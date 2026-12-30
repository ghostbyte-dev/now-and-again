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
import dev.ghostbyte.nowandagain.data.ColorTheme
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
import dev.ghostbyte.nowandagain.ui.theme.AppPalette
import dev.ghostbyte.nowandagain.ui.theme.appPalette
import dev.ghostbyte.nowandagain.ui.theme.isDark
import dev.ghostbyte.nowandagain.ui.theme.materialColorScheme
import kotlinx.datetime.LocalDateTime
import androidx.glance.unit.ColorProvider as GlanceColorProvider

private val BarHeight = 10.dp
private val SegmentGap = 2.dp

private fun widgetPalette(context: Context, themeMode: ThemeMode, colorTheme: ColorTheme): AppPalette {
    val systemDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
    val dark = themeMode.isDark(systemDark)
    return appPalette(colorTheme, dark) { materialColorScheme(context, dark) }
}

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

            val colorTheme = prefs[ColorKey]?.let { runCatching { ColorTheme.valueOf(it) }.getOrNull() }
                ?: settingsRepo.settings.value.colorTheme
            val palette = widgetPalette(context, themeMode, colorTheme)

            GlanceTheme(colors = ColorProviders(light = palette.colorScheme, dark = palette.colorScheme)) {
                WidgetContent(
                    tasks = tasks,
                    tick = tick,
                    palette = palette,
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
            val palette = widgetPalette(context, ThemeMode.System, ColorTheme.Neutral)

            GlanceTheme(colors = ColorProviders(light = palette.colorScheme, dark = palette.colorScheme)) {
                WidgetContent(
                    tasks = sampleTasks,
                    tick = System.currentTimeMillis(),
                    palette = palette,
                )
            }
        }
    }

    companion object {
        val TickKey = longPreferencesKey("tick")
        val ThemeKey = stringPreferencesKey("theme_mode")
        val ColorKey = stringPreferencesKey("color_theme")

        suspend fun refresh(context: Context) {
            val settingsRepo = SettingsRepository(
                SharedPreferencesSettings(context.getSharedPreferences("settings", Context.MODE_PRIVATE))
            )
            val settings = settingsRepo.settings.value

            val ids = GlanceAppWidgetManager(context).getGlanceIds(NextTasksWidget::class.java)
            ids.forEach { id ->
                updateAppWidgetState(context, id) { prefs ->
                    prefs[TickKey] = System.currentTimeMillis()
                    prefs[ThemeKey] = settings.themeMode.name
                    prefs[ColorKey] = settings.colorTheme.name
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
    palette: AppPalette,
) {
    val context = LocalContext.current
    val now = remember(tick, tasks) { currentLocalDateTime() }
    val today = now.date

    val barWidth = LocalSize.current.width - 40.dp

    val divider = GlanceColorProvider(palette.colorScheme.outlineVariant.copy(alpha = 0.5f))

    val items = tasks.sortedWith(
        compareBy({ it.daysLeft(today) }, { -it.progress(now) })
    )

    Box(
        modifier = GlanceModifier.fillMaxSize().appWidgetBackground()
            .background(GlanceColorProvider(palette.colorScheme.background)).cornerRadius(16.dp)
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
                                        .background(divider)
                                ) {}
                            }
                        }
                        TaskRow(task, now, barWidth, palette)
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskRow(task: Task, now: LocalDateTime, barWidth: Dp, palette: AppPalette) {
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
                DoneButton(task, status, palette)
            }
        }

        Spacer(GlanceModifier.height(10.dp))
        SegmentedBar(
            progress = progress,
            intervalDays = task.intervalDays,
            status = status,
            palette = palette,
        )
    }
}

@Composable
private fun DoneButton(task: Task, status: TaskStatus, palette: AppPalette) {
    val context = LocalContext.current
    val buttonColor = when (status) {
        TaskStatus.DoneToday -> palette.statusColors.success
        TaskStatus.DueToday -> palette.statusColors.warning
        TaskStatus.Overdue -> palette.statusColors.danger
        TaskStatus.Fine -> palette.colorScheme.primary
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
            colorFilter = ColorFilter.tint(GlanceColorProvider(palette.colorScheme.onPrimary)),
            modifier = GlanceModifier.size(24.dp),
        )
    }
}

@Composable
private fun SegmentedBar(progress: Float, intervalDays: Int, status: TaskStatus, palette: AppPalette) {
    val context = LocalContext.current
    val density = context.resources.displayMetrics.density
    val fill = when (status) {
        TaskStatus.DoneToday -> palette.statusColors.success
        TaskStatus.DueToday -> palette.statusColors.warning
        TaskStatus.Overdue -> palette.statusColors.danger
        TaskStatus.Fine -> palette.colorScheme.primary
    }.toArgb()
    val track = if (status == TaskStatus.DueToday) {
        palette.dueTodayTrack.toArgb()
    } else {
        palette.colorScheme.surfaceContainerHighest.toArgb()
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
