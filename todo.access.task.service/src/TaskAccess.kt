package todo.access.task.service

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import todo.access.task.contract.ITaskAccess
import todo.access.task.contract.Task

/** Small in-memory adapter. Replace this class to demonstrate another resource. */
class TaskAccess : ITaskAccess {
    private val mutex = Mutex()
    private val tasks = linkedMapOf<String, Task>()

    override suspend fun store(task: Task) {
        mutex.withLock { tasks[task.id] = task }
    }

    override suspend fun find(taskId: String): Task? =
        mutex.withLock { tasks[taskId] }

    override fun list(): Flow<Task> = flow {
        val snapshot = mutex.withLock { tasks.values.toList() }
        emitAll(snapshot.asFlow())
    }

    override suspend fun delete(taskId: String): Boolean =
        mutex.withLock { tasks.remove(taskId) != null }
}

