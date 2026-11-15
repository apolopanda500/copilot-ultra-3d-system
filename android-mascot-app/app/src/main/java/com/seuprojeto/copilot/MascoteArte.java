package com.seuprojeto.copilot;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

/**
 * ARTE DO MASCOTE (desenho do personagem no Canvas).
 *
 * Personagem chibi: cabeca grande, corpo pequeno, olhos expressivos com
 * brilho, bochechas, boca por emocao e extras por tipo (orelhas, chifres,
 * antena, capacete). Paletas proprias (pele) para cada heroi.
 */
public final class MascoteArte {

    /** Paleta (pele) do mascote. */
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

    /**
     * Desenha o personagem.
     *
     * @param cx,cy centro do personagem
     * @param r      raio de referencia (o corpo ocupa ~2r)
     * @param tipo   silhueta (Robô/Gato/Gata/Dragão/Alien/Astronauta)
     * @param humor  "triste" | "aberto" | "neutro" para a boca
     * @param phase  fase da animacao de vida (respiraçao), 0..2π
     * @param poseTiltY  inclinacao do corpo em graus (voo/agilidade) — controla o alcance do braco
     */
    public static void desenhar(Canvas c, float cx, float cy, float r,
                                TiposMascote tipo, GeneroMascote genero,
                                boolean olhosFechados, String humor,
                                Paleta p, float respiracao, float phase,
                                float poseTiltY) {
        desenhar(c, cx, cy, r, tipo, genero, olhosFechados, humor, p,
                respiracao, phase, poseTiltY, null);
    }

    /**
     * Versão com expressão viva: olhar, boca (lip-sync) e braço acenando.
     * Mantém a assinatura antiga funcionando (o overload acima delega para cá).
     */
    public static void desenhar(Canvas c, float cx, float cy, float r,
                                TiposMascote tipo, GeneroMascote genero,
                                boolean olhosFechados, String humor,
                                Paleta p, float respiracao, float phase,
                                float poseTiltY, MascotExpressao exp) {
        if (exp == null) exp = new MascotExpressao();
        if (p == null) p = PALETAS[0];
        if (tipo == null) tipo = TiposMascote.ROBO;
        if (genero == null) genero = GeneroMascote.NEUTRO;

        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);

        float cabecaY = cy - r * 0.42f;
        float cabecaR = r * 0.62f;
        float corpoY = cy + r * 0.52f;
        float corpoW = r * 0.86f;
        float corpoH = r * 0.62f;
        boolean temVisor = (tipo == TiposMascote.ROBO || tipo == TiposMascote.ALIEN
                || tipo == TiposMascote.ASTRONAUTA);
        boolean gatinho = (tipo == TiposMascote.GATA);

        // ---------- sombra no chao ----------
        fill.setColor(0x33000000);
        c.drawOval(new RectF(cx - corpoW * 0.95f, corpoY + corpoH * 0.72f,
                cx + corpoW * 0.95f, corpoY + corpoH * 1.05f), fill);

        // ---------- extras atras (orelhas/chifres/antena) ----------
        desenharExtras(c, cx, cabecaY, cabecaR, tipo, genero, p, glow, line);

        // ---------- MASCOTE: BRACOS ARTICULADOS (atrás do corpo) ----------
        // 1) Repouso: balanco suave por respiraçao; 2) Voo/agitado: estica os bracos
        float reachAmount = 0f;
        float absTilt = Math.abs(poseTiltY);
        if (absTilt > 6f) {
            reachAmount = (float) Math.min(1.0, (absTilt - 6f) / 28f);
        }
        float agitacao = (float) Math.sin(phase * 1.6f);
        float amplidao = 0.22f + 0.12f * Math.abs(agitacao) + reachAmount * 0.30f;
        // Aceno: quando aceno > 0 o braço direito sobe e oscila (tchau / "vim aqui").
        float aceno = Math.max(0f, Math.min(1f, exp.aceno));
        float onda = (float) Math.sin(exp.tempo * 11.0f) * 0.45f * aceno;
        desenharBraco(c, cx - corpoW * 0.88f, corpoY + corpoH * 0.25f, r, p,
                -1, Math.PI - 0.92f + agitacao * amplidao + reachAmount * 0.9f - onda * 0.35f);
        desenharBraco(c, cx + corpoW * 0.88f, corpoY + corpoH * 0.25f, r, p,
                1, 0.92f + agitacao * amplidao - reachAmount * 0.9f
                        - aceno * 2.35f + onda);

