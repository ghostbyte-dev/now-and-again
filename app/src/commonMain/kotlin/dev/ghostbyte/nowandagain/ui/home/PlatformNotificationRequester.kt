package dev.ghostbyte.nowandagain.ui.home

import androidx.compose.runtime.Composable

@Composable
expect fun rememberNotificationRequester(): () -> Unit
