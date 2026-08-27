package todo.manager.list.contract

import ifx.service.ErrorCode
import ifx.service.IService
import ifx.service.Response
import kotlinx.serialization.Serializable

/** Browser-facing todo-list use cases. */
interface IListManager : IService {
    suspend fun addTask(request: AddTaskRequest): Response<Task>
    suspend fun listTasks(): Response<List<Task>>
    suspend fun toggleTask(taskId: String): Response<Task>
    suspend fun deleteTask(taskId: String): Response<Boolean>
}

@Serializable
data class AddTaskRequest(val title: String)

@Serializable
data class Task(
    val id: String,
    val title: String,
    val completed: Boolean,
)

@Serializable
enum class ListError(override val message: String) : ErrorCode {
    EmptyTitle("Give the task a title"),
    TaskNotFound("The task no longer exists"),
    ;

    override val code: String = name
}

