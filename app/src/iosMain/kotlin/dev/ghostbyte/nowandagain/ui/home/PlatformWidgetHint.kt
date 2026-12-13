package dev.ghostbyte.nowandagain.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.ghostbyte.nowandagain.ui.components.WidgetHintCard
import platform.Foundation.NSUserDefaults

private const val KEY_WIDGET_HINT_DISMISSED = "widget_hint_dismissed"

@Composable
actual fun PlatformWidgetHint(
    hasItems: Boolean,
    modifier: Modifier,
) {
    val defaults = remember { NSUserDefaults.standardUserDefaults }
    var hintDismissed by remember {
        mutableStateOf(defaults.boolForKey(KEY_WIDGET_HINT_DISMISSED))
    }

    val showHint = !hintDismissed && hasItems

    if (showHint) {
        WidgetHintCard(
            modifier = modifier,
            canPin = false,
            onDismiss = {
                defaults.setBool(true, forKey = KEY_WIDGET_HINT_DISMISSED)
                hintDismissed = true
            },
        )
    }
}