        // ---------- corpo ----------
        Path corpoPath = new Path();
        corpoPath.addRoundRect(new RectF(cx - corpoW, corpoY - corpoH * 0.45f,
                        cx + corpoW, corpoY + corpoH),
                corpoW * 0.42f, corpoW * 0.42f, Path.Direction.CW);
        fill.setColor(p.corpoBase);
        fill.setAlpha(255);
        fill.setShader(new LinearGradient(0, corpoY - corpoH, 0, corpoY + corpoH,
                p.corpoTopo, p.corpoBase, Shader.TileMode.CLAMP));
        c.drawPath(corpoPath, fill);
        fill.setShader(null);
        fill.setColor(p.corpoBase);
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeWidth(Math.max(2f, r * 0.055f));
        line.setColor(p.contorno);
        c.drawPath(corpoPath, line);

        // brasao no peito (o "DNA" do mascote)
        fill.setColor(p.olho);
        fill.setAlpha(200);
        c.drawCircle(cx, corpoY + corpoH * 0.05f, r * 0.10f, fill);
        fill.setAlpha(255);

        // ---------- emblema da CLASSE RPG (guarda-roupa completo) ----------
        try {
            String classeId = CopilotSettings.INSTANCE.getClasse();
            MascotClass cls = MascotWardrobe.INSTANCE.byId(classeId);
            if (cls != null) {
                fill.setColor(cls.getCor());
                fill.setTextAlign(Paint.Align.CENTER);
                fill.setTextSize(r * 0.34f);
                fill.setTypeface(Typeface.DEFAULT_BOLD);
                fill.setAntiAlias(true);
                fill.setAlpha(235);
                c.drawText(cls.getEmblema(), cx, corpoY + corpoH * 0.62f, fill);
                fill.setAlpha(255);
            }
        } catch (Throwable ignore) {
            // Sem falhas de runtime por causa da classe
        }

        // ---------- cabeca ----------
        Path cabecaPath = new Path();
        if (tipo == TiposMascote.ROBO) {
            cabecaPath.addRoundRect(new RectF(cx - cabecaR, cabecaY - cabecaR * 0.92f,
                            cx + cabecaR, cabecaY + cabecaR * 0.92f),
                    cabecaR * 0.42f, cabecaR * 0.42f, Path.Direction.CW);
        } else {
            cabecaPath.addCircle(cx, cabecaY, cabecaR, Path.Direction.CW);
        }
        fill.setColor(p.corpoBase);
        fill.setAlpha(255);
        fill.setShader(new LinearGradient(0, cabecaY - cabecaR, 0, cabecaY + cabecaR,
                p.corpoTopo, p.corpoBase, Shader.TileMode.CLAMP));
        c.drawPath(cabecaPath, fill);
        fill.setShader(null);
        fill.setColor(p.corpoBase);
        line.setStrokeWidth(Math.max(2f, r * 0.06f));
        line.setColor(p.contorno);
        c.drawPath(cabecaPath, line);

