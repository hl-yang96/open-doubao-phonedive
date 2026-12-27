# 豆姐 · Open Doubao PhoneDive

把语音或文字变成手机上的实际操作。基于 [PhoneDive](https://github.com/hl-yang96/PhoneDive) 的独立开源 Android 客户端，与豆包及字节跳动无隶属关系。

[下载豆姐 0.4.14 APK](https://github.com/hl-yang96/open-doubao-phonedive/releases/download/v0.4.14-preview/Doujie-PhoneDive-0.4.14-arm64.apk) · [更新说明与 SHA-256](https://github.com/hl-yang96/open-doubao-phonedive/releases/tag/v0.4.14-preview) · [桌面客户端](https://github.com/hl-yang96/PhoneDive/releases/tag/v0.4.0-preview) · [桌面设置与支持范围](https://github.com/hl-yang96/PhoneDive/blob/release/doujie-0.4/desktop/README.md)

## 从一个任务开始

1. 使用 Android 11 以上的 arm64 手机。打开应用，按系统提示开启无障碍，在设置里配置自己的模型密钥。语音另需百炼，合成可用百炼或火山语音。
2. 首页先选 **前台执行**，点 **语音输入** 说「打开日历，看看今天星期几」。可以边执行边补充，等待确认或任务完成后直接接着说。也可以输入文字发送。
3. 点 **后台待命** 回到桌面，说「你好豆姐」唤醒，说「再见」或点「返回待命」结束本次交互。浮窗停止键取消当前操作并保留待命。应用内「关闭待命」和系统通知中的「关闭麦克风」可以完全停止收音。

待命时麦克风持续收音并发送至百炼云端识别，可能产生费用。任务执行期间截图、指令会发送给配置的模型服务。请自己接管敏感操作，避免在支付、登录或隐私页面启动。当前开发版本请先用无敏感数据的测试任务验证。

[配置、权限和构建说明](android/README.zh-CN.md) · [共用引擎说明](android/docs/shared-engine.zh-CN.md)

## 从源代码构建

准备 JDK 17 或 21、Android SDK 35 和 Python 3.12，设置 JAVA_HOME 和 ANDROID_HOME。Gradle 会直接打包仓库内的 src 目录。

```sh
python3 tools/sync_android.py --verify-local
PHONEDIVE_BUILD_PYTHON=python3.12 python3.12 android/build.py --tests
```

首次构建会生成本地开发签名。APK 位于 android/build/PhoneDive.apk。自己的签名无法覆盖其他签名构建的同包名应用。不要为覆盖安装随意删除已有数据。

## 同步源码

共用引擎维护在 [PhoneDive 的 release/doujie-0.4 分支](https://github.com/hl-yang96/PhoneDive/tree/release/doujie-0.4)。将两个仓库并列检出，在 PhoneDive 目录运行 `python3 tools/sync_android.py --write`，再运行 `python3 tools/sync_android.py` 比对。同步器校验目标文件的旧指纹，发现独立修改会停止并提示人工合并。此仓库的 CI 会验证源码清单并运行离线测试。

## 表情与副屏

空闲首页和未唤醒的桌面浮窗都显示流口水的睡脸。长按头像会冒出更大的 Z 字，轻点直接开始语音输入。聆听、操作、询问和完成各有表情，说话口型响应实时输出音量。

[副屏执行指南](android/docs/background.zh-CN.md) · [电脑辅助工具](tools/secondary_display.py)。可选 Shizuku 本机副屏（实验功能）或保持电脑连接的 scrcpy 副屏。连接后在首页选择「后台执行」。任务下方会显示副屏实况，点预览可放大或缩小。前后台选择对语音和文字都有效，副屏失联不会自行接管主屏。

MIT 许可适用于项目代码。角色美术为用户提供参考图后生成的演示素材，未附原始照片。第三方品牌、标识与角色权利归各自权利人，发布衍生版本时请使用有权使用的素材。
