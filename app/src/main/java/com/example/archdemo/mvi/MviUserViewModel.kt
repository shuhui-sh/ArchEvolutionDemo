package com.example.archdemo.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.archdemo.common.UserRepository
import com.example.archdemo.common.stamp
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ④ MVI 的核心：一个纯状态机。
 *
 * 三条硬规矩：
 *   1. 输入只有一个口子 —— [dispatch]
 *   2. 状态只有一个出口 —— [uiState]
 *   3. 一次性副作用走独立管道 —— [uiEffect]
 *
 * 只要你守住这三条，就能做到：任何时刻的界面，都能由「当初按了什么」完全推导出来。
 */
class MviUserViewModel(
    private val repository: UserRepository = UserRepository()
) : ViewModel() {

    // 【唯一状态输出】
    private val _uiState = MutableStateFlow(UserUiState())
    val uiState: StateFlow<UserUiState> = _uiState.asStateFlow()

    // 【唯一副作用管道】Channel 里的东西被取走一次就没了，转屏绝不会重放
    private val _uiEffect = Channel<UserUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<UserUiEffect> = _uiEffect.receiveAsFlow()

    // 【日志面板】只用于演示，不是业务状态
    private val _flowLog = MutableStateFlow<List<String>>(emptyList())
    val flowLog: StateFlow<List<String>> = _flowLog.asStateFlow()

    init {
        // 直接观察自己的状态流：每个新状态出现时记一笔。
        // 这在 MVVM 里做不到 —— 因为状态散在四个 LiveData 里，没有"唯一时刻"可言。
        viewModelScope.launch {
            uiState.collect { trace("[State] ${it.compact()}") }
        }
    }

    // 【唯一意图输入】
    fun dispatch(intent: UserUiIntent) {
        trace("[Intent] $intent")
        when (intent) {
            is UserUiIntent.LoadUser -> loadUser(intent.userId)
            UserUiIntent.ClickLike -> clickLike()
        }
    }

    private fun loadUser(userId: String) {
        viewModelScope.launch {
            // 状态演进①：进入加载态，同时原子性地清掉上次的错误
            _uiState.update { it.copy(isLoading = true, isError = false) }

            val result = repository.fetchUserSuspend(userId)

            // 状态演进②：根据结果生成全新的不可变状态
            result.onSuccess { user ->
                _uiState.update {
                    it.copy(isLoading = false, currentUser = user, isError = false, loadedAt = stamp())
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(isLoading = false, isError = true, currentUser = null)
                }
                val message = error.message ?: "请求失败"
                _uiEffect.send(UserUiEffect.ShowToast(message))
                trace("[Effect] ShowToast(\"$message\")")
            }
        }
    }

    private fun clickLike() {
        // 使用 getAndUpdate 将"读旧值"与"写新值"收在同一原子 CAS 区间，
        // 同时保持 lambda 纯粹（不在里面发副作用/打日志），避免 CAS 重试导致副作用重复触发。
        val previous = _uiState.getAndUpdate { old ->
            old.currentUser
                ?.let { user -> old.copy(currentUser = user.copy(level = user.level + 1)) }
                ?: old
        }
        if (previous.currentUser == null) {
            viewModelScope.launch {
                _uiEffect.send(UserUiEffect.ShowToast("请先加载用户数据"))
                trace("[Effect] ShowToast(\"请先加载用户数据\")")
            }
        }
    }

    private fun trace(line: String) {
        _flowLog.update { it + line }
    }
}
