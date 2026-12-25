# 公式编辑器（EquationEditor）

一个安卓平台的 LaTeX 公式编辑器，功能参照 [latexeditor.lagrida.com](https://latexeditor.lagrida.com/)：输入 LaTeX 源码 → 实时渲染成公式 → 导出高清图片 / PDF。

纯本地离线运行，无需联网。

## 功能

- **实时预览**：内置离线 KaTeX 渲染，输入即渲染；语法错误时给出红色提示并保留上次成功结果。
- **符号面板**：函数、极限/算子、希腊字母、运算符/关系、箭头、括号、常用结构（分式/根号/上下标/求和/积分/矩阵/方程组/多行对齐）、颜色、字体（`\mathrm`/`\mathbf`/`\mathbb`/`\boldsymbol` 等）、字号、空格/换行，点击插入并自动定位光标。
- **导出**：透明底 PNG、白底 PNG、PDF、复制图片到剪贴板、系统分享图片。
- **复制 / 清空**：一键复制 LaTeX 源码；一键清空输入。
- **主题**：浅色 / 深色 / 跟随系统。
- **中英双语**：默认中文，随系统语言。
- **自适应布局**：竖屏上下分栏，横屏左输入右面板。
- **接收外部分享的 LaTeX 文本**。

## 技术栈

- Kotlin + Jetpack Compose（Material3）
- 渲染：WebView + 本地 KaTeX（`app/src/main/assets/katex/`）
- minSdk 24 / targetSdk 35
- 无第三方持久化 / 网络依赖，纯单机

## 目录结构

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

用 Android Studio 打开项目根目录（需自行生成本机的 `local.properties` 指向 Android SDK），或命令行：

```bash
# Windows
gradlew.bat :app:assembleDebug

# macOS / Linux
./gradlew :app:assembleDebug
```

产物：`app/build/outputs/apk/debug/app-debug.apk`

运行单元测试：`gradlew.bat :app:testDebugUnitTest`

## 设计说明

- 公式渲染使用 **KaTeX**（本地离线打包），函数/颜色/字号等命令覆盖完整。
- KaTeX 及其字体遵循 MIT 许可证，详见 `app/src/main/assets/katex/LICENSE.md`。
- 导出采用离屏 WebView + 软件层渲染捕获为位图；透明 PNG 通过“白底渲染 → 白转透明”实现；PDF 为高倍率栅格化嵌入。
- 因 KaTeX 不输出 SVG，暂不支持矢量 SVG 导出。
