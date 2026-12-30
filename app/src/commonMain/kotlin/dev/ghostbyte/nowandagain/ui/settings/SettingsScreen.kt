package dev.ghostbyte.nowandagain.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import dev.ghostbyte.nowandagain.data.ColorTheme
import dev.ghostbyte.nowandagain.data.SettingsRepository
import dev.ghostbyte.nowandagain.data.ThemeMode
import dev.ghostbyte.nowandagain.generated.resources.Res
import dev.ghostbyte.nowandagain.generated.resources.action_cancel
import dev.ghostbyte.nowandagain.generated.resources.action_ok
import dev.ghostbyte.nowandagain.generated.resources.cd_back
import dev.ghostbyte.nowandagain.generated.resources.channel_description
import dev.ghostbyte.nowandagain.generated.resources.color_material
import dev.ghostbyte.nowandagain.generated.resources.color_neutral
import dev.ghostbyte.nowandagain.generated.resources.color_pink
import dev.ghostbyte.nowandagain.generated.resources.section_colors
import dev.ghostbyte.nowandagain.generated.resources.section_reminder
import dev.ghostbyte.nowandagain.generated.resources.section_theme
import dev.ghostbyte.nowandagain.generated.resources.setting_reminder
import dev.ghostbyte.nowandagain.generated.resources.setting_reminder_time
import dev.ghostbyte.nowandagain.generated.resources.settings_title
import dev.ghostbyte.nowandagain.generated.resources.theme_dark
import dev.ghostbyte.nowandagain.generated.resources.theme_light
import dev.ghostbyte.nowandagain.generated.resources.theme_system
import dev.ghostbyte.nowandagain.ui.theme.TopBarButton
import dev.ghostbyte.nowandagain.ui.theme.availableColorThemes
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
                    .height(96.dp)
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

            // Appearance (Unboxed)
            SegmentedSetting(
                title = stringResource(Res.string.section_theme),
                options = listOf(
                    ThemeMode.System to stringResource(Res.string.theme_system),
                    ThemeMode.Light to stringResource(Res.string.theme_light),
                    ThemeMode.Dark to stringResource(Res.string.theme_dark),
                ),
                selected = settings.themeMode,
                onSelect = settingsRepository::setThemeMode,
                modifier = Modifier.padding(top = 8.dp),
            )
            SegmentedSetting(
                title = stringResource(Res.string.section_colors),
                options = availableColorThemes.map { theme ->
                    theme to stringResource(
                        when (theme) {
                            ColorTheme.Material -> Res.string.color_material
                            ColorTheme.Neutral -> Res.string.color_neutral
                            ColorTheme.Pink -> Res.string.color_pink
                        }
                    )
                },
                selected = settings.colorTheme,
                onSelect = settingsRepository::setColorTheme,
                modifier = Modifier.padding(top = 20.dp),
            )

            // Platform Language Section (Android API 33+ / iOS, unboxed)
            PlatformLanguageSection()

            Spacer(Modifier.height(16.dp))

            // Reminder & Notifications Card
            SettingsCard(title = stringResource(Res.string.section_reminder)) {
                SettingsRow(
                    title = stringResource(Res.string.setting_reminder),
                    subtitle = stringResource(Res.string.channel_description),
                    onClick = {
                        settingsRepository.setReminderEnabled(!settings.reminderEnabled)
                    },
                ) {
                    Switch(checked = settings.reminderEnabled, onCheckedChange = null)
                }

                AnimatedVisibility(visible = settings.reminderEnabled) {
                    Column {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        )
                        SettingsRow(
                            title = stringResource(Res.string.setting_reminder_time),
                            onClick = { showTimePicker = true },
                        ) {
                            val formattedTime = remember(settings.reminderHour, settings.reminderMinute) {
                                val h = settings.reminderHour.toString().padStart(2, '0')
                                val m = settings.reminderMinute.toString().padStart(2, '0')
                                "$h:$m"
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = MaterialTheme.shapes.small,
                            ) {
                                Text(
                                    text = formattedTime,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                        PlatformNotificationSettingsSection()
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Platform Widget Setting Section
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

@Composable
private fun <T> SegmentedSetting(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(start = 24.dp, bottom = 6.dp)
                .semantics { heading() },
        )
        SingleChoiceSegmentedButtonRow(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp)
        ) {
            options.forEachIndexed { index, (value, label) ->
                SegmentedButton(
                    selected = selected == value,
                    onClick = { onSelect(value) },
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
internal fun SettingsCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        if (title != null) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(start = 4.dp, bottom = 6.dp)
                    .semantics { heading() },
            )
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
            ),
        ) {
            Column(
                modifier = Modifier.padding(vertical = 4.dp),
            ) {
                content()
            }
        }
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
    subtitle: String? = null,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
            )
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        trailing()
    }
}
