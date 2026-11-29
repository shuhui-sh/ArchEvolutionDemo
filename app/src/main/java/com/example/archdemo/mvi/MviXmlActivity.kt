package com.example.archdemo.mvi

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.archdemo.common.UserRepository
import com.example.archdemo.databinding.ActivityUserBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * ⑤ MVI 的 XML 版本：证明「不用 Compose 也能 MVI」。
 *
 * 关键技巧：不要整体订阅 UiState 然后无脑刷新所有控件，
 * 而是用 map + distinctUntilChanged 把状态「切片」，
 * 每一片只驱动它该管的那个控件 —— 这就是 XML 下的局部刷新。
 */
class MviXmlActivity : AppCompatActivity() {

    private val viewModel: MviUserViewModel by viewModels()
    private lateinit var binding: ActivityUserBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvScreenTitle.text = "⑤ MVI（XML）—— 同一状态机 + 状态切片"
        binding.tvHint.text = "不用 Compose 也能 MVI：关键在 map + distinctUntilChanged 局部刷新"
        binding.debugPanel.visibility = View.GONE
        binding.tvError.visibility = View.GONE

        // 1. 输入：只发意图
        binding.btnLoad.setOnClickListener {
            viewModel.dispatch(UserUiIntent.LoadUser(UserRepository.SUCCESS_ID))
        }
        binding.btnLoadFail.setOnClickListener {
            viewModel.dispatch(UserUiIntent.LoadUser(UserRepository.FAIL_ID))
        }
        binding.btnLike.setOnClickListener {
            viewModel.dispatch(UserUiIntent.ClickLike)
        }

        // 2. 输出：状态切片
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                // 切片 1：只关心 isLoading
                launch {
                    viewModel.uiState
                        .map { it.isLoading }
                        .distinctUntilChanged()
                        .collect { loading ->
                            binding.progressBar.isVisible = loading
                            binding.btnLoad.isEnabled = !loading
                            binding.btnLoadFail.isEnabled = !loading
                            binding.btnLike.isEnabled = !loading
                        }
                }

                // 切片 2：只关心展示文案
                launch {
                    viewModel.uiState
                        .map { it.displayText }
                        .distinctUntilChanged()
                        .collect { text ->
                            binding.tvUserInfo.text = text
                        }
                }

                // 切片 3：只关心错误态
                launch {
                    viewModel.uiState
                        .map { it.isError }
                        .distinctUntilChanged()
                        .collect { error ->
                            binding.tvError.isVisible = error
                        }
                }

                // 一次性副作用：Channel 保证只消费一次，Main.immediate 避免配置变更瞬间丢事件
                launch {
                    withContext(Dispatchers.Main.immediate) {
                        viewModel.uiEffect.collect { effect ->
                            when (effect) {
                                is UserUiEffect.ShowToast ->
                                    Toast.makeText(this@MviXmlActivity, effect.message, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }

                // 日志面板
                launch {
                    viewModel.flowLog.collect { lines ->
                        binding.tvFlowLog.text = lines.joinToString("\n")
                    }
                }
            }
        }
    }
}
