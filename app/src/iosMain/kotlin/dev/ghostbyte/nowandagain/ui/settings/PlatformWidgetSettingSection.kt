package dev.ghostbyte.nowandagain.ui.settings

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import dev.ghostbyte.nowandagain.generated.resources.Res
import dev.ghostbyte.nowandagain.generated.resources.action_ok
import dev.ghostbyte.nowandagain.generated.resources.app_name
import dev.ghostbyte.nowandagain.generated.resources.section_widget
import dev.ghostbyte.nowandagain.generated.resources.widget_hint_manual
import dev.ghostbyte.nowandagain.generated.resources.widget_hint_title
import dev.ghostbyte.nowandagain.ui.components.WidgetSettingRow
import org.jetbrains.compose.resources.stringResource

@Composable
actual fun PlatformWidgetSettingSection() {
    var showDialog by remember { mutableStateOf(false) }

    SettingsCard(title = stringResource(Res.string.section_widget)) {
        WidgetSettingRow(
            onRequestPin = { showDialog = true },
        )
    }

    if (showDialog) {
        val appName = stringResource(Res.string.app_name)
        AlertDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(stringResource(Res.string.action_ok))
                }
            },
            title = {
                Text(
                    text = stringResource(Res.string.widget_hint_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    text = stringResource(Res.string.widget_hint_manual, appName),
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
        )
    }
}
