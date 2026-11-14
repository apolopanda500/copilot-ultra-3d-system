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
     */
    public static void desenhar(Canvas c, float cx, float cy, float r,
                                TiposMascote tipo, GeneroMascote genero,
                                boolean olhosFechados, String humor,
                                Paleta p, float respiracao) {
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

        // boca
        float bocaY = cabecaY + r * 0.34f;
        line.setStrokeWidth(Math.max(2f, r * 0.065f));
        line.setColor(temVisor ? p.olho : p.contorno);
        if ("aberto".equals(humor)) {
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

    private static int withAlpha(int cor, int alpha) {
        return Color.argb(alpha, Color.red(cor), Color.green(cor), Color.blue(cor));
    }
}
