package com.example.archdemo.pragmatic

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
import com.example.archdemo.mvi.UserUiEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * ⑥ 务实派 View：和 MVI 版几乎一样，唯一区别是按钮直接调语义方法，
 * 不再包装 Intent。
 */
@Composable
fun PragmaticScreen(viewModel: PragmaticViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val log by viewModel.flowLog.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "⑥ 务实派 —— StateFlow 收敛 + 语义方法直调",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "输出端和 MVI 一样严格；输入端省掉 Intent，直接调方法",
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
                onClick = { viewModel.loadUser(UserRepository.SUCCESS_ID) }
            ) {
                Text("加载用户")
            }
            Button(
                enabled = !state.isLoading,
                onClick = { viewModel.loadUser(UserRepository.FAIL_ID) }
            ) {
                Text("失败用例")
            }
        }

        Spacer(Modifier.height(8.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isLoading,
            onClick = { viewModel.onLikeClicked() }
        ) {
            Text("点赞 +1 级")
        }

        Spacer(Modifier.height(16.dp))

        Text("状态流日志", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Spacer(Modifier.height(4.dp))
        FlowLogPanel(lines = log)
    }
}
