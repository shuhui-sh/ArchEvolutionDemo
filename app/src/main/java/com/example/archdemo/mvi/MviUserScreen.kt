package com.example.archdemo.mvi

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.archdemo.common.FlowLogPanel
import com.example.archdemo.common.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * ④ MVI 的 View：UI = f(State)。
 *
 * 整个函数里没有任何 if-else 业务判断、没有对 ViewModel 内部字段的读写，
 * 只是把 [state] 翻译成像素，把用户点击翻译成 [UserUiIntent]。
 */
@Composable
fun MviUserScreen(viewModel: MviUserViewModel) {
    // 1. 订阅唯一状态流（生命周期感知：页面不可见时自动停止收集）
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val log by viewModel.flowLog.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // 2. 收集一次性副作用：配合 repeatOnLifecycle(STARTED) 保证退后台时在 Channel 排队、回到前台才消费，
    //    配合 Dispatchers.Main.immediate 避免配置变更瞬间丢失已取出的事件，转屏绝不重放
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            withContext(Dispatchers.Main.immediate) {
                viewModel.uiEffect.collect { effect ->
                    when (effect) {
                        is UserUiEffect.ShowToast ->
                            Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    // 3. 纯声明式渲染
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "④ MVI（Compose）—— 单一 UiState + 单向数据流",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "① 点加载 → ② 旋转屏幕 → ③ 看时间戳还在不在",
            fontSize = 12.sp,
            color = Color.Gray
        )

        Spacer(Modifier.height(16.dp))

        if (state.isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
        }

        Text(
            text = state.displayText,
            color = if (state.isError) Color.Red else Color.Unspecified
        )

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                enabled = !state.isLoading,
                // 4. 只发意图，绝不直接调用 loadUser 之类的业务方法
                onClick = { viewModel.dispatch(UserUiIntent.LoadUser(UserRepository.SUCCESS_ID)) }
            ) {
                Text("加载用户")
            }
            Button(
                enabled = !state.isLoading,
                onClick = { viewModel.dispatch(UserUiIntent.LoadUser(UserRepository.FAIL_ID)) }
            ) {
                Text("失败用例")
            }
        }

        Spacer(Modifier.height(8.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isLoading,
            onClick = { viewModel.dispatch(UserUiIntent.ClickLike) }
        ) {
            Text("点赞 +1 级")
        }

        Spacer(Modifier.height(16.dp))

        Text("状态流日志", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Spacer(Modifier.height(4.dp))
        FlowLogPanel(lines = log)
    }
}
