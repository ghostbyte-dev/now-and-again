package dev.ghostbyte.nowandagain.domain

import androidx.compose.runtime.Composable
import dev.ghostbyte.nowandagain.data.Task
import dev.ghostbyte.nowandagain.data.currentLocalDate
import kotlinx.datetime.LocalDate

expect fun Task.dueLabel(today: LocalDate = currentLocalDate()): String

expect fun Task.intervalLabel(): String

expect fun Task.lastDoneLabel(today: LocalDate = currentLocalDate()): String

@Composable
expect fun Task.dueLabelComposable(today: LocalDate = currentLocalDate()): String

@Composable
expect fun Task.intervalLabelComposable(): String

@Composable
expect fun Task.lastDoneLabelComposable(today: LocalDate = currentLocalDate()): String
