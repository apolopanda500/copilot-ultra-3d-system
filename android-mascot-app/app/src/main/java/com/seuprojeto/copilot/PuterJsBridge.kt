/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Puter.js Bridge para Android)
 * DESENVOLVEDOR & AUTOR: Henrique De Carvalho
 * CONTATO / WHATSAPP: +55 (21) 98315-8911
 * E-MAIL: rickjax123@gmail.com
 * PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS
 * ============================================================================
 *
 * Bridge para usar Puter.js (https://js.puter.com/v2/) dentro do Android via WebView.
 * Puter.js oferece TTS e geracao de imagens ILIMITADOS e 100% GRATUITOS, sem API key.
 *
 * Uso: carrega um HTML leve no WebView que expoe puter.ai.txt2img e puter.ai.txt2speech
 * para o lado nativo (Kotlin) via JavaScriptInterface.
 */

package com.seuprojeto.copilot

import android.content.Context
import android.webkit.JavascriptInterface
import android.webkit.WebView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * JavaScriptInterface exposto para o WebView do Puter.js.
 * O lado JS chama estes métodos para retornar resultados ao Android.
 */
class PuterJsBridge(
    private val context: Context,
    private val onImagemGerada: (String) -> Unit,   // URL da imagem
    private val onAudioGerado: (String) -> Unit,    // URL/base64 do audio
    private val onErro: (String) -> Unit,
) {
    @JavascriptInterface
    fun imagemGerada(url: String) {
        CoroutineScope(Dispatchers.Main).launch { onImagemGerada(url) }
    }

    @JavascriptInterface
    fun audioGerado(url: String) {
        CoroutineScope(Dispatchers.Main).launch { onAudioGerado(url) }
    }

    @JavascriptInterface
    fun erro(mensagem: String) {
        CoroutineScope(Dispatchers.Main).launch { onErro(mensagem) }
    }
}

/**
 * HTML carregado no WebView que inicializa o Puter.js e expoe funcoes globais.
 */
fun htmlPuterJs(): String {
    return """
    <!DOCTYPE html>
    <html>
    <head><meta charset="UTF-8"><title>Puter Bridge</title></head>
    <body>
    <script src="https://js.puter.com/v2/"></script>
    <script>
    window.puterBridge = {
      gerarImagem: function(prompt, modelo, largura, altura) {
        return puter.ai.txt2img(prompt, {
          model: modelo || "stabilityai/stable-diffusion-xl-base-1.0",
          width: largura || 512,
          height: altura || 512
        }).then(img => {
          AndroidBridge.imagemGerada(img.src || img);
          return img.src || img;
        }).catch(err => {
          AndroidBridge.erro("Imagem: " + err.message);
        });
      },
      gerarAudio: function(texto, voz, engine, provider) {
        return puter.ai.txt2speech(texto, {
          voice: voz || "nova",
          engine: engine || "polly",
          provider: provider || "polly"
        }).then(audio => {
          AndroidBridge.audioGerado(audio.src || audio);
          return audio.src || audio;
        }).catch(err => {
          AndroidBridge.erro("Audio: " + err.message);
        });
      }
    };
    </script>
    </body>
    </html>
    """.trimIndent()
}

/**
 * Inicializa o WebView com Puter.js e registra a bridge.
 */
fun configurarWebViewPuter(
    webView: WebView,
    bridge: PuterJsBridge,
) {
    webView.settings.javaScriptEnabled = true
    webView.addJavascriptInterface(bridge, "AndroidBridge")
    webView.loadDataWithBaseURL(null, htmlPuterJs(), "text/html", "UTF-8", null)
}

/**
 * Chama geracao de imagem via Puter.js (client-side).
 */
fun chamarGerarImagemPuter(
    webView: WebView,
    prompt: String,
    modelo: String = "stabilityai/stable-diffusion-xl-base-1.0",
    largura: Int = 512,
    altura: Int = 512,
) {
    webView.evaluateJavascript(
        "window.puterBridge.gerarImagem('$prompt', '$modelo', $largura, $altura);",
        null
    )
}

/**
 * Chama geracao de audio TTS via Puter.js (client-side).
 */
fun chamarGerarAudioPuter(
    webView: WebView,
    texto: String,
    voz: String = "nova",
    engine: String = "polly",
    provider: String = "polly",
) {
    webView.evaluateJavascript(
        "window.puterBridge.gerarAudio('$texto', '$voz', '$engine', '$provider');",
        null
    )
}