        // brilho da cabeca (esquerda em cima)
        fill.setShader(new LinearGradient(cx - cabecaR, cabecaY - cabecaR,
                cx, cabecaY, 0x55FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        c.drawPath(cabecaPath, fill);
        fill.setShader(null);

        // ---------- rosto ----------
        float olhoY = cabecaY - r * 0.02f;
        float olhoDx = r * 0.27f;
        float olhoR = r * 0.145f;
        if (temVisor) {
            // visor escuro (robo/alien/astronauta)
            RectF visor = new RectF(cx - cabecaR * 0.78f, cabecaY - cabecaR * 0.42f,
                    cx + cabecaR * 0.78f, cabecaY + cabecaR * 0.52f);
            fill.setColor(p.visor);
            c.drawRoundRect(visor, cabecaR * 0.42f, cabecaR * 0.42f, fill);
            // reflexo do visor
            fill.setColor(0x22FFFFFF);
            c.drawRoundRect(new RectF(visor.left + cabecaR * 0.12f,
                    visor.top + cabecaR * 0.08f,
                    visor.left + cabecaR * 0.72f, visor.top + cabecaR * 0.30f),
                    cabecaR * 0.2f, cabecaR * 0.2f, fill);
        }

        // Olhar vivo: os olhos (e traços do rosto) acompanham o alvo na tela.
        float olharX = Math.max(-1f, Math.min(1f, exp.olharX));
        float olharY = Math.max(-1f, Math.min(1f, exp.olharY));
        c.save();
        c.translate(olharX * r * 0.075f, olharY * r * 0.055f);

        // olhos
        if (olhosFechados) {
            line.setStyle(Paint.Style.STROKE);
            line.setStrokeWidth(Math.max(2f, r * 0.07f));
            line.setColor(p.olho);
            c.drawLine(cx - olhoDx - olhoR, olhoY, cx - olhoDx + olhoR, olhoY, line);
            c.drawLine(cx + olhoDx - olhoR, olhoY, cx + olhoDx + olhoR, olhoY, line);
        } else {
            // brilho suave
            glow.setColor(withAlpha(p.olho, 70));
            c.drawCircle(cx - olhoDx, olhoY, olhoR * 1.9f, glow);
            c.drawCircle(cx + olhoDx, olhoY, olhoR * 1.9f, glow);
            fill.setColor(p.olho);
            c.drawCircle(cx - olhoDx, olhoY, olhoR, fill);
            c.drawCircle(cx + olhoDx, olhoY, olhoR, fill);
            // reflexo do olho (branco)
            fill.setColor(0xCCFFFFFF);
            c.drawCircle(cx - olhoDx - olhoR * 0.32f, olhoY - olhoR * 0.34f, olhoR * 0.36f, fill);
            c.drawCircle(cx + olhoDx - olhoR * 0.32f, olhoY - olhoR * 0.34f, olhoR * 0.36f, fill);
        }

        // sobrancelhas (emocao)
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeWidth(Math.max(1.5f, r * 0.05f));
        line.setColor(p.contorno);
        float sobrancelhaY = olhoY - r * 0.26f;
        if ("alerta".equals(humor)) {
            c.drawLine(cx - olhoDx - olhoR, sobrancelhaY + r * 0.06f,
                    cx - olhoDx + olhoR, sobrancelhaY - r * 0.04f, line);
            c.drawLine(cx + olhoDx - olhoR, sobrancelhaY - r * 0.04f,
                    cx + olhoDx + olhoR, sobrancelhaY + r * 0.06f, line);
        } else {
            c.drawLine(cx - olhoDx - olhoR, sobrancelhaY, cx - olhoDx + olhoR, sobrancelhaY, line);
            c.drawLine(cx + olhoDx - olhoR, sobrancelhaY, cx + olhoDx + olhoR, sobrancelhaY, line);
        }

        // bochechas
        fill.setColor(p.bochecha);
        c.drawCircle(cx - olhoDx * 1.5f, olhoY + r * 0.20f, r * 0.085f, fill);
        c.drawCircle(cx + olhoDx * 1.5f, olhoY + r * 0.20f, r * 0.085f, fill);

        // ---- FEMININO Premium: cílios + batom ----
        if (genero == GeneroMascote.FEMININO) {
            line.setStrokeWidth(Math.max(1.5f, r * 0.038f));
            line.setColor(p.contorno);
            // cílios do olho esquerdo
            c.drawLine(cx - olhoDx - olhoR * 0.9f, olhoY - olhoR * 1.6f, cx - olhoDx - olhoR * 1.25f, olhoY - olhoR * 2.1f, line);
            c.drawLine(cx - olhoDx, olhoY - olhoR * 1.8f, cx - olhoDx, olhoY - olhoR * 2.3f, line);
            c.drawLine(cx - olhoDx + olhoR * 0.9f, olhoY - olhoR * 1.6f, cx - olhoDx + olhoR * 1.25f, olhoY - olhoR * 2.1f, line);
            // cílios do olho direito
            c.drawLine(cx + olhoDx - olhoR * 0.9f, olhoY - olhoR * 1.6f, cx + olhoDx - olhoR * 1.25f, olhoY - olhoR * 2.1f, line);
            c.drawLine(cx + olhoDx, olhoY - olhoR * 1.8f, cx + olhoDx, olhoY - olhoR * 2.3f, line);
            c.drawLine(cx + olhoDx + olhoR * 0.9f, olhoY - olhoR * 1.6f, cx + olhoDx + olhoR * 1.25f, olhoY - olhoR * 2.1f, line);
            // batom
            float bocaYFem = cabecaY + r * 0.34f;
            fill.setColor(0xFFEF5B83);
            c.drawOval(new RectF(cx - r * 0.075f, bocaYFem + r * 0.025f, cx + r * 0.075f, bocaYFem + r * 0.115f), fill);
        }

        c.restore();

        // boca (lip-sync real: abre e fecha enquanto o TTS fala)
        float bocaY = cabecaY + r * 0.34f;
        line.setStrokeWidth(Math.max(2f, r * 0.065f));
        line.setColor(temVisor ? p.olho : p.contorno);
        float abertura = Math.max(0f, Math.min(1f, exp.bocaAbertura));
        if (abertura > 0.06f) {
            float altura = r * (0.05f + 0.20f * abertura);
            fill.setColor(temVisor ? p.olho : p.contorno);
            c.drawOval(new RectF(cx - r * 0.13f, bocaY - altura * 0.35f,
                    cx + r * 0.13f, bocaY + altura), fill);
            // língua (dá vida à fala)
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

        // ---------- GENERO (vale para QUALQUER tipo) ----------
        if (genero == GeneroMascote.FEMININO) {
            // laco na lateral da cabeca
            Path la1 = new Path();
            la1.moveTo(cx + cabecaR * 0.56f, cabecaY - cabecaR * 0.74f);
            la1.lineTo(cx + cabecaR * 1.00f, cabecaY - cabecaR * 1.02f);
            la1.lineTo(cx + cabecaR * 0.98f, cabecaY - cabecaR * 0.46f);
            la1.close();
            Path la2 = new Path();
            la2.moveTo(cx + cabecaR * 0.56f, cabecaY - cabecaR * 0.74f);
            la2.lineTo(cx + cabecaR * 0.20f, cabecaY - cabecaR * 1.06f);
            la2.lineTo(cx + cabecaR * 0.16f, cabecaY - cabecaR * 0.50f);
            la2.close();
            fill.setColor(0xFFFF6BCB);
            c.drawPath(la1, fill);
            c.drawPath(la2, fill);
            fill.setColor(0xCCFFFFFF);
            c.drawCircle(cx + cabecaR * 0.58f, cabecaY - cabecaR * 0.76f,
                    cabecaR * 0.10f, fill);
        } else if (genero == GeneroMascote.MASCULINO) {
            // bigode
            Path bigode = new Path();
            bigode.moveTo(cx, bocaY - r * 0.16f);
            bigode.quadTo(cx - r * 0.17f, bocaY - r * 0.32f, cx - r * 0.27f, bocaY - r * 0.10f);
            bigode.quadTo(cx, bocaY - r * 0.03f, cx + r * 0.27f, bocaY - r * 0.10f);
            bigode.quadTo(cx + r * 0.17f, bocaY - r * 0.32f, cx, bocaY - r * 0.16f);
            bigode.close();
            fill.setColor(p.contorno);
            c.drawPath(bigode, fill);
        }
    }

    /** Extras por tipo: orelhas, chifres, antena, capacete, lacinho. */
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
                // chifres
                line.setStyle(Paint.Style.STROKE);
                line.setStrokeWidth(Math.max(2f, cabecaR * 0.16f));
                line.setColor(0xFFF2E3C0);
                c.drawLine(cx - cabecaR * 0.66f, cabecaY - cabecaR * 0.62f,
                        cx - cabecaR * 1.02f, cabecaY - cabecaR * 1.34f, line);
                c.drawLine(cx + cabecaR * 0.66f, cabecaY - cabecaR * 0.62f,
                        cx + cabecaR * 1.02f, cabecaY - cabecaR * 1.34f, line);
                // focinho
                fill.setColor(p.contorno);
                c.drawOval(new RectF(cx - cabecaR * 0.26f, cabecaY + cabecaR * 0.18f,
                        cx + cabecaR * 0.26f, cabecaY + cabecaR * 0.46f), fill);
                break;
            }
            case ALIEN: {
                // anteninha com bolinha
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
                // anel do capacete
                line.setStyle(Paint.Style.STROKE);
                line.setStrokeWidth(Math.max(2f, cabecaR * 0.12f));
                line.setColor(0xCCFFFFFF);
                c.drawArc(new RectF(cx - cabecaR * 1.06f, cabecaY - cabecaR * 1.06f,
                        cx + cabecaR * 1.06f, cabecaY + cabecaR * 1.06f),
                        200, 140, false, line);
                break;
            }
            case ANJO: {
                // asas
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
                // máscara ninja
                fill.setColor(0xFF1F2937);
                c.drawRoundRect(new RectF(cx - cabecaR * 0.95f, cabecaY - cabecaR * 0.18f,
                        cx + cabecaR * 0.95f, cabecaY + cabecaR * 0.42f),
                        cabecaR * 0.18f, cabecaR * 0.18f, fill);
                // bandana
                fill.setColor(0xFFDC2626);
                c.drawRoundRect(new RectF(cx - cabecaR * 1.05f, cabecaY - cabecaR * 0.95f,
                        cx + cabecaR * 1.05f, cabecaY - cabecaR * 0.62f),
                        cabecaR * 0.12f, cabecaR * 0.12f, fill);
                // nó da bandana
                c.drawCircle(cx + cabecaR * 0.95f, cabecaY - cabecaR * 0.78f, cabecaR * 0.18f, fill);
                break;
            }
            case CIBORGUE: {
                // implantes metálicos nas laterais
                fill.setColor(0xFF94A3B8);
                c.drawRoundRect(new RectF(cx - cabecaR * 1.05f, cabecaY - cabecaR * 0.30f,
                        cx - cabecaR * 0.78f, cabecaY + cabecaR * 0.30f),
                        cabecaR * 0.08f, cabecaR * 0.08f, fill);
                c.drawRoundRect(new RectF(cx + cabecaR * 0.78f, cabecaY - cabecaR * 0.30f,
                        cx + cabecaR * 1.05f, cabecaY + cabecaR * 0.30f),
                        cabecaR * 0.08f, cabecaR * 0.08f, fill);
                // circuito no topo
                line.setStyle(Paint.Style.STROKE);
                line.setStrokeWidth(Math.max(1.2f, cabecaR * 0.06f));
                line.setColor(0xFF00E5FF);
                c.drawLine(cx - cabecaR * 0.4f, cabecaY - cabecaR * 0.95f,
                        cx + cabecaR * 0.4f, cabecaY - cabecaR * 0.95f, line);
                c.drawCircle(cx, cabecaY - cabecaR * 0.95f, cabecaR * 0.08f, fill);
                break;
            }
            case FADA: {
                // asas de borboleta (coloridas)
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
                // varinha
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
                // chifres curvos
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
                // cauda
                Path cauda = new Path();
                cauda.moveTo(cx, cabecaY + cabecaR * 1.6f);
                cauda.quadTo(cx + cabecaR * 0.9f, cabecaY + cabecaR * 2.0f,
                        cx + cabecaR * 0.5f, cabecaY + cabecaR * 2.4f);
                line.setStrokeWidth(Math.max(2f, cabecaR * 0.14f));
                c.drawPath(cauda, line);
                break;
            }
            case SAMURAI: {
                // capacete kabuto
                fill.setColor(0xFF1F2937);
                c.drawArc(new RectF(cx - cabecaR * 1.05f, cabecaY - cabecaR * 1.05f,
                        cx + cabecaR * 1.05f, cabecaY + cabecaR * 0.2f),
                        180, 180, true, fill);
                // chifre frontal
                Path chifre = new Path();
                chifre.moveTo(cx, cabecaY - cabecaR * 1.05f);
                chifre.lineTo(cx - cabecaR * 0.15f, cabecaY - cabecaR * 1.5f);
                chifre.lineTo(cx + cabecaR * 0.15f, cabecaY - cabecaR * 1.5f);
                chifre.close();
                fill.setColor(0xFFDC2626);
                c.drawPath(chifre, fill);
                // menpo (máscara facial)
                fill.setColor(0xFF374151);
                c.drawRoundRect(new RectF(cx - cabecaR * 0.5f, cabecaY + cabecaR * 0.1f,
                        cx + cabecaR * 0.5f, cabecaY + cabecaR * 0.45f),
                        cabecaR * 0.15f, cabecaR * 0.15f, fill);
                break;
            }
            case MAGO: {
                // chapéu pontudo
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
                // estrela no chapéu
                fill.setColor(0xFFFFD700);
                c.drawCircle(cx, cabecaY - cabecaR * 1.15f, cabecaR * 0.12f, fill);
                // barba
                fill.setColor(0xFFE5E7EB);
                c.drawOval(new RectF(cx - cabecaR * 0.5f, cabecaY + cabecaR * 0.3f,
                        cx + cabecaR * 0.5f, cabecaY + cabecaR * 0.75f), fill);
                break;
            }
            case ROBO:
            default: {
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
        }
    }

