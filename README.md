# 轻旅 · 旅行记账（QingLv Ledger）

按「旅行」建独立总账单的 Android 记账 App：记账、多币种实时汇率、凭证照片、统计与 AA 分摊、JSON/CSV 备份导入导出与系统分享。

- 包名 `com.qinglv.ledger` ｜ 版本 v2.4.0（versionCode 6）
- minSdk 24 / targetSdk 36
- 技术形态：**Java 原生壳 + 单文件 HTML/CSS/JS 页面（WebView 承载）**，零第三方依赖，APK 约 50 KB

## 功能（v2.4.0）

- **旅行总账单**：名称 / 天数 / 人数 / 预算 / 当地币种（记一笔默认选中），可编辑、可删除（二次确认）
- **记一笔**：6 大分类（住宿 / 交通 / 餐饮 / 门票 / 购物 / 其他），支持单位×倍数（晚数、往返、份数），13 种币种：CNY、USD、JPY、THB、EUR、HKD、KRW、MYR、SGD、GBP、AUD、IDR、PHP
- **实时汇率**：Frankfurter（ECB 参考汇率）联网更新，12 小时 TTL 自动刷新，设置页可手动更新或微调
- **统计 / AA 分摊**
- **凭证照片**：存到 `files/receipts/`，SQLite 只保存文件名
- **备份**：JSON 完整备份导出/导入、CSV 账单导出/导入（兼容旧 9 列 CSV）、系统分享面板（JSON / CSV）
- **外观**：浅色 / 深色跟随系统；Android 15+ edge-to-edge insets 适配；自适应图标（含 Android 13+ monochrome 主题图标）

## 目录结构

```
assets/index.html         单页应用（内联 CSS + JS，约 90 KB）
src/com/qinglv/ledger/
  MainActivity.java       WebView 壳 + edge-to-edge / WindowInsets + JS 桥（QingLvNative）
  DatabaseHelper.java     SQLite 键值存储
  ShareProvider.java      极简 ContentProvider：content://com.qinglv.ledger.share/<file>
res/                      字符串 / 颜色 / 主题 / 自适应图标
AndroidManifest.xml
build.ps1                 无 Gradle 的最小构建脚本：aapt2 → javac → d8 → zipalign → apksigner
```

## 构建

需要 JDK 17+、Android SDK build-tools 与对应 `android.jar`（`build.ps1` 顶部的 SDK 路径按本机环境修改）。

```powershell
pwsh ./build.ps1
```

产物：`build/QingLv-<version>.apk`。

### 签名说明

仓库**不包含** keystore 与签名口令：`qinglv.keystore`、`keystore.pass` 均在 `.gitignore` 里，仅本地保留。

- 构建前设置环境变量 `QINGLV_KS_PASS`，或在工程根目录放一个 `keystore.pass`（一行口令）。

## 已知问题

- 在小米 17（HyperOS 3 / Android 16）上启动即闪退，根因待抓 logcat 确认（Pixel 6 / Android 17 上正常）。
- 下一步计划：用 Kotlin + Jetpack Compose 重写，摆脱对系统 WebView 的依赖。

## 版本摘要

- **v2.4.0**：当地币种、旅行信息编辑/删除、深色模式、6 个新币种、系统分享导出 + CSV 导入、自适应图标、edge-to-edge 适配
- **v2.3.0**：账单行外币显示「原币合计 + 约合人民币」
- **v2.2.0**：全局字号放大、横向币种胶囊、实时汇率（Frankfurter）
- **v2.1.0**：凭证图片独立文件存储、双色图标
