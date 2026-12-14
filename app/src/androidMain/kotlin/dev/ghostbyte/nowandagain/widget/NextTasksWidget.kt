package dev.ghostbyte.nowandagain.widget

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.createBitmap
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.itemsIndexed
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.material3.ColorProviders
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.russhwolf.settings.SharedPreferencesSettings
import dev.ghostbyte.nowandagain.MainActivity
import dev.ghostbyte.nowandagain.R
import dev.ghostbyte.nowandagain.data.SettingsRepository
import dev.ghostbyte.nowandagain.data.Task
import dev.ghostbyte.nowandagain.data.ThemeMode
import dev.ghostbyte.nowandagain.data.currentLocalDate
import dev.ghostbyte.nowandagain.data.getDatabaseBuilder
import dev.ghostbyte.nowandagain.data.getRoomDatabase
import dev.ghostbyte.nowandagain.domain.TaskStatus
import dev.ghostbyte.nowandagain.domain.currentLocalDateTime
import dev.ghostbyte.nowandagain.domain.daysLeft
import dev.ghostbyte.nowandagain.domain.dueLabel
import dev.ghostbyte.nowandagain.domain.markDone
import dev.ghostbyte.nowandagain.domain.progress
import dev.ghostbyte.nowandagain.domain.status
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.minus
import dev.ghostbyte.nowandagain.ui.theme.DarkColorScheme
import dev.ghostbyte.nowandagain.ui.theme.DarkOutlineVariant
import dev.ghostbyte.nowandagain.ui.theme.DarkStatus
import dev.ghostbyte.nowandagain.ui.theme.LightColorScheme
import dev.ghostbyte.nowandagain.ui.theme.LightOutlineVariant
import dev.ghostbyte.nowandagain.ui.theme.LightStatus
import dev.ghostbyte.nowandagain.ui.theme.PinkColorScheme
import dev.ghostbyte.nowandagain.ui.theme.PinkLightOrange
import dev.ghostbyte.nowandagain.ui.theme.PinkOutlineVariant
import dev.ghostbyte.nowandagain.ui.theme.PinkStatus
import kotlinx.datetime.LocalDateTime
import androidx.glance.unit.ColorProvider as GlanceColorProvider

private val BarHeight = 10.dp
private val SegmentGap = 2.dp

class NextTasksWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Exact
    override val stateDefinition = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val dao = getRoomDatabase(getDatabaseBuilder(context)).taskDao()
        val initial = dao.getActive()
        val settingsRepo = SettingsRepository(
            SharedPreferencesSettings(context.getSharedPreferences("settings", Context.MODE_PRIVATE))
        )
        provideContent {
            val tasks by dao.observeActive().collectAsState(initial = initial)
            val prefs = currentState<Preferences>()
            val tick = prefs[TickKey] ?: 0L
            val themeStr = prefs[ThemeKey]
            val themeMode = themeStr?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: settingsRepo.settings.value.themeMode

            val isSystemDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                    Configuration.UI_MODE_NIGHT_YES

            val currentColorScheme = when (themeMode) {
                ThemeMode.System -> if (isSystemDark) DarkColorScheme else LightColorScheme
                ThemeMode.Light -> LightColorScheme
                ThemeMode.Dark -> DarkColorScheme
                ThemeMode.Pink -> PinkColorScheme
            }
            val currentOutlineVariant = when (themeMode) {
                ThemeMode.System -> if (isSystemDark) DarkOutlineVariant else LightOutlineVariant
                ThemeMode.Light -> LightOutlineVariant
                ThemeMode.Dark -> DarkOutlineVariant
                ThemeMode.Pink -> PinkOutlineVariant
            }

            val widgetColors = ColorProviders(light = currentColorScheme, dark = currentColorScheme)
            val widgetDivider = ColorProvider(
                day = currentOutlineVariant.copy(alpha = 0.5f),
                night = currentOutlineVariant.copy(alpha = 0.5f),
            )

            GlanceTheme(colors = widgetColors) {
                WidgetContent(
                    tasks = tasks,
                    tick = tick,
                    themeMode = themeMode,
                    widgetDivider = widgetDivider,
                )
            }
        }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        val sampleTasks = listOf(
            Task(id = 1, name = "Call grandma", intervalDays = 7, createdDate = currentLocalDate(), lastDoneDate = null),
            Task(id = 2, name = "Water the plants", intervalDays = 3, createdDate = currentLocalDate(), lastDoneDate = currentLocalDate()),
            Task(id = 3, name = "Go for a walk", intervalDays = 7, createdDate = currentLocalDate().minus(5, DateTimeUnit.DAY), lastDoneDate = null)
        )
        provideContent {
            val themeMode = ThemeMode.System
            val isSystemDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                    Configuration.UI_MODE_NIGHT_YES
            val currentColorScheme = if (isSystemDark) DarkColorScheme else LightColorScheme
            val currentOutlineVariant = if (isSystemDark) DarkOutlineVariant else LightOutlineVariant

            val widgetColors = ColorProviders(light = currentColorScheme, dark = currentColorScheme)
            val widgetDivider = ColorProvider(
                day = currentOutlineVariant.copy(alpha = 0.5f),
                night = DarkOutlineVariant.copy(alpha = 0.5f),
            )

            GlanceTheme(colors = widgetColors) {
                WidgetContent(
                    tasks = sampleTasks,
                    tick = System.currentTimeMillis(),
                    themeMode = themeMode,
                    widgetDivider = widgetDivider,
                )
            }
        }
    }

    companion object {
        val TickKey = longPreferencesKey("tick")
        val ThemeKey = stringPreferencesKey("theme_mode")

        suspend fun refresh(context: Context) {
            val settingsRepo = SettingsRepository(
                SharedPreferencesSettings(context.getSharedPreferences("settings", Context.MODE_PRIVATE))
            )
            val currentTheme = settingsRepo.settings.value.themeMode.name

            val ids = GlanceAppWidgetManager(context).getGlanceIds(NextTasksWidget::class.java)
            ids.forEach { id ->
                updateAppWidgetState(context, id) { prefs ->
                    prefs[TickKey] = System.currentTimeMillis()
                    prefs[ThemeKey] = currentTheme
                }
            }
            NextTasksWidget().updateAll(context)
        }
    }
}

