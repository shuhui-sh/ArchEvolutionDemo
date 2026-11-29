package com.example.archdemo.mvp

/**
 * MVP 的标志：先写契约，把 View 能做的 UI 动作和 Presenter 的业务入口全部列清楚。
 *
 * 注意 [View] 里的方法数量 —— 每加一个界面上要发生的事，这里就得多一个方法，
 * 这就是文章里说的「接口爆炸（Contract Hell）」。
 */
interface UserContract {

    interface View {
        fun showLoading()
        fun hideLoading()
        fun renderUserInfo(text: String)
        fun showErrorState()
        fun clearErrorState()
        fun showToast(message: String)

        /** 把日志打到屏幕上。连"调试日志"都要占一个接口方法 —— 这就是契约的成本 */
        fun log(tag: String, message: String)
    }

    interface Presenter {
        fun loadUser(userId: String)
        fun onLikeClicked()

        /** Activity 销毁时解绑引用，避免内存泄漏 */
        fun onDetach()
    }
}
