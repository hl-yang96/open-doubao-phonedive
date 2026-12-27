<p align="center">
  <img src="android/res/drawable-nodpi/doujie_mark.webp" width="138" alt="Doujie in her red scarf">
</p>
<h1 align="center">Doujie · PhoneDive for Android</h1>
<p align="center"><strong>Talk while your phone acts. Change your mind mid-task? Just keep talking.</strong></p>
<p align="center">
  <a href="https://github.com/hl-yang96/open-doubao-phonedive/releases/download/v0.4.14-preview/Doujie-PhoneDive-0.4.14-arm64.apk"><strong>Download APK · 0.4.14 preview</strong></a> ·
  <a href="https://github.com/hl-yang96/open-doubao-phonedive/releases/tag/v0.4.14-preview">Release notes &amp; SHA-256</a> ·
  <a href="README.md">简体中文</a>
</p>

Doujie is an open-source Android assistant that reads the screen, opens apps, taps, scrolls and types. Foreground tasks run on your phone without a computer, ADB or root. You need a network connection and your own API key for model inference. The app UI and the voice examples below are in Chinese.

## One wake phrase, several instructions

In a test on a Xiaomi phone, the assistant started opening Maoyan while the user was still describing the movie they wanted to see. Here is the exchange, condensed and translated.

| What the user said | What happened on screen |
| --- | --- |
| “Check nearby cinemas for Avengers 5 tomorrow after work, around seven or eight.” | Doujie found the movie and checked nearby cinemas for the next day. |
| “Open that one and check the times.” | It opened the cinema schedule, keeping the same date and film. |
| “Scroll up.” | Evening showtimes came into view. |
| “Any seats left for the 8:20 show?” | It opened the seating chart. No tickets were purchased. |

The user only needed to wake Doujie once. Results vary with the model, network and app version.

## Try it with the Clock app

1. **Connect.** Install the APK on an arm64 phone running Android 11 or later. Follow the setup prompts to enable **PhoneDive 手机助手** in Android Accessibility settings.
2. **Choose a model.** Under **偏好与连接 → 模型与语音配置**, select a provider, enter its API key and tap **保存配置**. Use the model selector at the bottom of the home screen to test the connection.
3. **Start with text.** Select **前台执行** (foreground), then send `打开时钟，切到秒表，不要启动` to open the stopwatch without starting it.
4. **Try voice.** Add a Bailian speech key on the same settings page. Tap **语音输入**, grant microphone access and say “打开日历” (open Calendar). Once it opens, say “切到下个月” (go to next month). You can also speak during a task or answer a clarification directly.

| Capability | Provider |
| --- | --- |
| Screen understanding and actions | DeepSeek Flash, Qwen 3.8 Flash or Qwen 4 35B-A3B via Bailian, or OpenAI GPT-6.1 Terra |
| Speech recognition and wake phrase | Bailian. If your speech key also has Qwen access, you can leave the separate Qwen key blank. |
| Optional spoken results | Bailian or Volcengine under **语音与播报**. A custom voice requires your own voice ID. |

> **Privacy and costs.** While standby is on, audio is continuously sent to Bailian for recognition, even before the wake phrase. Text-only use needs no microphone. The configured model receives instructions, transcripts and screen content needed for the task. Providers may charge for usage. Stop the assistant before entering credentials, verification codes or payment details.

## Listening and screen control are independent

**Voice standby** (后台待命) lets you wake Doujie from the launcher with “你好豆姐”. You can give another instruction after a task finishes. Say “再见” or tap **返回待命** to return to standby. To stop the microphone, tap **关闭待命** or use **关闭麦克风** in the notification. For a temporary session, use **语音输入** and then **结束语音**.

**Background execution** (后台执行) targets a connected secondary display. Select it on the home screen for either text or voice commands. Switch to another app, then return to check progress. Tap the preview to resize it. If the display disconnects, Doujie will not redirect taps to the main screen.

<p align="center">
  <img src="docs/images/workspace-clock.png" width="37%" alt="Compact preview showing the Clock app on a secondary display">
  &nbsp;&nbsp;
  <img src="docs/images/workspace-stopwatch.png" width="37%" alt="Expanded preview showing the stopwatch and stop control">
</p>
<p align="center"><sub>Android emulator UI test · compact and expanded previews of the Clock app</sub></p>

Secondary displays are experimental. Use on-device Shizuku or a computer running scrcpy. Some apps refuse to launch on a second display or reuse their main instance. The displays can share a keyboard, notifications and account state. [Setup and limitations (Chinese)](android/docs/background.zh-CN.md)

## Inside the APK

Doujie and [PhoneDive for desktop](https://github.com/hl-yang96/PhoneDive) share the same Python engine. Gradle bundles it with Chaquopy. Android supplies screen capture and touch input. Cloud models handle inference.

| Source | Responsibility |
| --- | --- |
| [Voice input](android/python/phonedive_android.py) and [wake phrase](android/python/phonedive_voice.py) | Stream transcript updates into the active session |
| [Conversation](src/phonedive/native_session.py) | Choose immediate actions while a planner tracks the goal and checks results |
| [Action dispatch](src/phonedive/native_android.py) and [target matching](src/phonedive/target_match.py) | Check the target region and map model coordinates to the device |
| [Android host](android/src/org/phonedive/android/NativeHost.java) and [preview](android/src/org/phonedive/android/WorkspacePreview.java) | Capture frames, dispatch gestures, enter text and preview the secondary display |

<details>
<summary><strong>Build, test and sync the engine</strong></summary>

Install JDK 17 or 21, Android SDK 35 and Python 3.12. Set `JAVA_HOME` and `ANDROID_HOME`. Run these commands at the repository root.

```sh
python3.12 tools/sync_android.py --verify-local
PHONEDIVE_BUILD_PYTHON=python3.12 python3.12 android/build.py --release
```

The APK is written to `android/build/PhoneDive.apk`. Keep the locally generated signing key for future updates. Builds signed with different keys cannot update one another in place.

See the [CI workflow](.github/workflows/verify.yml) for offline test dependencies and commands. Make shared engine changes in the [PhoneDive release branch](https://github.com/hl-yang96/PhoneDive/tree/release/doujie-0.4). With the two repositories checked out side by side, run `python3 tools/sync_android.py --write` from PhoneDive, then run `python3 tools/sync_android.py` to verify parity.

</details>

## Feedback and license

[Report a problem](https://github.com/hl-yang96/open-doubao-phonedive/issues/new) with your device, Android and app versions, model, execution mode, original instruction and the first unexpected action. Redact screenshots. Keep API keys, raw recordings and diagnostic archives private.

Code is licensed under [MIT](LICENSE). This independent project is unaffiliated with Doubao or ByteDance. Third-party names, characters and artwork belong to their respective owners.
