package dev.ghostbyte.nowandagain.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.ghostbyte.nowandagain.ui.components.NotificationStatusSection
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenNotificationSettingsURLString
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNUserNotificationCenter

@Composable
actual fun PlatformNotificationSettingsSection() {
    var notificationsAllowed by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(Unit) {
        UNUserNotificationCenter.currentNotificationCenter().getNotificationSettingsWithCompletionHandler { settings ->
            notificationsAllowed = settings?.authorizationStatus == UNAuthorizationStatusAuthorized
        }
    }

    NotificationStatusSection(
        notificationsAllowed = notificationsAllowed,
        onOpenSettings = {
            val url = NSURL(string = UIApplicationOpenNotificationSettingsURLString)
            if (UIApplication.sharedApplication.canOpenURL(url)) {
                UIApplication.sharedApplication.openURL(url, options = emptyMap<Any?, Any?>(), completionHandler = null)
            }
        },
    )
}
