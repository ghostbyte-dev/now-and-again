package dev.ghostbyte.nowandagain.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import dev.ghostbyte.nowandagain.R

@Composable
actual fun rememberCheckIcon(): Painter = painterResource(R.drawable.ic_check)

@Composable
actual fun rememberPlusIcon(): Painter = painterResource(R.drawable.ic_plus)

@Composable
actual fun rememberSettingsIcon(): Painter = painterResource(R.drawable.ic_settings)

@Composable
actual fun rememberBackIcon(): Painter = painterResource(R.drawable.ic_back)

@Composable
actual fun rememberCloseIcon(): Painter = painterResource(R.drawable.ic_close)

@Composable
actual fun rememberCowIcon(): Painter = painterResource(R.drawable.cow)
