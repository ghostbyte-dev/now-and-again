package dev.ghostbyte.nowandagain.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.ghostbyte.nowandagain.ui.components.NotificationBlockedSection
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenNotificationSettingsURLString
import platform.UserNotifications.UNAuthorizationStatusDenied
import platform.UserNotifications.UNUserNotificationCenter

@Composable
actual fun PlatformNotificationSettingsSection() {
    var notificationsBlocked by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        UNUserNotificationCenter.currentNotificationCenter().getNotificationSettingsWithCompletionHandler { settings ->
            notificationsBlocked = settings?.authorizationStatus == UNAuthorizationStatusDenied
        }
    }

    if (notificationsBlocked) {
        NotificationBlockedSection(
            onOpenSettings = {
                val url = NSURL(string = UIApplicationOpenNotificationSettingsURLString)
                if (UIApplication.sharedApplication.canOpenURL(url)) {
                    UIApplication.sharedApplication.openURL(url, options = emptyMap<Any?, Any?>(), completionHandler = null)
                }
            },
        )
    }
}
