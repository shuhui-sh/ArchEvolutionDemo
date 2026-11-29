package com.example.archdemo.mvvm

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.archdemo.common.FakeUserRepository
import com.example.archdemo.common.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * MVVM 的测试：逐个断言散装 LiveData 的值。
 * 注意第 3 个用例 —— 它能测出"幽灵状态"，但只能靠你事先想到要断言哪个字段。
 */
@OptIn(ExperimentalCoroutinesApi::class)
class UserViewModelTest {

    @get:Rule
    val instantExecutor = InstantTaskExecutorRule()

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `加载成功后 isLoading=false 且文案包含姓名`() = runTest(dispatcher) {
        val vm = UserViewModel(FakeUserRepository(Result.success(User("1001", "架构师小明", 99))))

        vm.loadUser("1001")
        advanceUntilIdle()

        assertEquals(false, vm.isLoading.value)
        assertEquals(false, vm.isError.value)
        assertTrue(vm.userInfoText.value!!.contains("架构师小明"))
    }

    @Test
    fun `加载失败后 isError=true 且提示加载失败`() = runTest(dispatcher) {
        val vm = UserViewModel(FakeUserRepository(Result.failure(IllegalArgumentException("boom"))))

        vm.loadUser("9999")
        advanceUntilIdle()

        assertEquals(false, vm.isLoading.value)
        assertEquals(true, vm.isError.value)
        assertEquals("加载失败", vm.userInfoText.value)
    }

    @Test
    fun `幽灵状态：先失败再成功，isError 仍然残留`() = runTest(dispatcher) {
        val repo = FakeUserRepository(Result.failure(IllegalArgumentException("boom")))
        val vm = UserViewModel(repo)
        vm.simulateGhostState = true

        vm.loadUser("9999")
        advanceUntilIdle()
        assertEquals(true, vm.isError.value)

        repo.result = Result.success(User("1001", "架构师小明", 99))
        vm.loadUser("1001")
        advanceUntilIdle()

        // 数据已经成功渲染出来了……
        assertTrue(vm.userInfoText.value!!.contains("架构师小明"))
        // ……但错误标记还挂着。界面上就是"列表 + 网络异常"同时出现。
        assertEquals(true, vm.isError.value)
    }
}
