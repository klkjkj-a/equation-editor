package com.example.equationeditor.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import com.example.equationeditor.data.Settings
import com.example.equationeditor.ui.theme.EquationEditorTheme
import com.example.equationeditor.ui.theme.ThemeMode

@Composable
fun EquationEditorApp(initialSource: String? = null) {
    val context = LocalContext.current

    var themeMode by remember { mutableStateOf(Settings.loadThemeMode(context)) }
    var source by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(initialSource ?: ""))
    }

    EquationEditorTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            EditorScreen(
                source = source,
                onSourceChange = { source = it },
                themeMode = themeMode,
                onThemeModeChange = {
                    themeMode = it
                    Settings.saveThemeMode(context, it)
                }
            )
        }
    }
}
