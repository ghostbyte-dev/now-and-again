package dev.ghostbyte.nowandagain.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import dev.ghostbyte.nowandagain.generated.resources.Res
import dev.ghostbyte.nowandagain.generated.resources.geist_variable
import org.jetbrains.compose.resources.Font

@Composable
fun appTypography(): Typography {
    val geistFont = FontFamily(Font(Res.font.geist_variable))
    val base = Typography()
    return Typography(
        displayLarge = base.displayLarge.copy(fontFamily = geistFont),
        displayMedium = base.displayMedium.copy(fontFamily = geistFont),
        displaySmall = base.displaySmall.copy(fontFamily = geistFont),
        headlineLarge = base.headlineLarge.copy(fontFamily = geistFont),
        headlineMedium = base.headlineMedium.copy(fontFamily = geistFont),
        headlineSmall = base.headlineSmall.copy(fontFamily = geistFont),
        titleLarge = base.titleLarge.copy(fontFamily = geistFont),
        titleMedium = base.titleMedium.copy(fontFamily = geistFont),
        titleSmall = base.titleSmall.copy(fontFamily = geistFont),
        bodyLarge = base.bodyLarge.copy(fontFamily = geistFont),
        bodyMedium = base.bodyMedium.copy(fontFamily = geistFont),
        bodySmall = base.bodySmall.copy(fontFamily = geistFont),
        labelLarge = base.labelLarge.copy(fontFamily = geistFont),
        labelMedium = base.labelMedium.copy(fontFamily = geistFont),
        labelSmall = base.labelSmall.copy(fontFamily = geistFont),
    )
}
