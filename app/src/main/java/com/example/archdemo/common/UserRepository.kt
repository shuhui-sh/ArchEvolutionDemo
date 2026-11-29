package com.example.archdemo.common

import kotlinx.coroutines.delay

/**
 * Model 层底座：模拟网络/数据库数据源。
 *
 * 同时提供两种风格，是为了公平对比四代架构：
 * - [fetchUserCallback]：传统回调 + 自建线程，供 MVC / MVP 使用（那一代的典型写法）
 * - [fetchUserSuspend]：协程挂起，供 MVVM / MVI / 务实派使用（现代写法）
 *
 * 写成 open 是为了单元测试可以继承出 [FakeUserRepository]。
 */
open class UserRepository(private val delayMillis: Long = 1_000L) {

    open fun fetchUserCallback(
        userId: String,
        onSuccess: (User) -> Unit,
        onError: (String) -> Unit
    ) {
        Thread {
            try {
                Thread.sleep(delayMillis)
                if (userId == SUCCESS_ID) {
                    onSuccess(successUser())
                } else {
                    onError(notFoundMessage(userId))
                }
            } catch (e: InterruptedException) {
                Thread.currentThread().interrupt()
            }
        }.start()
    }

    open suspend fun fetchUserSuspend(userId: String): Result<User> {
        delay(delayMillis)
        return if (userId == SUCCESS_ID) {
            Result.success(successUser())
        } else {
            Result.failure(IllegalArgumentException(notFoundMessage(userId)))
        }
    }

    protected fun successUser() = User(id = SUCCESS_ID, name = "架构师小明", level = 99)

    protected fun notFoundMessage(userId: String) = "未找到该用户 (ID: $userId)"

    companion object {
        const val SUCCESS_ID = "1001"
        const val FAIL_ID = "9999"
    }
}
