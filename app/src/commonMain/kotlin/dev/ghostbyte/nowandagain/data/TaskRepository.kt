package dev.ghostbyte.nowandagain.data

import kotlinx.coroutines.flow.Flow

class TaskRepository(
    private val dao: TaskDao,
    private val onTaskChanged: (suspend () -> Unit)? = null,
) {
    val tasks: Flow<List<Task>> = dao.observeActive()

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
