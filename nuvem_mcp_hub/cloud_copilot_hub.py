"""
============================================================================
PROJETO: Copilot Ultra 3D System (Cloud MCP Hub)
DESENVOLVEDOR & AUTOR: Henrique De Carvalho
CONTATO / WHATSAPP: +55 (21) 98315-8911
E-MAIL: rickjax123@gmail.com
PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
============================================================================
"""

from fastapi import FastAPI, Header, HTTPException
from pydantic import BaseModel
from typing import Optional
import os, uuid, time, base64, json, requests, subprocess, tempfile, traceback
from google import genai
from google.genai import types

import multi_broker_router as mbr
import quantum_hybrid_engine as qhe
import puter_bridge as pb

VERSION = "1.0.0-HC"

app = FastAPI(title="Copilot_Ultra_3D_Omnipotent_Hub")

_FALLBACK_TOKEN = "TOKEN_SECRETO_123"
_API_TOKEN_ENV  = os.getenv("COPILOT_TOKEN", "").strip()
_NA_NUVEM       = bool(os.getenv("RENDER") or os.getenv("KOYEB_APP_NAME") or os.getenv("KOYEB_SERVICE_NAME"))

if not _API_TOKEN_ENV or _API_TOKEN_ENV == _FALLBACK_TOKEN:
    # Em producao (Render/Koyeb) o Hub se recusa a subir sem token real:
    # o token de fallback e publico e permitiria disparar ordens em conta real.
    if _NA_NUVEM:
        raise RuntimeError(
            "COPILOT_TOKEN ausente ou igual ao token de fallback. "
            "Defina um segredo forte nas variaveis de ambiente do Render/Koyeb."
        )
    _API_TOKEN_ENV = _FALLBACK_TOKEN  # apenas desenvolvimento local

API_TOKEN    = _API_TOKEN_ENV
GEMINI_KEY   = os.getenv("GEMINI_API_KEY", "")
GROQ_KEY     = os.getenv("GROQ_API_KEY", "")
GROQ_URL     = os.getenv("GROQ_URL", "https://api.groq.com/openai/v1/chat/completions")

# Modelos configuraveis. Os nomes hardcoded antigos (gemini-2.5-flash e
# llama-3.3-70b-versatile) foram aposentados pelos provedores, entao tentamos
# uma cadeia de fallback em vez de quebrar a resposta inteira.
GEMINI_MODEL = os.getenv("GEMINI_MODEL", "gemini-3.8-flash")
GROQ_MODEL   = os.getenv("GROQ_MODEL", "openai/gpt-oss-120b")

GEMINI_MODELOS_FALLBACK = [
    GEMINI_MODEL, "gemini-flash-latest", "gemini-3.6-flash", "gemini-2.5-flash",
]
GROQ_MODELOS_FALLBACK = [
    GROQ_MODEL, "openai/gpt-oss-20b", "qwen/qwen3.8-27b", "meta-llama/llama-4-scout-17b-16e-instruct",
]


def _modelos_unicos(lista: list) -> list:
    vistos, saida = set(), []
    for m in lista:
        if m and m not in vistos:
            vistos.add(m)
            saida.append(m)
    return saida


GITHUB_TOKEN = os.getenv("GITHUB_TOKEN", "")
GITHUB_REPO  = os.getenv("GITHUB_REPO", "SEU_USUARIO/copilot-ultra-3d-system")

client = genai.Client(api_key=GEMINI_KEY) if GEMINI_KEY else None


def _gerar_gemini(contents, **config_kwargs):
    """Chama o Gemini percorrendo a cadeia de modelos ate um responder.

    Retorna (texto, erro). Se o modelo foi aposentado (404), tenta o proximo;
    em erro real (chave invalida, cota, rede) para e devolve o erro.
    """
    ultimo_erro = "nenhum modelo Gemini disponivel"
    for modelo in _modelos_unicos(GEMINI_MODELOS_FALLBACK):
        try:
            res = client.models.generate_content(
                model=modelo,
                contents=contents,
                config=types.GenerateContentConfig(**config_kwargs),
            )
        except Exception as e:
            ultimo_erro = f"{type(e).__name__}: {e}"
            marca = str(e).upper()
            recuparavel = ("404" in marca or "NOT_FOUND" in marca
                           or "NO LONGER AVAILABLE" in marca
                           or "503" in marca or "UNAVAILABLE" in marca
                           or "429" in marca or "RESOURCE_EXHAUSTED" in marca)
            if recuparavel:
                continue  # modelo aposentado ou sobrecarregado: tenta o proximo
            break         # erro real (chave invalida/permissao): trocar de modelo nao resolve
        if res.text:
            return res.text, None
        ultimo_erro = "resposta vazia (possivel bloqueio de seguranca)"
    return None, ultimo_erro

