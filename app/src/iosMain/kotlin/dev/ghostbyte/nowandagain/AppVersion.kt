package dev.ghostbyte.nowandagain

import platform.Foundation.NSBundle

actual val appVersionName: String
    get() = (NSBundle.mainBundle.infoDictionary?.get("CFBundleShortVersionString") as? String) ?: "1.0"
