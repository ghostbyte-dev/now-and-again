package dev.ghostbyte.nowandagain.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import dev.ghostbyte.nowandagain.generated.resources.Res
import dev.ghostbyte.nowandagain.generated.resources.section_widget
import dev.ghostbyte.nowandagain.generated.resources.setting_widget
import dev.ghostbyte.nowandagain.generated.resources.setting_widget_action
import dev.ghostbyte.nowandagain.widget.WidgetPinner
import org.jetbrains.compose.resources.stringResource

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
        SectionLabel(stringResource(Res.string.section_widget))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = { WidgetPinner.requestPin(context) })
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                stringResource(Res.string.setting_widget),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            Text(
                stringResource(Res.string.setting_widget_action),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
