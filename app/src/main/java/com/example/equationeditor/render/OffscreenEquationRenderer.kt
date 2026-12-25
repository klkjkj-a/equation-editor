package com.example.equationeditor.render

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONObject
import kotlin.coroutines.resume
import kotlin.math.max

/**
 * Renders LaTeX to a bitmap using a dedicated offscreen, software-layered WebView.
 * The result is always black text on a white background; callers that need a
 * transparent PNG should convert white pixels to transparent afterwards.
 */
object OffscreenEquationRenderer {

    suspend fun renderToBitmap(
        context: Context,
        tex: String,
        scale: Float
    ): Bitmap? = withContext(Dispatchers.Main) {
        suspendCancellableCoroutine { cont ->
            val webView = WebView(context.applicationContext)
            val handler = Handler(Looper.getMainLooper())
            val density = context.resources.displayMetrics.density
            val fontSize = (BASE_FONT_SIZE * scale).toInt().coerceAtLeast(BASE_FONT_SIZE)
            var finished = false

            cont.invokeOnCancellation { handler.post { webView.destroy() } }

            fun finish(bmp: Bitmap?) {
                if (!finished) {
                    finished = true
                    webView.destroy()
                    if (cont.isActive) cont.resume(bmp)
                }
            }

            val bridge = object : Any() {
                @JavascriptInterface
                fun onRenderResult(ok: Boolean, width: Int, height: Int) = Unit

                @JavascriptInterface
                fun onRenderError(message: String) {
                    handler.post { finish(null) }
                }

                @JavascriptInterface
                fun onRect(left: Int, top: Int, width: Int, height: Int) {
                    handler.post {
                        if (width <= 0 || height <= 0) {
                            finish(null)
                            return@post
                        }
                        handler.postDelayed({
                            finish(capture(webView, left, top, width, height, density))
                        }, 250)
                    }
                }
            }

            webView.settings.javaScriptEnabled = true
            webView.settings.allowFileAccess = true
            webView.setBackgroundColor(Color.WHITE)
            // Software layer must be set BEFORE the content is loaded, otherwise
            // draw(canvas) captures nothing (the content stays in a hardware layer).
            webView.setLayerType(View.LAYER_TYPE_SOFTWARE, null)
            // Give the page a large viewport up front so it lays out at a real size.
            webView.measure(
                View.MeasureSpec.makeMeasureSpec(2048, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(2048, View.MeasureSpec.EXACTLY)
            )
            webView.layout(0, 0, 2048, 2048)
            webView.addJavascriptInterface(bridge, "AndroidBridge")
            webView.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    webView.evaluateJavascript(
                        "renderForExport(${JSONObject.quote(tex)}, $fontSize)",
                        null
                    )
                }
            }
            webView.loadUrl("file:///android_asset/katex/editor.html")
        }
    }

    private fun capture(
        webView: WebView,
        left: Int,
        top: Int,
        width: Int,
        height: Int,
        density: Float
    ): Bitmap {
        val bw = max(1, (width * density).toInt())
        val bh = max(1, (height * density).toInt())
        val bmp = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.WHITE)
        canvas.translate(-left * density, -top * density)
        webView.draw(canvas)
        if (!isBlank(bmp)) return bmp

        // Fallback: capturePicture() records the content into a Picture.
        val pic = webView.capturePicture()
        if (pic.width > 0 && pic.height > 0) {
            val full = Bitmap.createBitmap(pic.width, pic.height, Bitmap.Config.ARGB_8888)
            val c = Canvas(full)
            c.drawColor(Color.WHITE)
            c.drawPicture(pic)
            val l = (left * density).toInt().coerceIn(0, max(0, full.width - 1))
            val t = (top * density).toInt().coerceIn(0, max(0, full.height - 1))
            val w = (width * density).toInt().coerceIn(1, max(1, full.width - l))
            val h = (height * density).toInt().coerceIn(1, max(1, full.height - t))
            val crop = Bitmap.createBitmap(full, l, t, w, h)
            full.recycle()
            bmp.recycle()
            return crop
        }
        return bmp
    }

    private fun isBlank(bitmap: Bitmap): Boolean {
        val stepX = max(1, bitmap.width / 64)
        val stepY = max(1, bitmap.height / 64)
        var y = 0
        while (y < bitmap.height) {
            var x = 0
            while (x < bitmap.width) {
                val p = bitmap.getPixel(x, y)
                val r = (p shr 16) and 0xFF
                val g = (p shr 8) and 0xFF
                val b = p and 0xFF
                if (r < 250 || g < 250 || b < 250) return false
                x += stepX
            }
            y += stepY
        }
        return true
    }
}
