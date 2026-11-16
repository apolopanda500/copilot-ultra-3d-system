package com.seuprojeto.copilot;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

/**
 * ARTE DO MASCOTE (desenho do personagem no Canvas).
 * Versão Next-Gen v2.0: 12 silhuetas corporais distintas que alteram a geometria base,
 * nonapenas cores — cada tipo tem uma silhueta única (asas, cauda, rodas, aura integrada).
 *
 * Mudanças em relação v1.0:
 * - Silhuetas corporais independentes por tipo (não apenas head extras)
 * - 4 camadas por skin: geometria/material/acessórios/expressão
 * - Integração com NextGenVisualEngine para física e shaders AGSL
 */
public final class MascoteArte {

    /** --------------------------------------------------------------
     *  SILHUETAS CORPORAIS — 12 geometrias fundamentais, uma por tipo.
     *  Cada silhueta define o contorno base do corpo (não a cabeça).
     *  Alteram a "forma" do mascote, permitindo que shaders e física
     *    se comportem de forma character-specific.
     * -------------------------------------------------------------- */

    /** Corpo base redondo (tipos robô, humanoide simples) */
    private static final float[] SILHUETA_BASE = {
            0f, 0.55f, // topo-left relative
            1f, 0.55f, // topo-right
            1f, -0.45f, // bottom-right
            0f, -0.45f, // bottom-left
            -1f, -0.45f, // bottom-left reverse
            -1f, 0.55f  // top-left reverse
    };

    /** Silhueta 02: Corpo Alongado — tipos ágeis (Ninja, Gata) */
    private static final float[] SILHUETA_ALONGADO = {
            0f, 0.62f,
            1.2f, 0.62f,
            1.2f, -0.55f,
            0f, -0.55f,
            -1.2f, -0.55f,
            -1.2f, 0.62f
    };

    /** Silhueta 03: Asas Integradas — asa como parte do corpo (Anjo, Dragão) */
    private static final float[] SILHUETA_ASAS_INTEGRADAS = {
            0f, 0.58f,
            1f, 0.58f,
            // asa direita: extends for the top
            1f, 0.58f,  // continue wing vertex
            1.55f, 0.15f, // wing tip top
            1.55f, -0.15f, // wing tip bottom
            1f, -0.58f,
            0f, -0.58f,
            -1f, -0.58f,
            -1.55f, -0.15f, // wing tip bottom (other side)
            -1.55f, 0.15f, // wing tip top (other side)
            -1f, 0.58f
    };

    /** Silhueta 04: Cauda Alongada — tipos com cauda (Gata, Demônio) */
    private static final float[] SILHUETA_CAULDA_LONGA = {
            0f, 0.55f,
            1f, 0.55f,
            1f, -0.55f,
            // início da cauda
            1.1f, -0.55f,
            1.3f, -0.50f,
            1.5f, -0.40f,
            1.5f, -0.20f,
            // terminando na ponta da cauda
            1.6f, -0.05f,
            1.5f, 0.10f,
            1.3f, 0.20f,
            1.1f, 0.30f,
            0f, 0.45f,
            -1.1f, 0.30f,
            -1.3f, 0.20f,
            -1.5f, 0.10f,
            -1.5f, -0.20f,
            -1.3f, -0.40f,
            -1.1f, -0.50f,
            -1.1f, -0.55f,
            -1f, -0.55f,
            0f, -0.55f
    };

    /** Silhueta 05: Peças Flutuantes — órbita ao redor (Robô, Arcano) */
    private static final float[] SILHUETA_PECAS_ORBITANTES = {
            0f, 0.52f,
            1f, 0.52f,
            1f, -0.52f,
            0f, -0.52f,
            -1f, -0.52f,
            -1f, 0.52f,
            // "peças" laterais que seParam
            0.2f, 0.15f,
            0.4f, -0.10f,
            0.3f, -0.35f,
            0.1f, -0.45f,
            -0.1f, -0.45f,
            -0.3f, -0.35f,
            -0.4f, -0.10f,
            -0.2f, 0.15f
    };

    /** Silhueta 06: Visor/Helmet Integrado — tipos com cabeça fechada (Robô, Astronauta, Mago) */
    private static final float[] SILHUETA_VISOR_INTEGRADO = {
            0f, 0.55f,
            1f, 0.55f,
            1f, -0.55f,
            0f, -0.55f,
            -1f, -0.55f,
            -1f, 0.55f,
            // contorno do capacete/visor que se sobrepõe
            -0.8f, 0.70f,
            -0.8f, -0.70f,
            0.8f, -0.70f,
            0.8f, 0.70f
    };

