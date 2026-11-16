/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System - FullBodyFilamentView (v3.0)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 *
 * Visualizador de corpo completo 3D usando Google Filament com um modelo .glb
 * humanoide articulado. Substitui o MascotAvatarView 2D anterior por um corpo
 * articulado com respiração contínua, flutuação, gestos de braços durante a fala
 * e rotação suave do corpo sobre uma janela transparente (overlay).
 *
 * Funcionamento:
 * - Modelo .glb carregado dos assets do app (gerado externamente ou via Filament
 *   model converter para a hierarquia cabeça-tórax-braços-pernas).
 * - FullBody3DController fornece a pose (respiração, balanço, joelhos, cabeça).
 * - Transformação matriz 4x4 aplicada ao nó raiz do modelo a cada frame.
 * - Janela SurfaceView com Z_ORDER_ON_TOP para flutuar sobre outros aplicativos.
 */

package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.graphics.PixelFormat
import android.opengl.Matrix
import android.view.Choreographer
import android.view.SurfaceView
import com.google.android.filament.View
import com.google.android.filament.utils.ModelViewer
import com.google.android.filament.utils.Utils
import com.seuprojeto.copilot.automation.engine.FullBody3DController
import java.nio.ByteBuffer
import kotlin.math.sin

class FullBodyFilamentView(context: Context) : SurfaceView(context) {

    companion object {
        init {
            Utils.init()
        }
    }

    /** Visualizador Filament nativo — responsável pelo renderização 3D. */
    private lateinit var modelViewer: ModelViewer

    /** Controlador de anatomia (respiração, balanço, joelhos, cabeça). */
    private val bodyController = FullBody3DController()

    /** Motor de cronograma de frames para manter 60 FPS consistentes. */
    private val choreographer = Choreographer.getInstance()

    /** Matriz de transformação 4x4 aplicada ao nó raiz do modelo .glb. */
    private val matrizTransformacao = FloatArray(16)

    /** Flags de estado atual — controlados por outros componentes do sistema. */
    var emMovimento: Boolean = false
    var estaFalando: Boolean = false
    var anguloYawUsuario: Float = 0f

    /** Carimbo de tempo do último frame (ns), para cálculo de deltaTime. */
    private var ultimoFrameNanos = 0L

    /** Callback de frame do Choreographer — executado sempre que a tela atualiza. */
    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            // Reagenda próximo frame imediatamente para taxa constante
            choreographer.postFrameCallback(this)

            // Calcula deltaTime em segundos (mínimo 0.001s, máximo 0.05s para estabilidade)
            val deltaTime = if (ultimoFrameNanos == 0L) 0.016f
            else ((frameTimeNanos - ultimoFrameNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            ultimoFrameNanos = frameTimeNanos

            // 1. Atualiza a lógica de pose corporal (respiração, gestos, equilíbrio)
            bodyController.atualizarCorpoCompleto(deltaTime, emMovimento, estaFalando)

            // 2. Aplica a transformação matricial no modelo 3D
            aplicarTransformacaoCorpoCompleto()

            // 3. Renderiza o próximo quadro no modelo Filament
            modelViewer.render(frameTimeNanos)
        }
    }

    /** Construtor: inicializa o SurfaceView com formato transparente e o modelo Filament. */
    init {
        // Permite que a view fique sobre outros aplicativos (overlay)
        setZOrderOnTop(true)
        holder.setFormat(PixelFormat.TRANSLUCENT)

        // Inicializa o utilitário nativo do Filament (required antes de criar ModelViewer)
        modelViewer = ModelViewer(this)

        // Configurações de renderização para overlay transparente
        modelViewer.view.blendMode = View.BlendMode.TRANSLUCENT
        modelViewer.scene.skybox = null  // Céu removido para overlay

        // Inicia o loop de frames assim que a view é attached à janela
        // (será retomado em onAttachedToWindow caso a view seja criada off-screen)
    }

    /** Carrega um modelo .glb do pacote de recursos do aplicativo.
     *  @param caminhoAsset Caminho relativo aos assets, ex: "models/fullbody.glb"
     *  @return true se o modelo carregou com sucesso, false em caso de erro */
    fun carregarCorpoCompletoGlb(caminhoAsset: String): Boolean {
        try {
            val bytes = context.assets.open(caminhoAsset).use { it.readBytes() }
            modelViewer.loadModelGlb(ByteBuffer.wrap(bytes))
            // Ajusta a transformação inicial para "unidade cube" (centro 0,0,0, escala 1)
            modelViewer.transformToUnitCube()
            return true
        } catch (_: Exception) {
            // Fallback silencioso: o MascotAvatarView 2D assume caso o .glb não exista
            return false
        }
    }

    /** Aplica a matriz de transformação corrente no nó raiz do modelo 3D.
     *  Esta método lê o estado do FullBody3DController e constrói uma matriz
     *  de tradução (respiração + flutuação), rotação (yaw do usuário + balanço)
     *  e escala (pulsação torácica).
     */
    private fun aplicarTransformacaoCorpoCompleto() {
        val asset = modelViewer.asset ?: return

        // Acesso ao gerenciador de transformações do Filament para alterar a matriz do nó
        val tm = modelViewer.engine.transformManager
        val rootInstance = tm.getInstance(asset.root)
        if (rootInstance == 0) return  // Nó raiz não encontrado — seguro sair

        // --- Construir matriz 4x4 a partir do pose corporal ---
        val pose = bodyController.pose

        // --- Fator de escala controlado pela respiração torácica ---
        //Quando o tórax respira (sin wave), a escala varia levemente em torno de 1.0f
        val escalaRespiracao = 1.0f + pose.respiracaoTorax

        // --- Deslocamento vertical controlado pela flutuação gravitacional ---
        // O corpo "flutua" suavemente ±12px; aqui convertemos para unidade de modelo
        val deslocamentoY = pose.flutuacaoVertical * 0.004f

        // --- Balanço no eixo Z derivado do balanço de braços ---
        // Os braços balançam ±28° ao caminhar; traduzimos em rotação mínima do corpo
        val balancoZ = (sin(pose.balancoBracoEsq * 0.05f) * 2.5f).toFloat()

        // --- Montar matriz de transformação ---
        // 1. Resetar identidade
        Matrix.setIdentityM(matrizTransformacao, 0)

        // 2. Traduzir levemente em Y (efito de flutuação)
        Matrix.translateM(matrizTransformacao, 0, 0f, deslocamentoY, 0f)

        // 3. Rotacionar no eixo Y baseado no yaw do usuário (arrastar o mascote)
        Matrix.rotateM(matrizTransformacao, 0, anguloYawUsuario, 0f, 1f, 0f)

        // 4. Aplicar pequeno balanço no Z derivado do movimento dos braços
        Matrix.rotateM(matrizTransformacao, 0, balancoZ, 0f, 0f, 1f)

        // 5. Aplicar escala respiratória (efeto de "peito expandindo/colapsando")
        Matrix.scaleM(matrizTransformacao, 0, escalaRespiracao, escalaRespiracao, escalaRespiracao)

        // --- Enviar a matriz transformada para o nó raiz do modelo ---
        tm.setTransform(rootInstance, matrizTransformacao)
    }

    /** Chamado quando a view é attached à janela — inicia o loop de frames. */
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        ultimoFrameNanos = 0L
        // Posta o primeiro callback; a partir daí o Choreographer mantém taxa constante
        choreographer.postFrameCallback(frameCallback)
    }

    /** Chamado quando a view é detached da janela — para o loop de frames e libera recursos. */
    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        choreographer.removeFrameCallback(frameCallback)
    }
}