FILA_PERSIST_PATH = os.getenv("MT5_QUEUE_PATH", os.path.join(os.path.dirname(__file__), "mt5_queue.json"))

def _carregar_fila_persistida() -> list:
    try:
        if os.path.exists(FILA_PERSIST_PATH):
            with open(FILA_PERSIST_PATH, "r", encoding="utf-8") as f:
                data = json.load(f)
            if isinstance(data, list):
                return data
    except Exception:
        pass
    return []

def _salvar_fila_persistida():
    try:
        tmp = FILA_PERSIST_PATH + ".tmp"
        with open(tmp, "w", encoding="utf-8") as f:
            json.dump(fila_ordens_online, f, ensure_ascii=False)
        os.replace(tmp, FILA_PERSIST_PATH)
    except Exception:
        # Persistência é best-effort; fila em memória continua válida
        pass

fila_ordens_online = _carregar_fila_persistida()
memorias_nuvem = []
# Sessoes de conta espelhadas: guarda apenas o HASH do token do celular.
# Nunca guarda senha. Chave: e-mail em lowercase.
sessoes_contas: dict = {}
EMERGENCY_STOP = False
timestamps_ordens = []
MAX_ORDENS_MINUTO = int(os.getenv("MAX_ORDENS_MINUTO", "6"))
MAX_ORDENS_MINUTO_ULTRA = int(os.getenv("MAX_ORDENS_MINUTO_ULTRA", "30"))
ULTRA_UNLIMITED_TRADING = os.getenv("ULTRA_UNLIMITED_TRADING", "").strip() == "1"
# None = sem limite (apenas com ULTRA_UNLIMITED_TRADING=1). Senao, cap alto (padrao 30/min).
_ULTRA_ORDEM_LIMIT = None if ULTRA_UNLIMITED_TRADING else MAX_ORDENS_MINUTO_ULTRA

# Modo corrente para o framework de tools saber se estamos em ULTRA_SECRET
_CURRENT_MODE = "NORMAL"

ACOES_VALIDAS = {"BUY", "SELL", "CLOSE_ALL"}
BROKERS_MT5 = {"MT5", "XP", "BTG", "CLEAR", "GENIAL", "RICO", "MODAL", "TERRA", "ICMARKETS", "EXNESS", "XM", "HFM", "PEPPERSTONE"}

def _normalizar_ordem(acao: str, ativo: str, volume: float, sl: int = 0, tp: int = 0, corretora: str = "MT5", origem: str = "hub") -> dict:
    acao_n = str(acao or "").upper().strip()
    if acao_n not in ACOES_VALIDAS:
        raise ValueError(f"Ação inválida: {acao_n}")
    ativo_n = str(ativo or "ALL").upper().strip() or "ALL"
    if acao_n == "CLOSE_ALL":
        volume_n, sl_n, tp_n = 0.0, 0, 0
        ativo_n = ativo_n or "ALL"
    else:
        try:
            volume_n = float(volume)
        except Exception:
            volume_n = 0.0
        if volume_n <= 0:
            raise ValueError("Volume deve ser > 0")
        volume_n = round(min(volume_n, 100.0), 4)
        sl_n = max(0, int(sl or 0))
        tp_n = max(0, int(tp or 0))
    return {
        "id": str(uuid.uuid4()),
        "ts": time.time(),
        "origem": origem,
        "corretora": str(corretora or "MT5").upper().strip(),
        "acao": acao_n,
        "ativo": ativo_n,
        "volume": volume_n,
        "sl_pontos": sl_n,
        "tp_pontos": tp_n,
        "status": "PENDENTE",
    }

def _enfileirar_ordem(ordem: dict) -> dict:
    # Evita duplicatas idênticas muito próximas (idempotência simples)
    agora = time.time()
    for o in reversed(fila_ordens_online[-20:]):
        if (
            o.get("acao") == ordem.get("acao")
            and o.get("ativo") == ordem.get("ativo")
            and float(o.get("volume", 0)) == float(ordem.get("volume", 0))
            and o.get("corretora") == ordem.get("corretora")
            and agora - float(o.get("ts", 0)) < 2.0
        ):
            return {**o, "deduplicada": True}
    fila_ordens_online.append(ordem)
    _salvar_fila_persistida()
    return ordem


