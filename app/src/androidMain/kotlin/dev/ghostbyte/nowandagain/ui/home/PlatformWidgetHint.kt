package dev.ghostbyte.nowandagain.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import dev.ghostbyte.nowandagain.data.HintPreference
import dev.ghostbyte.nowandagain.ui.components.WidgetHintCard
import dev.ghostbyte.nowandagain.widget.WidgetPinner

@Composable
actual fun PlatformWidgetHint(
    hasItems: Boolean,
    modifier: Modifier,
) {
    val context = LocalContext.current
    val hintPrefs = remember { HintPreference(context.applicationContext) }
    var hintDismissed by remember { mutableStateOf(hintPrefs.widgetHintDismissed) }
    var hasWidget by remember { mutableStateOf(WidgetPinner.hasWidget(context)) }

    LifecycleResumeEffect(Unit) {
        hasWidget = WidgetPinner.hasWidget(context)
        onPauseOrDispose {}
    }

    LaunchedEffect(hasWidget) {
        if (hasWidget && !hintDismissed) {
            hintPrefs.dismissWidgetHint()
            hintDismissed = true
        }
    }

    val showHint = !hintDismissed && !hasWidget && hasItems

    if (showHint) {
        val canPin = WidgetPinner.canPin(context)
        WidgetHintCard(
            modifier = modifier,
            canPin = canPin,
            onRequestPin = { WidgetPinner.requestPin(context) },
            onDismiss = {
                hintPrefs.dismissWidgetHint()
                hintDismissed = true
            },
        )
    }
}
