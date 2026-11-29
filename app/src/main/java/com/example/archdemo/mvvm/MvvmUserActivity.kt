package com.example.archdemo.mvvm

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.archdemo.common.FlowLogger
import com.example.archdemo.common.UserRepository
import com.example.archdemo.databinding.ActivityUserBinding

/**
 * ③ MVVM：View 只做两件事 —— 转发事件 + 订阅数据。
 *
 * 和 MVP 最大的区别：这里没有任何 UserContract 接口，
 * ViewModel 也不知道 Activity 的存在，只是数据一变，观察者自动被回调。
 */
class MvvmUserActivity : AppCompatActivity() {

    // Jetpack 托管：转屏时 ViewModel 不重建，数据自动保留
    private val viewModel: UserViewModel by viewModels()

    private lateinit var binding: ActivityUserBinding
    private lateinit var logger: FlowLogger

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserBinding.inflate(layoutInflater)
        setContentView(binding.root)
        logger = FlowLogger(binding.tvFlowLog)

        binding.tvScreenTitle.text = "③ MVVM —— 数据驱动 + 散装 LiveData"
        binding.tvHint.text = "转屏：数据还在 ✓；失败后转屏，Toast 会再弹一次"
        binding.debugPanel.visibility = View.VISIBLE

        // ===== 1. 绑定输入：View 调 ViewModel 的方法 =====
        binding.btnLoad.setOnClickListener {
            logger.log("[View]", "onClick → viewModel.loadUser(1001)")
            viewModel.loadUser(UserRepository.SUCCESS_ID)
        }
        binding.btnLoadFail.setOnClickListener {
            logger.log("[View]", "onClick → viewModel.loadUser(9999)")
            viewModel.loadUser(UserRepository.FAIL_ID)
        }
        binding.btnLike.setOnClickListener {
            logger.log("[View]", "onClick → viewModel.onLikeClicked()")
            viewModel.onLikeClicked()
        }

        binding.swGhost.isChecked = viewModel.simulateGhostState
        binding.swGhost.setOnCheckedChangeListener { _, checked ->
            viewModel.simulateGhostState = checked
            logger.log("[View]", "幽灵状态开关 = $checked")
        }
        binding.swSticky.isChecked = viewModel.stickyToast
        binding.swSticky.setOnCheckedChangeListener { _, checked ->
            viewModel.stickyToast = checked
            logger.log("[View]", "粘性 Toast 开关 = $checked")
        }

        // ===== 2. 订阅输出：数据是什么，UI 就自动变成什么 =====
        viewModel.isLoading.observe(this) { loading ->
            binding.progressBar.isVisible = loading
            setButtonsEnabled(!loading)
            logger.log("[Observe]", "isLoading = $loading")
        }
        viewModel.userInfoText.observe(this) { text ->
            binding.tvUserInfo.text = text
            logger.log("[Observe]", "userInfoText = $text")
        }
        viewModel.isError.observe(this) { error ->
            binding.tvError.isVisible = error
            logger.log("[Observe]", "isError = $error")
        }
        viewModel.stickyToastMessage.observe(this) { message ->
            if (!message.isNullOrEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                logger.log("[Observe]", "stickyToast = $message（粘性：新观察者会收到最后一条）")
            }
        }
        viewModel.onceToastEvent.observe(this) { event ->
            event?.getContentIfNotHandled()?.let { message ->
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                logger.log("[Observe]", "onceToast = $message（Event 包装：只消费一次）")
            }
        }

        logger.log("[Note]", "onCreate 重新执行，但 ViewModel 没重建 → 数据还在")
    }

    private fun setButtonsEnabled(enabled: Boolean) {
        binding.btnLoad.isEnabled = enabled
        binding.btnLoadFail.isEnabled = enabled
        binding.btnLike.isEnabled = enabled
    }
}
