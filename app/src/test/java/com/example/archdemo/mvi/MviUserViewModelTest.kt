package com.example.archdemo.mvi

import com.example.archdemo.common.FakeUserRepository
import com.example.archdemo.common.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * MVI 测试为什么"最纯粹"：输入一串 Intent，断言输出的 State 序列。
 * 没有 View、没有 Android、没有回调顺序 —— 就是一个纯函数的状态机。
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MviUserViewModelTest {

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
    fun `Intent 序列 → State 序列`() = runTest(dispatcher) {
        val vm = MviUserViewModel(
            FakeUserRepository(Result.success(User("1001", "架构师小明", 99)))
        )
        val states = mutableListOf<UserUiState>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect { states += it }
        }

        vm.dispatch(UserUiIntent.LoadUser("1001"))
        advanceUntilIdle()

        // 加载中 -> 加载完成，状态是一条连续的轨迹
        assertTrue(states.any { it.isLoading })
        assertEquals("架构师小明", states.last().currentUser?.name)
        assertEquals(false, states.last().isLoading)

        vm.dispatch(UserUiIntent.ClickLike)
        advanceUntilIdle()

        assertEquals(100, states.last().currentUser!!.level)
        job.cancel()
    }

    @Test
    fun `加载失败：状态进入错误态，并发出一次性 ShowToast`() = runTest(dispatcher) {
        val vm = MviUserViewModel(
            FakeUserRepository(Result.failure(IllegalArgumentException("未找到该用户")))
        )
        val effects = mutableListOf<UserUiEffect>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiEffect.collect { effects += it }
        }

        vm.dispatch(UserUiIntent.LoadUser("9999"))
        advanceUntilIdle()

        assertEquals(true, vm.uiState.value.isError)
        assertEquals(false, vm.uiState.value.isLoading)
        assertEquals(1, effects.size)
        assertTrue(effects.first() is UserUiEffect.ShowToast)

        job.cancel()
    }

    @Test
    fun `未加载就点赞：状态不变，只发一次提示`() = runTest(dispatcher) {
        val vm = MviUserViewModel(
            FakeUserRepository(Result.success(User("1001", "架构师小明", 99)))
        )
        val effects = mutableListOf<UserUiEffect>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiEffect.collect { effects += it }
        }
        val before = vm.uiState.value

        vm.dispatch(UserUiIntent.ClickLike)
        advanceUntilIdle()

        assertEquals(before, vm.uiState.value)
        assertEquals(1, effects.size)
        job.cancel()
    }
}
