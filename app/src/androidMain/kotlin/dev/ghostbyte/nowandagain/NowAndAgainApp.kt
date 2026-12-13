package dev.ghostbyte.nowandagain

import android.annotation.SuppressLint
import android.app.Application
import android.os.Build
import androidx.glance.appwidget.GlanceAppWidgetManager
import dev.ghostbyte.nowandagain.notifications.Notifications
import dev.ghostbyte.nowandagain.notifications.ReminderScheduler
import dev.ghostbyte.nowandagain.widget.NextTasksReceiver
import dev.ghostbyte.nowandagain.widget.WidgetRefreshScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NowAndAgainApp : Application() {
    @SuppressLint("NewApi")
    override fun onCreate() {
        super.onCreate()
        Notifications.createChannel(this)
        ReminderScheduler.schedule(this)
        WidgetRefreshScheduler.schedule(this)

        if (Build.VERSION.SDK_INT >= 35) {
            CoroutineScope(Dispatchers.IO).launch {
                runCatching {
                    GlanceAppWidgetManager(applicationContext).setWidgetPreviews(NextTasksReceiver::class)
                }
            }
        }
    }
}