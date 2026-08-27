package todo.access.task.contract

import ifx.service.IService
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable

/** Resource boundary for persisted tasks. */
interface ITaskAccess : IService {
    suspend fun store(task: Task)
    suspend fun find(taskId: String): Task?
    fun list(): Flow<Task>
    suspend fun delete(taskId: String): Boolean
}

@Serializable
data class Task(
    val id: String,
    val title: String,
    val completed: Boolean = false,
)

