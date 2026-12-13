package dev.ghostbyte.nowandagain.data

import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine

class TaskRepository(
    private val dao: TaskDao,
    private val onTaskChanged: (suspend () -> Unit)? = null,
) {
    private val refreshSignal = MutableStateFlow(Clock.System.now().toEpochMilliseconds())

    fun refresh() {
        refreshSignal.value = Clock.System.now().toEpochMilliseconds()
    }

    val tasks: Flow<List<Task>> = combine(dao.observeActive(), refreshSignal) { _, _ ->
        dao.getActive()
    }

    suspend fun add(name: String, intervalDays: Int) {
        dao.insert(Task(name = name.trim(), intervalDays = intervalDays))
        onTaskChanged?.invoke()
    }

    suspend fun update(task: Task) {
        dao.update(task)
        onTaskChanged?.invoke()
    }

    suspend fun delete(task: Task) {
        dao.delete(task)
        onTaskChanged?.invoke()
    }

    suspend fun restore(task: Task) {
        dao.insert(task)
        onTaskChanged?.invoke()
    }
}
