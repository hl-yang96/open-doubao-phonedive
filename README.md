# 豆姐 · Open Doubao PhoneDive

把语音或文字变成手机上的实际操作。基于 [PhoneDive](https://github.com/hl-yang96/PhoneDive) 的独立开源 Android 客户端，与豆包及字节跳动无隶属关系。

[下载安卓和电脑安装包](https://github.com/hl-yang96/open-doubao-phonedive/releases/tag/v0.4.0-preview) · [桌面设置与支持范围](https://github.com/hl-yang96/PhoneDive/blob/release/doujie-0.4/desktop/README.md)

## 从一个任务开始

1. 使用 Android 11 以上的 arm64 手机。打开应用，按系统提示开启无障碍，在设置里配置自己的模型密钥。语音另需百炼，合成可用百炼或火山语音。
2. 点 **开启通话** 直接说「帮我打开日历，看看今天星期几」。也可以直接输入文字发送。
3. 点 **后台待命** 回到桌面，说「你好豆包」唤醒，说「拜拜」回到待命。悬浮停止按钮或系统通知可以完全关闭收音。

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

PhoneDive 是共用引擎的维护仓库。将两个仓库并列检出，在 PhoneDive 目录运行 `python3 tools/sync_android.py --write`，再运行 `python3 tools/sync_android.py` 比对。同步器校验目标文件的旧指纹，发现独立修改会停止并提示人工合并。此仓库的 CI 会验证源码清单并运行离线测试。

MIT License

## 表情与副屏

点头像直接开启通话，长按空闲的头像触发搞怪彩蛋。待命、聆听、操作、询问、完成各有不同表情，说话口型响应实时输出音量。

[副屏执行指南](android/docs/background.zh-CN.md) · [电脑辅助工具](tools/secondary_display.py)。这是实验功能，要求授权的电脑保持连接。明确说「在后台执行」才会切到副屏，副屏失联不会自行接管主屏。

MIT 许可适用于项目代码。角色美术为用户提供参考图后生成的演示素材，未附原始照片。第三方品牌、标识与角色权利归各自权利人，发布衍生版本时请使用有权使用的素材。
