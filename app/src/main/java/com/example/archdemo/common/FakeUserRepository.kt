package com.example.archdemo.common

/**
 * 测试替身：立即返回预设结果，不睡眠、不起线程。
 * 有了它，MVP / MVVM / MVI 的单元测试都能在纯 JVM 上毫秒级跑完。
 */
class FakeUserRepository(var result: Result<User>) : UserRepository(delayMillis = 0) {

    var callbackCalls = 0
        private set
    var suspendCalls = 0
        private set

    override fun fetchUserCallback(
        userId: String,
        onSuccess: (User) -> Unit,
        onError: (String) -> Unit
    ) {
        callbackCalls++
        result
            .onSuccess(onSuccess)
            .onFailure { onError(it.message ?: "unknown") }
    }

    override suspend fun fetchUserSuspend(userId: String): Result<User> {
        suspendCalls++
        return result
    }
}
