package com.example.archdemo.mvc

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.archdemo.common.FlowLogger
import com.example.archdemo.common.User
import com.example.archdemo.common.UserRepository
import com.example.archdemo.common.stamp
import com.example.archdemo.databinding.ActivityUserBinding

/**
 * ① MVC：Activity 既当 View（改控件）又当 Controller（做业务、调数据）。
 *
 * 看这个类的时候注意三件事同时发生在一个文件里：
 *   1. 业务计算（等级 +1）
 *   2. 文案拼装（"姓名：… | 等级：…"）
 *   3. 控件操作（visibility / text / Toast）
 * 这就是「上帝类」的起点。
 */
class MvcUserActivity : AppCompatActivity() {

    // Activity 直接持有 Model
    private val repository = UserRepository()

    // 业务状态直接躺在 Activity 字段里 —— 转屏即丢
    private var currentUser: User? = null
    private var loadedAt: String? = null

    private lateinit var binding: ActivityUserBinding
    private lateinit var logger: FlowLogger

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserBinding.inflate(layoutInflater)
        setContentView(binding.root)
        logger = FlowLogger(binding.tvFlowLog)

        binding.tvScreenTitle.text = "① MVC —— Activity 既当 View 又当 Controller"
        binding.tvHint.text = "转屏后 currentUser 会丢：数据活在 Activity 字段里"
        binding.debugPanel.visibility = View.GONE
        binding.tvError.visibility = View.GONE
        binding.tvUserInfo.text = "请点击按钮加载"

        // 每次 onCreate 都执行：转屏时你可以从这行日志看到状态被清零了
        logger.log("[Note]", "onCreate 重新执行，currentUser = $currentUser")

        binding.btnLoad.setOnClickListener {
            logger.log("[View]", "用户点击『加载用户』")
            loadUserData(UserRepository.SUCCESS_ID)
        }
        binding.btnLoadFail.setOnClickListener {
            logger.log("[View]", "用户点击『加载失败用例』")
            loadUserData(UserRepository.FAIL_ID)
        }
        binding.btnLike.setOnClickListener { onLikeClicked() }
    }

    private fun loadUserData(userId: String) {
        // ===== View 职责：改界面 =====
        binding.progressBar.visibility = View.VISIBLE
        setButtonsEnabled(false)
        binding.tvError.visibility = View.GONE

        // ===== Controller 职责：调数据层 =====
        logger.log("[Controller]", "repository.fetchUserCallback($userId)")
        repository.fetchUserCallback(
            userId = userId,
            onSuccess = { user ->
                runOnUiThread {
                    // 线程切换、销毁判断，全得自己写
                    if (isDestroyed || isFinishing) return@runOnUiThread
                    currentUser = user
                    loadedAt = stamp()

                    // ===== 又回到 View 职责 =====
                    binding.progressBar.visibility = View.GONE
                    setButtonsEnabled(true)
                    binding.tvUserInfo.text = format(user)
                    logger.log("[View]", "tvUserInfo.text = 拼装好的文案")
                }
            },
            onError = { message ->
                runOnUiThread {
                    if (isDestroyed || isFinishing) return@runOnUiThread
                    binding.progressBar.visibility = View.GONE
                    setButtonsEnabled(true)
                    binding.tvUserInfo.text = "加载失败"
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                    logger.log("[View]", "Toast + 错误文案，也全在 Activity 里")
                }
            }
        )
    }

    private fun onLikeClicked() {
        val user = currentUser
        if (user == null) {
            Toast.makeText(this, "请先加载用户数据", Toast.LENGTH_SHORT).show()
            logger.log("[View]", "未加载就点赞 → 直接 Toast")
            return
        }
        // 业务计算（+1）和 UI 刷新（改 TextView）粘在一起
        val updated = user.copy(level = user.level + 1)
        currentUser = updated
        binding.tvUserInfo.text = format(updated)
        logger.log("[Activity]", "等级 +1 并直接改 TextView（业务与 UI 混杂）")
    }

    private fun format(user: User): String =
        "姓名：${user.name} | 等级：Lv.${user.level}（加载于 ${loadedAt ?: "-"}）"

    private fun setButtonsEnabled(enabled: Boolean) {
        binding.btnLoad.isEnabled = enabled
        binding.btnLoadFail.isEnabled = enabled
        binding.btnLike.isEnabled = enabled
    }
}
