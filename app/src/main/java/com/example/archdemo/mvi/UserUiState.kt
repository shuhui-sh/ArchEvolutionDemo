package com.example.archdemo.mvi

import com.example.archdemo.common.User

/**
 * MVI 的 Model：整个页面在某一时刻的唯一、不可变状态快照。
 *
 * 注意和 MVVM 的区别：这里没有四份独立的变量，
 * 而是把所有 UI 需要的信息收进一个不可变 data class。
 * 每次状态演进通过单次 copy() 原子产出，大幅压缩「数据已加载却仍挂着错误条」这类幽灵状态的空间。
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
