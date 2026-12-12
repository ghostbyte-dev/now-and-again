package dev.ghostbyte.nowandagain.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.ghostbyte.nowandagain.generated.resources.Res
import dev.ghostbyte.nowandagain.generated.resources.app_name
import dev.ghostbyte.nowandagain.generated.resources.widget_hint_close
import dev.ghostbyte.nowandagain.generated.resources.widget_hint_manual
import dev.ghostbyte.nowandagain.generated.resources.widget_hint_title
import dev.ghostbyte.nowandagain.ui.theme.rememberCloseIcon
import org.jetbrains.compose.resources.stringResource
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
        val appName = stringResource(Res.string.app_name)

        Surface(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
            ),
        ) {
            Box {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        stringResource(Res.string.widget_hint_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 32.dp),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        stringResource(Res.string.widget_hint_manual, appName),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = {
                        defaults.setBool(true, forKey = KEY_WIDGET_HINT_DISMISSED)
                        hintDismissed = true
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(40.dp),
                ) {
                    Icon(
                        painter = rememberCloseIcon(),
                        contentDescription = stringResource(Res.string.widget_hint_close),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
