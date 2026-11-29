package com.example.archdemo.common

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val TIME_FORMAT = ThreadLocal.withInitial { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

/**
 * 页面展示用的时间戳。
 *
 * 它的唯一用途是转屏实验：加载完成后显示「加载于 14:23:07」，
 * 旋转屏幕后如果这行字还在，说明数据没丢（ViewModel / StateFlow 存活）；
 * 如果变回「请点击按钮加载」，说明数据死在了 Activity / Presenter 里。
 */
fun stamp(): String = TIME_FORMAT.get()!!.format(Date())
