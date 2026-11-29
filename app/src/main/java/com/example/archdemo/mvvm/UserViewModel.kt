package com.example.archdemo.mvvm

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.archdemo.common.Event
import com.example.archdemo.common.User
import com.example.archdemo.common.UserRepository
import com.example.archdemo.common.stamp
import kotlinx.coroutines.launch

/**
 * ③ MVVM：ViewModel 不知道 View 的存在，只负责改自己的数据。
 *
 * 【请重点观察这里的状态写法】
 * 一个字段一个 MutableLiveData，互不相干。这就是文章说的「散装状态」：
 *   - 谁能保证 isLoading 和 isError 不会同时为 true？
 *   - 谁能保证成功时一定记得把 isError 改回 false？
 * 没人能保证，全靠程序员人脑记。
 *
 * 下面两个开关就是为了让你亲手制造这种 Bug。
 */
class UserViewModel(
    private val repository: UserRepository = UserRepository()
) : ViewModel() {

    private var currentUser: User? = null
    private var loadedAt: String? = null

    // ===== 散装状态：四份独立的 LiveData =====
    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _userInfoText = MutableLiveData("请点击按钮加载")
    val userInfoText: LiveData<String> = _userInfoText

    private val _isError = MutableLiveData(false)
    val isError: LiveData<Boolean> = _isError

    // ===== 故障演示开关 =====
    /** 打开后，成功分支故意不重置 isError → 制造「数据出来了，错误图还挂着」的幽灵状态 */
    var simulateGhostState = false

    /** true：用原生 LiveData（粘性，转屏重放）；false：用 Event 包装（社区补丁） */
    var stickyToast = true

    private val _stickyToast = MutableLiveData<String?>()
    val stickyToastMessage: LiveData<String?> = _stickyToast

    private val _onceToast = MutableLiveData<Event<String>?>()
    val onceToastEvent: LiveData<Event<String>?> = _onceToast

    fun loadUser(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _userInfoText.value = "正在拼命加载中..."
            // 注意：这里刻意不动 _isError。
            // 只有在成功分支里重置它 —— 一旦漏写，就是幽灵状态。
            val result = repository.fetchUserSuspend(userId)
            _isLoading.value = false

            result.onSuccess { user ->
                currentUser = user
                loadedAt = stamp()
                _userInfoText.value = format(user)
                if (!simulateGhostState) {
                    _isError.value = false
                }
            }.onFailure { e ->
                _isError.value = true
                _userInfoText.value = "加载失败"
                emitToast(e.message ?: "未知错误")
            }
        }
    }

    fun onLikeClicked() {
        val user = currentUser
        if (user == null) {
            emitToast("请先加载用户数据")
            return
        }
        val updated = user.copy(level = user.level + 1)
        currentUser = updated
        _userInfoText.value = format(updated)
    }

    private fun format(user: User): String =
        "姓名：${user.name} | 等级：Lv.${user.level}（加载于 ${loadedAt ?: "-"}）"

    private fun emitToast(message: String) {
        if (stickyToast) {
            _stickyToast.value = message
        } else {
            _onceToast.value = Event(message)
        }
    }
}
