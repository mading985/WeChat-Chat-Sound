# 更新日志

## v1.7

- 提示音音量通道改为消息通知音量（`USAGE_NOTIFICATION` + `CONTENT_TYPE_SONIFICATION`）

## v1.6

- 修复 Android 11+ 安装失败（`resources.arsc` 改为未压缩并 4 字节对齐）

## v1.5

- 首页底部加入 GitHub 项目链接，点击直接打开仓库点 Star

## v1.4

- 重新设计应用图标
- 首页改为流体玻璃风格，参考 AndroidLiquidGlass
- 赞赏支持移到独立二级页面，首页不展示二维码

## v1.3

- 模块作者署名改为「酷安 @一个马丁」
- 打包 v1.3 预编译 APK

## v1.2

- 提示音改用媒体音量（`USAGE_MEDIA` + `CONTENT_TYPE_MUSIC`），避免通知音量为 0 时完全无声
- 从 `ChatFooter` 的 View 直接获取 Context，修复 `Application.attach` / 隐藏 API 取不到 Context 时静默返回的问题
- 同时支持 `onPackageLoaded` 与 `onPackageReady` 的 classLoader
- 增加详细的 LSPosed 日志：当前聊天、跳过原因、播放成功/失败
- `createTime` 兼容毫秒时间戳

## v1.1

- 新增发出消息提示音 `SentMessage`
- App 内加入「收到消息 / 发出消息」两个试听按钮

## v1.0

- 初始版本：微信聊天界面收到消息时播放 iOS `ReceivedMessage`
