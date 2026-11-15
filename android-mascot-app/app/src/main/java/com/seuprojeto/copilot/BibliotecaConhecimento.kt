/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Biblioteca de Conhecimento)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * ============================================================================
 * Biblioteca compacta e pronta para voz: cada entrada tem palavras-chave
 * (sem acentos) + uma frase útil de até ~280 caracteres, como um bom amigo
 * explicaria. Consultada pelo WakeCommandDispatcher em:
 *   "MASCOTE O QUE VOCÊ SABE SOBRE <tema>"
 *   "MASCOTE EXPLIQUE <tema>"
 *   "MASCOTE DEFINIÇÃO DE <tema>"
 *   "MASCOTE BIBLIOTECA" (lista os temas cobertos)
 * ============================================================================
 */

package com.seuprojeto.copilot

object BibliotecaConhecimento {

    data class Entrada(val chaves: List<String>, val resposta: String)

    private fun norm(s: String): String =
        java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .lowercase(java.util.Locale("pt", "BR"))
            .replace(Regex("[^a-z0-9 ]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    private val ENTRADAS = listOf(
        // ---------- SAÚDE & BEM-ESTAR ----------
        Entrada(listOf("agua", "hidratacao"), "Água: o corpo perde água o tempo todo (suor, respiração, urina). Uma referência simples são 2 litros por dia, mas o melhor sinal é a sede e a cor da urina (clara = bem hidratado). Em dias quentes ou com exercício, os 2,5 a 3 litros fazem sentido."),
        Entrada(listOf("dormir", "sono", "acordar cedo"), "Sono: o adulto médio precisa de 7 a 9 horas. Dormir pouco derruba atenção, humor e memória. Dica prática: mesmo horário de dormir e acordar, celular longe da cama, quarto escuro e frio. Soneca de 20 minutos rende sem roubar sono noturno."),
        Entrada(listOf("preguica", "procrastinacao", "procrastinar"), "Procrastinação é falta de clareza + medo do desconforto, quase nunca 'preguiça'. Técnica útil: regra dos 2 minutos (se leva menos que 2 minutos, faz agora) e dividir a tarefa em passos ridículos de fáceis; começar é a parte mais difícil."),
        Entrada(listOf("estresse", "ansiedade"), "Estresse e ansiedade: o corpo reage como se houvesse perigo real (adrenalina, coração acelerado). Técnicas de emergência: respiração 4-7-8 (inspira 4, segura 7, solta 8), nomear 5 coisas que você vê, e alongar. Se for persistente, um médico ou psicólogo é o caminho certo — não é fraqueza, é cuidado."),
        Entrada(listOf("cafe", "cafeina"), "Café: a cafeína bloqueia a adenosina (química do sono). Efeito máximo em 30-60 min, meia-vida ~5 horas. Corte o café depois das 15h se o sono estiver ruins. Uma dose de 50-400mg/dia é segura para a maioria dos adultos."),
        Entrada(listOf("exercicio", "academia", "treino"), "O corpo humano é feito para se mover. O mínimo que muda tudo: 150 min por semana de caminhada/cardio + 2 sessões de força (pode ser em casa). Constância vence intensidade — melhor 20 min todo dia do que 2h no sábado."),
        Entrada(listOf("alimentacao", "dieta", "comida"), "Regra 80/20: 80% de comida de verdade (arroz, feijão, legumes, frutas, ovos, carne, peixe, farinhas integrais), 20% de prazer sem culpa. Fibra antes de carboidrato simples, proteína em toda refeição, e água antes de comer."),
        Entrada(listOf("banco de horas", "sono polifasico"), "Sono polifásico não engana o corpo a longo prazo — o cérebro paga a conta (memória, humor, risco cardiovascular). Dormir o suficiente e tirar sonecas curtas (até 30 min) é a estratégia real para quem acorda cedo."),

        // ---------- DINHEIRO & TRABALHO ----------
        Entrada(listOf("juros compostos", "juros"), "Juros compostos = dinheiro gerando dinheiro. A conta mágica: quanto antes começar, mais trabalha por você; quanto mais tira no começo pra consumir, menos sobra. Regra prática: 10%+ da renda investida todo mês, automático, sem discutir com você mesmo."),
        Entrada(listOf("reserva de emergencia", "emergencia"), "Reserva de emergência: 3 a 6 meses do custo de vida, guardados em aplicação fácil de resgatar (Tesouro Selic, CDB líquida de liquidez diária). É o que transforma 'perdeu o emprego' de tragédia em inconveniência."),
        Entrada(listOf("dividas", "divida", "financiamento"), "Dívidas com juros altos (cartão, cheque especial, crediário) são o inimigo nº 1: pagam taxa astronômica. Prioridade: quitar os juros maiores primeiro (bola de neve), renegociar o resto, e nunca rolar fatura do cartão para o mês seguinte."),
        Entrada(listOf("cartao de credito", "cartao"), "Cartão de crédito é ferramenta, não é renda extra. Trate a fatura como dinheiro que já saiu: controle gastos por categoria, ative débito automático de mínimo zero (pague o total), e desconfie de anuidade — muitos bancos isentam sob pedido."),
        Entrada(listOf("negociar", "negociacao"), "Negociação básica: quem fala primeiro da condição perde força. Pergunte, escute, questione o custo total, e ofereça à vista com desconto; tudo é negociável — do plano de celular à prestação da casa. Silêncio estratégico funciona."),
        Entrada(listOf("imposto de renda", "irpf"), "Imposto de Renda: quem tem renda até o limite de isenção do ano é dispensado; acima, declara até o prazo (geralmente maio). Guarde comprovantes de saúde, educação e previdência — eles reduzem legítimo imposto a pagar."),
        Entrada(listOf("aposentadoria", "previdencia"), "Aposentadoria: a Previdência oficial ajuda, mas não é suficiente. Previdência privada com taxa de administração abaixo de 1,5% e tabela regressiva, ou CDBs/Tesouro, compõem longo prazo com segurança jurídica. Comece já — mesmo com pouco."),
        Entrada(listOf("carreira", "salario", "promocao"), "Carreira se constrói com: ser difícil de substituir (habilidade rara), visibilidade (suas entregas conhecidas pelo chefe certo) e negociação na hora certa (após resultados fortes). Ninguém oferece; você pede."),
        Entrada(listOf("curriculo", "entrevista"), "Currículo: 1 página, resultados concretos ('reduzi 20% dos custos', 'atendia 50 clientes/mês'), não só tarefas. Entrevista: estudar a empresa, preparar 3 histórias de conquistas (método STAR: situação, tarefa, ação, resultado), perguntar ao final."),
        Entrada(listOf("freela", "freelancer", "renda extra"), "Renda extra: venda o que você já sabe (aulas, design, edição, manutenção, consultoria) antes de aprender algo novo. Comece grátis para 2-3 pessoas para montar portfólio, depois cobre. Consistência vence perfeição."),

        // ---------- TECNOLOGIA & INTERNET ----------
        Entrada(listOf("senha", "seguranca digital", "senhas fortes"), "Senhas: 1 frase longa e pessoal por site (ex: café-terra-cobra-azul), nunca repetidas, com 2FA quando disponível. Um gerenciador de senhas (Bitwarden, 1Password) elimina o problema de lembrar de tudo."),
        Entrada(listOf("phishing", "golpes", "golpe por email"), "Phishing: desconfie de pressa + pedido de senha/pix/código, remetente estranho ou link que não aponta para o domínio oficial. Passe o mouse sobre o link antes de clicar (no celular: segurar o link mostra o destino). Na dúvida, NÃO clique — vá pelo app oficial."),
        Entrada(listOf("wifi", "wi-fi"), "Wi-Fi cai? Roteador no alto e no centro, longe do micro-ondas e de espelhos; 2,4GHz atravessa paredes, 5GHz é mais rápido porém mais fraco a distância; trocava a senha padrão do painel do roteador. Reiniciar resolve metade dos problemas."),
        Entrada(listOf("vpn"), "VPN: criptografa seu tráfego e esconde o que você acessa da rede local. Útil em Wi-Fi público (aeroporto, café) e para acessar suas contas de outros países. Não deixa você anônimo na internet — só protege a viagem do dado."),
        Entrada(listOf("backup", "backup de arquivos"), "Backup: regra 3-2-1 — 3 cópias, 2 mídias diferentes, 1 fora de casa. Celular: Google Fotos/iCloud já faz boa parte; computador: HD externo + nuvem. Backup que não é testado não existe."),
        Entrada(listOf("nova pasta", "organizacao digital"), "Organização digital: uma pasta-mãe por ano (2026/), subpastas por projeto, nomes com data (2026-03-15-orcamento), desktop sem ícone, e revisão mensal de 10 minutos. Se você não acha em 30 segundos, o sistema está errado."),

        // ---------- ROBÓTICA & IA ----------
        Entrada(listOf("robo", "robotica"), "Robô: toda máquina que percebe o ambiente (sensores), decide (controle/IA) e age (atuadores). O ponto fraco historicamente é percepção e bateria — por isso robôs industriais trabalham em celas delimitadas e robôs domésticos são simples."),
        Entrada(listOf("ia", "inteligencia artificial"), "IA: sistemas que aprendem padrões a partir de exemplos em vez de regras escritas. Tipos úteis hoje: modelos de linguagem (texto), visão (reconhecer imagens), previsão (séries temporais) e decisão (jogos/automação). Limitação: ela generaliza mal fora do que viu — sempre confira."),
        Entrada(listOf("chatgpt", "llm", "modelo de linguagem"), "Modelos de linguagem (LLMs): preveem a próxima palavra com base em trilhões de exemplos; por isso são bons em texto, resumo e código, e ruins em fatos muito novos ou exatos (confira fontes). Melhor resultado: contexto rico + pedido específico + exemplos do formato desejado."),
        Entrada(listOf("prompt"), "Prompt eficaz: diga papel, contexto, objetivo, formato, e dê um exemplo do resultado. 'Você é um especialista em X; preciso de Y em até 200 palavras; segue um exemplo do que quero' rende 10x mais que 'me fale sobre X'."),
        Entrada(listOf("automacao", "rotinas"), "Automação: tudo que você faz igual 3 vezes por semana é candidato. Comece com gatilhos simples (quando chega email X → salva em planilha → notifica). Ferramentas: Atalhos (iPhone), Tasker (Android), Zapier/Make (nuvem)."),
        Entrada(listOf("algoritmo"), "Algoritmo é simplesmente uma receita de passos. Todo app, jogo e sistema operacional roda um. O poder não está na palavra difícil, está na precisão: a mesma instrução ambígua produz resultados diferentes sempre."),
        Entrada(listOf("drone"), "Drones: mini aeronaves controladas por rádio com giroscópios e GPS. Voar é saber os limites legais (não acima de 120m, longe de aeroportos, sem pessoas) e a autonomia da bateria (15-30 min na prática)."),
        Entrada(listOf("automata", "automacao residencial", "casa inteligente"), "Casa inteligente: começa por iluminação (lâmpadas Wi-Fi/Tuya) e assistente de voz. Regra: tudo que dá para automatizar por horário (irrigação, luzes, aquecimento) deve ser, e o que não controla nada bem, não vale o preço."),

        // ---------- HISTÓRIA & MUNDO ----------
        Entrada(listOf("segunda guerra mundial", "segunda guerra"), "Segunda Guerra Mundial (1939-1945): o maior conflito da história. Começou com a invasão da Polônia pela Alemanha nazista, envolveu 70+ países e terminou com a rendição da Alemanha e do Japão (bombas atômicas em Hiroshima e Nagasaki). Resultou na ONU e na divisão do mundo em Guerra Fria."),
        Entrada(listOf("revolucao francesa"), "Revolução Francesa (1789-1799): o povo derrubou a monarquia absolutista, aboliu privilégios de nobreza/clero e espalhou os ideais de liberdade, igualdade e fraternidade — que até hoje são base das democracias ocidentais."),
        Entrada(listOf("independencia do brasil", "independencia brasil"), "Independência do Brasil: em 7 de setembro de 1822, às margens do rio Ipiranga, Dom Pedro gritou 'Independência ou morte!' e rompeu com Portugal, após pressões inglesas e portuguesas e a chegada das Cortes. Primeiro governo: monarquia constitucional."),
        Entrada(listOf("guerra fria"), "Guerra Fria (1947-1991): disputa entre EUA (capitalismo/OTAN) e URSS (socialismo/Pacto de Varsóvia), sem guerra direta entre os dois — só por intermediários (Coreia, Vietnã, Afeganistão), propaganda e corrida armamentista e espacial. Acabou com a queda do Muro de Berlim (1989) e o fim da URSS."),
        Entrada(listOf("revolucao industrial"), "Revolução Industrial (século 18-19): a máquina a vapor trocou força humana e animal por máquinas; fábricas concentraram trabalho e criaram cidades, o capitalismo moderno e os direitos dos trabalhadores (via sindicatos e lutas)."),
        Entrada(listOf("renascimento"), "Renascimento (séculos 14-16): redescoberta dos textos clássicos, racionalismo, arte humanista (Leonardo, Michelangelo), navegações e o início da ciência moderna. Foi a ponte entre a Idade Média e o mundo moderno."),

        // ---------- CIÊNCIA & NATUREZA ----------
        Entrada(listOf("buraco negro"), "Buraco negro: região do espaço onde a gravidade é tão forte que nada escapa — nem a luz. Forma-se do colapso de estrelas muito massivas. Dá para 'ver' pela luz que se curva ao redor e pelo disco de acreção."),
        Entrada(listOf("gravidade"), "Gravidade é a curvatura do espaço-tempo perto de massa (Einstein generalizou Newton). Na prática, tudo cai em direção ao centro da Terra a 9,8 m/s²; a Lua não cai porque está sempre 'errando o alvo' em órbita."),
        Entrada(listOf("dna", "genoma"), "DNA é o código da vida: 4 letrinhas (A, T, C, G) escritas em sequência; 3 bilhões delas em cada célula humana. Ele comanda proteínas e traços. Mutações são erros na cópia — quase todos inofensivos ou ruins, raríssimos bons."),
        Entrada(listOf("evolucao"), "Evolução: espécies mudam porque os mais adaptados ao ambiente reproduzem mais (seleção natural, Darwin). Em milhões de anos, pequenas mudanças viram espécies novas. Somos parentes de todos os seres vivos (últimos ancestrais comuns há ~650 milhões de anos)."),
        Entrada(listOf("fotossintese"), "Fotossíntese: plantas usam luz solar + água + gás carbônico para fazer açúcar e soltar oxigênio. Sem ela, não haveria oxigênio respirável nem a cadeia alimentar que sustenta todos os animais."),
        Entrada(listOf("agua fervendo", "altitude"), "Na praia a água ferve a 100°C; na serra (mais alto, menos pressão) ferve mais cedo e cozinha mais devagar. Panela de pressão resolve justamente isso: sobe a pressão, sobe o ponto de ebulição, cozinha mais rápido."),
        Entrada(listOf("virus", "bacteria", "gripe"), "Bactéria: organismo vivo, tratável com antibiótico. Vírus: não é vivo, invade células, não mata com antibiótico — o corpo se livra sozinho (repouso, hidratação) ou com antiviral específico. Gripe: vírus, antibiótico não cura."),

        // ---------- RELACIONAMENTOS & COMUNICAÇÃO ----------
        Entrada(listOf("conflito", "briga", "discussao"), "Brigas: o que está por trás quase nunca é o assunto (é respeito, autonomia, segurança). Regra de ouro: atacar o problema, não a pessoa; falar em 'eu' ('eu me sinto…'), não em 'você é…'. Hora certa: nunca com fome, sono ou raiva acumulada."),
        Entrada(listOf("escuta ativa", "ouvir"), "Ouvir de verdade (escuta ativa): repetir com suas palavras o que a pessoa disse antes de responder, perguntar o que sente, evitar interromper e manter a atenção no celular no zero. Metade dos conflitos morre aí."),
        Entrada(listOf("desculpa", "perdao"), "Pedido de desculpas eficaz: reconhecer o erro específico ('fiz X, entendi que te magoou'), assumir responsabilidade sem 'mas', reparar (consertar ou combinar), e mudar o comportamento. 'Desculpa, se você se ofendeu' não é desculpa."),
        Entrada(listOf("feedback"), "Feedback difícil: método SBI — Situação (quando/onde), Comportamento (o que fez), Impacto (efeito em você/equipe). 'Na reunião de ontem, você falou por cima da Maria; o time perdeu confiança pra propor ideias.' Sem sermão, sem rodeio."),
        Entrada(listOf("publico", "falar em publico"), "Medo de falar em público é normal (é o medo mais comum). Receita: comece com o ponto principal, ensaie em voz alta, olhe para os rostos gentis, respire na barriga, e lembre-se: o público quer que dê certo — ninguém veio te julgar em silêncio."),

        // ---------- APRENDIZADO & PRODUTIVIDADE ----------
        Entrada(listOf("pomodoro"), "Técnica Pomodoro: 25 min de foco total + 5 min de pausa; 4 ciclos → pausa maior (15-30 min). Funciona porque o cérebro não aguenta foco profundo por horas — o ritmo cria tração e evita o esgotamento."),
        Entrada(listOf("memoria", "memorizar"), "Memória se constrói assim: associar com algo já conhecido + revisar espaçadamente (após 1 dia, 1 semana, 1 mês). Fazer fichas (flashcards) com sua própria cabeça ativa é o dobro de eficaz do que reler."),
        Entrada(listOf("leitura rapida", "ler"), "Ler mais rápido sem perder retenção: ler com o dedo ou cursor (marcador de ritmo), ler blocos e não palavras, pular o que você já sabe, e discuta o que leu com alguém. Leia o que te interessa — o cérebro retém o que ama."),
        Entrada(listOf("meta", "metas smart"), "Meta SMART: Específica, Mensurável, Atingível, Relevante, com Prazo. 'Ser rico' não é meta; 'poupar R$ 500/mês por 6 meses pra emergência' é. Se você não consegue ver se alcançou, não é meta."),
        Entrada(listOf("foco", "concentracao"), "Foco: o inimigo é a notificação. Modo avião + site bloqueador (StayFocusd/Forest), um bloco de 50 min sem interrupção, e a lista de 3 tarefas do dia ('não negociável'). Fazer é mais valioso do que planejar."),
        Entrada(listOf("ingles", "idiomas"), "Aprender idioma: 15 min por dia de podcast/YouTube + 10 palavras novas + 1 conversa semanal (app ou pessoa). Seis meses de constância rendem o básico com conforto. Imersão vence estudo acadêmico para qualquer um."),

        // ---------- CASA & VIDA DIÁRIA ----------
        Entrada(listOf("limpeza", "arrumar casa", "faxina"), "Rotina 10 minutos: 10 min/dia de arrumação rápida (o que está fora do lugar volta para o lugar) + 1 cômodo por semana com esfrega total. Casa limpa por manutenção é mil vezes mais leve do que faxina épica."),
        Entrada(listOf("cozinhar", "receita"), "Cozinhar: domine 5 pratos que você ama (arroz, feijão, omelete, macarrão, frango) e 3 molhos; temperar é sal+limão+ervas quase sempre; o forno te devolve qualquer coisa assada. Aprenda a técnica, não as receitas."),
        Entrada(listOf("compra mercado", "lista de compras"), "Mercado inteligente: vá alimentado, com lista por setor (hortifruti → congelados → secos), compare preço por kg não por embalagem, e desconfie de promoção perto da validade (ok se for consumir já)."),
        Entrada(listOf("economizar energia", "conta de luz"), "Conta de luz mais baixa: lâmpadas LED, chuveiro no mínimo no verão, geladeira vedando bem, tirar da tomada standby, ventilador no lugar do ar-condicionado quando o dia < 29°C. Atacar o chuveiro é o que mais pesa no bolso."),

        // ---------- VISÃO DE MUNDO & FILOSOFIA ----------
        Entrada(listOf("filosofia", "estoicismo"), "Estoicismo: divida o que depende de você (atitude, esforço, escolhida) do que não depende (opinião alheia, tráfego, passado, sorte). Atue no primeiro, aceite o segundo. É o melhor antídoto contra a frustração do mundo real."),
        Entrada(listOf("sentido da vida", "proposito"), "Sentido da vida é para caçar sozinho: geralmente aparece onde há amor (pessoas), serviço (ajudar) ou criação (fazer algo que te dure). A resposta certa é a que te faz levantar da cama — e ela muda com as estações da vida."),
        Entrada(listOf("habito", "disciplina"), "Hábito: fio condutor — gatilho (alarme/horário), rotina (a ação mínima de 2 min), recompensa (prazer imediato). Tornar a coisa desejada mais fácil e a indesejada mais difícil é a tática real: celular noutra sala, tênis à vista.")
    )

    /** Busca por tema livre (ex.: "alimentação", "sono"). */
    fun buscar(tema: String): String? {
        val t = norm(tema)
        if (t.isBlank()) return null
        ENTRADAS.firstOrNull { e -> e.chaves.any { t.contains(it) || it.contains(t) } }?.let { return it.resposta }
        // busca por palavras soltas
        val palavras = t.split(" ").filter { it.length > 3 }
        palavras.forEach { p ->
            ENTRADAS.firstOrNull { e -> e.chaves.any { it.contains(p) || p.contains(it) } }?.let { return it.resposta }
        }
        return null
    }

    /** Lista os temas cobertos (para voz/painel). */
    fun listarTemas(): String =
        "Saúde e bem-estar · Dinheiro e trabalho · Tecnologia e internet · Robótica e IA · História e mundo · Ciência e natureza · Relacionamentos e comunicação · Aprendizado e produtividade · Casa e dia a dia · Filosofia e visão de mundo"
}
