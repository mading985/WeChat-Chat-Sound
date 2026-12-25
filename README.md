# 微信聊天提示音（iOS）

<img src="assets/icon.png" width="112" align="right" alt="微信聊天提示音图标">

在安卓微信的聊天界面里，补回 iOS 那一声：收到消息播放 `ReceivedMessage`，发出消息播放 `SentMessage`。

这是一个运行在微信进程里的 LSPosed 模块，不改微信 APK，不破坏微信签名。

作者：**酷安 @一个马丁** · [GitHub 仓库](https://github.com/mading985/WeChat-Chat-Sound) · [更新日志](CHANGELOG.md)

<!-- TODO: 在这里放一张 App 首页截图，例如 <img src="assets/screenshot-home.png" width="320" alt="App 首页"> -->

## 下载

- **[下载最新版](https://github.com/mading985/WeChat-Chat-Sound/releases/latest)**（推荐）
- 历史版本：[Releases](https://github.com/mading985/WeChat-Chat-Sound/releases)

## 兼容性

| 项目 | 要求 |
| --- | --- |
| Android | 10+（minSdk 29） |
| 框架 | LSPosed，需支持 libxposed API 101 |
| 微信 | `com.tencent.mm`，Hook 点按 **8.0.80** 核对 |

微信更新后如果 Hook 点改名或换签名，模块需要跟着适配，日志会直接打印 `not found` 方便定位。其他微信版本未经核对，不保证可用。

## 安装

1. 安装 APK
2. 在 LSPosed 中启用「微信聊天提示音（iOS）」
3. 作用域勾选 **微信（com.tencent.mm）**
4. 强制停止微信后重新打开
5. 进入聊天，把**媒体音量**调大后收发消息测试

> 注意：提示音走的是**媒体音量**，不是通知音量。通知音量调到 0 不影响它，但媒体音量为 0 时听不到。

## 功能

- 你在微信聊天界面收到消息时，播放 `ReceivedMessage`
- 你自己发出消息时，播放 `SentMessage`
- 只在微信聊天界面且微信在前台时播放；切到后台就交回给微信自己的通知音
- 走**媒体音量**，通知音量为 0 也不会被静音
- 过滤聊天里的系统消息、撤回消息等，不会每次数据库写入都响
- 15 秒之前的旧消息不会补响
- 500ms 内重复的同一个消息不会连续播放
- 在 App 首页点卡片可以试听收到 / 发出两个音效

## 隐私

模块只在本地判断「现在该不该响这一声」：

- 不联网，不上传任何消息内容
- 读取消息表字段只为判断会话、方向和时间；`content` 仅在本地用于去重 hash，不保存、不外传

## 我为什么做这个

我平时一直在用 iOS 的聊天提示音，换到安卓微信之后总觉得聊天里少了一点反馈：对方发来消息、我自己发出去消息，都没有那一声。

后台通知音能换，但聊天界面里这一声换不了。系统提示音又只能按通知渠道响，没法判断「我现在是不是就在这个聊天里」。

所以我没有去改微信 APK，而是写了一个运行在微信进程里的 LSPosed 模块：Hook 当前聊天和消息入库，在正确的时机自己播放提示音。这样不用重打包微信，也不会破坏微信签名。

## 没有声音？先这样排查

1. 先把**媒体音量**调大
2. 确认 LSPosed 中模块已启用、作用域勾选了微信
3. 强制停止微信再打开
4. 看 LSPosed 日志里 tag `Hos4WxChat` 的输出，正常应该能看到：

```text
module loaded in com.tencent.mm
hooks installed (ready) proc=com.tencent.mm loader=...
hooked ChatFooter.setUserName
hooked com.tencent.wcdb.database.SQLiteDatabase.insertWithOnConflict
hooked com.tencent.wcdb.compat.SQLiteDatabase.insertWithOnConflict
ChatFooter.setUserName currentChat=...
play sound for ... type=... isSend=... ctx=footer
sound played sent=... file=... bytes=...
```

- 如果一条 `Hos4WxChat` 日志都没有，说明模块没有被 LSPosed 注入，先检查框架、模块启用状态和作用域。
- 如果日志里是 `sound played` 但没声音，检查手机是否全局静音 / 勿扰，或媒体音量被系统压到 0。

反馈问题时，请附上：微信版本、Android 版本、LSPosed 版本，以及 `Hos4WxChat` 相关日志（发之前请先脱敏，不要带上聊天内容）。

## 常见问题

### 后台通知会响吗

不会。模块只在微信聊天界面前台可见时播放；后台通知还是微信自己的通知音。

### 群聊能用吗

可以。群聊的 `talker` 是群 ID，和 `ChatFooter.setUserName` 收到的当前会话 ID 一致。

### 为什么旧消息不补响

因为加了 15 秒的新鲜度判断，避免重新打开微信或同步历史消息时把旧消息全响一遍。

## 实现原理

### 1. 当前聊天是谁

我在 `com.tencent.mm.pluginsdk.ui.chat.ChatFooter` 上 Hook 了：

```java
setUserName(String)
```

这个方法的参数就是当前聊天对象的 ID（好友 wxid 或群聊 `@chatroom`）。每次它被调用时，我会：

- 更新 `currentChat`
- 保存 `ChatFooter` 的弱引用
- 从 `ChatFooter` 这个 View 直接取 `getContext()`，作为后面播放提示音用的 Context

这一条很重要：旧版本我依赖 `Application.attach` 和隐藏 API 去取 Context，取不到时播放会静默返回。现在直接拿 `ChatFooter` 的 Context，成功率更高。

### 2. 消息什么时候入库

我 Hook 了微信 WCDB 的插入方法：

```java
insertWithOnConflict(String table, String nullColumnHack,
                     ContentValues values, int conflictAlgorithm)
```

同时覆盖了：

- `com.tencent.wcdb.database.SQLiteDatabase`
- `com.tencent.wcdb.compat.SQLiteDatabase`

当 `table` 是 `message` 时，我读取 `ContentValues` 里的这些字段：

| 字段 | 用途 |
| --- | --- |
| `type` | 消息类型，只处理文本、图片、语音、卡片、视频、表情、位置、小程序、短视频等 |
| `isSend` | `0` 是收到，非 `0` 是我发出 |
| `talker` | 会话 ID，和 `currentChat` 比较 |
| `createTime` | 消息时间，过滤历史消息 |
| `content` | 用于去重 hash |

只有 `talker` 等于当前聊天时才会继续。这样即使后台在写别的地方的消息，也不会乱响。

### 3. 什么时候才播放

消息入库不代表我现在就在这个聊天里，所以我在真正播放前还会检查：

- `ChatFooter` 是否已经 attach 到窗口
- `ChatFooter.isShown()` 和窗口可见性
- 当前进程 importance 是否在前台可见范围
- 屏幕是否处于交互状态
- `createTime` 是否在 15 秒内
- 上次播放是否在 500ms 内
- 同一个消息 key 是否已经播放过

`createTime` 我做了毫秒兼容：如果时间戳大于 10000000000，就先除以 1000 再比较。

### 4. 怎么播放

提示音是两段 Ogg Vorbis 音频，我以 Base64 形式放在 `SoundPlayer.java` 里。第一次播放时解码到微信自己的 cache 目录，之后直接复用文件。

播放使用：

```java
AudioAttributes.USAGE_MEDIA
AudioAttributes.CONTENT_TYPE_MUSIC
```

并通过 `MediaPlayer` 在独立 `HandlerThread` 上准备和播放。播放成功或失败都会通过回调写进 LSPosed 日志。

我特意没有用 `USAGE_NOTIFICATION`。很多 HyperOS / MIUI 用户的通知音量是 0 或很低，这时候 `MediaPlayer.start()` 不会报错，但实际完全听不到。改用媒体音量之后，只要媒体音量不是 0 就能听到，通知音量为 0 也没关系。

### 5. 生命周期和 Context

模块同时实现了：

- `onPackageLoaded`：用默认 classLoader 尽早挂钩
- `onPackageReady`：用框架给出的实际 classLoader 再挂一次

我用一个 identity set 记录已经挂过的 ClassLoader，避免重复 Hook。Context 优先从 `ChatFooter` 的 View 获取，失败时再尝试 `Application.attach` 和 `ActivityThread.currentApplication()`。

### 6. 兼容性核对

我按微信 **8.0.80** 的 dex 核对过：

- `ChatFooter.setUserName(String)` 仍然存在
- `SQLiteDatabase.insertWithOnConflict` 仍然存在
- `message` 表的 `talker`、`type`、`isSend`、`createTime` 仍然是这些字段

## 界面

我把模块 App 的界面重新做了一版，参考了 [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) 的玻璃质感：

- 深蓝渐变背景 + 半透明玻璃卡片
- 收到 / 发出两个音效卡片，点卡片或右侧圆形按钮直接试听
- 启用步骤放在首页
- 赞赏支持放在单独的二级页面，首页只保留一个很小的「支持作者 →」
- 首页不展示二维码，不会一打开就像在要钱

模块图标也是我重新画的：蓝色渐变、白色对话气泡和声波，配 iOS 风格的蓝色。

## 构建

需要：

- JDK 17
- Android SDK Platform 36
- Android SDK Build Tools（需要 `aapt`、`d8`、`zipalign`、`apksigner`）

```bash
export ANDROID_HOME=/path/to/Android/Sdk
tools/build.sh
```

自定义签名（注意：直接写在命令行里的密码会留在 shell 历史中，建议改用本地配置文件或环境注入，并确保不要提交到仓库）：

```bash
KEYSTORE=/path/to/your.keystore \
KEY_ALIAS=your_alias \
STORE_PASS=your_store_pass \
KEY_PASS=your_key_pass \
tools/build.sh
```

仓库不包含我的正式签名密钥。使用不同密钥签名的版本不能直接覆盖安装，需要先卸载旧版。

## 目录

```text
app/src/main/java/com/dsh/wxchatsound/
  MainActivity.java           首页：音效试听、启用说明、支持作者入口
  DonateActivity.java         单独的支持作者页面
  ModuleMain.java             LSPosed Hook：当前聊天、消息入库、播放判断
  SoundPlayer.java            内嵌 Ogg 提示音和 MediaPlayer 播放
  Ui.java                     玻璃卡片、颜色、字号等 UI 工具
  LiquidBackgroundView.java   深蓝渐变 + 光斑背景
app/src/main/resources/META-INF/xposed/
  module.prop                 LSPosed 模块信息
  scope.list                  作用域：com.tencent.mm
  java_init.list              入口类
app/src/main/assets/          图标、支付宝/微信赞赏码
app/src/main/res/             自适应图标资源
assets/                       README 用到的图标和赞赏码
audio/                        原始 Ogg 提示音
libs/                         libxposed API 101
tools/build.sh                一键编译、打包、签名
release/                      预编译 APK
```

## 致谢

- [libxposed API](https://github.com/libxposed/api)（Apache-2.0）
- [WeKit / wcx](https://github.com/Johnny520/wcx)：Hook 点和数据库监听思路参考
- [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass)：界面玻璃质感参考

## 许可证

代码采用 [MIT License](LICENSE)。

本项目与腾讯、微信、LSPosed 官方无关。提示音素材来自 iOS，版权归 Apple Inc. 所有，仅用于学习交流，请勿用于商业用途；MIT 许可证不覆盖提示音素材。

## 赞赏支持

如果这个模块帮到你，可以请我喝一杯；不看也不影响使用。

| 支付宝 | 微信 |
| --- | --- |
| <img src="assets/alipay_reward.jpg" width="240" alt="支付宝赞赏码"> | <img src="assets/wechat_reward.png" width="240" alt="微信赞赏码"> |

酷安：**@一个马丁**
