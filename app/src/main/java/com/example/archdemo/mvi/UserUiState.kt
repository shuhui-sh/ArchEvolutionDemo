package com.example.archdemo.mvi

import com.example.archdemo.common.User

/**
 * MVI 的 Model：整个页面在某一时刻的唯一、不可变状态快照。
 *
 * 注意和 MVVM 的区别：这里没有四份独立的变量，
 * 而是把所有 UI 需要的信息收进一个 data class。
 * 于是「加载中又报错」这种非法组合，从类型上就不可能被表达出来。
 */
data class UserUiState(
    val isLoading: Boolean = false,
    val currentUser: User? = null,
    val isError: Boolean = false,
    val loadedAt: String? = null
) {
    /**
     * 派生状态：界面文案直接由当前状态算出来。
     * 它不存储，也就永远不会和 [isLoading] / [isError] 打架。
     */
    val displayText: String
        get() = when {
            isLoading -> "正在拼命加载中..."
            isError -> "加载失败，请重试"
            currentUser != null -> "姓名：${currentUser.name} | 等级：Lv.${currentUser.level}（加载于 ${loadedAt ?: "-"}）"
            else -> "请点击按钮加载"
        }

    /** 日志面板用的一行摘要 */
    fun compact(): String =
        "UserUiState(loading=$isLoading, user=${currentUser?.name ?: "-"}, " +
            "lv=${currentUser?.level ?: "-"}, error=$isError)"
}
