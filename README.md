<p align="center">
  <img src="docs/banner.png" alt="BlackRise" width="100%">
</p>

<p align="center">
  <a href="../../releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/aminshotorbaniofficial-web/BlackRise-Client?style=for-the-badge&color=c6f24e&labelColor=101310"></a>
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-c6f24e?style=for-the-badge&labelColor=101310">
  <img alt="Cores" src="https://img.shields.io/badge/Xray--core-%2B%20sing--box-c6f24e?style=for-the-badge&labelColor=101310">
</p>

<p align="center"><b>English</b> · <a href="#فارسی">فارسی</a></p>

# BlackRise

A fast, light VPN client for Android. Xray-core and sing-box run side by side, and the app picks the right engine for each server.

<p align="center">
  <img src="docs/poster.png" alt="BlackRise features" width="420">
</p>

## Download

Get the latest APK from **[Releases](../../releases/latest)**.

| File | Use it on |
|---|---|
| `app-arm64-v8a-release.apk` | Almost every phone made in the last years (pick this one) |
| `app-armeabi-v7a-release.apk` | Older 32-bit phones |
| `app-universal-release.apk` | Not sure? Works everywhere, but larger |

Settings > Application > **Check for updates** tells you when a newer release is out.

## Features

- **Two cores, one app:** Xray-core for VLESS / VMess / Trojan (Reality, xhttp, mKCP, WebSocket, gRPC), sing-box for Hysteria2, plus WireGuard. Auto engine selection per server.
- **Built against blocking:** Reality, Hysteria2 with obfs, TLS fragment, Mux, TCP Fast Open, secure DNS pre-resolution of server domains.
- **Safety:** kill switch (Xray), IPv6 leak protection, app lock, hide from screenshots, connection leak test.
- **Control:** per-app proxy (include / exclude), LAN bypass, custom DNS and MTU, auto-reconnect with automatic failover to the next server.
- **Servers:** subscriptions with usage and expiry per provider, QR scanner, clipboard import, real ping, one-tap "best server", edit servers in place, backup and restore.
- **Everywhere:** Quick Settings tile, home-screen widget, notification with Pause / Resume / Disconnect and live speed.
- **Looks:** 3 themes (Ember, Emerald, Daylight), English / فارسی / Русский / 中文 with full RTL support.

## Add servers

`vless://` · `vmess://` · `trojan://` · `hy2://` / `hysteria2://` · WireGuard `.conf` · raw sing-box outbound JSON · subscription links (plain or base64).

## Build

Builds run on GitHub Actions: it compiles `libbox.aar` (sing-box), Xray-core and hev-socks5-tunnel from source, then builds the APKs.

1. Push to `main`. Debug and release APKs appear as workflow artifacts.
2. **Publish a release:** push a tag like `v1.2.0`. The workflow attaches the signed APKs to a new GitHub Release.
3. **Signing (do this once):** create a keystore and add four repository secrets: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`. Without them, release builds use the debug key and cannot update over a build signed with a different key. Keep your `.jks` file and passwords safe and out of the repo.

Local build: download the `libbox-aar` artifact from a CI run, put it in `app/libs/`, then build in Android Studio.

## Credits and licence

Built on [Xray-core](https://github.com/XTLS/Xray-core), [sing-box](https://github.com/SagerNet/sing-box) (GPL-3.0+) and [hev-socks5-tunnel](https://github.com/heiher/hev-socks5-tunnel). Distributing this app means complying with their licences.

Made with M ♥

---

<a name="فارسی"></a>
<div dir="rtl">

# فارسی

**BlackRise** یک کلاینت VPN سریع و سبک برای اندروید است. هسته‌های Xray-core و sing-box کنار هم کار می‌کنند و برنامه برای هر سرور هستهٔ مناسب را خودکار انتخاب می‌کند.

## دانلود

آخرین APK را از بخش **[Releases](../../releases/latest)** بگیر. برای تقریباً همهٔ گوشی‌های امروزی فایل `arm64-v8a` را نصب کن. اگر مطمئن نیستی، فایل `universal` را بگیر. بخش تنظیمات > برنامه > **بررسی به‌روزرسانی** خبر می‌دهد نسخهٔ جدید آمده یا نه.

## امکانات

- **دو هسته در یک برنامه:** Xray برای VLESS / VMess / Trojan، و sing-box برای Hysteria2، به‌علاوهٔ WireGuard.
- **مقابله با فیلترینگ:** Reality، Hysteria2، Fragment، Mux و تبدیل امن دامنهٔ سرور.
- **امنیت:** کیل سوییچ، جلوگیری از نشت IPv6، قفل برنامه، پنهان‌سازی از اسکرین‌شات و تست نشت.
- **کنترل:** پراکسی برای هر برنامه، عبور از شبکهٔ محلی، DNS و MTU دلخواه، اتصال مجدد خودکار و رفتن به سرور بعدی.
- **سرورها:** اشتراک با نمایش حجم و انقضا، اسکن QR، پینگ واقعی، «بهترین سرور» با یک ضربه، ویرایش سرور، پشتیبان‌گیری.
- **دسترسی سریع:** کاشی تنظیمات سریع، ویجت و نوتیفیکیشن با توقف / ادامه / قطع و سرعت زنده.
- **ظاهر:** سه پوسته و چهار زبان با پشتیبانی کامل راست‌به‌چپ.

## ساخت و انتشار

بیلد روی GitHub Actions انجام می‌شود. برای انتشار، یک تگ مثل `v1.2.0` را push کن تا APKهای امضاشده به Release اضافه شوند. برای امضا یک بار چهار secret (`KEYSTORE_BASE64`، `KEYSTORE_PASSWORD`، `KEY_ALIAS`، `KEY_PASSWORD`) را در تنظیمات ریپو بساز. فایل `.jks` و رمزها را محرمانه نگه دار.

</div>
