package dev.ghostbyte.nowandagain.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.ghostbyte.nowandagain.data.AppDatabase
import dev.ghostbyte.nowandagain.data.Task
import dev.ghostbyte.nowandagain.data.TaskRepository
import dev.ghostbyte.nowandagain.domain.TaskStatus
import dev.ghostbyte.nowandagain.domain.currentLocalDateTime
import dev.ghostbyte.nowandagain.domain.daysLeft
import dev.ghostbyte.nowandagain.domain.markDone
import dev.ghostbyte.nowandagain.domain.progress
import dev.ghostbyte.nowandagain.domain.status
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.time.Duration.Companion.milliseconds

data class TaskItem(
    val task: Task,
    val daysLeft: Long,
    val progress: Float,
    val status: TaskStatus,
)

data class HomeUiState(
    val items: List<TaskItem> = emptyList(),
    val loading: Boolean = false,
)

class HomeViewModel(
    database: AppDatabase,
    onTaskChanged: (suspend () -> Unit)? = null,
) : ViewModel() {

    private val repo = TaskRepository(database.taskDao(), onTaskChanged)

    private val now: Flow<LocalDateTime> = flow {
        while (true) {
            emit(currentLocalDateTime())
            delay(60_000.milliseconds)
        }
    }

    val state: StateFlow<HomeUiState> =
        combine(repo.tasks, now) { tasks, now ->
            val day = now.date
            val items = tasks
                .map { TaskItem(it, it.daysLeft(day), it.progress(now), it.status(day)) }
                .sortedWith(compareBy({ it.daysLeft }, { -it.progress }))
            HomeUiState(items = items, loading = false)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState(loading = false))

    fun refresh() {
        repo.refresh()
    }

    fun addTask(name: String, intervalDays: Int) {
        viewModelScope.launch { repo.add(name, intervalDays) }
    }

    fun markDone(task: Task) {
        viewModelScope.launch { repo.update(task.markDone()) }
    }

    fun restore(previous: Task) {
        viewModelScope.launch { repo.update(previous) }
    }

    fun delete(task: Task) {
        viewModelScope.launch { repo.delete(task) }
    }

    fun editTask(task: Task, name: String, intervalDays: Int, lastDone: LocalDate?) {
        viewModelScope.launch {
            repo.update(
                task.copy(
                    name = name.trim(),
                    intervalDays = intervalDays,
                    lastDoneDate = lastDone,
                )
            )
        }
    }

    fun undoDelete(task: Task) {
        viewModelScope.launch { repo.restore(task) }
    }
}