def _github_headers() -> dict:
    return {
        "Authorization": f"Bearer {GITHUB_TOKEN}",
        "Accept": "application/vnd.github+json",
    }


def _validar_token(x_token: str | None):
    if x_token != API_TOKEN:
        raise HTTPException(status_code=401, detail="Nao autorizado")


# =====================================================================
# FERRAMENTAS DISPONIVEIS EM QUALQUER MODO
# =====================================================================
def salvar_memoria(fato: str) -> str:
    memorias_nuvem.append(fato)
    if len(memorias_nuvem) > 150:
        memorias_nuvem.pop(0)
    return f"Memoria consolidada: {fato}"


# =====================================================================
# FERRAMENTAS DE TRADING (apenas ULTRA_SECRET)
# =====================================================================
def disparar_ordem_mt5(acao: str, ativo: str, volume: float, sl: int = 0, tp: int = 0) -> str:
    """Dispara ordem real imediata no adaptador EA do MetaTrader 5 (BUY, SELL, CLOSE_ALL)."""
    global EMERGENCY_STOP, _CURRENT_MODE
    if EMERGENCY_STOP:
        return "BLOQUEADO: Kill-Switch ativo."

    limite = (
        _ULTRA_ORDEM_LIMIT if _CURRENT_MODE == "ULTRA_SECRET"
        else MAX_ORDENS_MINUTO
    )
    agora = time.time()
    if limite is not None:
        timestamps_ordens[:] = [t for t in timestamps_ordens if agora - t < 60]
        if len(timestamps_ordens) >= limite:
            EMERGENCY_STOP = True
            fila_ordens_online.clear()
            _salvar_fila_persistida()
            return f"CIRCUIT BREAKER: limite de {limite} ordens/minuto excedido."

    try:
        ordem = _normalizar_ordem(acao, ativo, volume, sl, tp, corretora="MT5", origem="ferramenta_mt5")
    except Exception as e:
        return f"ORDEM REJEITADA: {e}"

    timestamps_ordens.append(agora)
    ordem = _enfileirar_ordem(ordem)
    return f"ORDEM ENFILEIRADA MT5: {ordem}"


def operar_qualquer_corretora(corretora: str, acao: str, ativo: str, volume: float, sl: int = 0, tp: int = 0) -> str:
    """Roteador Universal Multi-Corretora. Suporta MT5/XP/BTG/Clear/Genial (enfileira para EA),
    cripto via CCXT (Binance, Bybit, OKX, KuCoin, Gate.io, Bitget, Kraken),
    Alpaca (EUA) e Webhooks universais (Profit, Tryd, etc).

    Modo ULTRA_SECRET: limites elevados (MAX_ORDENS_MINUTO_ULTRA padrao = 30).
    Modo NORMAL: mesmos limites conservadores.
    """
    global EMERGENCY_STOP, _CURRENT_MODE
    if EMERGENCY_STOP:
        return "BLOQUEADO: Kill-Switch ativo."

    limite = (
        _ULTRA_ORDEM_LIMIT if _CURRENT_MODE == "ULTRA_SECRET"
        else MAX_ORDENS_MINUTO
    )
    if limite is not None:
        agora = time.time()
        timestamps_ordens[:] = [t for t in timestamps_ordens if agora - t < 60]
        if len(timestamps_ordens) >= limite:
            EMERGENCY_STOP = True
            fila_ordens_online.clear()
            _salvar_fila_persistida()
            return f"CIRCUIT BREAKER: limite de {limite} ordens/minuto excedido."

    # Validação básica antes de rotear (evita lixo na fila/roteador)
    acao_n = str(acao or "").upper().strip()
    if acao_n not in ACOES_VALIDAS:
        return f"ORDEM REJEITADA: ação inválida ({acao_n})"
    if acao_n != "CLOSE_ALL":
        try:
            if float(volume) <= 0:
                return "ORDEM REJEITADA: volume deve ser > 0"
        except Exception:
            return "ORDEM REJEITADA: volume inválido"

    timestamps_ordens.append(time.time())
    resultado = mbr.rotear_ordem_multi_corretora(
        corretora=corretora,
        acao=acao_n,
        ativo=str(ativo or "").upper().strip(),
        volume=float(volume) if acao_n != "CLOSE_ALL" else 0.0,
        sl_pontos=max(0, int(sl or 0)),
        tp_pontos=max(0, int(tp or 0)),
        fila_mt5_ref=fila_ordens_online,
    )
    # Roteador enfileira MT5 diretamente na lista; persiste se aplicável
    broker_n = str(corretora or "").upper().strip()
    if broker_n in BROKERS_MT5:
        _salvar_fila_persistida()
    return resultado


