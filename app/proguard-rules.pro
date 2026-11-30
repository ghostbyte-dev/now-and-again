# Add project specific R8 rules here.

# Room Database keep rules
-keep class androidx.room.** { *; }
-keep class * extends androidx.room.RoomDatabase { *; }

# Kotlin Coroutines
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
-keep class kotlinx.coroutines.** { *; }

# Compose Multiplatform & Navigation
-keep class androidx.navigation.** { *; }

# Jetpack Glance Widget keep rules
-keep class androidx.glance.** { *; }
-keep class * extends androidx.glance.appwidget.GlanceAppWidget { *; }
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver { *; }
-keep class dev.ghostbyte.nowandagain.widget.** { *; }
