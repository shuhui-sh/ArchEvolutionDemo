package com.example.archdemo.mvi

/**
 * MVI 的 Intent：用户在界面上能做的所有操作，穷举在这里。
 *
 * 注意它不是 android.content.Intent —— 它是「用户意图」。
 * 用 sealed interface 的好处：新增一个意图时，编译器会强制你在 when 里处理它。
 */
sealed interface UserUiIntent {
    data class LoadUser(val userId: String) : UserUiIntent
    data object ClickLike : UserUiIntent
}