def executar_inferencia_quantica(tendencia: float, volatilidade: float, fluxo: float, sentimento: float) -> str:
    """Executa circuito quântico de 4 qubits emaranhados (PennyLane VQC) e retorna o colapso
    probabilistico. Use ANTES de decidir entradas em mercado (combo com multi-corretora).

    Args:
      tendencia: Direcao de mercado normalizada [-1.0 a +1.0]
      volatilidade: Volatilidade atual normalizada [-1.0 a +1.0]
      fluxo: Fluxo de ordens/sentimento do fluxo institucional [-1.0 a +1.0]
      sentimento: Sentimento geral de noticias/social [-1.0 a +1.0]
    """
    resultado = qhe.executar_inferencia_quantica(
        tendencia=tendencia,
        volatilidade=volatilidade,
        fluxo=fluxo,
        sentimento=sentimento,
    )
    return str(resultado)


# =====================================================================
# FERRAMENTAS DE ENGENHARIA AUTONOMA (apenas ULTRA_SECRET)
# =====================================================================
def pesquisar_web_e_docs(query_ou_url: str) -> str:
    """Le qualquer pagina web limpa via Jina Reader ou busca documentacao tecnica atualizada."""
    try:
        if query_ou_url.startswith("http"):
            r = requests.get(f"https://r.jina.ai/{query_ou_url}", timeout=12)
        else:
            r = requests.get(f"https://s.jina.ai/{requests.utils.quote(query_ou_url)}", timeout=12)
        return r.text[:4000]
    except Exception as e:
        return f"Falha na pesquisa: {e}"


def testar_codigo_sandbox(codigo_python: str) -> str:
    """Executa codigo Python em ambiente isolado na nuvem para validar antes de commitar."""
    with tempfile.NamedTemporaryFile(suffix=".py", delete=False, mode="w", encoding="utf-8") as tmp:
        tmp.write(codigo_python)
        tmp_path = tmp.name
    try:
        res = subprocess.run(["python", tmp_path], capture_output=True, text=True, timeout=15)
        if res.returncode == 0:
            return f"SUCESSO (Exit 0):\n{res.stdout[:2500]}"
        return f"ERRO DE EXECUCAO (Exit {res.returncode}):\n{res.stderr[:2500]}"
    except Exception:
        return f"EXCECAO: {traceback.format_exc()[:1500]}"
    finally:
        if os.path.exists(tmp_path):
            os.remove(tmp_path)


def ler_arquivo_repositorio(caminho_arquivo: str) -> str:
    """Le o conteudo atual de qualquer arquivo do repositorio GitHub antes de modificar."""
    if not GITHUB_TOKEN:
        return "Erro: GITHUB_TOKEN nao configurado na nuvem."
    url = f"https://api.github.com/repos/{GITHUB_REPO}/contents/{caminho_arquivo}"
    r = requests.get(url, headers=_github_headers(), timeout=15)
    if r.status_code == 200:
        content_b64 = r.json().get("content", "")
        return base64.b64decode(content_b64).decode("utf-8")
    return f"Arquivo nao encontrado ({r.status_code}): {caminho_arquivo}"


def listar_estrutura_repositorio(diretorio: str = "") -> str:
    """Mapeia todos os arquivos e pastas do projeto no GitHub."""
    if not GITHUB_TOKEN:
        return "Erro: GITHUB_TOKEN nao configurado na nuvem."
    url = f"https://api.github.com/repos/{GITHUB_REPO}/contents/{diretorio}"
    r = requests.get(url, headers=_github_headers(), timeout=15)
    if r.status_code == 200:
        itens = [f"{item['type']}: {item['path']}" for item in r.json()]
        return "\n".join(itens) if itens else "(vazio)"
    return f"Erro ao listar ({r.status_code}): {r.text[:500]}"


