package todo.subsystem.local

import ifx.host.Host
import ifx.host.IHost.Companion.registerService
import ifx.proxy.factory.RSocketProxyFactory
import ifx.subsystem.default
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.runBlocking
import todo.access.task.contract.ITaskAccess
import todo.access.task.service.TaskAccess
import todo.manager.list.contract.IListManager
import todo.manager.list.service.ListManager

private const val DEFAULT_RSOCKET_PORT = 31337
private const val DEFAULT_JSON_RPC_PORT = 31338

fun main(): Unit = runBlocking {
    val rsocketPort = System.getenv("TODO_RSOCKET_PORT")?.toIntOrNull() ?: DEFAULT_RSOCKET_PORT
    val jsonRpcPort = System.getenv("TODO_JSON_RPC_PORT")?.toIntOrNull() ?: DEFAULT_JSON_RPC_PORT
    val host = Host.default(
        name = "iFX Todo",
        rsocketPort = rsocketPort,
        jsonRpcPort = jsonRpcPort,
    )
    val proxyFactory = RSocketProxyFactory.forHost(host)
    host.onClose { proxyFactory.close() }

    host
        .registerService<ITaskAccess> { TaskAccess() }
        .registerService<IListManager> { ListManager(proxyFactory) }
        .open()

    Runtime.getRuntime().addShutdownHook(Thread { host.close() })
    println("iFX Todo is running")
    println("  Web SDK: ws://localhost:$rsocketPort")
    println("  Service Explorer: http://localhost:$rsocketPort")
    println("  JSON-RPC: http://localhost:$jsonRpcPort")
    awaitCancellation()
}
