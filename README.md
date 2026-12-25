# 微信聊天提示音（iOS）

LSPosed / libxposed API 101 模块：在微信聊天界面里，收到消息播放 iOS 的 `ReceivedMessage`，自己发出消息播放 `SentMessage`。

作者：**酷安 @一个马丁**

GitHub 仓库：https://github.com/mading985/WeChat-Chat-Sound

- 只在微信聊天界面且微信在前台时播放
- 声音走**媒体音量**，不依赖通知音量
- 后台通知仍然使用微信自己的通知音
- Hook 点按微信 **8.0.80** 核对

## 下载安装

- GitHub Release：https://github.com/mading985/WeChat-Chat-Sound/releases/tag/v1.3
- 仓库内 APK：[WeChatChatSound-iOS-LSPosed-v1.3.apk](release/WeChatChatSound-iOS-LSPosed-v1.3.apk)

环境要求：

- Android 10+（minSdk 29）
- 已安装 LSPosed / Vector 等支持 **libxposed API 101** 的框架
- 微信 `com.tencent.mm`

安装步骤：

1. 安装 APK
2. 在 LSPosed / Vector 中启用「微信聊天提示音（iOS）」
3. 作用域勾选 **微信（com.tencent.mm）**
4. 强制停止微信后重新打开
5. 进入聊天，把**媒体音量**调大后测试

> 如果没声音，先看 LSPosed 日志里 tag `Hos4WxChat`：
> `hooks installed` → `hooked ChatFooter.setUserName` → `hooked ...insertWithOnConflict` → `play sound` → `sound played`。
> 没有任何 `Hos4WxChat` 日志，说明模块没有被框架注入。

## 实现说明

| 位置 | 作用 |
| --- | --- |
| `ChatFooter.setUserName(String)` | 记录当前打开的聊天 ID |
| `SQLiteDatabase.insertWithOnConflict` | 监听 `message` 表写入，读取 `talker`、`type`、`isSend`、`createTime` |
| `SoundPlayer` | 使用 `AudioAttributes.USAGE_MEDIA` + `CONTENT_TYPE_MUSIC` 播放 Ogg Vorbis 提示音 |

说明：

- 只处理聊天界面中比较新的消息，15 秒之前的旧消息不会补响
- 同时 Hook 了 `com.tencent.wcdb.database.SQLiteDatabase` 和 `com.tencent.wcdb.compat.SQLiteDatabase`
- 当前聊天、消息类型、`isSend`、Context 和播放结果都会写入 LSPosed 日志，便于排查

## 构建

需要：

- JDK 17
- Android SDK Platform 36
- Android SDK Build Tools（包含 `aapt`、`d8`、`zipalign`、`apksigner`）

```bash
export ANDROID_HOME=/path/to/Android/Sdk
tools/build.sh
```

脚本会生成：

```text
release/WeChatChatSound-iOS-LSPosed-v1.3.apk
```

签名：

```bash
KEYSTORE=/path/to/your.keystore \
KEY_ALIAS=your_alias \
STORE_PASS=your_store_pass \
KEY_PASS=your_key_pass \
tools/build.sh
```

正式发布请使用你自己的密钥；仓库不包含作者签名密钥。使用不同密钥打包的新版本不能直接覆盖安装，需要先卸载旧版。

## 项目结构

```text
app/src/main/java/com/dsh/wxchatsound/
  MainActivity.java     模块说明、试听按钮、赞赏码
  ModuleMain.java       Hook 入口与聊天/数据库监听
  SoundPlayer.java      内嵌提示音与 MediaPlayer 播放
app/src/main/resources/META-INF/xposed/
  module.prop           LSPosed 模块信息
  scope.list            作用域：com.tencent.mm
  java_init.list        入口类
assets/                 赞赏码图片
audio/                  原始 Ogg 提示音
libs/                   libxposed API 101
tools/build.sh          一键编译、打包、签名
release/                预编译 APK
```

## 赞赏支持

如果这个模块对你有帮助，可以请作者喝一杯。

| 支付宝 | 微信 |
| --- | --- |
| <img src="assets/alipay_reward.jpg" width="360" alt="支付宝赞赏码"> | <img src="assets/wechat_reward.png" width="360" alt="微信赞赏码"> |

酷安：**@一个马丁**

## 更新日志

见 [CHANGELOG.md](CHANGELOG.md)。

## 致谢与声明

- [libxposed API](https://github.com/libxposed/api)（Apache-2.0）
- 思路参考：[WeKit / wcx](https://github.com/Johnny520/wcx)

本项目与腾讯、微信、LSPosed 官方无关。提示音素材来自 iOS，版权归 Apple Inc. 所有，仅用于学习交流，请勿用于商业用途。