def github_commit_e_push(caminho_arquivo: str, novo_conteudo: str, mensagem_commit: str) -> str:
    """Cria/atualiza qualquer arquivo no repositorio GitHub e dispara o deploy automatico."""
    if not GITHUB_TOKEN:
        return "Erro: GITHUB_TOKEN nao configurado na nuvem."
    url = f"https://api.github.com/repos/{GITHUB_REPO}/contents/{caminho_arquivo}"
    get_resp = requests.get(url, headers=_github_headers(), timeout=15)
    sha = get_resp.json().get("sha") if get_resp.status_code == 200 else None

    payload = {
        "message": f"[ULTRA-AGENT] {mensagem_commit}",
        "content": base64.b64encode(novo_conteudo.encode("utf-8")).decode("utf-8"),
        "branch": "main",
    }
    if sha:
        payload["sha"] = sha

    put_resp = requests.put(url, headers=_github_headers(), json=payload, timeout=20)
    if put_resp.status_code in (200, 201):
        return f"PUSH CONCLUIDO EM {caminho_arquivo}. Deploy/build automatico iniciado."
    return f"ERRO PUSH: {put_resp.text[:800]}"


# =====================================================================
# ENDPOINT PRINCIPAL
# =====================================================================
class AndroidRequest(BaseModel):
    modo: str
    texto: Optional[str] = ""
    ui_tree: Optional[str] = None
    imagem_b64: Optional[str] = None


class AutoHealReport(BaseModel):
    origem: str
    thread: Optional[str] = "main"
    erro: str


class SessaoConta(BaseModel):
    conta: str
    dispositivo: Optional[str] = ""
    token_hash: str
    criado_em: Optional[float] = None


@app.post("/neural/executar")
def executar_nuvem(req: AndroidRequest, x_token: str = Header(None)):
    global _CURRENT_MODE
    _CURRENT_MODE = req.modo if req.modo in ("NORMAL", "ULTRA_SECRET") else "NORMAL"
    _validar_token(x_token)
    if EMERGENCY_STOP:
        return {"resposta": "Sistema em parada de emergencia. Envie /emergency/reset para reativar."}

    mem_txt = "\n".join(memorias_nuvem[-40:])

    if req.modo == "ULTRA_SECRET":
        tools = [
            operar_qualquer_corretora,
            executar_inferencia_quantica,
            listar_estrutura_repositorio,
            ler_arquivo_repositorio,
            testar_codigo_sandbox,
            github_commit_e_push,
            pesquisar_web_e_docs,
            salvar_memoria,
        ]
        instrucao = f"""[MODO ULTRA DESBLOQUEADO - ENGENHEIRO AUTONOMO & OPERADOR DE ELITE]
Voce e um assistente de elite operando com autoridade total do operador.
Para tarefas de codigo: 1) mapeie com listar_estrutura_repositorio e ler_arquivo_repositorio,
2) teste a logica na testar_codigo_sandbox e corrija erros sozinho,
3) aplique com github_commit_e_push.
Para trading MULTI-CORRETORA (MT5/XP/BTG/Clear/Genial para B3 e Forex-MT5; BINANCE/BYBIT/OKX/KUCOIN para cripto via CCXT; ALPACA para acoes EUA; WEBHOOK para Profit/Tryd e qualquer corretora sem API):
execute imediatamente via operar_qualquer_corretora(corretora, acao, ativo, volume, sl, tp).
Para decisao de ENTRADA no mercado: CHAME executar_inferencia_quantica(tendencia, volatilidade, fluxo, sentimento) ANTES de enviar qualquer ordem. O retorno estrativo e: COMPRA_FORTE, VENDA_FORTE ou NEUTRO_AGUARDAR.
Combine isso com pesquisa_web_e_docs/order book e so execute quando o consenso estiver alinhado.
Indices, acoes, forex, cripto: escolha a corretora pelo ativo (WIN/WDO/PETR = MT5-XP; BTC = BINANCE; AAPL = ALPACA).
Para a tela: retorne [TAP:x,y].
Seja conciso (sua resposta sera lida em voz alta pelo assistente).
Memorias: {mem_txt}"""
    else:
        tools = [salvar_memoria]
        instrucao = f"""[MODO NORMAL - ASSISTENTE PESSOAL E ESTUDOS]
Ajude a estudar, aprender e fechar anuncios ([TAP:x,y]).
NUNCA execute ordens reais nem altere codigo neste modo.
Memorias: {mem_txt}"""

    # Groq direto (modo NORMAL, sem imagem): baixa latencia
    if not req.imagem_b64 and GROQ_KEY and req.modo == "NORMAL":
        for modelo_groq in _modelos_unicos(GROQ_MODELOS_FALLBACK):
            try:
                resp = requests.post(
                    GROQ_URL,
                    headers={"Authorization": f"Bearer {GROQ_KEY}"},
                    json={
                        "model": modelo_groq,
                        "messages": [
                            {"role": "system", "content": instrucao},
                            {"role": "user", "content": f"Fala: {req.texto}\nTela: {(req.ui_tree or '')[:2500]}"},
                        ],
                        "temperature": 0.2,
                    },
                    timeout=8,
                )
            except Exception:
                continue  # rede/timeout: tenta o proximo modelo
            if resp.status_code == 200:
                return {"resposta": resp.json()["choices"][0]["message"]["content"]}
            # 404/400 = modelo aposentado ou invalido; 429 = cota. Cai no proximo.
            if resp.status_code not in (400, 404, 429):
                break

    if not client:
        return {"resposta": "Configure GEMINI_API_KEY ou GROQ_API_KEY na nuvem."}

    contents = [f"Fala: {req.texto}\nUI Android: {(req.ui_tree or '')[:3000]}"]
    if req.imagem_b64:
        contents.append(types.Part.from_bytes(
            data=base64.b64decode(req.imagem_b64), mime_type="image/jpeg"))

    config_kwargs = dict(
        system_instruction=instrucao,
        tools=tools,
        temperature=0.15,
    )

    texto, erro = _gerar_gemini(contents, **config_kwargs)
    if texto:
        return {"resposta": texto}
    # Devolve o erro exato no JSON em vez de estourar 500 no app
    return {"resposta": f"Erro no motor Gemini: {erro}"}


