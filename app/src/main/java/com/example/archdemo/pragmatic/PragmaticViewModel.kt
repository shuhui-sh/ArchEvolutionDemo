package com.example.archdemo.pragmatic

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.archdemo.common.UserRepository
import com.example.archdemo.common.stamp
import com.example.archdemo.mvi.UserUiEffect
import com.example.archdemo.mvi.UserUiState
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
 * ⑥ 务实派（State-Holder UDF：输出收敛 + 语义方法直调）。
 *
 * 和 MVI 唯一的区别在「输入端」：
 *   - MVI：View 只能 dispatch(UserUiIntent)，ViewModel 里 when 分发
 *   - 务实派：借鉴 Now in Android，View 直接调 loadUser() / onLikeClicked()，省掉 Intent 类
 *
 * 而「输出端」保留单一 StateFlow<UiState>，一次性副作用采用工程常见的 Channel<UiEffect> 折中
 * （Google 官方指南则更主张把一次性事件也归入 UiState 并回调清除）。
 */
class PragmaticViewModel(
    private val repository: UserRepository = UserRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserUiState())
    val uiState: StateFlow<UserUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<UserUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<UserUiEffect> = _uiEffect.receiveAsFlow()

    private val _flowLog = MutableStateFlow<List<String>>(emptyList())
    val flowLog: StateFlow<List<String>> = _flowLog.asStateFlow()

    init {
        viewModelScope.launch {
            uiState.collect { trace("[State] ${it.compact()}") }
        }
    }

    // ← 注意：这里没有 dispatch，没有 Intent 密封类。语义方法直调。
    fun loadUser(userId: String) {
        trace("[Call] loadUser($userId)")
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isError = false) }
            repository.fetchUserSuspend(userId)
                .onSuccess { user ->
                    _uiState.update {
                        it.copy(isLoading = false, currentUser = user, isError = false, loadedAt = stamp())
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isLoading = false, isError = true, currentUser = null)
                    }
                    val message = error.message ?: "请求失败"
                    _uiEffect.send(UserUiEffect.ShowToast(message))
                    trace("[Effect] ShowToast(\"$message\")")
                }
        }
    }

    fun onLikeClicked() {
        trace("[Call] onLikeClicked()")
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
