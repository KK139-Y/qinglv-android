# 轻旅 · QingLv Ledger

**一趟旅行一本账 · One trip, one clean ledger.**

[中文](#中文) ｜ [English](#english) ｜ [⬇ 下载 APK / Download APK](https://github.com/KK139-Y/qinglv-android/releases/latest)

轻旅是一款按「旅行」建独立总账单的 Android 旅行记账 App：外币自动折算人民币、多人出门直接看人均和预算进度、凭证照片和小票存在一起。
QingLv Ledger is a tiny, offline-first travel expense tracker for Android built around one idea: one trip, one self-contained ledger.

| 新建旅行 · 当地币种 | 编辑 / 删除旅行 | 深色 · 账单 |
| --- | --- | --- |
| ![新建旅行](docs/screenshots/01-new-trip.png) | ![编辑旅行](docs/screenshots/02-edit-trip.png) | ![深色账单](docs/screenshots/03-dark-ledger.png) |

| 深色 · 记一笔 | 设置 · 分享与实时汇率 | 自适应图标 |
| --- | --- | --- |
| ![记一笔](docs/screenshots/04-dark-entry.png) | ![设置](docs/screenshots/05-settings.png) | ![图标](docs/screenshots/06-icon.png) |

---

## 中文

### 它解决什么

出门记账最烦三件事：外币要心算、几个人 AA 要另开计算器、回来看账单对着一堆截图回忆。轻旅把这三件事收进「一趟旅行」里——建好行程、选好当地币种和预算，剩下只管记。

### 下载安装

- 到 [Releases](https://github.com/KK139-Y/qinglv-android/releases/latest) 下载 `QingLv-x.y.z.apk`（当前 v2.4.0，约 50 KB）
- 支持 Android 7.0 及以上（minSdk 24）
- 首次安装需要在系统里允许「安装未知来源应用」

### 功能

- 🧾 **旅行总账单**：每趟旅行独立记账；名称、天数、人数、预算、当地币种可随时编辑，删除有二次确认
- 💱 **13 种币种**：CNY、USD、JPY、THB、EUR、HKD、KRW、MYR、SGD、GBP、AUD、IDR、PHP；账单显示「原币合计 + 约合人民币」；每趟旅行可设当地币种，记一笔时默认选中
- 📈 **实时汇率**：Frankfurter（欧洲央行 ECB 参考汇率）联网更新，12 小时自动刷新，设置页可手动更新或微调；断网时使用内置默认汇率照常记账
- 🧮 **单位 × 倍数**：住宿按「几晚」、交通「单程 / 往返」、餐饮门票「几份」，单价与合计自动算
- 📊 **统计与 AA**：按分类、按天汇总；人均分摊一眼可见
- 📷 **凭证照片**：拍 / 选小票附在账目上，压缩后存在应用私有目录
- 💾 **备份与分享**：JSON 完整备份、CSV 账单导出 / 导入（兼容旧 9 列格式），接系统分享面板，可直接发微信 / 网盘
- 🌙 **深色模式**：跟随系统深浅色；适配 Android 15+ edge-to-edge
- 🎨 **自适应图标**：含 Android 13+ 主题图标（monochrome）

### 数据与隐私

- 所有数据保存在本机 SQLite 数据库与应用私有目录；没有账号、没有云同步、没有广告和统计 SDK
- 应用只有 `INTERNET` 一个权限，仅用于更新汇率；凭证和备份只有在你自己点「分享 / 导出」时才会离开设备
- 汇率来自免费公开接口 [Frankfurter](https://frankfurter.dev)，不需要任何密钥

### 技术形态

- Java 原生壳 + 单文件 HTML/CSS/JS（WebView 承载），零第三方依赖，所以安装包只有约 50 KB
- 无 Gradle：`aapt2 → javac → d8 → zipalign → apksigner`，见 `build.ps1`
- 下一版（v3）计划：Kotlin + Jetpack Compose 重写，彻底摆脱对系统 WebView 的依赖

### 已知问题

- 在小米 17（HyperOS 3 / Android 16）上启动可能闪退，原因尚在排查（Pixel 6 / Android 17 上正常）；遇到问题欢迎开 Issue 并附上系统版本
- 记一笔键盘最底一行在长屏手机上需要面板内轻滑才能看全

---

## English

### What it is

QingLv Ledger is a tiny, offline-first travel expense tracker for Android built around one idea: **one trip, one self-contained ledger**. Foreign-currency spending is converted to CNY as you type, per-person totals and budget progress stay visible, and receipts live next to the entries they belong to.

### Download

- Grab the latest `QingLv-x.y.z.apk` from [Releases](https://github.com/KK139-Y/qinglv-android/releases/latest) (currently v2.4.0, ~50 KB)
- Requires Android 7.0+ (minSdk 24)
- On first install you may need to allow installing apps from unknown sources

### Features

- 🧾 **Trips as ledgers** — one independent ledger per trip; name, days, travellers, budget and local currency are editable, and deleting a trip asks for confirmation
- 💱 **13 currencies** — CNY, USD, JPY, THB, EUR, HKD, KRW, MYR, SGD, GBP, AUD, IDR, PHP; every row shows the original amount plus its approximate CNY value, and new entries default to the trip's local currency
- 📈 **Live exchange rates** — refreshed from Frankfurter (ECB reference rates), cached for 12 hours, refreshable or editable manually; built-in defaults keep the app usable offline
- 🧮 **Unit × multiplier** — hotel nights, one-way/return transport, per-item meals and tickets
- 📊 **Stats & split** — category and day breakdowns with per-person totals
- 📷 **Receipt photos** — attach a photo to an entry; it is compressed and stored in app-private storage
- 💾 **Backup & sharing** — full JSON backup, CSV export/import (legacy 9-column CSV supported), integrated with the system share sheet
- 🌙 **Dark mode** follows the system, with edge-to-edge support for Android 15+
- 🎨 **Adaptive launcher icon**, including Android 13+ themed (monochrome) icons

### Privacy

- Everything stays on device (SQLite + app-private files): no account, no cloud sync, no ads, no analytics SDK
- The only permission is `INTERNET`, used solely to fetch exchange rates. Receipts and backups never leave the phone unless you explicitly export or share them
- Rates come from the public, key-less [Frankfurter](https://frankfurter.dev) API

### Tech

- A thin Java shell hosting a single-file HTML/CSS/JS app in a WebView; zero third-party dependencies, hence the ~50 KB APK
- No Gradle: `aapt2 → javac → d8 → zipalign → apksigner` (see `build.ps1`)
- Planned v3: rewrite in Kotlin + Jetpack Compose to drop the system-WebView dependency

### Known issues

- May crash on launch on Xiaomi 17 (HyperOS 3 / Android 16); the root cause is still under investigation (works fine on Pixel 6 / Android 17). If you hit it, please open an issue with your OS version
- The bottom row of the on-screen keypad may need a small scroll on tall phones

---

## 项目结构 · Project structure

```
assets/index.html         单页应用（内联 CSS + JS）· single-page app (inline CSS + JS)
src/com/qinglv/ledger/
  MainActivity.java       WebView 壳 + edge-to-edge/WindowInsets + JS 桥
  DatabaseHelper.java     SQLite 键值存储 · key-value store
  ShareProvider.java      分享用极简 ContentProvider · minimal ContentProvider for sharing
res/                      字符串 / 颜色 / 主题 / 自适应图标
docs/screenshots/         README 截图
AndroidManifest.xml
build.ps1                 无 Gradle 的最小构建脚本 · dependency-free build script
```

## 构建 · Build

需要 JDK 17+、Android SDK build-tools 与对应 `android.jar`（`build.ps1` 顶部的 SDK 路径按本机环境修改）。
Requires JDK 17+, Android SDK build-tools and the matching `android.jar` (edit the SDK paths at the top of `build.ps1`).

```powershell
pwsh ./build.ps1
```

产物 / Output: `build/QingLv-<version>.apk`.

### 签名 · Signing

仓库**不包含** keystore 与签名口令：`qinglv.keystore`、`keystore.pass` 均在 `.gitignore` 中，仅本地保留。
The repository **does not** contain the keystore or its password (`qinglv.keystore`, `keystore.pass` are git-ignored).

- 构建前设置环境变量 `QINGLV_KS_PASS`，或在工程根目录放一个 `keystore.pass`（一行口令）。
  Set `QINGLV_KS_PASS`, or put a one-line `keystore.pass` in the project root before building.

## 版本摘要 · Version highlights

- **v2.4.0** — 当地币种、旅行信息编辑/删除、深色模式、6 个新币种、系统分享导出 + CSV 导入、自适应图标、edge-to-edge 适配
  Local currency per trip, trip editing/deletion, dark mode, 6 new currencies, share-sheet export + CSV import, adaptive icons, edge-to-edge
- **v2.3.0** — 账单行外币显示「原币合计 + 约合人民币」· original amount + approximate CNY per row
- **v2.2.0** — 全局字号放大、横向币种胶囊、实时汇率 · larger typography, currency chips, live rates
- **v2.1.0** — 凭证图片独立文件存储、双色图标 · file-based receipt storage, two-tone icons

## 许可 · License

暂未声明许可证（保留所有权利）。如需引用或分发，请先联系作者。
No license has been declared yet (all rights reserved). Please contact the author before reuse or redistribution.
