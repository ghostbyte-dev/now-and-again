package dev.ghostbyte.nowandagain.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import dev.ghostbyte.nowandagain.generated.resources.Res
import dev.ghostbyte.nowandagain.generated.resources.section_widget
import dev.ghostbyte.nowandagain.ui.components.WidgetSettingRow
import dev.ghostbyte.nowandagain.widget.WidgetPinner
import org.jetbrains.compose.resources.stringResource

@Composable
actual fun PlatformWidgetSettingSection() {
    val context = LocalContext.current
    val canPin = remember { WidgetPinner.canPin(context) }

    if (canPin) {
        SettingsCard(title = stringResource(Res.string.section_widget)) {
            WidgetSettingRow(
                onRequestPin = { WidgetPinner.requestPin(context) },
            )
        }
    }
}
