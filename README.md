<p align="center">
  <img src="android/res/drawable-nodpi/doujie_mark.webp" width="138" alt="戴着红围巾的豆姐">
</p>
<h1 align="center">豆姐 · PhoneDive for Android</h1>
<p align="center"><strong>边说，手机边做。看到一半改了主意，接着说就行。</strong></p>
<p align="center">
  <a href="https://github.com/hl-yang96/open-doubao-phonedive/releases/download/v0.4.14-preview/Doujie-PhoneDive-0.4.14-arm64.apk"><strong>下载 APK · 0.4.14 预览版</strong></a>　·　
  <a href="https://github.com/hl-yang96/open-doubao-phonedive/releases/tag/v0.4.14-preview">更新日志与校验值</a>　·　
  <a href="android/README.zh-CN.md">配置指南</a>　·　
  <a href="README.en.md">English</a>
</p>

想在自己的安卓手机上试试「豆包手机」式的语音操作？豆姐是一款开源 Android 助手，能看懂当前屏幕，替你打开应用、点按、滑动和输入。**前台操作只需一部手机**，无需电脑、ADB 或 Root。模型和语音识别需要联网，使用你自己的 API Key。

## 一句「你好豆姐」之后

「帮我打开猫眼，买个电影票，我想看……」

这次在小米手机上，片名还没说完，猫眼就已经打开了。接下来，看到哪一步，就能说下一句。

| 你接着说 | 豆姐在手机上做什么 |
| --- | --- |
| 「明天下班想看《复仇者联盟5》，看看附近七八点有没有场。」 | 找到影片，切到明天，查看附近影院。 |
| 「点进去看看有几点的。」 | 打开影院排片，沿用刚才的日期和片名。 |
| 「往上滑。」 | 把晚场翻出来，保留一部分上一屏的内容。 |
| 「看看八点二十那场还有座吗？」 | 打开座位图，停在选座前。 |

以上对话根据实测精简。全程只唤醒一次，查到座位后没有下单。不同应用版本、网络和模型会影响操作速度与准确率。

## 第一次用，先试试时钟

1. **安装并连接。** 准备 Android 11 或更高版本的 arm64 手机。安装上方 APK，打开豆姐，按引导在系统无障碍设置中启用 **PhoneDive 手机助手**。
2. **选一个模型。** 在右上角 **偏好与连接 → 模型与语音配置** 中选择模型，填入对应的 API Key，点 **保存配置**。首页底部可以切换模型、测试连接。
3. **先发文字。** 选 **前台执行**，输入「打开时钟，切到秒表，不要启动」。看到秒表页面，就可以试试语音了。
4. **再试语音。** 在同一配置页填写百炼语音 API Key，点头像或 **语音输入**，授权麦克风后直接说「打开日历」。等日历打开，再说「切到下个月」。执行中、等待确认和完成后都能接着说。

| 想用的能力 | 需要配置什么 |
| --- | --- |
| 看屏幕、执行任务 | 官方 DeepSeek Flash、百炼千问 3.8 Flash / 千问 4 35B-A3B、OpenAI GPT-6.1 Terra |
| 语音输入、唤醒词 | 百炼语音。使用千问时，如同一密钥已开通两项服务，只填百炼语音密钥即可 |
| 朗读结果（可选） | 在 **语音与播报** 里选百炼或火山语音。使用复刻音色还需自己的音色 ID |

> **开启麦克风前请留意**　后台待命期间，音频也会持续发给百炼识别，可能产生费用。只用文字时可以不开麦。执行任务时，指令、转写和必要的屏幕内容会发送给所选模型。请在登录、付款、输入验证码等敏感步骤前停止操作，自己接手。

## 待命和后台执行有什么区别？

**后台待命管什么时候听。** 点 **后台待命** 回到桌面，说「你好豆姐」唤醒。任务完成后可以直接交代下一件事。说「再见」或点 **返回待命**，下次再用唤醒词。要完全停止收音，点 **关闭待命** 或使用通知里的 **关闭麦克风**。只想临时说几句，可以从首页点 **语音输入**，说完点 **结束语音**。

