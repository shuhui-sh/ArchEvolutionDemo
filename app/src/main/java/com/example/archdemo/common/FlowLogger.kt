package com.example.archdemo.common

import android.widget.TextView

/**
 * XML 页面用的极简「状态流日志面板」。
 * 把架构的每一步数据流直接打在屏幕上，比翻 Logcat 更直观。
 */
class FlowLogger(private val textView: TextView) {

    fun log(tag: String, message: String) {
        textView.append("${stamp()}  $tag  $message\n")
    }

    fun clear() {
        textView.text = ""
    }
}