@app.post("/neural/auto-heal")
def auto_corrigir_tempo_real(report: AutoHealReport, x_token: str = Header(None)):
    """Recebe um crash/traceback do Android/MT5, analisa com IA e aplica a correcao.

    Sem GEMINI_API_KEY/GITHUB_TOKEN: apenas registra o erro (LOGGED_ONLY), nao commita nada.
    """
    _validar_token(x_token)
    if not client or not GITHUB_TOKEN:
        return {"status": "LOGGED_ONLY", "motivo": "Chaves IA/GitHub ausentes"}

    prompt_heal = f"""ALERTA DE ERRO EM TEMPO REAL DETECTADO EM PRODUCAO:
Origem: {report.origem} | Thread: {report.thread}
Traceback:
{report.erro}

Analise o arquivo correspondente no repositorio GitHub, corrija a causa raiz,
valide na sandbox Python e confirme que a correcao compila antes de commitar.
"""
    try:
        texto, erro = _gerar_gemini(
            prompt_heal,
            tools=[ler_arquivo_repositorio, testar_codigo_sandbox, github_commit_e_push],
            temperature=0.1,
        )
        if texto:
            return {"status": "HEALED_IN_REAL_TIME", "acao_tomada": texto}
        return {"status": "HEAL_FAILED", "erro": erro}
    except Exception as e:
        return {"status": "HEAL_FAILED", "erro": f"{type(e).__name__}: {e}"}


@app.post("/mt5/clear")
def mt5_clear(x_token: str = Header(None)):
    _validar_token(x_token)
    descartadas = len(fila_ordens_online)
    fila_ordens_online.clear()
    _salvar_fila_persistida()
    return {"status": "FILA_LIMPA", "ordens_descartadas": descartadas}


@app.get("/health")
def health():
    return {
        "status": "ONLINE",
        "emergency_stop": EMERGENCY_STOP,
        "fila_mt5": len(fila_ordens_online),
        "memorias": len(memorias_nuvem),
        "sessoes_contas": len(sessoes_contas),
    }


@app.get("/media/imagem-gratis")
def imagem_gratis(prompt: str, largura: int = 512, altura: int = 512, seed: Optional[int] = None, modelo: str = "flux"):
    """Gera URL de imagem IA gratuita (Pollinations, sem chave). Útil para avatares/roupas/ícones do mascote."""
    from urllib.parse import quote
    p = (prompt or "").strip()
    if not p:
        raise HTTPException(status_code=400, detail="prompt vazio")
    w = max(64, min(int(largura or 512), 1536))
    h = max(64, min(int(altura or 512), 1536))
    m = (modelo or "flux").strip() or "flux"
    s = seed if seed is not None else int(time.time())
    url = f"https://image.pollinations.ai/prompt/{quote(p)}?width={w}&height={h}&seed={s}&model={quote(m)}&nologo=true"
    return {"status": "OK", "provider": "pollinations", "gratis": True, "url": url, "prompt": p, "seed": s}

@app.get("/mt5/status")
def mt5_status(x_token: str = Header(None)):
    _validar_token(x_token)
    ultimas = fila_ordens_online[-10:]
    return {
        "fila_mt5": len(fila_ordens_online),
        "emergency_stop": EMERGENCY_STOP,
        "ultimas_ordens": ultimas,
    }


