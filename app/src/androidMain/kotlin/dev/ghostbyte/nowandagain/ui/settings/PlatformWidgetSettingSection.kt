package dev.ghostbyte.nowandagain.ui.settings

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import dev.ghostbyte.nowandagain.ui.components.WidgetSettingRow
import dev.ghostbyte.nowandagain.widget.WidgetPinner

@Composable
actual fun PlatformWidgetSettingSection() {
    val context = LocalContext.current
    var hasWidget by remember { mutableStateOf(WidgetPinner.hasWidget(context)) }
    val canPin = remember { WidgetPinner.canPin(context) }

    LifecycleResumeEffect(Unit) {
        hasWidget = WidgetPinner.hasWidget(context)
        onPauseOrDispose {}
    }

    if (canPin && !hasWidget) {
        WidgetSettingRow(
            onRequestPin = { WidgetPinner.requestPin(context) },
        )
    }
}