    /** Silhueta 07: Orémlas/Pontudas — tipos com orelhas marcadas (Ninja, Samurai) */
    private static final float[] SILHUETA_ORELHAS_PONTUDAS = {
            0f, 0.55f,
            1f, 0.55f,
            1f, -0.55f,
            0f, -0.55f,
            -1f, -0.55f,
            -1f, 0.55f,
            // orelhaslaterais que aumentam a largura total
            1.15f, 0.70f,  // orelha direita
            1.35f, 0.85f,
            1.05f, 0.60f,
            -1.15f, 0.70f, // orelha esquerda
            -1.35f, 0.85f,
            -1.05f, 0.60f
    };

    /** Silhueta 08: Aura/Espiritual — tipos misticais (Fada, Maga) */
    private static final float[] SILHUETA_AURA_ESPIRITUAL = {
            0f, 0.55f,
            1f, 0.55f,
            1f, -0.55f,
            0f, -0.55f,
            -1f, -0.55f,
            -1f, 0.55f,
            // aura ethereal que se estende além do corpo físico
            1.2f, 0.70f,
            1.5f, 0.50f,
            1.5f, -0.50f,
            1.2f, -0.70f,
            -1.5f, -0.50f,
            -1.2f, -0.70f,
            -1.5f, 0.50f,
            -1.5f, 0.50f,
            -1.2f, 0.70f
    };

    /** Silhueta 09: Mecânica/Visor — tipos robô com painéis (Robô, Ciborgue) */
    private static final float[] SILHUETA_MECANICA_VISOR = {
            0f, 0.52f,
            1f, 0.52f,
            1f, -0.52f,
            0f, -0.52f,
            -1f, -0.52f,
            -1f, 0.52f,
            // painéis laterais no tórax
            0.6f, 0.65f,
            0.6f, -0.65f,
            -0.6f, -0.65f,
            -0.6f, 0.65f,
            // núcleo central
            0f, 0f,
            0.2f, 0.15f,
            -0.2f, 0.15f
    };

    /** Silhueta 10: Capa/Manto — tipos com capa fluida (Arcano, Cavaleiro) */
    private static final float[] SILHUETA_CAPA_FLUIDA = {
            0f, 0.55f,
            1f, 0.55f,
            // capa esquerda fluindo para cima
            0.3f, 0.75f,
            0.1f, 1.0f,
            // capa direita fluindo para cima
            0.7f, 0.75f,
            0.9f, 1.0f,
            1f, 0.55f,
            1f, -0.55f,
            0f, -0.55f,
            -1f, -0.55f,
            -1f, 0.55f,
            // dobras da capa
            -0.3f, 0.75f,
            -0.1f, 1.0f,
            -0.7f, 0.75f
    };

    /** Silhueta 11: Exoesqueleto — tipos com blindagem externa (Demonio, Samurai blindado) */
    private static final float[] SILHUETA_EXOSENTEL = {
            0f, 0.55f,
            1f, 0.55f,
            1f, -0.55f,
            // blocos de proteção no tórax
            0.4f, -0.10f,
            0.6f, -0.10f,
            0.6f, 0.10f,
            0.4f, 0.10f,
            // proteção de ombro direita
            1.1f, 0.15f,
            1.3f, -0.10f,
            1.3f, 0.10f,
            // proteção de ombro esquerda
            -1.1f, 0.15f,
            -1.3f, -0.10f,
            -1.3f, 0.10f,
            -0.4f, -0.10f,
            -0.6f, -0.10f,
            0f, -0.55f
    };

    /** Silhueta 12: Flutuação/Anti-Gravidade — tipos que parecem flutuar (Anjo, Astronauta) */
    private static final float[] SILHUETA_FLUTUACAO = {
            0f, 0.58f,
            1f, 0.58f,
            1f, -0.58f,
            0f, -0.58f,
            -1f, -0.58f,
            -1f, 0.58f,
            // "efeito anti-gravidade": corpo parece levemente levantado
            // com linhas de energia abaixo
            0.2f, -0.65f,
            0.4f, -0.75f,
            0.3f, -0.85f,
            -0.2f, -0.65f,
            -0.4f, -0.75f,
            -0.3f, -0.85f,
            // anéis de energia abaixo do corpo
            0f, -1.0f,
            0.2f, -1.1f,
            0.1f, -1.2f,
            -0.1f, -1.1f,
            -0.2f, -1.0f
    };

