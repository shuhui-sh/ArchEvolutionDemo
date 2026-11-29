package com.example.archdemo.common

/**
 * 一次性事件包装。
 *
 * LiveData 天生「粘性」：把最后一个值保留下来，新观察者一挂上就立刻收到。
 * 用来传 Toast / 导航这类一次性事件时，屏幕一转就会重放一遍。
 *
 * 这是社区为它发明的补丁（SingleLiveEvent / EventWrapper 思路）：
 * 消费一次后把 [handled] 置 true，再取就是 null。
 *
 * MVI 用 Channel 从根上绕开了这个问题 —— 见 `mvi/MviUserViewModel.uiEffect`。
 */
class Event<out T>(private val content: T) {

    private var handled = false

    fun getContentIfNotHandled(): T? {
        if (handled) return null
        handled = true
        return content
    }
}