    /**
     * Desenha um braco articulado: ombro -> cotovelo -> mao, com curva suave.
     * stylestão com gradiente para dar volume. side: -1 esquerda / +1 direita.
     */
    private static void desenharBraco(Canvas c, float shoulderX, float shoulderY,
                                     float r, Paleta p, int side, double angleRad) {
        // Comprimento por segmento
        float upper = r * 0.30f;
        float fore  = r * 0.34f;

        double a = angleRad;
        float elbowX = shoulderX + (float) Math.cos(a) * upper;
        float elbowY = shoulderY + (float) Math.sin(a) * upper;
        // antebraco ligeiramente "engavetado" (sigmoide) para parecer humano
        double outAngle = a * 0.78 + 0.12;
        float handX = elbowX + (float) Math.cos(outAngle) * fore;
        float handY = elbowY + (float) Math.sin(outAngle) * fore;

        Paint outline = new Paint(Paint.ANTI_ALIAS_FLAG);
        outline.setStyle(Paint.Style.STROKE);
        outline.setStrokeCap(Paint.Cap.ROUND);
        outline.setStrokeJoin(Paint.Join.ROUND);
        outline.setStrokeWidth(r * 0.26f);
        outline.setColor(p.contorno);

        Paint fillArm = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillArm.setStyle(Paint.Style.STROKE);
        fillArm.setStrokeCap(Paint.Cap.ROUND);
        fillArm.setStrokeJoin(Paint.Join.ROUND);
        fillArm.setStrokeWidth(r * 0.17f);
        fillArm.setShader(new LinearGradient(shoulderX, shoulderY, handX, handY,
                p.corpoTopo, p.corpoBase, Shader.TileMode.CLAMP));

        Paint hand = new Paint(Paint.ANTI_ALIAS_FLAG);
        hand.setColor(p.corpoBase);

        // caminho suave com controle no cotovelo
        Path armPath = new Path();
        armPath.moveTo(shoulderX, shoulderY);
        armPath.quadTo(elbowX, elbowY, handX, handY);

        c.drawPath(armPath, outline);
        c.drawPath(armPath, fillArm);
        fillArm.setShader(null);

        // palma da mao + dedos sinalizando
        c.drawCircle(handX, handY, r * 0.105f, outline);
        hand.setColor(p.corpoTopo);
        c.drawCircle(handX, handY, r * 0.075f, hand);
        // muãozinha: linha lateral (dedo indicador)
        hand.setStyle(Paint.Style.STROKE);
        hand.setStrokeWidth(Math.max(1.5f, r * 0.022f));
        hand.setColor(p.contorno);
        c.drawLine(handX, handY, handX + side * r * 0.16f, handY - r * 0.02f, hand);
    }

    private static int withAlpha(int cor, int alpha) {
        return Color.argb(alpha, Color.red(cor), Color.green(cor), Color.blue(cor));
    }
}
