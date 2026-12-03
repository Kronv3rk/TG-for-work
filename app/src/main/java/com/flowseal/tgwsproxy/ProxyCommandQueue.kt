package com.flowseal.tgwsproxy

import java.util.concurrent.Executor

internal class ProxyCommandQueue(
    private val worker: Executor,
    private val deliver: (Runnable) -> Unit
) {
    fun submit(operation: () -> Unit, cleanupOnFailure: () -> Unit, complete: (Result<Unit>) -> Unit) {
        worker.execute {
            val result = runCatching(operation)
            result.exceptionOrNull()?.let { primary ->
                runCatching(cleanupOnFailure).exceptionOrNull()?.let { cleanup ->
                    if (cleanup !== primary) primary.addSuppressed(cleanup)
                }
            }
            deliver(Runnable { complete(result) })
        }
    }
}
