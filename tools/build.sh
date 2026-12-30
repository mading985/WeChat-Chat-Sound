#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
OUT="${OUT:-$ROOT/release/WeChatChatSound-iOS-LSPosed-v1.6.apk}"
BUILD="$ROOT/build"

SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [ -z "$SDK" ] && [ -d "$HOME/Android/Sdk" ]; then SDK="$HOME/Android/Sdk"; fi
if [ -z "$SDK" ]; then
  echo "ANDROID_HOME/ANDROID_SDK_ROOT 未设置" >&2
  exit 1
fi

BUILD_TOOLS="${BUILD_TOOLS:-$(ls -d "$SDK"/build-tools/* 2>/dev/null | sort -V | tail -1)}"
ANDROID_JAR="${ANDROID_JAR:-$(ls -d "$SDK"/platforms/android-* 2>/dev/null | sort -V | tail -1)/android.jar}"
AAPT_JAR="${AAPT_JAR:-$ANDROID_JAR}"
AAPT="${AAPT:-$BUILD_TOOLS/aapt}"
D8="${D8:-$BUILD_TOOLS/d8}"
ZIPALIGN="${ZIPALIGN:-$BUILD_TOOLS/zipalign}"
APKSIGNER="${APKSIGNER:-$BUILD_TOOLS/apksigner}"
LIBXPOSED="${LIBXPOSED:-$ROOT/libs/libxposed-api-101.jar}"

if [ ! -f "$ANDROID_JAR" ]; then echo "android.jar 不存在: $ANDROID_JAR" >&2; exit 1; fi
if [ ! -f "$AAPT_JAR" ]; then echo "aapt 使用的 android.jar 不存在: $AAPT_JAR" >&2; exit 1; fi
if [ ! -f "$LIBXPOSED" ]; then echo "libxposed jar 不存在: $LIBXPOSED" >&2; exit 1; fi

KEYSTORE="${KEYSTORE:-$ROOT/keystore/debug.keystore}"
KEY_ALIAS="${KEY_ALIAS:-wxchat}"
STORE_PASS="${STORE_PASS:-android}"
KEY_PASS="${KEY_PASS:-android}"

if [ ! -f "$KEYSTORE" ]; then
  mkdir -p "$(dirname "$KEYSTORE")"
  keytool -genkeypair -keystore "$KEYSTORE" -alias "$KEY_ALIAS" \
    -storepass "$STORE_PASS" -keypass "$KEY_PASS" \
    -dname "CN=WeChat Chat Sound" -keyalg RSA -keysize 2048 -validity 10000
fi

rm -rf "$BUILD"
mkdir -p "$BUILD/classes" "$BUILD/dex" "$(dirname "$OUT")"

echo "[1/5] javac"
javac -source 8 -target 8 -encoding UTF-8 \
  -classpath "$ANDROID_JAR:$LIBXPOSED" \
  -d "$BUILD/classes" \
  $(find "$ROOT/app/src/main/java" -name '*.java')

echo "[2/5] d8"
"$D8" --lib "$ANDROID_JAR" --min-api 29 --output "$BUILD/dex" \
  $(find "$BUILD/classes" -name '*.class')

echo "[3/5] manifest"
"$AAPT" package -f -M "$ROOT/app/src/main/AndroidManifest.xml" \
  -S "$ROOT/app/src/main/res" -I "$AAPT_JAR" -F "$BUILD/manifest.apk"

echo "[4/5] package"
python3 - "$ROOT" "$BUILD" <<'PY'
import os, sys, zipfile
root, build = sys.argv[1], sys.argv[2]
out = os.path.join(build, "unsigned.apk")
with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as z:
    with zipfile.ZipFile(os.path.join(build, "manifest.apk")) as m:
        for name in m.namelist():
            info = m.getinfo(name)
            zi = zipfile.ZipInfo(name, date_time=info.date_time)
            # Android 11+ (targetSdk 30+) requires resources.arsc stored uncompressed
            # and 4-byte aligned. zipalign handles the alignment after packaging.
            zi.compress_type = zipfile.ZIP_STORED if name == "resources.arsc" else zipfile.ZIP_DEFLATED
            zi.external_attr = info.external_attr
            z.writestr(zi, m.read(name))
    z.write(os.path.join(build, "dex", "classes.dex"), "classes.dex")
    for rel in (
        "META-INF/xposed/module.prop",
        "META-INF/xposed/scope.list",
        "META-INF/xposed/java_init.list",
    ):
        z.write(os.path.join(root, "app/src/main/resources", rel), rel)
    assets = os.path.join(root, "app/src/main/assets")
    for name in sorted(os.listdir(assets)):
        path = os.path.join(assets, name)
        if os.path.isfile(path):
            z.write(path, "assets/" + name)
print(out)
PY

echo "[5/5] align + sign"
"$ZIPALIGN" -f 4 "$BUILD/unsigned.apk" "$BUILD/aligned.apk"
"$APKSIGNER" sign --ks "$KEYSTORE" --ks-key-alias "$KEY_ALIAS" \
  --ks-pass "pass:$STORE_PASS" --key-pass "pass:$KEY_PASS" \
  --out "$OUT" "$BUILD/aligned.apk"
"$APKSIGNER" verify --verbose "$OUT" | head -8
echo "OK: $OUT"
