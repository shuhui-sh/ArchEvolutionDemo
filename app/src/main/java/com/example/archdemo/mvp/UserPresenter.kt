package com.example.archdemo.mvp

import com.example.archdemo.common.User
import com.example.archdemo.common.UserRepository
import com.example.archdemo.common.stamp

/**
 * 纯 Kotlin 类：不 import 任何 android.*，所以能在纯 JVM 上毫秒级做单元测试。
 *
 * 但请注意每个分支都在手动「命令」View：
 *   showLoading() → hideLoading() → renderUserInfo()
 * 少写一句 hideLoading()，界面就永远卡在转圈。
 */
class UserPresenter(
    private var view: UserContract.View?,
    private val repository: UserRepository = UserRepository()
) : UserContract.Presenter {

    private var currentUser: User? = null
    private var loadedAt: String? = null

    override fun loadUser(userId: String) {
        // 命令式：先手动把上次的错误态清掉（忘了写 = 幽灵状态不消失）
        view?.clearErrorState()
        view?.showLoading()
        view?.log("[Presenter]", "repository.fetchUserCallback($userId)")

        repository.fetchUserCallback(
            userId = userId,
            onSuccess = { user ->
                currentUser = user
                loadedAt = stamp()

                // 成功分支：三条命令，一条都不能少
                view?.hideLoading()
                view?.renderUserInfo(format(user))
                view?.log("[Presenter]", "fetch 成功 → 命令 View 渲染")
            },
            onError = { message ->
                // 失败分支：同样三条命令，必须和成功分支对齐
                view?.hideLoading()
                view?.showErrorState()
                view?.showToast(message)
                view?.log("[Presenter]", "fetch 失败 → 命令 View 显示错误")
            }
        )
    }

    override fun onLikeClicked() {
        val user = currentUser
        if (user == null) {
            view?.showToast("请先加载用户数据")
            return
        }
        val updated = user.copy(level = user.level + 1)
        currentUser = updated
        view?.renderUserInfo(format(updated))
        view?.log("[Presenter]", "等级 +1（业务在 Presenter 里，Activity 不知道）")
    }

    private fun format(user: User): String =
        "姓名：${user.name} | 等级：Lv.${user.level}（加载于 ${loadedAt ?: "-"}）"

    override fun onDetach() {
        view = null
    }
}
