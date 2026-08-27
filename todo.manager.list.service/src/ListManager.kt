package todo.manager.list.service

import ifx.proxy.contract.IProxyFactory
import ifx.proxy.contract.create
import ifx.service.Response
import java.util.UUID
import kotlinx.coroutines.flow.toList
import todo.access.task.contract.ITaskAccess
import todo.access.task.contract.Task as StoredTask
import todo.manager.list.contract.AddTaskRequest
import todo.manager.list.contract.IListManager
import todo.manager.list.contract.ListError
import todo.manager.list.contract.Task

class ListManager(
    private val proxyFactory: IProxyFactory,
) : IListManager {
    private val tasks get() = proxyFactory.create<ITaskAccess>()

    override suspend fun addTask(request: AddTaskRequest): Response<Task> {
        val title = request.title.trim()
        if (title.isEmpty()) return Response(ListError.EmptyTitle)

        val task = StoredTask(
            id = UUID.randomUUID().toString(),
            title = title,
        )
        tasks.store(task)
        return Response(task.toManagerTask())
    }

    override suspend fun listTasks(): Response<List<Task>> =
        Response(tasks.list().toList().map(StoredTask::toManagerTask))

    override suspend fun toggleTask(taskId: String): Response<Task> {
        val current = tasks.find(taskId) ?: return Response(ListError.TaskNotFound)
        val updated = current.copy(completed = !current.completed)
        tasks.store(updated)
        return Response(updated.toManagerTask())
    }

    override suspend fun deleteTask(taskId: String): Response<Boolean> =
        if (tasks.delete(taskId)) Response(true) else Response(ListError.TaskNotFound)
}

private fun StoredTask.toManagerTask() = Task(id, title, completed)

