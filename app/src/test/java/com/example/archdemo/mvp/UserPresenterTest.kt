package com.example.archdemo.mvp

import com.example.archdemo.common.FakeUserRepository
import com.example.archdemo.common.User
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * MVP 的可测试性来源：Presenter 只依赖 UserContract.View 接口。
 * 用一个"记录调用的假 View"替换真 Activity，就能在纯 JVM 上验证命令序列。
 */
class UserPresenterTest {

    private class RecordingView : UserContract.View {
        val calls = mutableListOf<String>()
        var renderedText: String? = null

        override fun showLoading() {
            calls += "showLoading"
        }

        override fun hideLoading() {
            calls += "hideLoading"
        }

        override fun renderUserInfo(text: String) {
            calls += "renderUserInfo"
            renderedText = text
        }

        override fun showErrorState() {
            calls += "showErrorState"
        }

        override fun clearErrorState() {
            calls += "clearErrorState"
        }

        override fun showToast(message: String) {
            calls += "showToast"
        }

        override fun log(tag: String, message: String) {
            calls += "log"
        }
    }

    @Test
    fun `加载成功：Presenter 按正确顺序命令 View`() {
        val view = RecordingView()
        val presenter = UserPresenter(
            view = view,
            repository = FakeUserRepository(Result.success(User("1001", "架构师小明", 99)))
        )

        presenter.loadUser("1001")

        assertEquals(
            listOf("clearErrorState", "showLoading", "hideLoading", "renderUserInfo"),
            view.calls.filter { it != "log" }
        )
        assertTrue(view.renderedText!!.startsWith("姓名：架构师小明 | 等级：Lv.99"))
    }

    @Test
    fun `加载失败：必须同时 hideLoading 和 showErrorState`() {
        val view = RecordingView()
        val presenter = UserPresenter(
            view = view,
            repository = FakeUserRepository(Result.failure(IllegalArgumentException("boom")))
        )

        presenter.loadUser("9999")

        assertEquals(
            listOf("clearErrorState", "showLoading", "hideLoading", "showErrorState", "showToast"),
            view.calls.filter { it != "log" }
        )
    }

    @Test
    fun `destroy 后 Presenter 不再命令 View，避免内存泄漏`() {
        val view = RecordingView()
        val presenter = UserPresenter(
            view = view,
            repository = FakeUserRepository(Result.success(User("1001", "架构师小明", 99)))
        )

        presenter.onDetach()
        presenter.loadUser("1001")

        assertTrue(view.calls.isEmpty())
    }
}