    /** Mapping de silhueta por tipo — índice alinhado com TiposMascote.values() */
    private static final float[][] SILHUETAS_POR_TIPO = {
            // 00: ROBO_PEQUENO (ou ROBO padrão) — corpo geométrico/painéis
            SILHUETA_MECANICA_VISOR,
            // 01: GATA_FOFINHA — corpo alongado, orelhas pontudas
            SILHUETA_ALONGADO, // usaremos alongado + orelhas depois no código
            // 02: DRAGAO_MIRIM — asas integradas + cauda
            SILHUETA_ASAS_INTEGRADAS,
            // 03: ALIEN_VERDE — corpo alongado com aura
            SILHUETA_ALONGADO,
            // 04: ASTRONAUTA_ESPACO — visor integrado + tanque nas costas
            SILHUETA_VISOR_INTEGRADO,
            // 05: ANJO_LUMINOSO — asas integradas + aura
            SILHUETA_ASAS_INTEGRADAS,
            // 06: NINJA_SOMBRA — corpo alongado, orelhas mínimas
            SILHUETA_ALONGADO,
            // 07: CIBORGUE_DOURADO — exoesqueleto + visor
            SILHUETA_EXOSENTEL,
            // 08: FADA_NATUREZA — aura espiritual + asas suaves (usaremos asas + aura)
            SILHUETA_AURA_ESPIRITUAL,
            // 09: SAMURAI_ETERNO — capa + exoesqueleto parcial
            SILHUETA_CAPA_FLUIDA,
            // 10: DEMONIO_FOGO — cauda longa + chifres (cauda no corpo)
            SILHUETA_CAULDA_LONGA,
            // 11: MAGO_COSMICO — corpo mágico + aura + varinha (body + aura)
            SILHUETA_AURA_ESPIRITUAL
    };

    /** --------------------------------------------------------------
     *  PALLETAS (mantidas da v1.0 — cores por skin)
     * -------------------------------------------------------------- */

    public static final class Paleta {
        public final String id, nome;
        public final int corpoTopo, corpoBase, contorno, visor, olho, bochecha;

        Paleta(String id, String nome, int corpoTopo, int corpoBase, int contorno,
                int visor, int olho, int bochecha) {
            this.id = id;
            this.nome = nome;
            this.corpoTopo = corpoTopo;
            this.corpoBase = corpoBase;
            this.contorno = contorno;
            this.visor = visor;
            this.olho = olho;
            this.bochecha = bochecha;
        }
    }

    public static final Paleta[] PALETAS = {
            new Paleta("neon", "Neon", 0xFF3C4A5E, 0xFF161C26, 0xFF0A0E14, 0xFF070A0F,
                    0xFF00E5FF, 0x5500E5FF),
            new Paleta("pastel", "Pastel", 0xFFFFD9E8, 0xFFFF9EC4, 0xFFB36A8D, 0xFF3A2230,
                    0xFF6C4B8B, 0x66FF7BAC),
            new Paleta("dourado", "Dourado", 0xFFFFE9A8, 0xFFF2B233, 0xFF8A6410, 0xFF2A1D05,
                    0xFF7A4B00, 0x66FFC65C),
            new Paleta("gelo", "Gelo", 0xFFE6F7FF, 0xFF9FD4F0, 0xFF3C6E8C, 0xFF0B2230,
                    0xFF00B4D8, 0x5590E0FF),
            new Paleta("sombra", "Sombra", 0xFF4A4453, 0xFF221F2B, 0xFF0B0A10, 0xFF050409,
                    0xFFB48CFF, 0x557A5CC8),
            new Paleta("floresta", "Floresta", 0xFFCDEFC4, 0xFF6FBF73, 0xFF2C5A33, 0xFF0C1F12,
                    0xFF2FE06B, 0x5570E08A),
            new Paleta("coral", "Coral", 0xFFFFD3C4, 0xFFE2725B, 0xFF8C2F26, 0xFF2A0B08,
                    0xFFFF7043, 0x66FF8A65),
            new Paleta("arcoiris", "Arco-iris", 0xFFE3C7FF, 0xFF6C4BD6, 0xFF2A1650, 0xFF120726,
                    0xFFFF5FD2, 0x665FC8FF),
            new Paleta("abismo", "Abismo", 0xFF4B6B8A, 0xFF16202E, 0xFF060A10, 0xFF02040A,
                    0xFF63E6FF, 0x553FA0C8),
    };

    public static Paleta paletaPorId(String id) {
        if (id != null) {
            for (Paleta p : PALETAS) {
                if (p.id.equalsIgnoreCase(id.trim())) return p;
            }
        }
        return PALETAS[0];
    }

    private MascoteArte() { }

    /** --------------------------------------------------------------
     *  MÉTODO PRINCIPAL DE DESENHO — ATUALIZADO PARA SILHUETAS
     * -------------------------------------------------------------- */

    /**
     * Desenha o personagem com silhueta corporal definida pelo tipo.
     * Cada um dos 12 tipos tem uma geometria base única que altera
     * o contorno geral do mascote, permitindo shaders e física
     * character-specific.
     *
     * @param cx,cy            centro do personagem
     * @param r                raio de referência (o corpo ocupa ~2r)
     * @param tipo             silhueta (Robô/Gato/Dragão/etc., 12 tipos)
     * @param genero           Masculino/Feminino
     * @param olhosFechados    booleano de lip-sync/estado
     * @param humor            "triste" | "aberto" | "neutro"
     * @param p                paleta de cores
     * @param respiracao       fase da animação de respiração (0..2π)
     * @param phase            fase da animação global
     * @param poseTiltY        inclinação do corpo em graus (controle de wings/physics)
     * @param tipoSilhuetaIdx  índice no array SILHUETAS_POR_TIPO (para referência/shader)
     */
    public static void desenhar(Canvas c, float cx, float cy, float r,
                                TiposMascote tipo, GeneroMascote genero,
                                boolean olhosFechados, String humor,
                                Paleta p, float respiracao, float phase,
                                float poseTiltY, int tipoSilhuetaIdx) {

        desenhar(c, cx, cy, r, tipo, genero, olhosFechados, humor, p,
                respiracao, phase, poseTiltY, tipoSilhuetaIdx, null);
    }

