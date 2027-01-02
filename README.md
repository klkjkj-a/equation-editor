# 公式编辑器（EquationEditor）

一个安卓平台的 LaTeX 公式编辑器，功能参照 [latexeditor.lagrida.com](https://latexeditor.lagrida.com/)：输入 LaTeX 源码 → 实时渲染成公式 → 导出高清图片 / PDF。

## 功能

- **实时预览**：内置离线 KaTeX 渲染（不联网），输入即渲染。
- **符号面板**：函数、极限/算子、希腊字母、运算符/关系、箭头、括号、常用结构（分式/根号/上下标/求和/积分/矩阵/方程组/多行对齐）、颜色、字体（mathrm/mathbf/mathbb 等）、字号、空格/换行，点击插入 LaTeX 片段并自动定位光标。
- **导出**：透明底 PNG（2x/3x）、白底 PNG、PDF、复制图片到剪贴板、系统分享图片。
- **复制**：一键复制 LaTeX 源码到剪贴板。
- **中英双语**（默认中文，随系统语言）、**深浅色**（跟随系统/手动切换）、**竖屏上下、横屏左输入右面板**自适应布局、**接收外部分享的 LaTeX 文本**。

## 技术栈与架构

- Kotlin + Jetpack Compose（Material3），minSdk 24 / targetSdk 35。
- 渲染：WebView + 本地 KaTeX（`app/src/main/assets/katex/`）。
- 导出：离屏 WebView + 软件层渲染捕获为位图。
- 主题偏好：`SharedPreferences`（`Settings`）。

```
app/src/main/java/com/example/equationeditor/
├── MainActivity.kt                     # 入口 + 接收外部分享文本
├── render/EquationWebView.kt           # WebView 实时预览
├── render/OffscreenEquationRenderer.kt # 离屏渲染导出为位图
├── palette/PaletteData.kt              # 符号面板数据（分类 → LaTeX 映射）
├── palette/Snippet.kt                  # 片段插入与光标定位
├── data/Settings.kt                    # 主题偏好
├── export/EquationExporter.kt          # PNG/PDF/剪贴板/分享
└── ui/                                 # AppRoot / EditorScreen / theme
```

## 构建

1. 用 Android Studio 打开项目根目录（`local.properties` 已指向本机 SDK），或命令行：
   ```bash
   # Windows
   gradlew.bat :app:assembleDebug
   ```
   产物：`app/build/outputs/apk/debug/app-debug.apk`
2. 运行单元测试：`gradlew.bat :app:testDebugUnitTest`（覆盖 `PaletteData` 映射与 `Snippet` 光标逻辑）。

## 与最初方案的偏差（环境约束）

| 方案项 | 原计划 | 实际 | 原因 |
|---|---|---|---|
| 渲染引擎 | MathJax(tex-svg) | KaTeX | 构建环境无网络，无法下载 MathJax v3；本机已有完整 KaTeX 离线包。KaTeX 对函数/颜色/字号命令覆盖等价 |
| SVG 导出 | 支持 | 未做 | KaTeX 不输出 SVG；无网络获取 MathJax v3（可输出 SVG）。PNG/PDF 已覆盖主要需求 |
| 持久化 | Room | 无 | Room 需下载新依赖（离线不可行）；历史功能后续按用户要求移除 |
| PNG 倍率 | 1x/2x/3x | 2x（高清）/ 3x（超清） | 简化 UI |
| PDF | 栅格化 | 栅格化 | 与原假设一致（矢量由 SVG 覆盖，本版 SVG 未做） |

## 手工验收清单（真机）

1. 输入 `\frac{1}{2}` → 预览实时显示分数；输入 `x +`（括号不闭合）→ 预览下方出现红色错误条，且上次成功渲染保留。
2. 点击面板「函数 → sin」「常用结构 → 分式」→ 正确插入且光标落在括号内；「颜色 → 红」→ 插入 `\color{red}{}` 且渲染为红色。
3. 导出：透明 PNG（2x/3x）、白底 PNG、PDF 均能保存并打开且非空白；「复制图片」可粘贴到微信/Word；「分享图片」可发送。
4. 点「复制」后到微信/备忘录粘贴，能看到 LaTeX 源码。
5. 主题按钮循环「跟随系统 → 浅色 → 深色」；系统语言切英文后界面变英文（默认中文）。
6. 横屏为左侧输入/预览上下排、右侧面板；竖屏为上下分栏；旋转屏幕后输入内容不丢失。
7. 从别的应用分享一段纯文本到本 App，能作为初始公式载入。

## 说明

- 导出图片采用离屏 WebView + 软件层渲染捕获（透明底默认）；PDF 为高倍率栅格化嵌入。
- 冷启动在深色模式下可能有极短暂的浅色窗口（Activity 主题未接 DayNight），不影响功能。
- 应用名「公式编辑器 / EquationEditor」，图标为蓝底白色 √（根号）符号；包名 `com.example.equationeditor`（个人用途）。
- 顶栏图标（copy / delete / share / light / dark / check）来自 Google Material Icons，以 Apache License 2.0 开源协议提供。
