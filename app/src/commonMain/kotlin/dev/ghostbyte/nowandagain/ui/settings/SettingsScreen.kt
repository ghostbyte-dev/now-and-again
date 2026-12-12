package dev.ghostbyte.nowandagain.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.ghostbyte.nowandagain.appVersionName
import dev.ghostbyte.nowandagain.data.SettingsRepository
import dev.ghostbyte.nowandagain.data.ThemeMode
import dev.ghostbyte.nowandagain.generated.resources.Res
import dev.ghostbyte.nowandagain.generated.resources.action_cancel
import dev.ghostbyte.nowandagain.generated.resources.action_ok
import dev.ghostbyte.nowandagain.generated.resources.cd_back
import dev.ghostbyte.nowandagain.generated.resources.section_appearance
import dev.ghostbyte.nowandagain.generated.resources.section_reminder
import dev.ghostbyte.nowandagain.generated.resources.setting_reminder
import dev.ghostbyte.nowandagain.generated.resources.setting_reminder_time
import dev.ghostbyte.nowandagain.generated.resources.settings_title
import dev.ghostbyte.nowandagain.generated.resources.theme_dark
import dev.ghostbyte.nowandagain.generated.resources.theme_light
import dev.ghostbyte.nowandagain.generated.resources.theme_pink
import dev.ghostbyte.nowandagain.generated.resources.theme_system
import dev.ghostbyte.nowandagain.ui.components.ListDivider
import dev.ghostbyte.nowandagain.ui.theme.TopBarButton
import dev.ghostbyte.nowandagain.ui.theme.rememberBackIcon
import org.jetbrains.compose.resources.stringResource

@Composable
fun SettingsScreen(
    settingsRepository: SettingsRepository,
    onBack: () -> Unit,
    onReminderTimeChanged: ((Int, Int) -> Unit)? = null,
) {
    val settings by settingsRepository.settings.collectAsStateWithLifecycle()
    var showTimePicker by remember { mutableStateOf(false) }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .heightIn(min = maxHeight)
                .verticalScroll(rememberScrollState()),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                TopBarButton(onClick = onBack) {
                    Icon(
                        painter = rememberBackIcon(),
                        contentDescription = stringResource(Res.string.cd_back),
                        modifier = Modifier.size(22.dp),
                    )
                }
                Text(
                    text = stringResource(Res.string.settings_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() },
                )
            }

            SectionLabel(stringResource(Res.string.section_appearance))
            val modes = listOf(
                ThemeMode.System to stringResource(Res.string.theme_system),
                ThemeMode.Light to stringResource(Res.string.theme_light),
                ThemeMode.Dark to stringResource(Res.string.theme_dark),
                ThemeMode.Pink to stringResource(Res.string.theme_pink),
            )
            SingleChoiceSegmentedButtonRow(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                modes.forEachIndexed { index, (mode, label) ->
                    SegmentedButton(
                        selected = settings.themeMode == mode,
                        onClick = { settingsRepository.setThemeMode(mode) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = modes.size,
                            baseShape = MaterialTheme.shapes.small,
                        ),
                        icon = {},
                    ) { Text(label) }
                }
            }

            PlatformLanguageSection()

            SectionLabel(stringResource(Res.string.section_reminder))
            SettingsRow(
                title = stringResource(Res.string.setting_reminder),
                onClick = {
                    settingsRepository.setReminderEnabled(!settings.reminderEnabled)
                },
            ) {
                Switch(checked = settings.reminderEnabled, onCheckedChange = null)
            }

            AnimatedVisibility(visible = settings.reminderEnabled) {
                Column {
                    ListDivider()
                    SettingsRow(
                        title = stringResource(Res.string.setting_reminder_time),
                        onClick = { showTimePicker = true },
                    ) {
                        val formattedTime = remember(settings.reminderHour, settings.reminderMinute) {
                            val h = settings.reminderHour.toString().padStart(2, '0')
                            val m = settings.reminderMinute.toString().padStart(2, '0')
                            "$h:$m"
                        }
                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    PlatformNotificationSettingsSection()
                }
            }

            PlatformWidgetSettingSection()

            Spacer(Modifier.weight(1f))

            Text(
                text = "v$appVersionName",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 48.dp, bottom = 24.dp),
            )
        }
    }

    if (showTimePicker) {
        ReminderTimeDialog(
            initialHour = settings.reminderHour,
            initialMinute = settings.reminderMinute,
            onConfirm = { hour, minute ->
                settingsRepository.setReminderTime(hour, minute)
                onReminderTimeChanged?.invoke(hour, minute)
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderTimeDialog(
    initialHour: Int,
    initialMinute: Int,
    onConfirm: (Int, Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true,
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(state.hour, state.minute) }) {
                Text(stringResource(Res.string.action_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.action_cancel)) }
        },
        text = { TimePicker(state = state) },
    )
}

@Composable
private fun SettingsRow(
    title: String,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
        )
        trailing()
    }
}

@Composable
internal fun SectionLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .padding(start = 20.dp, end = 20.dp, top = 40.dp, bottom = 8.dp)
            .semantics { heading() },
    )
}