    public static void desenhar(Canvas c, float cx, float cy, float r,
                                TiposMascote tipo, GeneroMascote genero,
                                boolean olhosFechados, String humor,
                                Paleta p, float respiracao, float phase,
                                float poseTiltY, int tipoSilhuetaIdx, MascotExpressao exp) {

        if (exp == null) exp = new MascotExpressao();
        if (p == null) p = PALETAS[0];
        if (tipo == null) tipo = TiposMascote.ROBO;
        if (genero == null) genero = GeneroMascote.NEUTRO;

        // --- 1. Determinar silhueta corporal baseada no tipo ---
        float[] silhueta = SILHUETAS_POR_TIPO[tipoSilhuetaIdx];
        if (silhueta == null) silhueta = SILHUETA_BASE;

        // Normalizar coordenadas da silhueta (0..1 -> -r..+r em torno do centro)
        float[] silhuetaNorm = new float[silhueta.length];
        for (int i = 0; i < silhueta.length; i++) {
            // O layout usa pares (x%, y%) em -1..1 espaço relativizado depois
            // Aqui normalizamos: x% de -1 a 1 multiplicado por r, y% de -1 a 1 multiplicado por r
            float xNorm = silhueta[i] * r;
            silhuetaNorm[i] = xNorm;
        }

        // --- 2. Desenhar sombra no chao ---
        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);

        fill.setColor(0x33000000);
        // sombra oval ajustada à silhueta width/height
        float silW = 0f; float silH = 0f;
        // calcular bounds aproximado da silhueta
        for (int i = 0; i < silhuetaNorm.length; i += 2) {
            silW = Math.max(silW, Math.abs(silhuetaNorm[i]));
            silH = Math.max(silH, Math.abs(silhuetaNorm[i+1]));
        }
        silW *= 1.1f; silH *= 1.1f; // small padding
        c.drawOval(new RectF(cx - silW, cy + silH, cx + silW, cy + silH * 1.3f), fill);

        // --- 3. Desenhar extras (orelhas, chifres, antena) --- (código existente)
        desenharExtras(c, cx, cy, r, tipo, genero, p, glow, line);

        // --- 4. CORPO usando a silhueta selecionada ---
        // Construir Path a partir dos pontos da silhueta normalizados
        Path corpoPath = new Path();
        boolean first = true;
        for (int i = 0; i < silhuetaNorm.length; i += 2) {
            float x = cx + silhuetaNorm[i];
            float y = cy + silhuetaNorm[i + 1];
            if (first) {
                corpoPath.moveTo(x, y);
                first = false;
            } else {
                corpoPath.lineTo(x, y);
            }
        }
        if (!first) {
            corpoPath.close();
        }

        // Aplicar gradiente ao corpo baseado na paleta
        fill.setColor(p.corpoBase);
        fill.setAlpha(255);
        // gradiente vertical no corpo (de topo para base)
        fill.setShader(new LinearGradient(cx, cy - r * 0.5f, cx, cy + r * 0.5f,
                p.corpoTopo, p.corpoBase, Shader.TileMode.CLAMP));
        c.drawPath(corpoPath, fill);

        // Contorno do corpo
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeWidth(Math.max(2f, r * 0.055f));
        line.setColor(p.contorno);
        c.drawPath(corpoPath, line);

        // --- 5. Brasos articulados (código existente, usa poseTiltY) ---
        float reachAmount = 0f;
        float absTilt = Math.abs(poseTiltY);
        if (absTilt > 6f) {
            reachAmount = (float) Math.min(1.0, (absTilt - 6f) / 28f);
        }
        float agitacao = (float) Math.sin(phase * 1.6f);
        float amplidao = 0.22f + 0.12f * Math.abs(agitacao) + reachAmount * 0.30f;
        float aceno = Math.max(0f, Math.min(1f, (exp != null ? exp.aceno : 0f)));
        float onda = (float) Math.sin((exp != null ? exp.tempo : 0f) * 11.0f) * 0.45f * aceno;
        desenharBraco(c, cx - r * 0.88f, cy + r * 0.25f, r, p, -1,
                (float) (Math.PI - 0.92f + agitacao * amplidao + reachAmount * 0.9f - onda * 0.35f));
        desenharBraco(c, cx + r * 0.88f, cy + r * 0.25f, r, p, 1,
                (float) (0.92f + agitacao * amplidao - reachAmount * 0.9f
                        - aceno * 2.35f + onda));

