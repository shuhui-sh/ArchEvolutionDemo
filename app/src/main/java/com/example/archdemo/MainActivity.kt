package com.example.archdemo

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.archdemo.databinding.ActivityMainBinding
import com.example.archdemo.mvi.MviComposeActivity
import com.example.archdemo.mvi.MviXmlActivity
import com.example.archdemo.mvc.MvcUserActivity
import com.example.archdemo.mvp.MvpUserActivity
import com.example.archdemo.mvvm.MvvmUserActivity
import com.example.archdemo.pragmatic.PragmaticActivity

/**
 * 六种实现的入口。挨个点开，对比同一业务下代码的流向。
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnMvc.setOnClickListener { open(MvcUserActivity::class.java) }
        binding.btnMvp.setOnClickListener { open(MvpUserActivity::class.java) }
        binding.btnMvvm.setOnClickListener { open(MvvmUserActivity::class.java) }
        binding.btnMviCompose.setOnClickListener { open(MviComposeActivity::class.java) }
        binding.btnMviXml.setOnClickListener { open(MviXmlActivity::class.java) }
        binding.btnPragmatic.setOnClickListener { open(PragmaticActivity::class.java) }
    }

    private fun open(target: Class<*>) {
        startActivity(Intent(this, target))
    }
}
