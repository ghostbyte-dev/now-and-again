package dev.ghostbyte.nowandagain.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun PlatformWidgetHint(
    hasItems: Boolean,
    modifier: Modifier = Modifier,
)