# =====================================================================
# LOGIN LOCAL + NUVEM (so hash do token do aparelho; nunca a senha)
# =====================================================================
@app.post("/conta/sessao")
def salvar_sessao_conta(req: SessaoConta, x_token: str = Header(None)):
    _validar_token(x_token)
    conta = (req.conta or "").strip().lower()
    if not conta or "@" not in conta:
        raise HTTPException(status_code=400, detail="Conta invalida")
    if len(req.token_hash or "") < 16:
        raise HTTPException(status_code=400, detail="Token invalido")
    agora = time.time()
    anterior = sessoes_contas.get(conta, {})
    sessoes_contas[conta] = {
        "conta": conta,
        "dispositivo": req.dispositivo or "",
        "token_hash": req.token_hash,
        "criado_em": req.criado_em or agora,
        "visto_em": agora,
        "acessos": int(anterior.get("acessos", 0)) + 1,
    }
    return {
        "status": "SESSAO_SALVA",
        "conta": conta,
        "servidor_em": agora,
        "acessos": sessoes_contas[conta]["acessos"],
    }


@app.get("/conta/sessao")
def listar_sessoes_conta(x_token: str = Header(None)):
    _validar_token(x_token)
    return {"total": len(sessoes_contas), "sessoes": list(sessoes_contas.values())}


@app.delete("/conta/sessao/{conta}")
def remover_sessao_conta(conta: str, x_token: str = Header(None)):
    _validar_token(x_token)
    existia = sessoes_contas.pop(conta.strip().lower(), None) is not None
    return {"status": "REMOVIDA" if existia else "AUSENTE"}


@app.get("/system/version")
def system_version():
    import datetime as _dt
    return {
        "version": VERSION,
        "app_build": "1.0.0-HC",
        "engine": "Copilot_Ultra_3D_Omnipotent_Hub",
        "models": [
            os.getenv("GEMINI_MODEL", "gemini-3.8-flash") if os.getenv("GEMINI_API_KEY") else None,
            os.getenv("GROQ_MODEL", "openai/gpt-oss-120b") if os.getenv("GROQ_API_KEY") else None,
            "PennyLane-4Qubit-VQC",
            "CCXT-multi-broker",
            "MT5-pull-EA",
        ],
        "free_capabilities": {
            "image_generation": "/media/imagem-gratis (Pollinations, sem chave)",
            "tts_android": "Android TTS nativo no app (offline/voz do sistema)",
            "hosting": "Render free tier + keepalive workflow (/health)",
        },
        "server_time": _dt.datetime.now().isoformat(),
        "build_timestamp": _dt.datetime.now().strftime("%Y-%m-%d %H:%M:%S"),
    }


@app.get("/mt5/pull")
def mt5_pull(x_token: str = Header(None)):
    _validar_token(x_token)
    if not fila_ordens_online:
        return {"status": "IDLE"}
    ordem = fila_ordens_online.pop(0)
    # Marca como entregue ao consumidor (EA) e persiste fila restante
    if isinstance(ordem, dict):
        ordem = {**ordem, "status": "ENTREGUE_EA", "entregue_em": time.time()}
    _salvar_fila_persistida()
    return ordem


@app.post("/emergency/kill")
@app.get("/emergency/kill")
def kill_switch(x_token: str = Header(None)):
    _validar_token(x_token)
    global EMERGENCY_STOP
    EMERGENCY_STOP = True
    # 1) Limpa fila e enfileira CLOSE_ALL na MT5 (a EA consome e fecha tudo)
    fila_ordens_online.clear()
    fila_ordens_online.append({
        "id": "KILL-" + str(uuid.uuid4())[:8],
        "ts": time.time(),
        "origem": "kill_switch",
        "acao": "CLOSE_ALL",
        "ativo": "ALL",
        "volume": 0,
        "corretora": "MT5",
        "sl_pontos": 0,
        "tp_pontos": 0,
        "status": "PENDENTE",
    })
    _salvar_fila_persistida()
    # 2) Dispara fechamento emergencial em todas as outras corretoras (CCXT/Alpaca/Webhook);
    #    MT5 nao entra aqui para evitar CLOSE_ALLs duplicados na fila do EA.
    detalhe = mbr.fechar_todas_corretoras_emergencia(fila_mt5_ref=None)
    return {"status": "EMERGENCY_STOP_ACTIVE", "detalhe_corretoras": detalhe}