val TaskIdKey = ActionParameters.Key<Long>("taskId")

@Composable
private fun WidgetContent(
    tasks: List<Task>,
    tick: Long,
    themeMode: ThemeMode,
    widgetDivider: GlanceColorProvider,
) {
    val context = LocalContext.current
    val now = remember(tick, tasks) { currentLocalDateTime() }
    val today = now.date

    val barWidth = LocalSize.current.width - 40.dp

    val dark = when (themeMode) {
        ThemeMode.System -> (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
        ThemeMode.Pink -> false
    }

    val colorScheme = when (themeMode) {
        ThemeMode.System -> if (dark) DarkColorScheme else LightColorScheme
        ThemeMode.Light -> LightColorScheme
        ThemeMode.Dark -> DarkColorScheme
        ThemeMode.Pink -> PinkColorScheme
    }

    val items = tasks.sortedWith(
        compareBy({ it.daysLeft(today) }, { -it.progress(now) })
    )

    Box(
        modifier = GlanceModifier.fillMaxSize().appWidgetBackground()
            .background(GlanceColorProvider(colorScheme.background)).cornerRadius(16.dp)
            .clickable(actionStartActivity<MainActivity>())
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        if (items.isEmpty()) {
            Box(
                modifier = GlanceModifier.fillMaxSize()
                    .clickable(actionStartActivity<MainActivity>()),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    context.getString(R.string.widget_empty),
                    style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant),
                )
            }
        } else {
            LazyColumn(GlanceModifier.fillMaxWidth()) {
                itemsIndexed(items, itemId = { _, task -> task.id }) { index, task ->
                    Column(GlanceModifier.fillMaxWidth()) {
                        if (index > 0) {
                            Box(GlanceModifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                                Box(
                                    GlanceModifier.fillMaxWidth().height(1.dp)
                                        .background(widgetDivider)
                                ) {}
                            }
                        }
                        TaskRow(task, now, barWidth, themeMode)
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskRow(task: Task, now: LocalDateTime, barWidth: Dp, themeMode: ThemeMode) {
    val context = LocalContext.current
    val today = now.date
    val status = task.status(today)

    val progress = if (status == TaskStatus.DoneToday) 1f else task.progress(now).coerceIn(0f, 1f)

    Column(
        modifier = GlanceModifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 14.dp)
            .clickable(actionStartActivity<MainActivity>()),
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(GlanceModifier.defaultWeight()) {
                Text(
                    task.name,
                    maxLines = 1,
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = GlanceTheme.colors.onSurface,
                    ),
                )
                Text(
                    task.dueLabel(context.resources, today),
                    maxLines = 1,
                    style = TextStyle(
                        fontSize = 13.sp,
                        color = GlanceTheme.colors.onSurfaceVariant,
                    ),
                )
            }
            Spacer(GlanceModifier.width(12.dp))
            if (status == TaskStatus.DoneToday) {
                Box(GlanceModifier.size(44.dp), contentAlignment = Alignment.Center) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_check),
                        contentDescription = context.getString(R.string.cd_done_today),
                        colorFilter = ColorFilter.tint(GlanceTheme.colors.onSurfaceVariant),
                        modifier = GlanceModifier.size(24.dp),
                    )
                }
            } else {
                DoneButton(task, status, themeMode)
            }
        }

        Spacer(GlanceModifier.height(10.dp))
        SegmentedBar(
            progress = progress,
            intervalDays = task.intervalDays,
            status = status,
            themeMode = themeMode,
        )
    }
}

