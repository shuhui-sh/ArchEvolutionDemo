package com.example.archdemo.mvi

/**
 * MVI 的 Effect：一次性副作用。
 *
 * 和 UiState 的区别是关键：
 *   - UiState  是「状态」，要能重放（转屏后界面必须恢复原样）
 *   - UiEffect 是「事件」，只能消费一次（Toast 弹过就没了）
 *
 * 二者混在一起用 LiveData 传，就是粘性事件重放的灾难。
 */
sealed interface UserUiEffect {
    data class ShowToast(val message: String) : UserUiEffect
}
