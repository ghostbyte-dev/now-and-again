package dev.ghostbyte.nowandagain.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import dev.ghostbyte.nowandagain.generated.resources.Res
import dev.ghostbyte.nowandagain.generated.resources.cow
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
fun rememberCowIcon(): Painter = painterResource(Res.drawable.cow)
