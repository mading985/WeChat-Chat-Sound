# 签名密钥

本仓库不包含正式签名密钥。

`release/` 里的 APK 使用作者的密钥签名。要发布可覆盖安装的新版本，请使用同一份密钥：

```bash
KEYSTORE=/secure/path/wxchat.keystore \
KEY_ALIAS=wxchat \
STORE_PASS=******** \
KEY_PASS=******** \
tools/build.sh
```

如果只是自己编译测试，`tools/build.sh` 会在 `keystore/debug.keystore` 自动生成一个调试密钥。调试密钥签名的 APK 不能覆盖安装正式版。
