package com.example.equationeditor.ui

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.equationeditor.R
import com.example.equationeditor.export.EquationExporter
import com.example.equationeditor.palette.PaletteData
import com.example.equationeditor.palette.PaletteEntry
import com.example.equationeditor.palette.Snippet
import com.example.equationeditor.render.EquationWebView
import com.example.equationeditor.render.OffscreenEquationRenderer
import com.example.equationeditor.ui.theme.ThemeMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun Color.toHexString(): String {
    val r = (red * 255f).toInt().coerceIn(0, 255)
    val g = (green * 255f).toInt().coerceIn(0, 255)
    val b = (blue * 255f).toInt().coerceIn(0, 255)
    return String.format("#%02X%02X%02X", r, g, b)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    source: TextFieldValue,
    onSourceChange: (TextFieldValue) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val renderer = remember { EquationWebView(context) }

    var renderError by remember { mutableStateOf<String?>(null) }
    var exportMenuOpen by remember { mutableStateOf(false) }
    var themeMenuOpen by remember { mutableStateOf(false) }
    var selectedCategory by rememberSaveable { mutableStateOf(0) }

    var pendingPng by remember { mutableStateOf<Bitmap?>(null) }
    var pendingPdf by remember { mutableStateOf<Bitmap?>(null) }

    val equationColorHex = MaterialTheme.colorScheme.onSurface.toHexString()

    fun toast(message: String) = Toast.makeText(context, message, Toast.LENGTH_SHORT).show()

    DisposableEffect(Unit) {
        renderer.onResult = { _, _ -> renderError = null }
        renderer.onError = { renderError = it }
        onDispose { renderer.destroy() }
    }

    LaunchedEffect(source.text, equationColorHex) {
        if (source.text.isBlank()) {
            renderer.clear()
            renderError = null
        } else {
            delay(180)
            renderError = null
            renderer.render(source.text, colorHex = equationColorHex)
        }
    }

    val createPngLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("image/png")
    ) { uri ->
        val bmp = pendingPng
        pendingPng = null
        if (uri != null && bmp != null) {
            scope.launch {
                val ok = runCatching {
                    context.contentResolver.openOutputStream(uri)?.use {
                        EquationExporter.writePng(bmp, it)
                    } ?: false
                }.getOrDefault(false)
                toast(if (ok) context.getString(R.string.saved) else context.getString(R.string.export_failed))
                bmp.recycle()
            }
        } else {
            bmp?.recycle()
        }
    }

    val createPdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val bmp = pendingPdf
        pendingPdf = null
        if (uri != null && bmp != null) {
            scope.launch {
                val ok = runCatching {
                    context.contentResolver.openOutputStream(uri)?.use {
                        EquationExporter.writePdf(bmp, it)
                    } ?: false
                }.getOrDefault(false)
                toast(if (ok) context.getString(R.string.saved) else context.getString(R.string.export_failed))
                bmp.recycle()
            }
        } else {
            bmp?.recycle()
        }
    }

    fun insertSnippet(latex: String) {
        onSourceChange(Snippet.apply(source, latex))
    }

    fun copySource() {
        if (source.text.isBlank()) {
            toast(context.getString(R.string.empty_input))
            return
        }
        EquationExporter.copyTextToClipboard(
            context,
            source.text,
            context.getString(R.string.action_copy_source)
        )
        toast(context.getString(R.string.copied))
    }

    fun clearSource() {
        onSourceChange(TextFieldValue(""))
    }

    fun exportPng(scale: Float, transparent: Boolean) {
        if (source.text.isBlank()) {
            toast(context.getString(R.string.empty_input))
            return
        }
        scope.launch {
            val rendered = OffscreenEquationRenderer.renderToBitmap(context, source.text + "\\quad", scale)
            if (rendered == null) {
                toast(context.getString(R.string.export_failed))
            } else {
                val bmp = if (transparent) EquationExporter.whiteToTransparent(rendered) else rendered
                if (bmp !== rendered) rendered.recycle()
                pendingPng = bmp
                createPngLauncher.launch("equation_" + System.currentTimeMillis() + ".png")
            }
        }
    }

    fun exportPdf() {
        if (source.text.isBlank()) {
            toast(context.getString(R.string.empty_input))
            return
        }
        scope.launch {
            val bmp = OffscreenEquationRenderer.renderToBitmap(context, source.text + "\\quad", 2f)
            if (bmp == null) {
                toast(context.getString(R.string.export_failed))
            } else {
                pendingPdf = bmp
                createPdfLauncher.launch("equation_" + System.currentTimeMillis() + ".pdf")
            }
        }
    }

    fun copyImage() {
        if (source.text.isBlank()) {
            toast(context.getString(R.string.empty_input))
            return
        }
        scope.launch {
            val rendered = OffscreenEquationRenderer.renderToBitmap(context, source.text + "\\quad", 2f)
            if (rendered == null) {
                toast(context.getString(R.string.export_failed))
            } else {
                val bmp = EquationExporter.whiteToTransparent(rendered)
                rendered.recycle()
                val ok = EquationExporter.copyImageToClipboard(context, bmp, "equation.png")
                toast(if (ok) context.getString(R.string.copied) else context.getString(R.string.export_failed))
                bmp.recycle()
            }
        }
    }

    fun shareImage() {
        if (source.text.isBlank()) {
            toast(context.getString(R.string.empty_input))
            return
        }
        scope.launch {
            val rendered = OffscreenEquationRenderer.renderToBitmap(context, source.text + "\\quad", 2f)
            if (rendered == null) {
                toast(context.getString(R.string.export_failed))
            } else {
                val bmp = EquationExporter.whiteToTransparent(rendered)
                rendered.recycle()
                EquationExporter.shareImage(context, bmp, "equation.png")
                bmp.recycle()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    TextButton(onClick = { copySource() }) { Text(stringResource(R.string.action_copy)) }
                    TextButton(onClick = { clearSource() }) { Text(stringResource(R.string.action_clear)) }
                    Box {
                        TextButton(onClick = { exportMenuOpen = true }) {
                            Text(stringResource(R.string.action_export))
                        }
                        DropdownMenu(
                            expanded = exportMenuOpen,
                            onDismissRequest = { exportMenuOpen = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.export_png_transparent_2x)) },
                                onClick = { exportMenuOpen = false; exportPng(2f, true) }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.export_png_transparent_3x)) },
                                onClick = { exportMenuOpen = false; exportPng(3f, true) }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.export_png_white)) },
                                onClick = { exportMenuOpen = false; exportPng(2f, false) }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.export_pdf)) },
                                onClick = { exportMenuOpen = false; exportPdf() }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.export_copy_image)) },
                                onClick = { exportMenuOpen = false; copyImage() }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.export_share)) },
                                onClick = { exportMenuOpen = false; shareImage() }
                            )
                        }
                    }
                    Box {
                        TextButton(onClick = { themeMenuOpen = true }) {
                            Text(stringResource(R.string.theme_brightness))
                        }
                        DropdownMenu(
                            expanded = themeMenuOpen,
                            onDismissRequest = { themeMenuOpen = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.theme_light)) },
                                onClick = { themeMenuOpen = false; onThemeModeChange(ThemeMode.LIGHT) }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.theme_dark)) },
                                onClick = { themeMenuOpen = false; onThemeModeChange(ThemeMode.DARK) }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.theme_system)) },
                                onClick = { themeMenuOpen = false; onThemeModeChange(ThemeMode.SYSTEM) }
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
        ) {
            BoxWithConstraints(Modifier.weight(1f)) {
                val landscape = maxWidth > 600.dp
                if (landscape) {
                    Row(Modifier.fillMaxSize()) {
                        Column(Modifier.weight(1f).fillMaxHeight()) {
                            SourceField(source, onSourceChange, Modifier.weight(1f))
                            Preview(renderer, renderError, Modifier.weight(1f))
                        }
                        VerticalDivider()
                        PalettePanel(
                            selectedCategory = selectedCategory,
                            onSelectCategory = { selectedCategory = it },
                            onInsert = { insertSnippet(it) },
                            modifier = Modifier
                                .width(300.dp)
                                .fillMaxHeight()
                        )
                    }
                } else {
                    Column(Modifier.fillMaxSize()) {
                        SourceField(source, onSourceChange, Modifier.weight(1f))
                        Preview(renderer, renderError, Modifier.weight(1f))
                        PalettePanel(
                            selectedCategory = selectedCategory,
                            onSelectCategory = { selectedCategory = it },
                            onInsert = { insertSnippet(it) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1.5f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SourceField(
    source: TextFieldValue,
    onSourceChange: (TextFieldValue) -> Unit,
    modifier: Modifier
) {
    OutlinedTextField(
        value = source,
        onValueChange = onSourceChange,
        modifier = modifier.fillMaxSize(),
        placeholder = { Text(stringResource(R.string.hint_source)) },
        textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 15.sp)
    )
}

@Composable
private fun Preview(renderer: EquationWebView, error: String?, modifier: Modifier) {
    val surface = MaterialTheme.colorScheme.surface
    val errorColor = MaterialTheme.colorScheme.error
    Column(modifier) {
        AndroidView(
            factory = { renderer.view },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(surface)
        )
        if (error != null) {
            Text(
                text = stringResource(R.string.error_label) + ": " + error,
                color = errorColor,
                style = TextStyle(fontSize = 13.sp),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun PalettePanel(
    selectedCategory: Int,
    onSelectCategory: (Int) -> Unit,
    onInsert: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = PaletteData.categories
    val half = (categories.size + 1) / 2
    val first = categories.take(half)
    val second = categories.drop(half)
    val gridState = rememberLazyGridState()

    LaunchedEffect(selectedCategory) {
        gridState.scrollToItem(0)
    }

    Column(modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    first.forEachIndexed { i, category ->
                        FilterChip(
                            selected = i == selectedCategory,
                            onClick = { onSelectCategory(i) },
                            label = { Text(stringResource(category.titleRes)) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    second.forEachIndexed { i, category ->
                        val index = half + i
                        FilterChip(
                            selected = index == selectedCategory,
                            onClick = { onSelectCategory(index) },
                            label = { Text(stringResource(category.titleRes)) }
                        )
                    }
                }
            }
        }
        val entries = categories.getOrElse(selectedCategory) { categories.first() }.entries
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Adaptive(minSize = 92.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(entries) { entry ->
                PaletteButton(entry, onInsert)
            }
        }
    }
}

@Composable
private fun PaletteButton(entry: PaletteEntry, onInsert: (String) -> Unit) {
    OutlinedButton(
        onClick = { onInsert(entry.latex) },
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Text(
            text = if (entry.labelRes != 0) stringResource(entry.labelRes) else entry.label,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            fontSize = 13.sp
        )
    }
}