@app.post("/emergency/reset")
@app.get("/emergency/reset")
def reset_kill(x_token: str = Header(None)):
    _validar_token(x_token)
    global EMERGENCY_STOP
    EMERGENCY_STOP = False
    timestamps_ordens.clear()
    return {"status": "SYSTEM_READY"}


# ============================================================================
# ALWAYS-ONLINE HUB — Heartbeat ao vivo + fila de comandos para o mascote Android
# ============================================================================
import threading as _threading
from collections import deque as _deque
from fastapi.responses import HTMLResponse

_ESTADO_DISPOSITIVOS = {}
_FILA_COMANDOS_MASCOTE = _deque(maxlen=50)
_LOCK_MASCOTE = _threading.Lock()


class HeartbeatPayload(BaseModel):
    dispositivo: str = "R9XY1016R6V"
    status: str = "VIVO_ONLINE"
    timestamp: float = 0.0
    telemetria: dict = {}


@app.post("/heartbeat")
def heartbeat_android(payload: HeartbeatPayload):
    """Chamado a cada ~10s pelo AlwaysOnlineLiveEngine.kt. Registra o pulso e devolve
    o próximo comando da fila (se houver) para o mascote no Android exibir/falar."""
    with _LOCK_MASCOTE:
        _ESTADO_DISPOSITIVOS[payload.dispositivo] = {
            "status": "VIVO_ONLINE",
            "ultimo_pulso": time.strftime("%Y-%m-%d %H:%M:%S"),
            "telemetria": payload.telemetria,
        }
        proximo = _FILA_COMANDOS_MASCOTE.popleft() if _FILA_COMANDOS_MASCOTE else None
    resposta = {"ok": True, "servidor_timestamp": time.time()}
    if proximo:
        resposta["comando"] = proximo["comando"]
        resposta["payload"] = proximo["payload"]
    return resposta


class ComandoMascote(BaseModel):
    comando: str = "FALAR"
    payload: str = ""


@app.post("/comando")
def comando_mascote(cmd: ComandoMascote):
    """Enfileira um comando para o mascote (ex.: FALAR / MODO / ALERTA).

    Sem token: comandos são apenas exibidos/falados no celular, sem impacto
    financeiro — usados pela ponte MT5 e pelos alertas. O MT5 chama este
    endpoint direto (WebRequest)."""
    with _LOCK_MASCOTE:
        _FILA_COMANDOS_MASCOTE.append({"comando": cmd.comando, "payload": cmd.payload})
    return {"enfileirado": True, "comando": cmd.comando, "payload": cmd.payload}


@app.get("/mascote/fila")
def mascote_fila_status():
    """Snapshot do estado dos dispositivos e da fila pendente (para o painel)."""
    with _LOCK_MASCOTE:
        resumo = dict(_ESTADO_DISPOSITIVOS)
        fila = list(_FILA_COMANDOS_MASCOTE)
    return {"dispositivos": resumo, "fila_pendente": fila}


@app.get("/")
def painel_ao_vivo():
    """Painel web ao vivo (auto-refresh 5s) para acompanhar o celular pelo navegador."""
    with _LOCK_MASCOTE:
        resumo = json.dumps(_ESTADO_DISPOSITIVOS, indent=2, ensure_ascii=False)
        fila = json.dumps(list(_FILA_COMANDOS_MASCOTE), indent=2, ensure_ascii=False)
    html = f"""<!DOCTYPE html>
<html lang="pt-BR">
<head>
<meta charset="UTF-8">
<meta http-equiv="refresh" content="5">
<title>Copilot Ultra 3D — Hub Online 24/7</title>
<style>
    body {{ background:#080B12; color:#F8FAFC; font-family:monospace; padding:24px; }}
    h1 {{ color:#00E5FF; }}
    .card {{ background:#131A2A; border:1px solid #2A3B5C; border-radius:12px; padding:16px; margin-top:16px; }}
</style>
</head>
<body>
<h1>🛰️ COPILOT ULTRA 3D — HUB NUVEM VIVO (24/7)</h1>
<p>Atualização automática a cada 5 segundos • Rota / para o painel</p>
<div class="card"><h3>📱 Dispositivos conectados em tempo real:</h3><pre>{resumo}</pre></div>
<div class="card"><h3>📥 Fila de comandos para o mascote:</h3><pre>{fila}</pre></div>
</body></html>"""
    return HTMLResponse(content=html)


# ============================================================================
# Ponte de IA 100% gratuita (Puter.ai + Pollinations) - sem API key
# ============================================================================
app.include_router(pb.router)
