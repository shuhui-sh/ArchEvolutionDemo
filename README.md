# ArchEvolutionDemo —— 四种架构的配套可运行工程

这是文章《Android 架构演进全解：从 MVC、MVP、MVVM 到 MVI》的配套工程。

**同一个业务**（加载用户 + 点赞升级），**六种实现**。界面长得几乎一样，差异只在背后的架构。挨个点开对比，比读十遍文档管用。

## 运行效果（模拟器实测截图）

| 六种架构入口 | MVC 转屏 → 数据丢失 |
|---|---|
| ![menu](docs/screenshots/00-menu.png) | ![mvc-rotated](docs/screenshots/03-mvc-rotated-lost.png) |

| MVI 转屏 → 数据保留 | MVVM 幽灵状态：数据 + 错误条并存 |
|---|---|
| ![mvi-rotated](docs/screenshots/05-mvi-rotated-kept.png) | ![ghost](docs/screenshots/07-mvvm-ghost-state.png) |

| MVI 点赞 +1 → Lv.100 | MVVM 转屏 → 粘性 Toast 重放 |
|---|---|
| ![liked](docs/screenshots/11-mvi-liked.png) | ![sticky](docs/screenshots/13-mvvm-sticky-replay.png) |

### 验证清单

| 项 | 结果 |
|---|---|
| `assembleDebug` | ✅ 通过 |
| 单元测试 | ✅ 9/9 通过 |
| 六屏启动与渲染 | ✅ |
| MVC / MVP 转屏 | ✅ 数据丢失 |
| MVVM / MVI 转屏 | ✅ 数据保留 |
| MVI 点赞 +1 | ✅ Lv.99 → Lv.100，日志可见 `ClickLike` → 新 State |
| MVVM 幽灵状态 | ✅ 数据与错误条并存 |
| MVVM 粘性 Toast | ✅ 首次 Toast 消失后转屏，凭空重放一次 |

> 说明：以上均在 Android 模拟器（AVD `Medium_Phone_API_37.0`）上验证，未在真机测试。MVI(XML) 与务实派两屏只验证了渲染，未逐按钮点测。

---

## 一、怎么跑起来

### 用 Android Studio（推荐）

1. `File → Open`，选中本目录 `ArchEvolutionDemo`
2. 等 Gradle Sync 完成
3. 选一个模拟器或真机，点 Run

> 如果 Sync 报 SDK 路径错误，检查 `local.properties` 里的 `sdk.dir`。
> 换机器时把它改成自己的 Android SDK 路径，或删掉该文件让 Gradle 用 `ANDROID_HOME`。

### 用命令行

```bash
cd ArchEvolutionDemo
./gradlew installDebug          # 编译并安装到已连接的设备
./gradlew assembleDebug         # 只编译，APK 在 app/build/outputs/apk/debug/
./gradlew test                  # 跑 JVM 单元测试
```

### 环境

| 项 | 版本 |
|---|---|
| Gradle | 8.7（wrapper 已内置） |
| AGP | 8.5.2 |
| Kotlin | 2.0.0 |
| compileSdk / targetSdk | 34 |
| minSdk | 24 |
| JDK | 17+ |

没有用 Hilt、kapt、ksp —— 手工注入 `UserRepository`，少一个变慢和出错的来源。

---

## 二、六屏导览

| 屏 | UI | 一句话 |
|---|---|---|
| ① MVC | XML | Activity 既当 View 又当 Controller，业务、线程、文案、控件全在一个类 |
| ② MVP | XML | 引入 Contract 契约 + Presenter；Activity 只剩无脑渲染，但接口越加越多 |
| ③ MVVM | XML | 四个散装 LiveData；数据驱动很爽，但状态互不约束，还能触发幽灵状态和粘性事件 |
| ④ MVI (Compose) | Compose | 唯一 `StateFlow<UiState>` + 唯一 `dispatch(Intent)` + Channel 旁路副作用 |
| ⑤ MVI (XML) | XML | 同一个状态机，用 `map + distinctUntilChanged` 做状态切片，证明 MVI 不依赖 Compose |
| ⑥ 务实派 | Compose | 输出端收敛为单一 `StateFlow`（配 `Channel` 处理副作用），输入端省掉 Intent 直接调方法 |

---

## 三、三个"看得见"的教具

### 1. 状态流日志条

每一屏底部都有一条绿色日志。操作时盯着它看：

```
14:23:05  [View]  onClick → viewModel.loadUser(1001)
14:23:05  [State] UserUiState(loading=false, user=-, lv=-, error=false)
14:23:05  [State] UserUiState(loading=true, user=-, lv=-, error=false)
14:23:06  [State] UserUiState(loading=false, user=架构师小明, lv=99, error=false)
```

**对比着看**：MVVM 屏的日志是四路 `[Observe]` 各说各的；MVI 屏的日志是一条连续的 `State` 轨迹。这就是"状态分裂"和"单一可信源"的直观差别。

### 2. 转屏实验

加载成功后，文案里带一个时间戳：`（加载于 14:23:07）`。然后旋转屏幕：

| 架构 | 转屏后 |
|---|---|
| MVC | 时间戳消失，回到"请点击按钮加载"（数据活在 Activity 字段里） |
| MVP | 同样消失（Presenter 随 Activity 重建） |
| MVVM | **时间戳还在**（ViewModel 存活） |
| MVI | **时间戳还在**（ViewModel + StateFlow） |

