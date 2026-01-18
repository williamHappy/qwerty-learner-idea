# Qwerty Learner IntelliJ IDEA 插件设计文档

**项目名称：** Qwerty Learner for IntelliJ IDEA
**设计日期：** 2026-01-18
**参考项目：** [Qwerty Learner VSCode](https://github.com/RealKai42/qwerty-learner-vscode)
**设计者：** will + Claude

---

## 📋 项目概述

### 目标
开发一个 IntelliJ IDEA 插件，为键盘工作者提供单词记忆与英语肌肉记忆训练。用户可以在编写代码的同时进行打字练习，插件会自动清除输入内容，不影响文档编辑。

### 核心特性
- 在编辑器顶部固定行显示当前单词
- 实时校验输入并提供视觉反馈
- 支持多种词库（CET4/6、TOEFL、GRE、编程术语等）
- 章节系统和循环模式
- 音效和发音支持
- 学习进度统计
- 完全离线可用

---

## 🏗️ 整体架构设计

### 架构分层

```
┌─────────────────────────────────────────────────────┐
│                   表现层 (Presentation)              │
│  • EditorStickyLineProvider  • TypingIndicatorPanel │
│  • SettingsConfigurable                             │
└─────────────────────────────────────────────────────┘
                          ↕
┌─────────────────────────────────────────────────────┐
│                   业务逻辑层 (Business)               │
│  • TypingEngine  • WordManager  • ProgressTracker   │
└─────────────────────────────────────────────────────┘
                          ↕
┌─────────────────────────────────────────────────────┐
│                      数据层 (Data)                    │
│  • DictionaryRepository  • UserPreferences          │
│  • StatisticsService                                │
└─────────────────────────────────────────────────────┘
                          ↕
┌─────────────────────────────────────────────────────┐
│                   基础设施层 (Infrastructure)          │
│  • KeyboardEventDispatcher  • SoundPlayer           │
└─────────────────────────────────────────────────────┘
```

### 技术栈
- **语言：** Kotlin
- **构建工具：** Gradle (Kotlin DSL)
- **平台 SDK：** IntelliJ Platform (2023.1+)
- **测试框架：** JUnit 5 + MockK

---

## 🔧 核心组件设计

### 1. TypingEngine（打字引擎）

**职责：**
- 监听键盘输入事件
- 实时校验用户输入与目标单词的匹配度
- 管理打字状态（输入中、正确、错误、完成）
- 触发音效播放和 UI 更新

**核心方法：**
```kotlin
class TypingEngine(private val project: Project) {
    private var currentWord: String = ""
    private var userInput: String = ""
    private val state: TypingState = TypingState.IDLE

    fun handleKeyPress(keyChar: Char): ValidationResult
    fun startTyping()
    fun pauseTyping()
    fun resetWord()
    fun onWordComplete()
}
```

### 2. WordManager（词库管理器）

**职责：**
- 从插件打包的 JSON 文件加载词库
- 支持多种词典切换
- 按章节切分词库（默认每章 20 个单词）
- 支持随机模式和循环模式

**数据结构：**
```kotlin
data class Word(
    val name: String,      // 单词
    val phonetic: String?, // 音标
    val trans: String,     // 释义
    val usSpeech: String?, // 美式发音
    val ukSpeech: String?  // 英式发音
)

data class Dictionary(
    val name: String,
    val description: String,
    val words: List<Word>
)
```

### 3. EditorStickyLineProvider（编辑器固定行）

**职责：**
- 在编辑器顶部创建不可编辑的固定行
- 显示当前目标单词
- 高亮显示已输入部分和错误部分
- 实时更新显示状态

**实现方式：**
- 使用 `Editor.Inlay` 或 `RangeHighlighter`
- 通过 `EditorMarkupModel` 管理高亮样式
- 支持占位符配置（`-`、`*`、`_` 或无）
- 支持默写模式（完全隐藏单词）

### 4. KeyboardEventDispatcher（键盘事件分发器）

**职责：**
- 拦截键盘输入事件
- 区分普通输入和练习输入
- 处理快捷键冲突

**实现方式：**
- 通过 `TypedActionHandler` 拦截字符输入
- 优先级设置为 `first`，确保最先捕获
- 通过文档变化监听器防御性清除多余字符

---

## 🔄 数据流与状态管理

### 状态流转

```
IDLE（空闲）
  → [用户按快捷键]
    → ACTIVE（练习中）
      → [输入正确] → NEXT_WORD → ACTIVE
      → [输入错误] → CLEAR_INPUT → ACTIVE
      → [按暂停键] → PAUSED
    → [继续/结束]
  → IDLE
```

### 数据流

**启动流程：**
```
用户按 Ctrl+Shift+Q
  → KeyboardEventDispatcher
  → TypingEngine.start()
  → WordManager.loadChapter(chapterId)
  → EditorStickyLineProvider.showWord(word)
  → 更新状态栏
```

**输入流程：**
```
用户按键
  → TypedActionHandler
  → TypingEngine.handleKeyPress(keyChar)
  → ValidationResult
  → SoundPlayer.playSound(result)
  → EditorStickyLineProvider.updateHighlight(result)
  → ProgressTracker.update(result)
```

**完成流程：**
```
单词完成
  → TypingEngine.onWordComplete()
  → ProgressTracker.record(word, accuracy, time)
  → WordManager.getNextWord()
  → 检查章节是否完成
  → [是] → 显示章节统计 → [循环模式] 加载下一章
  → [否] → 显示下一个单词
```

### 配置管理

**配置项（复用 VSCode 版本）：**

| Key | 类型 | 默认值 | 说明 |
|-----|------|--------|------|
| `dictionary` | String | "cet4" | 当前词库 |
| `chapter` | Int | 1 | 当前章节 |
| `chapterLength` | Int | 20 | 每章单词数 |
| `wordVisibility` | Boolean | true | 显示单词 |
| `keySound` | Boolean | true | 键盘音效 |
| `voiceType` | String | "us" | 发音类型 (us/uk/close) |
| `highlightWrongColor` | String | "#EE3D11" | 错误高亮色 |
| `highlightWrongDelay` | Int | 400 | 错误清空延迟(ms) |
| `placeholder` | String | "-" | 占位符 |
| `random` | Boolean | false | 随机模式 |
| `chapterCycle` | Boolean | false | 循环模式 |
| `wordExerciseTime` | Int | 1 | 每词练习次数 |
| `readOnlyInterval` | Int | 5000 | 只读模式间隔(ms) |

**存储方式：**
- 使用 `PropertiesComponent` 存储用户配置
- Key 前缀：`qwerty.learner.*`

---

## ⚠️ 错误处理与边界情况

### 1. 输入冲突处理

**问题：** 用户快速输入或同时按多键时产生字符残留

**解决方案：**
- 使用 `DocumentListener` 监听文档变化
- 在 `beforeDocumentChange` 记录快照
- 在 `documentChanged` 立即清除多余字符
- 添加防御性清理机制（定时检查）

### 2. 中文输入法问题

**问题：** 中文输入法会干扰字符捕获

**解决方案：**
- 检测输入法状态
- 状态栏提示用户关闭中文输入法
- 过滤非 ASCII 字符

### 3. 只读文档处理

**问题：** 在只读文档中无法使用删除字符的方式

**解决方案：**
- 检测文档只读状态
- 切换到纯监听模式（不实际写入字符）
- 提示用户切换到可编辑文档

### 4. 快捷键冲突

**问题：** 用户快捷键可能与其他插件冲突

**解决方案：**
- 允许用户在设置中修改快捷键
- 使用 `ActionManager` 注册可配置快捷键
- 提供冲突检测提示

### 5. 词库加载失败

**处理流程：**
```kotlin
try {
    loadDictionary(selectedDict)
} catch (e: Exception) {
    loadDefaultDictionary() // 回退到内置词库
    showNotification("词库加载失败，已切换到默认词库", NotificationType.ERROR)
}
```

### 6. 文件资源缺失

**处理策略：**
- 词库文件打包在插件 JAR 中
- 使用 `this::class.java.getResourceAsStream()` 加载
- 提供内置精简版词库作为后备
- 所有音效文件也打包在 JAR 中

---

## 📁 项目结构

```
qwerty-learner-idea/
├── build.gradle.kts
├── gradle.properties
├── settings.gradle.kts
├── CHANGELOG.md
├── README.md
├── LICENSE
├── docs/
│   └── plans/
│       └── 2026-01-18-qwerty-learner-idea-design.md
├── src/
│   └── main/
│       ├── kotlin/
│       │   └── com/
│       │       └── qwerty/
│       │           └── learner/
│       │               ├── QwertyLearnerPlugin.kt
│       │               ├── engine/
│       │               │   ├── TypingEngine.kt
│       │               │   ├── TypingState.kt
│       │               │   └── KeyboardHandler.kt
│       │               ├── ui/
│       │               │   ├── stickyline/
│       │               │   │   ├── EditorStickyLineProvider.kt
│       │               │   │   └── WordRenderer.kt
│       │               │   ├── panel/
│       │               │   │   └── TypingIndicatorPanel.kt
│       │               │   └── settings/
│       │               │       ├── QwertyLearnerConfigurable.kt
│       │               │       └── SettingsPanel.kt
│       │               ├── manager/
│       │               │   ├── WordManager.kt
│       │               │   └── DictionaryRepository.kt
│       │               ├── model/
│       │               │   ├── Word.kt
│       │               │   ├── Dictionary.kt
│       │               │   └── ValidationResult.kt
│       │               ├── service/
│       │               │   ├── SoundPlayer.kt
│       │               │   ├── StatisticsService.kt
│       │               │   └── UserPreferences.kt
│       │               ├── action/
│       │               │   ├── ToggleAction.kt
│       │               │   ├── ChangeChapterAction.kt
│       │               │   └── ChangeDictionaryAction.kt
│       │               └── util/
│       │                   ├── Constants.kt
│       │                   └── NotificationUtils.kt
│       └── resources/
│           ├── META-INF/
│           │   └── plugin.xml
│           ├── dictionaries/
│           │   ├── cet4.json
│           │   ├── cet6.json
│           │   ├── toefl.json
│           │   ├── ielts.json
│           │   ├── gre.json
│           │   ├── gmat.json
│           │   ├── sat.json
│           │   ├── js-array.json
│           │   ├── js-string.json
│           │   └── ...
│           ├── sounds/
│           │   ├── keypress.mp3
│           │   ├── correct.mp3
│           │   └── wrong.mp3
│           └── messages/
│               └── bundle.properties
└── tests/
    └── kotlin/
        └── com/
            └── qwerty/
                └── learner/
                    ├── engine/
                    │   └── TypingEngineTest.kt
                    ├── manager/
                    │   └── WordManagerTest.kt
                    └── service/
                        └── StatisticsServiceTest.kt
```

---

## 🧪 测试策略

### 单元测试
- **框架：** JUnit 5 + MockK
- **覆盖范围：**
  - TypingEngine 的输入校验逻辑
  - WordManager 的词库加载和切分
  - DictionaryRepository 的数据解析
  - StatisticsService 的进度计算

### 集成测试
- 使用 `IdeTestingUtil` 创建测试环境
- 测试真实的编辑器交互
- 测试快捷键触发和状态切换

### 手动测试清单
- ✓ 不同 IDE 版本（2023.1, 2023.2, 2023.3, 2024.1）
- ✓ 不同操作系统（Windows, macOS, Linux）
- ✓ 不同文件类型
- ✓ 快捷键冲突
- ✓ 词库切换
- ✓ 配置保存和恢复
- ✓ 快速输入场景
- ✓ 中文输入法场景

---

## 🚀 发布计划

### 版本规划

**v1.0.0 (MVP)**
- 基础打字练习功能
- CET-4 词库
- 基本配置（错误颜色、音效开关、占位符）
- 快捷键启动/暂停
- 章节切换
- 编辑器顶部显示单词

**v1.1.0**
- 添加更多词库（CET-6, TOEFL, IELTS, GRE, 编程术语）
- 学习进度统计
- 章节循环模式
- 随机模式

**v1.2.0**
- 单词发音（美式/英式）
- 默写模式
- 只读模式
- 音标显示

**v1.3.0**
- 自定义词库支持
- 导入/导出学习数据
- 统计图表

### 发布渠道

1. **JetBrains Marketplace**（主要）
   - 注册开发者账号
   - 提交插件审核
   - 支持自动更新

2. **GitHub Releases**（备用）
   - 提供手动下载
   - 发布变更日志

### CI/CD

- 使用 GitHub Actions 自动构建
- 每次推送标签触发构建
- 自动发布到 GitHub Releases

---

## ⌨️ 快捷键定义

| 功能 | macOS | Windows/Linux | 说明 |
|------|-------|---------------|------|
| 启动/暂停 | ⌃ ⇧ Q | ⇧ ⌥ Q | 全局生效 |
| 章节循环 | ⌃ ⇧ C | ⇧ ⌥ C | 开关循环模式 |
| 打开命令面板 | ⌘ ⇧ P | ⌃ ⇧ P | 查看 Qwerty 命令 |

---

## 📚 词库列表

### 英语词汇
- CET-4（大学英语四级）
- CET-6（大学英语六级）
- TOEFL（托福）
- IELTS（雅思）
- GRE
- GMAT
- SAT
- 考研
- 专四、专八
- 高考 3500 词
- 商务英语（BEC）

### 编程术语
- JavaScript: Array, String, Math, Object, Promise, Map & Set, Date, Global
- Python: Built-in, String, Array, Math, Class, File, System, Set
- Java: ArrayList, LinkedList, String, HashMap, StringBuffer, Character
- C#: List API
- Linux

### 其他
- 新概念英语（1-4册）
- Essential Words
- Suffix Words
- Word Roots

---

## 🔐 依赖插件

- `com.intellij.modules.platform` - IntelliJ Platform Core

---

## 📄 许可证

待定（建议使用 MIT 或 Apache 2.0）

---

## 📞 联系方式

- 作者：will
- 参考项目：[RealKai42/qwerty-learner-vscode](https://github.com/RealKai42/qwerty-learner-vscode)