@Composable
private fun DoneButton(task: Task, status: TaskStatus, themeMode: ThemeMode) {
    val context = LocalContext.current
    val dark = when (themeMode) {
        ThemeMode.System -> (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
        ThemeMode.Pink -> false
    }

    val colorScheme = when (themeMode) {
        ThemeMode.System -> if (dark) DarkColorScheme else LightColorScheme
        ThemeMode.Light -> LightColorScheme
        ThemeMode.Dark -> DarkColorScheme
        ThemeMode.Pink -> PinkColorScheme
    }

    val statusColors = when (themeMode) {
        ThemeMode.System -> if (dark) DarkStatus else LightStatus
        ThemeMode.Light -> LightStatus
        ThemeMode.Dark -> DarkStatus
        ThemeMode.Pink -> PinkStatus
    }

    val buttonColor = when (status) {
        TaskStatus.DoneToday -> statusColors.success
        TaskStatus.DueToday -> statusColors.warning
        TaskStatus.Overdue -> statusColors.danger
        TaskStatus.Fine -> colorScheme.primary
    }

    Box(
        modifier = GlanceModifier.size(44.dp).background(buttonColor)
            .cornerRadius(10.dp).clickable(
                actionRunCallback<MarkDoneAction>(actionParametersOf(TaskIdKey to task.id))
            ),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            provider = ImageProvider(R.drawable.ic_check),
            contentDescription = context.getString(R.string.cd_mark_done, task.name),
            colorFilter = ColorFilter.tint(GlanceColorProvider(colorScheme.onPrimary)),
            modifier = GlanceModifier.size(24.dp),
        )
    }
}

@Composable
private fun SegmentedBar(progress: Float, intervalDays: Int, status: TaskStatus, themeMode: ThemeMode) {
    val context = LocalContext.current
    val density = context.resources.displayMetrics.density
    val dark = when (themeMode) {
        ThemeMode.System -> (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
        ThemeMode.Pink -> false
    }

    val colorScheme = when (themeMode) {
        ThemeMode.System -> if (dark) DarkColorScheme else LightColorScheme
        ThemeMode.Light -> LightColorScheme
        ThemeMode.Dark -> DarkColorScheme
        ThemeMode.Pink -> PinkColorScheme
    }

    val statusColors = when (themeMode) {
        ThemeMode.System -> if (dark) DarkStatus else LightStatus
        ThemeMode.Light -> LightStatus
        ThemeMode.Dark -> DarkStatus
        ThemeMode.Pink -> PinkStatus
    }

    val fill = when (status) {
        TaskStatus.DoneToday -> statusColors.success
        TaskStatus.DueToday -> statusColors.warning
        TaskStatus.Overdue -> statusColors.danger
        TaskStatus.Fine -> colorScheme.primary
    }.toArgb()
    val track = if (themeMode == ThemeMode.Pink && status == TaskStatus.DueToday) {
        PinkLightOrange.toArgb()
    } else {
        colorScheme.surfaceContainerHighest.toArgb()
    }

    val widthPx = (((LocalSize.current.width - 40.dp).value) * density).toInt().coerceIn(200, 720)
    val heightPx = (BarHeight.value * density).toInt().coerceAtLeast(8)

    val bitmap = remember(widthPx, heightPx, intervalDays, progress, fill, track) {
        drawBar(
            widthPx = widthPx,
            heightPx = heightPx,
            days = intervalDays,
            progress = progress,
            fill = fill,
            track = track,
            gapPx = SegmentGap.value * density,
            radiusPx = 3f * density,
        )
    }

    Image(
        provider = ImageProvider(bitmap),
        contentDescription = null,
        contentScale = ContentScale.FillBounds,
        modifier = GlanceModifier.fillMaxWidth().height(BarHeight),
    )
}

private fun drawBar(
    widthPx: Int,
    heightPx: Int,
    days: Int,
    progress: Float,
    fill: Int,
    track: Int,
    gapPx: Float,
    radiusPx: Float,
): Bitmap {
    val bitmap = createBitmap(widthPx, heightPx)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val w = widthPx.toFloat()
    val h = heightPx.toFloat()

    val fits = (w - gapPx * (days - 1)) / days >= gapPx * 2
    val segments = if (days > 1 && fits) days else 1
    val segmentWidth = (w - gapPx * (segments - 1)) / segments

    canvas.clipPath(Path().apply {
        addRoundRect(RectF(0f, 0f, w, h), radiusPx, radiusPx, Path.Direction.CW)
    })

    for (i in 0 until segments) {
        val left = i * (segmentWidth + gapPx)
        val part = (progress * segments - i).coerceIn(0f, 1f)

        paint.color = track
        canvas.drawRect(left, 0f, left + segmentWidth, h, paint)
        if (part > 0f) {
            paint.color = fill
            canvas.drawRect(left, 0f, left + segmentWidth * part, h, paint)
        }
    }
    return bitmap
}

class MarkDoneAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val id = parameters[TaskIdKey] ?: return
        val dao = getRoomDatabase(getDatabaseBuilder(context)).taskDao()
        dao.getById(id)?.let { dao.update(it.markDone()) }
        NextTasksWidget.refresh(context)
    }
}