模拟器里可以按 `Ctrl+←/→`，或者命令行：

```bash
adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 1   # 横屏
adb shell settings put system user_rotation 0   # 竖屏
```

### 3. 故障演示开关（MVVM 屏）

**① 幽灵状态**
1. 打开"模拟幽灵状态"开关
2. 点「加载失败用例」→ 出现红色错误条
3. 点「加载用户」→ 数据加载成功

结果：**数据出来了，红色错误条还挂在那儿**。因为成功分支被改成了"忘记重置 `_isError`"。
把开关关掉再试一次，错误条就正常消失了。

> 对应的单元测试：`UserViewModelTest.幽灵状态：先失败再成功，isError 仍然残留`

**② 粘性 Toast**
1. 保持"粘性 Toast"开关打开
2. 点「加载失败用例」→ 弹一次 Toast
3. 旋转屏幕

结果：**Toast 又弹了一次**。因为 LiveData 会把最后一个值推给新观察者。
把开关关掉（改用 `Event` 包装）再试，转屏就不会重放了。

再去 MVI 屏做同样的操作：不管你转多少次，Toast 都不会重放 —— 因为 `UiEffect` 走的是 `Channel`，取走一次就没了。

---

## 四、文件 ↔ 文章小节对照

| 文章小节 | 工程文件 |
|---|---|
| 二、统一业务场景（Model 层） | `common/User.kt`<br>`common/UserRepository.kt` |
| 3.2 MVC 代码实战 | `mvc/MvcUserActivity.kt` |
| 4.1–4.2 MVP 契约与 Presenter | `mvp/UserContract.kt`<br>`mvp/UserPresenter.kt`<br>`mvp/MvpUserActivity.kt` |
| 5.2 MVVM 代码实战 | `mvvm/UserViewModel.kt`<br>`mvvm/MvvmUserActivity.kt` |
| 6.2 第一步 MVI 三件套 | `mvi/UserUiState.kt`<br>`mvi/UserUiIntent.kt`<br>`mvi/UserUiEffect.kt` |
| 6.2 第二步 MVI ViewModel | `mvi/MviUserViewModel.kt` |
| 6.2 视角 A：Compose | `mvi/MviUserScreen.kt`<br>`mvi/MviComposeActivity.kt` |
| 6.2 视角 B：XML + 状态切片 | `mvi/MviXmlActivity.kt` |
| 第 8 章"务实派" | `pragmatic/PragmaticViewModel.kt`<br>`pragmatic/PragmaticScreen.kt` |
| 7.2 测试难度对比 | `src/test/.../mvp/UserPresenterTest.kt`<br>`src/test/.../mvvm/UserViewModelTest.kt`<br>`src/test/.../mvi/MviUserViewModelTest.kt`<br>`src/test/.../mvc/MvcTestabilityNotes.kt` |

---

## 五、单元测试

```bash
./gradlew test
```

| 架构 | 测试方式 | 文件 |
|---|---|---|
| MVC | 写不了（只有注释解释为什么） | `MvcTestabilityNotes.kt` |
| MVP | 假 View 记录调用序列，断言命令顺序 | `UserPresenterTest.kt` |
| MVVM | 逐个断言散装 LiveData，包含幽灵状态回归用例 | `UserViewModelTest.kt` |
| MVI | 输入 Intent 序列 → 断言 State 序列 | `MviUserViewModelTest.kt` |

九条用例全部是纯 JVM，毫秒级。

---

## 六、相对文章代码的适配说明

文章里的代码是讲解用的片段，落成工程时做了几处必要调整，都在这里说明：

1. **`UserRepository` 改为 `open class`，并新增 `FakeUserRepository`**
   文章的 `UserRepository` 是 `final` 的，无法替换。单元测试必须能注入假数据，所以方法加 `open`。生产用法 `UserRepository()` 完全不变。

2. **MVP 的 `Contract.View` 多了 `clearErrorState()` 和 `log()`**
   这不是改进，是**故意展示接口膨胀**：连"打一行调试日志"都要占一个接口方法。

3. **MVVM 的 Toast 增加了 `Event` 包装分支**
   文章只提到 `SingleLiveEvent` 补丁。工程把它做成开关，让你能亲手对比"粘性 vs 一次性"。

4. **依赖补充**
   文章 XML 示例用到的 `isVisible`（`androidx.core`）和 `repeatOnLifecycle`（`androidx.lifecycle:lifecycle-runtime-ktx`）都已加入 `app/build.gradle.kts`。

5. **Compose 入口改为显式传 ViewModel**
   文章用 `viewModel()` 默认参数。工程里由 Activity 显式传入，方便同一个 ViewModel 在 Compose 和 XML 两个 View 上复用。

---

## 七、建议的阅读顺序

1. 先跑起来，把六屏都点一遍，看日志条
2. 做一遍三个实验（转屏、幽灵状态、粘性 Toast）
3. 打开文章对照代码读：
   - 先读 `mvc/` → 感受"上帝类"
   - 再读 `mvp/` → 理解契约的价值和成本
   - 再读 `mvvm/` → 体会数据驱动，以及散装状态的隐患
   - 最后读 `mvi/` 三件套 → 重点看 `dispatch` 和 `update` 的关系
4. 跑 `./gradlew test`，对比四种架构的测试写法
5. 自己动手：在 MVI 屏加一个「重置」按钮（提示：新增一个 `Intent`）
