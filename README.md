# LSP Nova Manager

> 把复杂的模块管理，变成 4 步。一个给新手看的 LSP / Vector 管理器界面。

基于 **JingMatrix/Vector**（原 LSPosed 的活跃续作，2026 年仍在更新、支持 Android 17）最新源码的 `manager-ui` 信息架构重做：保留「状态头 / 模块行 / 面板导航 / 安装步骤」的骨架，换掉层层嵌套的术语，换成全中文、大按钮、每步一句白话解释的界面。

## 📦 APK 直接下载

**https://github.com/lyu323/LSP-Nova-Manager/releases/latest/download/LSP-Nova-Manager.apk**

<details>
<summary>备用：从 Releases 页面手动下载</summary>

打开 https://github.com/lyu323/LSP-Nova-Manager/releases ，下载 `LSP-Nova-Manager.apk` 附件即可。

</details>

下载后直接安装（需允许「未知来源」）。首次打开建议先点首页的「开始 4 步设置」。

## ✨ 界面

| 页面 | 做什么 |
| :-- | :-- |
| 首页 | 环境自检 + 4 个快捷入口 + 一句话解释 LSP 是什么 |
| 引导 | 4 步时间线，可勾选进度、可重置，每步带「白话」说明与跳转按钮 |
| 模块 | 用 3 张示例卡讲清模块与作用域，一键进官方模块仓库 |
| 设置 | 深浅色切换、复制 APK 链接、检查更新、上游与协议 |

设计上：深色 Material 3 风格、渐变品牌头、20dp 圆角卡片、底部指示条导航；零第三方依赖，纯 `android.widget` 代码构建，所以包体小、启动快。

## 🔗 上游与源码依据

| 项 | 值 |
| :-- | :-- |
| 上游仓库 | https://github.com/JingMatrix/Vector |
| 基准提交 | `7afa2b83a37c` — *Update dependencies and rebase LSPlant (#1111)*，2026-11-30 |
| 最新稳定版 | Vector v2.2（2026-08-04） |
| 参考模块 | `manager-ui`（Compose Material 3）、`manager` |
| 协议 | GPL-3.0（与上游一致） |

`upstream/` 目录里放了从该提交抓取的关键源码快照（`StatusHeader.kt`、`ModuleRow.kt`、`PanelHeader.kt`、`TopLevelDestination.kt`、`ThemeMode.kt`、`InstallStep.kt`）和 `manager-ui` 的完整文件清单，方便对照。

## ⚠️ 它是什么、不是什么

- ✅ 是：一个**独立可安装的管理器界面 App**，负责把流程讲明白、把入口放整齐、带新手引导。
- ❌ 不是：Zygisk 框架本体，不替代 Vector / LSPosed 模块，也不能单独启用 Xposed 模块。
- 框架本体请从 https://github.com/JingMatrix/Vector/releases/latest 下载 **`-Release.zip`**（别选 Debug），在 Magisk / KernelSU / APatch 里「从本地安装」并重启；重启后通知栏点开框架自带管理器，再勾选模块与作用域。
- 本 App **不申请 Root 权限、不执行 `su`、不修改系统文件**，只做只读的环境提示。

## 🛠 自己构建

仓库里带 GitHub Actions（`.github/workflows/build.yml`），在 Actions 页点 **Run workflow** 即可；构建完会自动发布到 Releases 并附上 APK。

本地构建只需要 Android SDK 的 `platforms;android-35` + `build-tools;35.0.0`：

```bash
export ANDROID_HOME=/path/to/android-sdk
bash app/build.sh
# 产物：app/build/LSP-Nova-Manager.apk
```

构建链是 `aapt2 → javac → d8 → zipalign → apksigner`，不依赖 Gradle / AndroidX / Kotlin / Compose，也不需要 NDK。

## 📄 许可证

GPL-3.0，见 [LICENSE](LICENSE)。新增界面代码 Copyright (c) 2026 lyu323；上游代码版权归原作者所有。
