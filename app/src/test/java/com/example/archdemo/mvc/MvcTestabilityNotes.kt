package com.example.archdemo.mvc

/**
 * 为什么 MVC 没有（也写不出）单元测试文件？—— 这本身就是结论。
 *
 * [MvcUserActivity] 里所有逻辑都写在 AppCompatActivity 的私有方法里：
 *
 *   - 「等级 +1」的计算写在 onLikeClicked() 里，依赖 currentUser 字段
 *   - 文案拼装写在 format() 里，和 TextView 赋值粘在一起
 *   - 成功/失败分支里直接调 Toast、runOnUiThread、isDestroyed
 *
 * 要测「点一下按钮等级有没有 +1」，你必须：
 *   1. 启动一个真实 Activity（Robolectric 或 instrumentation）
 *   2. 找到 Button 并触发点击
 *   3. 异步等 1 秒
 *   4. 读 TextView 的 text 做断言
 *
 * 这不是单元测试，是界面集成测试：慢、脆、依赖环境。
 * 对比一下 mvp / mvvm / mvi 三个目录里的测试 —— 全部是纯 JVM、毫秒级。
 *
 * 这就是 MVC 在架构评估表里"单元测试难度：极难"的实际含义。
 */
internal object MvcTestabilityNotes
