<div align="center">

<img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" width="96" alt="WebToApp Studio icon" />

# WebToApp Studio

### Build Android APKs from web projects, directly on your phone.

**Made in India ♥️ · Created by Nitin Sahni ([@thefitnesscodex](https://www.instagram.com/thefitnesscodex/))**

Start with a URL, local HTML/frontend project, media gallery, or server runtime (Node.js, PHP, Python, Go, WordPress), preview it on your phone, and build a signed standalone APK or Play AAB without needing a PC.

</div>

---

## Highlights

- **12 App Targets**: Web, Multi-Web, Offline Pack, HTML, Frontend, Media/Gallery, Desktop Widget, PHP, WordPress, Node.js, Python, and Go — all unlocked out of the box.
- **On-Device Build Environment**: Local Node.js, npm, pnpm, Yarn, esbuild, PHP 8.4 + Composer, Python 3.14 + pip, and Go 1.26 toolchains with resilient DNS and self-hosted runtime mirrors.
- **Browser Engines & Networking**: System WebView + optional GeckoView, DoH (7 providers), ECH, TLS fingerprint spoofing, SOCKS5/PAC proxies, CORS bypass, Android TV support.
- **Privacy & Hardening**: 50+ vector browser fingerprint defense, Hosts ad blocker, AES-256-GCM asset encryption, anti-debug hardening, and activation gating.
- **Extensions & Packaging**: Userscripts (`GM_*`), Chrome MV3 extensions, Plugin Market, custom V1/V2/V3 APK signing, Google Play AAB export, and App Modifier/Cloner.
- **Easy Updates**: Built-in GitHub Releases updater wired directly to `babooshnitin/webtoapp-studio`.

## Download & Updates

Download the latest signed APK from [Releases](https://github.com/babooshnitin/webtoapp-studio/releases/latest) (Android 7.0 / API 24+).

## Creator

- **Created by**: Nitin Sahni
- **Instagram**: [@thefitnesscodex](https://www.instagram.com/thefitnesscodex/)
- **Origin**: Made in India ♥️

## Build from Source

```bash
./gradlew :app:assembleStandardRelease
```

Configure release signing in `local.properties` (`signing.storeFile`, `signing.storePassword`, `signing.keyAlias`, `signing.keyPassword`).
