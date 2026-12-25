package com.example.equationeditor.export

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.OutputStream

/**
 * Turns a rendered equation bitmap into PNG/PDF files, clipboard images and shares.
 * Downloads use the Storage Access Framework (no storage permission), and
 * clipboard/share use a FileProvider content Uri.
 */
object EquationExporter {

    private const val EXPORT_DIR = "exports"
    private const val AUTHORITY_SUFFIX = ".fileprovider"

    private fun authority(context: Context): String = context.packageName + AUTHORITY_SUFFIX

    private fun exportDir(context: Context): File =
        File(context.cacheDir, EXPORT_DIR).apply { mkdirs() }

    fun writePng(bitmap: Bitmap, out: OutputStream): Boolean = runCatching {
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        out.flush()
    }.isSuccess

    fun writePdf(bitmap: Bitmap, out: OutputStream): Boolean {
        val doc = PdfDocument()
        return try {
            val margin = 8
            val pageInfo = PdfDocument.PageInfo.Builder(
                bitmap.width + margin * 2, bitmap.height + margin * 2, 1
            ).create()
            val page = doc.startPage(pageInfo)
            page.canvas.drawBitmap(bitmap, margin.toFloat(), margin.toFloat(), null)
            doc.finishPage(page)
            doc.writeTo(out)
            out.flush()
            true
        } catch (_: Exception) {
            false
        } finally {
            doc.close()
        }
    }

    /** Converts white pixels to transparent, turning a black-on-white render into a transparent PNG. */
    fun whiteToTransparent(source: Bitmap): Bitmap {
        val bmp = source.copy(Bitmap.Config.ARGB_8888, true)
        val pixels = IntArray(bmp.width * bmp.height)
        bmp.getPixels(pixels, 0, bmp.width, 0, 0, bmp.width, bmp.height)
        for (i in pixels.indices) {
            val c = pixels[i]
            val r = (c shr 16) and 0xFF
            val g = (c shr 8) and 0xFF
            val b = c and 0xFF
            val alpha = 255 - minOf(r, minOf(g, b))
            pixels[i] = (alpha shl 24) or (c and 0x00FFFFFF)
        }
        bmp.setPixels(pixels, 0, bmp.width, 0, 0, bmp.width, bmp.height)
        return bmp
    }

    /** Writes the bitmap to a cache PNG and returns a shareable content Uri. */
    private fun writeCachePng(context: Context, bitmap: Bitmap, name: String): Uri? = try {
        val file = File(exportDir(context), name)
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        FileProvider.getUriForFile(context, authority(context), file)
    } catch (_: Exception) {
        null
    }

    fun copyImageToClipboard(context: Context, bitmap: Bitmap, name: String): Boolean {
        val uri = writeCachePng(context, bitmap, name) ?: return false
        val clip = ClipData.newUri(context.contentResolver, name, uri)
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(clip)
        return true
    }

    fun copyTextToClipboard(context: Context, text: String, label: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun shareImage(context: Context, bitmap: Bitmap, name: String): Boolean {
        val uri = writeCachePng(context, bitmap, name) ?: return false
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, null))
        return true
    }

    fun createDocumentIntent(name: String, mimeType: String): Intent =
        Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = mimeType
            putExtra(Intent.EXTRA_TITLE, name)
        }
}
