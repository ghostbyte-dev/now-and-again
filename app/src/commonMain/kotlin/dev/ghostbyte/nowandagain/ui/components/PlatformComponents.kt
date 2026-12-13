package dev.ghostbyte.nowandagain.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.ghostbyte.nowandagain.generated.resources.Res
import dev.ghostbyte.nowandagain.generated.resources.app_name
import dev.ghostbyte.nowandagain.generated.resources.language_system
import dev.ghostbyte.nowandagain.generated.resources.notifications_allowed
import dev.ghostbyte.nowandagain.generated.resources.notifications_blocked_desc
import dev.ghostbyte.nowandagain.generated.resources.notifications_blocked_title
import dev.ghostbyte.nowandagain.generated.resources.notifications_open_settings
import dev.ghostbyte.nowandagain.generated.resources.section_language
import dev.ghostbyte.nowandagain.generated.resources.setting_widget
import dev.ghostbyte.nowandagain.generated.resources.setting_widget_action
import dev.ghostbyte.nowandagain.generated.resources.setting_widget_desc
import dev.ghostbyte.nowandagain.generated.resources.widget_hint_action
import dev.ghostbyte.nowandagain.generated.resources.widget_hint_body
import dev.ghostbyte.nowandagain.generated.resources.widget_hint_close
import dev.ghostbyte.nowandagain.generated.resources.widget_hint_manual
import dev.ghostbyte.nowandagain.generated.resources.widget_hint_title
import dev.ghostbyte.nowandagain.ui.theme.rememberCheckIcon
import dev.ghostbyte.nowandagain.ui.theme.rememberCloseIcon
import org.jetbrains.compose.resources.stringResource

@Composable
fun LanguageSelectionSection(
    selectedLanguage: String?,
    onLanguageSelected: (String?) -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(Res.string.section_language),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(start = 24.dp, top = 20.dp, bottom = 6.dp)
                .semantics { heading() },
        )

        val options = listOf(
            null to stringResource(Res.string.language_system),
            "en" to "English",
            "de" to "Deutsch",
        )

        SingleChoiceSegmentedButtonRow(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp)
        ) {
            options.forEachIndexed { index, (tag, label) ->
                SegmentedButton(
                    selected = selectedLanguage == tag,
                    onClick = { onLanguageSelected(tag) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = options.size,
                        baseShape = MaterialTheme.shapes.small,
                    ),
                    icon = {},
                ) { Text(label) }
            }
        }
    }
}

@Composable
fun NotificationStatusSection(
    notificationsAllowed: Boolean?,
    onOpenSettings: () -> Unit,
) {
    if (notificationsAllowed == null) return

    if (!notificationsAllowed) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f),
            border = BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.error.copy(alpha = 0.25f),
            ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenSettings)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.notifications_blocked_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stringResource(Res.string.notifications_blocked_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = stringResource(Res.string.notifications_open_settings),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    } else {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.3f),
            border = BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
            ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    painter = rememberCheckIcon(),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = stringResource(Res.string.notifications_allowed),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun NotificationBlockedSection(
    onOpenSettings: () -> Unit,
) {
    NotificationStatusSection(
        notificationsAllowed = false,
        onOpenSettings = onOpenSettings,
    )
}

@Composable
fun WidgetSettingRow(
    onRequestPin: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onRequestPin)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                stringResource(Res.string.setting_widget),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                stringResource(Res.string.setting_widget_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            stringResource(Res.string.setting_widget_action),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
fun WidgetHintCard(
    modifier: Modifier = Modifier,
    canPin: Boolean,
    onRequestPin: () -> Unit = {},
    onDismiss: () -> Unit,
) {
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
                    if (canPin) stringResource(Res.string.widget_hint_body)
                    else stringResource(Res.string.widget_hint_manual, appName),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (canPin) {
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onRequestPin,
                        shape = MaterialTheme.shapes.small,
                    ) { Text(stringResource(Res.string.widget_hint_action)) }
                }
            }
            IconButton(
                onClick = onDismiss,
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
