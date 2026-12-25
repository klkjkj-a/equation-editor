package com.example.equationeditor.render

import android.content.Context
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONObject

internal const val BASE_FONT_SIZE = 22

internal fun jsQuote(value: String): String = JSONObject.quote(value)

/**
 * Owns the single on-screen WebView that renders LaTeX for live preview.
 */
class EquationWebView(context: Context) {

    val view: WebView = WebView(context)
    private val handler = Handler(Looper.getMainLooper())
    private var pendingInitialRender: String? = null

    /** Called on the main thread after a successful render: (widthCss, heightCss). */
    var onResult: ((width: Int, height: Int) -> Unit)? = null

    /** Called on the main thread when the LaTeX cannot be parsed. */
    var onError: ((message: String) -> Unit)? = null

    private val bridge = object : Any() {
        @JavascriptInterface
        fun onRenderResult(ok: Boolean, width: Int, height: Int) {
            handler.post {
                if (ok) onResult?.invoke(width, height) else onResult?.invoke(0, 0)
            }
        }

        @JavascriptInterface
        fun onRenderError(message: String) {
            handler.post { onError?.invoke(message) }
        }
    }

    init {
        view.settings.javaScriptEnabled = true
        view.settings.allowFileAccess = true
        view.setBackgroundColor(Color.TRANSPARENT)
        view.addJavascriptInterface(bridge, "AndroidBridge")
        view.webViewClient = object : WebViewClient() {
            override fun onPageFinished(v: WebView?, url: String?) {
                pendingInitialRender?.let {
                    pendingInitialRender = null
                    render(it)
                }
            }
        }
        view.loadUrl("file:///android_asset/katex/editor.html")
    }

    /** Renders the LaTeX source at the given CSS font size (default 22px). */
    fun render(tex: String, fontSize: Int = BASE_FONT_SIZE, colorHex: String = "#000000") {
        val js = "render(${jsQuote(tex)}, $fontSize, ${jsQuote(colorHex)})"
        view.evaluateJavascript(js, null)
    }

    fun clear() {
        view.evaluateJavascript("clearEq()", null)
    }

    fun destroy() {
        view.destroy()
    }
}
