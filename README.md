# 小爱双击语音 / XiaoaiDoubleTapVoice

一个只作用于小米小爱同学的 LSPosed 模块：把「双击底部手势提示线」从「超级小爱文字输入」改为直接进入「超级小爱语音输入」。

> 非官方模块，与小米 / 小爱同学官方无关。需要 KernelSU 或 Magisk + LSPosed + Zygisk。使用前请确认你有能力通过 Recovery 或 ADB 回滚模块。

## 下载

**v1.0.0 APK**

https://github.com/meen2026/XiaoaiDoubleTapVoice/releases/download/v1.0.0/XiaoaiDoubleTapVoice.apk

校验值（SHA-256）：

```text
c7c2522070ff4994e6188b5e0af7b95b9f0aafda575ff96c52abf2c3da02d3d3
```

Release 资产由 GitHub Actions 下载已验证的 APK 后发布。

## 解决的问题

在 HyperOS 4 / Android 17 上，小爱同学 8.2.90 更新后：

- 长按底部手势提示线：超级小爱语音输入
- 双击底部手势提示线：超级小爱文字输入，弹出键盘
- 系统设置里的双击选项也只有「无」和「超级小爱文字输入」

本模块不改系统设置，也不改小爱 APK；它只在小爱 `VoiceService` 收到双击 Intent 时改写来源参数，让小爱走「长按电源键」的语音分支。

## 原理

模块 Hook `com.xiaomi.voiceassistant.VoiceService` 的：

- `onStartCommand(Intent, int, int)`
- `processIntent(Intent)`

当 Intent 的 `voice_assist_start_from_key` 是 `double_click_*gesture_line` 时：

1. 把来源改为 `long_press_power_launch_xiaoai`；
2. 删除 `voice_assist_function_key`（原本为 `pull_up_keyboard`，会导致文字键盘）；
3. 删除 `is_keyboard_input_open`。

随后小爱按「长按电源键」的语音流程启动，不会弹出文字输入键盘。

没有无障碍服务、没有模拟按键、没有常驻服务、没有网络权限。

## 已验证环境

**本模块 v1.0.0 是在下面这台机器、这个版本的小爱上实际验证通过的：**

| 项目 | 版本 / 型号 |
|---|---|
| 手机型号 | 小米 17 Pro Max（`2509FPN0BC` / 代号 `popsicle`） |
| 系统 | HyperOS `OS4.0.8.0.XPBCNXM` |
| Android | Android 17 / SDK 37 |
| 小爱同学 | `8.2.90.11316`（versionCode `508002090`） |
| LSPosed | `2.2.2` / API 102 |
| Root 环境 | KernelSU `3.3.2` + Zygisk Next `1.5.3` |

验证内容：双击底部手势提示线后，直接进入超级小爱语音输入，没有弹出文字键盘。

其他 HyperOS / 小爱版本的方法名可能不同；如果 Hook 失败，LSPosed 日志里会出现 `XiaoaiDoubleTapVoice: hook failed`，不会导致小爱崩溃。

## 安装

1. 下载上面的 APK。
2. 在 LSPosed 中启用「小爱双击语音」。
3. 作用域只勾选 `com.miui.voiceassist`。
4. 强制停止小爱，或重启手机。
5. 双击底部手势提示线测试。

系统设置里双击选项仍显示「超级小爱文字输入」，这是桌面侧没有开放语音选项导致的；实际行为由模块改写，不需要改设置。

## 构建源码

要求：

- JDK 17
- Android SDK 35
- Gradle 8.9+

Android Studio 直接打开项目即可；命令行：

```bash
gradle assembleDebug
```

产物在 `app/build/outputs/apk/debug/app-debug.apk`。

仓库里的 Release 使用已经验证过的 APK 发布，不依赖 CI 重新编译；源码仍保留完整 Gradle 工程，方便自行修改和构建。

## 回滚

在 LSPosed 中停用或卸载模块即可。模块没有替换系统文件，也没有修改小爱 APK。

如果模块导致小爱异常：

1. LSPosed 中停用模块；
2. 重启手机；
3. 必要时在 KernelSU/Magisk 中禁用 Zygisk 或进入 LSPosed 安全模式。

## 目录

```text
app/src/main/java/com/doubao/xiaoai/doubletap/Hook.java   Hook 实现
app/src/main/AndroidManifest.xml                          LSPosed 模块声明
app/src/main/assets/xposed_init                           Xposed 入口
.github/workflows/release.yml                             Release 发布流程
```

## License

MIT License，见 [LICENSE](LICENSE)。

## 免责声明

本模块会改变小爱同学的启动行为，属于系统级修改。请自行承担使用风险；作者不对因使用本模块导致的设备异常、数据丢失或账号问题负责。请勿将本模块用于违反当地法律法规或服务条款的场景。
