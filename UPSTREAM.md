# 上游源码快照说明

本仓库在 2026-12-01 查阅并抓取了 GitHub 上仍在活跃维护的 LSP 系管理器框架源码：

- 仓库：`JingMatrix/Vector`（`LSPosed/LSPosed` 自 v1.9.2 / 2023-10 后停更，JingMatrix 的续作 2026-03 更名为 Vector）
- 默认分支：`master`
- 最新提交：`7afa2b83a37c` — *Update dependencies and rebase LSPlant (#1111)*，2026-11-30T21:05:56Z
- 最新 Release：v2.2（2026-08-04）
- 许可：GPL-3.0
- UI 技术栈：`manager-ui` 模块，Jetpack Compose + Material 3（`StatusHeader` / `ModuleRow` / `PanelHeader` / `TabbedListPanel` / `Ambience` / `Navigator` / `Store`）

`upstream/` 内文件为上述提交的只读快照，仅作设计对照，不参与本仓库 APK 的编译：

| 文件 | 作用 |
| :-- | :-- |
| `StatusHeader.kt` | 框架状态头 |
| `ModuleRow.kt` | 模块列表行 |
| `PanelHeader.kt` | 面板标题栏 |
| `TopLevelDestination.kt` | 顶层导航目的地 |
| `ThemeMode.kt` | 主题模式 |
| `InstallStep.kt` | 安装步骤模型 |
| `tree.txt` | 该提交下 `manager-ui` 的 77 个 Kotlin 文件清单 |

完整源码请访问 https://github.com/JingMatrix/Vector 。
