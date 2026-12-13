package dev.ghostbyte.nowandagain.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import dev.ghostbyte.nowandagain.generated.resources.Res
import dev.ghostbyte.nowandagain.generated.resources.footer_mascot_dark
import dev.ghostbyte.nowandagain.generated.resources.footer_mascot_light
import dev.ghostbyte.nowandagain.generated.resources.footer_mascot_pink
import dev.ghostbyte.nowandagain.generated.resources.ic_back
import dev.ghostbyte.nowandagain.generated.resources.ic_check
import dev.ghostbyte.nowandagain.generated.resources.ic_close
import dev.ghostbyte.nowandagain.generated.resources.ic_plus
import dev.ghostbyte.nowandagain.generated.resources.ic_settings
import org.jetbrains.compose.resources.painterResource

@Composable
fun rememberCheckIcon(): Painter = painterResource(Res.drawable.ic_check)

@Composable
fun rememberPlusIcon(): Painter = painterResource(Res.drawable.ic_plus)

@Composable
fun rememberSettingsIcon(): Painter = painterResource(Res.drawable.ic_settings)

@Composable
fun rememberBackIcon(): Painter = painterResource(Res.drawable.ic_back)

@Composable
fun rememberCloseIcon(): Painter = painterResource(Res.drawable.ic_close)

@Composable
fun rememberCowIcon(): Painter {
    val background = MaterialTheme.colorScheme.background
    val resource = when (background) {
        PinkBackground -> Res.drawable.footer_mascot_pink
        DarkBackground -> Res.drawable.footer_mascot_dark
        else -> Res.drawable.footer_mascot_light
    }
    return painterResource(resource)
}