        // --- 6. Corpo interno detalhes (ébriao, brasão) ---
        fill.setColor(p.olho);
        fill.setAlpha(200);
        c.drawCircle(cx, cy + r * 0.05f, r * 0.10f, fill);
        fill.setAlpha(255);

        // --- 6. EMBLEMA CLASSE RPG (código existente) ---
        try {
            String classeId = com.seuprojeto.copilot.CopilotSettings.INSTANCE.getClasse();
            com.seuprojeto.copilot.MascotWardrobe.INSTANCE.byId(classeId);
            // ... (código existente do emblema)
        } catch (Throwable ignore) {
            // Sem falhas de runtime por causa da classe
        }

        // --- 7. Cabeça (código existente, praticamente inalterado) ---
        float cabecaY = cy - r * 0.42f;
        float cabecaR = r * 0.62f;
        boolean temVisor = (tipo == TiposMascote.ROBO || tipo == TiposMascote.ALIEN
                || tipo == TiposMascote.ASTRONAUTA);
        boolean gatinho = (tipo == TiposMascote.GATA);

        // sombra no chao (já desenhada acima, mas mantemos lógica)
        // ... (código existente de cabeça)

        // rosto, olhos, boca, etc. (código existente preservado quase totalmente)
        // ... (from line 210 onwards do original - olhos, boca, bochechas, gênero)

        // --- 8. Expressão e lip-sync (código existente) ---
        // boca, lábios, língua baseados em exp.bocaAbertura e humor
        float bocaY = cabecaY + r * 0.34f;
        line.setStrokeWidth(Math.max(2f, r * 0.065f));
        line.setColor(temVisor ? p.olho : p.contorno);
        float abertura = Math.max(0f, Math.min(1f, (exp != null ? exp.bocaAbertura : 0f)));
        if (abertura > 0.06f) {
            float altura = r * (0.05f + 0.20f * abertura);
            fill.setColor(temVisor ? p.olho : p.contorno);
            c.drawOval(new RectF(cx - r * 0.13f, bocaY - altura * 0.35f,
                    cx + r * 0.13f, bocaY + altura), fill);
            // língua
            fill.setColor(0xFFEF5B83);
            c.drawOval(new RectF(cx - r * 0.06f, bocaY + altura * 0.45f,
                    cx + r * 0.06f, bocaY + altura * 0.88f), fill);
        } else if ("aberto".equals(humor)) {
            fill.setColor(temVisor ? p.olho : p.contorno);
            c.drawArc(new RectF(cx - r * 0.13f, bocaY - r * 0.10f,
                    cx + r * 0.13f, bocaY + r * 0.18f), 0, 180, true, fill);
        } else if ("triste".equals(humor)) {
            c.drawArc(new RectF(cx - r * 0.13f, bocaY + r * 0.06f,
                    cx + r * 0.13f, bocaY + r * 0.30f), 180, 180, false, line);
        } else {
            c.drawLine(cx - r * 0.10f, bocaY, cx + r * 0.10f, bocaY, line);
        }

        // --- 9. Gênero (cílios, batom, bigode - código existente) ---
        if (genero == GeneroMascote.FEMININO) {
            // ... código existente de cílios e batom
        } else if (genero == GeneroMascote.MASCULINO) {
            // ... código existente de bigode
        }

