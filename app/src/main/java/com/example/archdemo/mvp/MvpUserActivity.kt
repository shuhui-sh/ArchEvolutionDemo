package com.example.archdemo.mvp

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.archdemo.common.FlowLogger
import com.example.archdemo.common.UserRepository
import com.example.archdemo.databinding.ActivityUserBinding

/**
 * ② MVP：Activity 降级为「提线木偶」。
 *
 * 这个类里没有任何业务判断 —— 全是 findViewById、visibility、text、Toast。
 * 但代价是：每个 UI 动作都要在 [UserContract.View] 里开一个接口方法。
 */
class MvpUserActivity : AppCompatActivity(), UserContract.View {

    private lateinit var presenter: UserContract.Presenter
    private lateinit var binding: ActivityUserBinding
    private lateinit var logger: FlowLogger

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserBinding.inflate(layoutInflater)
        setContentView(binding.root)
        logger = FlowLogger(binding.tvFlowLog)

        binding.tvScreenTitle.text = "② MVP —— Activity 只做提线木偶"
        binding.tvHint.text = "转屏后 Presenter 会重建，currentUser 同样丢失"
        binding.debugPanel.visibility = View.GONE
        binding.tvError.visibility = View.GONE
        binding.tvUserInfo.text = "请点击按钮加载"

        // 注入自己作为 View 实现
        presenter = UserPresenter(view = this)

        // Activity 只转发事件，不做任何判断
        binding.btnLoad.setOnClickListener { presenter.loadUser(UserRepository.SUCCESS_ID) }
        binding.btnLoadFail.setOnClickListener { presenter.loadUser(UserRepository.FAIL_ID) }
        binding.btnLike.setOnClickListener { presenter.onLikeClicked() }

        log("[View]", "onCreate 重新执行：新建了一个 Presenter，上一份数据已丢失")
    }

    // ================== 以下全是无脑的 UI 渲染 ==================

    override fun showLoading() = runOnUiThread {
        binding.progressBar.visibility = View.VISIBLE
        setButtonsEnabled(false)
    }

    override fun hideLoading() = runOnUiThread {
        binding.progressBar.visibility = View.GONE
        setButtonsEnabled(true)
    }

    override fun renderUserInfo(text: String) = runOnUiThread {
        binding.tvUserInfo.text = text
    }

    override fun showErrorState() = runOnUiThread {
        binding.tvUserInfo.text = "加载失败"
        binding.tvError.visibility = View.VISIBLE
    }

    override fun clearErrorState() = runOnUiThread {
        binding.tvError.visibility = View.GONE
    }

    override fun showToast(message: String) = runOnUiThread {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun log(tag: String, message: String) = runOnUiThread {
        logger.log(tag, message)
    }

    private fun setButtonsEnabled(enabled: Boolean) {
        binding.btnLoad.isEnabled = enabled
        binding.btnLoadFail.isEnabled = enabled
        binding.btnLike.isEnabled = enabled
    }

    override fun onDestroy() {
        super.onDestroy()
        // 必须在这里切断引用，否则 Presenter 会一直攥着已销毁的 Activity
        presenter.onDetach()
    }
}