**后台执行管在哪块屏幕上操作。** 连接副屏后，在首页选 **后台执行**。你可以切到别的应用，回到豆姐查看进度，点预览放大或缩小。前后台选择对文字和语音都生效。副屏断开时，豆姐不会自动转到主屏继续点击。

<p align="center">
  <img src="docs/images/workspace-clock.png" width="37%" alt="豆姐后台执行，任务下方的小窗口显示时钟">
  &nbsp;&nbsp;
  <img src="docs/images/workspace-stopwatch.png" width="37%" alt="放大副屏预览后，秒表和停止操作按钮同时可见">
</p>
<p align="center"><sub>Android 模拟器界面测试 · 时钟副屏的普通预览与放大预览</sub></p>

副屏是实验功能。可选手机上的 Shizuku，或连接电脑使用 scrcpy。部分应用会拒绝在副屏运行，也可能复用主屏实例。两个屏幕可能共享键盘、通知和账号。[查看副屏配置与限制 →](android/docs/background.zh-CN.md)

## 它是怎么工作的？

豆姐和 [PhoneDive 桌面端](https://github.com/hl-yang96/PhoneDive) 共用同一份 Python 执行引擎。Gradle 通过 Chaquopy 把引擎打进 APK，手机负责采集画面和执行手势，模型服务负责推理。

| 从哪里读代码 | 解决的问题 |
| --- | --- |
| [语音输入](android/python/phonedive_android.py) · [唤醒词](android/python/phonedive_voice.py) | 处理流式转写，把补充要求送进当前会话 |
| [会话与快慢轨](src/phonedive/native_session.py) | 快轨根据最新画面给出下一步，慢轨跟踪完整目标、处理追问并核对结果 |
| [动作执行](src/phonedive/native_android.py) · [目标匹配](src/phonedive/target_match.py) | 核对点击区域，把模型坐标映射到实际屏幕 |
| [安卓执行器](android/src/org/phonedive/android/NativeHost.java) · [副屏预览](android/src/org/phonedive/android/WorkspacePreview.java) | 对接系统截图、手势、文本输入和副屏 |

<details>
<summary><strong>从源码构建 APK、运行测试和同步引擎</strong></summary>

准备 JDK 17 或 21、Android SDK 35 和 Python 3.12，设置 `JAVA_HOME` 和 `ANDROID_HOME`。在仓库根目录运行以下命令。

```sh
python3.12 tools/sync_android.py --verify-local
PHONEDIVE_BUILD_PYTHON=python3.12 python3.12 android/build.py --release
```

产物在 `android/build/PhoneDive.apk`。首次构建生成本地开发签名。请保留签名文件，自签名 APK 无法直接覆盖其他签名的安装包。

离线测试的依赖和命令见 [CI 配置](.github/workflows/verify.yml)。修改共享代码时，请先在 [PhoneDive 发布分支](https://github.com/hl-yang96/PhoneDive/tree/release/doujie-0.4) 修改。将两个仓库并列检出，在 PhoneDive 目录执行 `python3 tools/sync_android.py --write`，再执行 `python3 tools/sync_android.py` 比对两边源码。[共用引擎设计](android/docs/shared-engine.zh-CN.md)

</details>

## 反馈与许可

遇到误点、唤醒失败或副屏中断，欢迎[提交 Issue](https://github.com/hl-yang96/open-doubao-phonedive/issues/new)。请写明手机型号、Android 和豆姐版本、模型、前台或后台、原指令，以及在哪一步偏离预期。截图请先脱敏，勿上传密钥、原始录音或完整诊断包。

代码采用 [MIT 许可](LICENSE)。豆姐是独立开源项目，与豆包及字节跳动无隶属关系。第三方品牌、角色和美术素材的权利归各自权利人。