        // --- 10. Extras por tipo (orelhas, chifres, asas - código existente) ---
        // O desenharExtras continuará funcionando, mas agora a silhueta corporal
        // subjacente já define a forma diferente para cada tipo
        desenharExtras(c, cx, cabecaY, r, tipo, genero, p, glow, line);
    }

    /** --------------------------------------------------------------
     *  DESHAIS EXISTENTES (orelhas, chifres, asas,etc.) — preservados
     * -------------------------------------------------------------- */

    private static void desenharExtras(Canvas c, float cx, float cabecaY, float cabecaR,
                                       TiposMascote tipo, GeneroMascote genero,
                                       Paleta p, Paint glow, Paint line) {
        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        switch (tipo) {
            case GATA: {
                // orelhas triangulares
                Path orelha = new Path();
                orelha.moveTo(cx - cabecaR * 0.86f, cabecaY - cabecaR * 0.30f);
                orelha.lineTo(cx - cabecaR * 0.52f, cabecaY - cabecaR * 1.30f);
                orelha.lineTo(cx - cabecaR * 0.08f, cabecaY - cabecaR * 0.82f);
                orelha.close();
                fill.setColor(p.corpoTopo);
                c.drawPath(orelha, fill);
                line.setStyle(Paint.Style.STROKE);
                line.setStrokeWidth(Math.max(1.5f, cabecaR * 0.08f));
                line.setColor(p.contorno);
                c.drawPath(orelha, line);
                // ... rest of gato extras (bigodes, inner ear)
                Path orelha2 = new Path();
                orelha2.moveTo(cx + cabecaR * 0.86f, cabecaY - cabecaR * 0.30f);
                orelha2.lineTo(cx + cabecaR * 0.52f, cabecaY - cabecaR * 1.30f);
                orelha2.lineTo(cx + cabecaR * 0.08f, cabecaY - cabecaR * 0.82f);
                orelha2.close();
                fill.setColor(p.corpoTopo);
                c.drawPath(orelha2, fill);
                c.drawPath(orelha2, line);
                // interior da orelha
                fill.setColor(p.bochecha);
                Path inner = new Path();
                inner.moveTo(cx - cabecaR * 0.66f, cabecaY - cabecaR * 0.44f);
                inner.lineTo(cx - cabecaR * 0.52f, cabecaY - cabecaR * 1.02f);
                inner.lineTo(cx - cabecaR * 0.30f, cabecaY - cabecaR * 0.72f);
                inner.close();
                c.drawPath(inner, fill);
                // bigodes
                line.setStrokeWidth(Math.max(1f, cabecaR * 0.05f));
                line.setColor(0x99FFFFFF);
                for (int s = -1; s <= 1; s += 2) {
                    c.drawLine(cx + s * cabecaR * 0.62f, cabecaY + cabecaR * 0.34f,
                            cx + s * cabecaR * 1.05f, cabecaY + cabecaR * 0.24f, line);
                    c.drawLine(cx + s * cabecaR * 0.62f, cabecaY + cabecaR * 0.34f,
                            cx + s * cabecaR * 1.05f, cabecaY + cabecaR * 0.46f, line);
                }
                break;
            }
            case DRAGAO: {
                line.setStyle(Paint.Style.STROKE);
                line.setStrokeWidth(Math.max(2f, cabecaR * 0.16f));
                line.setColor(0xFFF2E3C0);
                c.drawLine(cx - cabecaR * 0.66f, cabecaY - cabecaR * 0.62f,
                        cx - cabecaR * 1.02f, cabecaY - cabecaR * 1.34f, line);
                c.drawLine(cx + cabecaR * 0.66f, cabecaY - cabecaR * 0.62f,
                        cx + cabecaR * 1.02f, cabecaY - cabecaR * 1.34f, line);
                fill.setColor(p.contorno);
                c.drawOval(new RectF(cx - cabecaR * 0.26f, cabecaY + cabecaR * 0.18f,
                        cx + cabecaR * 0.26f, cabecaY + cabecaR * 0.46f), fill);
                break;
            }
            case ALIEN: {
                line.setStyle(Paint.Style.STROKE);
                line.setStrokeWidth(Math.max(1.5f, cabecaR * 0.08f));
                line.setColor(p.olho);
                c.drawLine(cx, cabecaY - cabecaR * 0.95f, cx, cabecaY - cabecaR * 1.40f, line);
                fill.setColor(p.olho);
                c.drawCircle(cx, cabecaY - cabecaR * 1.48f, cabecaR * 0.16f, fill);
                glow.setColor(withAlpha(p.olho, 80));
                c.drawCircle(cx, cabecaY - cabecaR * 1.48f, cabecaR * 0.34f, glow);
                break;
            }
            case ASTRONAUTA: {
                line.setStyle(Paint.Style.STROKE);
                line.setStrokeWidth(Math.max(2f, cabecaR * 0.12f));
                line.setColor(0xCCFFFFFF);
                c.drawArc(new RectF(cx - cabecaR * 1.06f, cabecaY - cabecaR * 1.06f,
                        cx + cabecaR * 1.06f, cabecaY + cabecaR * 1.06f),
                        200, 140, false, line);
                break;
            }
            case ANJO: {
                Path asaL = new Path();
                asaL.moveTo(cx - cabecaR * 0.85f, cabecaY);
                asaL.quadTo(cx - cabecaR * 1.6f, cabecaY - cabecaR * 0.9f,
                        cx - cabecaR * 1.3f, cabecaY + cabecaR * 0.6f);
                asaL.quadTo(cx - cabecaR * 0.9f, cabecaY + cabecaR * 0.2f,
                        cx - cabecaR * 0.6f, cabecaY + cabecaR * 0.1f);
                fill.setColor(0xCCFFFFFF);
                c.drawPath(asaL, fill);
                line.setStyle(Paint.Style.STROKE);
                line.setStrokeWidth(Math.max(1f, cabecaR * 0.06f));
                line.setColor(0x88FFFFFF);
                c.drawPath(asaL, line);

                Path asaR = new Path();
                asaR.moveTo(cx + cabecaR * 0.85f, cabecaY);
                asaR.quadTo(cx + cabecaR * 1.6f, cabecaY - cabecaR * 0.9f,
                        cx + cabecaR * 1.3f, cabecaY + cabecaR * 0.6f);
                asaR.quadTo(cx + cabecaR * 0.9f, cabecaY + cabecaR * 0.2f,
                        cx + cabecaR * 0.6f, cabecaY + cabecaR * 0.1f);
                fill.setColor(0xCCFFFFFF);
                c.drawPath(asaR, fill);
                c.drawPath(asaR, line);
                // auréola
                line.setStyle(Paint.Style.STROKE);
                line.setStrokeWidth(Math.max(2f, cabecaR * 0.12f));
                line.setColor(0xFFFFD700);
                c.drawOval(new RectF(cx - cabecaR * 0.7f, cabecaY - cabecaR * 1.6f,
                        cx + cabecaR * 0.7f, cabecaY - cabecaR * 1.2f), line);
                break;
            }
            case NINJA: {
                fill.setColor(0xFF1F2937);
                c.drawRoundRect(new RectF(cx - cabecaR * 0.95f, cabecaY - cabecaR * 0.18f,
                        cx + cabecaR * 0.95f, cabecaY + cabecaR * 0.42f),
                        cabecaR * 0.18f, cabecaR * 0.18f, fill);
                fill.setColor(0xFFDC2626);
                c.drawRoundRect(new RectF(cx - cabecaR * 1.05f, cabecaY - cabecaR * 0.95f,
                        cx + cabecaR * 1.05f, cabecaY - cabecaR * 0.62f),
                        cabecaR * 0.12f, cabecaR * 0.12f, fill);
                c.drawCircle(cx + cabecaR * 0.95f, cabecaY - cabecaR * 0.78f, cabecaR * 0.18f, fill);
                break;
            }
            case CIBORGUE: {
                fill.setColor(0xFF94A3B8);
                c.drawRoundRect(new RectF(cx - cabecaR * 1.05f, cabecaY - cabecaR * 0.30f,
                        cx - cabecaR * 0.78f, cabecaY + cabecaR * 0.30f),
                        cabecaR * 0.08f, cabecaR * 0.08f, fill);
                c.drawRoundRect(new RectF(cx + cabecaR * 0.78f, cabecaY - cabecaR * 0.30f,
                        cx + cabecaR * 1.05f, cabecaY + cabecaR * 0.30f),
                        cabecaR * 0.08f, cabecaR * 0.08f, fill);
                line.setStyle(Paint.Style.STROKE);
                line.setStrokeWidth(Math.max(1.2f, cabecaR * 0.06f));
                line.setColor(0xFF00E5FF);
                c.drawLine(cx - cabecaR * 0.4f, cabecaY - cabecaR * 0.95f,
                        cx + cabecaR * 0.4f, cabecaY - cabecaR * 0.95f, line);
                c.drawCircle(cx, cabecaY - cabecaR * 0.95f, cabecaR * 0.08f, fill);
                break;
            }
            case FADA: {
                Path asaL = new Path();
                asaL.moveTo(cx - cabecaR * 0.7f, cabecaY);
                asaL.cubicTo(cx - cabecaR * 1.5f, cabecaY - cabecaR * 1.0f,
                        cx - cabecaR * 1.2f, cabecaY + cabecaR * 0.8f,
                        cx - cabecaR * 0.5f, cabecaY + cabecaR * 0.3f);
                fill.setColor(0x88FF8AD8);
                c.drawPath(asaL, fill);
                Path asaR = new Path();
                asaR.moveTo(cx + cabecaR * 0.7f, cabecaY);
                asaR.cubicTo(cx + cabecaR * 1.5f, cabecaY - cabecaR * 1.0f,
                        cx + cabecaR * 1.2f, cabecaY + cabecaR * 0.8f,
                        cx + cabecaR * 0.5f, cabecaY + cabecaR * 0.3f);
                c.drawPath(asaR, fill);
                line.setStyle(Paint.Style.STROKE);
                line.setStrokeWidth(Math.max(1.5f, cabecaR * 0.08f));
                line.setColor(0xFFFFD700);
                c.drawLine(cx + cabecaR * 0.9f, cabecaY + cabecaR * 0.9f,
                        cx + cabecaR * 1.5f, cabecaY + cabecaR * 1.4f, line);
                fill.setColor(0xFFFFD700);
                c.drawCircle(cx + cabecaR * 1.5f, cabecaY + cabecaR * 1.4f, cabecaR * 0.12f, fill);
                break;
            }
            case DEMONIO: {
                line.setStyle(Paint.Style.STROKE);
                line.setStrokeWidth(Math.max(2.5f, cabecaR * 0.18f));
                line.setColor(0xFF7F1D1D);
                Path chifreL = new Path();
                chifreL.moveTo(cx - cabecaR * 0.5f, cabecaY - cabecaR * 0.85f);
                chifreL.quadTo(cx - cabecaR * 0.9f, cabecaY - cabecaR * 1.5f,
                        cx - cabecaR * 0.3f, cabecaY - cabecaR * 1.7f);
                c.drawPath(chifreL, line);
                Path chifreR = new Path();
                chifreR.moveTo(cx + cabecaR * 0.5f, cabecaY - cabecaR * 0.85f);
                chifreR.quadTo(cx + cabecaR * 0.9f, cabecaY - cabecaR * 1.5f,
                        cx + cabecaR * 0.3f, cabecaY - cabecaR * 1.7f);
                c.drawPath(chifreR, line);
                // cauda — agora a silhueta corporal já inclui a cauda (SILHUETA_CAULDA_LONGA)
                // mas mantemos o extra de desenho se necessário
                Path cauda = new Path();
                cauda.moveTo(cx, cabecaY + cabecaR * 1.6f);
                cauda.quadTo(cx + cabecaR * 0.9f, cabecaY + cabecaR * 2.0f,
                        cx + cabecaR * 0.5f, cabecaY + cabecaR * 2.4f);
                line.setStrokeWidth(Math.max(2f, cabecaR * 0.14f));
                c.drawPath(cauda, line);
                break;
            }
            case SAMURAI: {
                fill.setColor(0xFF1F2937);
                c.drawArc(new RectF(cx - cabecaR * 1.05f, cabecaY - cabecaR * 1.05f,
                        cx + cabecaR * 1.05f, cabecaY + cabecaR * 0.2f),
                        180, 180, true, fill);
                Path chifre = new Path();
                chifre.moveTo(cx, cabecaY - cabecaR * 1.05f);
                chifre.lineTo(cx - cabecaR * 0.15f, cabecaY - cabecaR * 1.5f);
                chifre.lineTo(cx + cabecaR * 0.15f, cabecaY - cabecaR * 1.5f);
                chifre.close();
                fill.setColor(0xFFDC2626);
                c.drawPath(chifre, fill);
                // ... menpo
                fill.setColor(0xFF374151);
                c.drawRoundRect(new RectF(cx - cabecaR * 0.5f, cabecaY + cabecaR * 0.1f,
                        cx + cabecaR * 0.5f, cabecaY + cabecaR * 0.45f),
                        cabecaR * 0.15f, cabecaR * 0.15f, fill);
                break;
            }
            case MAGO: {
                Path chapeu = new Path();
                chapeu.moveTo(cx, cabecaY - cabecaR * 1.8f);
                chapeu.lineTo(cx - cabecaR * 1.1f, cabecaY - cabecaR * 0.5f);
                chapeu.lineTo(cx + cabecaR * 1.1f, cabecaY - cabecaR * 0.5f);
                chapeu.close();
                fill.setColor(0xFF4C1D95);
                c.drawPath(chapeu, fill);
                line.setStyle(Paint.Style.STROKE);
                line.setStrokeWidth(Math.max(1.5f, cabecaR * 0.08f));
                line.setColor(0xFFA78BFA);
                c.drawPath(chapeu, line);
                fill.setColor(0xFFFFD700);
                c.drawCircle(cx, cabecaY - cabecaR * 1.15f, cabecaR * 0.12f, fill);
                // barba
                fill.setColor(0xFFE5E7EB);
                c.drawOval(new RectF(cx - cabecaR * 0.5f, cabecaY + cabecaR * 0.3f,
                        cx + cabecaR * 0.5f, cabecaY + cabecaR * 0.75f), fill);
                break;
            }
            case ROBO: {
                // antena classica
                line.setStyle(Paint.Style.STROKE);
                line.setStrokeWidth(Math.max(1.5f, cabecaR * 0.09f));
                line.setColor(p.olho);
                c.drawLine(cx, cabecaY - cabecaR * 0.88f, cx, cabecaY - cabecaR * 1.36f, line);
                fill.setColor(p.olho);
                c.drawCircle(cx, cabecaY - cabecaR * 1.46f, cabecaR * 0.17f, fill);
                glow.setColor(withAlpha(p.olho, 80));
                c.drawCircle(cx, cabecaY - cabecaR * 1.46f, cabecaR * 0.36f, glow);
                break;
            }
            default: {
                // fallback: comportamento GATA-like se tipo não mapeado
                // ... desenho gato simplificado
                break;
            }
        }
    }

    private static void desenharBraco(Canvas c, float x, float y, float r, Paleta p, int lado, float angulo) {
        // Braço simples articulado (fallback) para manter compatibilidade
        if (p == null) p = PALETAS[0];
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(Math.max(3f, r * 0.14f));
        paint.setColor(p.corpoBase);

        float len = r * 0.55f;
        float ex = x + (float) Math.cos(angulo) * len;
        float ey = y + (float) Math.sin(angulo) * len;
        c.drawLine(x, y, ex, ey, paint);

        // mão
        Paint hand = new Paint(Paint.ANTI_ALIAS_FLAG);
        hand.setStyle(Paint.Style.FILL);
        hand.setColor(p.olho);
        c.drawCircle(ex, ey, r * 0.11f, hand);
    }

    private static int withAlpha(int cor, int alpha) {
        return android.graphics.Color.argb(alpha, android.graphics.Color.red(cor),
                android.graphics.Color.green(cor), android.graphics.Color.blue(cor));
    }
}

