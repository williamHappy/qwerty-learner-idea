# Qwerty Learner for IntelliJ IDEA

> 为键盘工作者设计的单词记忆与英语肌肉记忆锻炼软件

[![Version](https://img.shields.io/badge/version-1.0.0-blue.svg)](https://github.com/yourusername/qwerty-learner-idea)
[![License](https://img.shields.io/github/license/yourusername/qwerty-learner-idea.svg)](LICENSE)

## ✨ 特性

- 🎯 在编辑器顶部显示单词，不影响代码编写
- ⌨️ 实时校验输入并提供视觉反馈
- 📚 支持多种词库（CET4/6、TOEFL、IELTS、编程术语等）
- 🔄 章节系统和循环模式
- 🔊 音效和发音支持
- 📊 学习进度统计
- 💾 完全离线可用

## 📸 截图

![Screenshot](docs/images/screenshot.png)

## 🚀 安装

### 从源码构建

1. 克隆仓库
```bash
git clone https://github.com/yourusername/qwerty-learner-idea.git
cd qwerty-learner-idea
```

2. 构建插件
```bash
./gradlew buildPlugin
```

3. 在 IntelliJ IDEA 中安装
   - 打开 `Settings` → `Plugins`
   - 点击齿轮图标 → `Install Plugin from Disk`
   - 选择 `build/distributions/qwerty-learner-idea-1.0.0.zip`

## 🎛 使用说明

### 快捷键

| 功能 | macOS | Windows/Linux |
|------|-------|---------------|
| 启动/暂停 | ⌃ ⇧ Q | ⇧ ⌥ Q |
| 切换词典 | 通过菜单 | 通过菜单 |
| 切换章节 | 通过菜单 | 通过菜单 |

### 基本用法

1. 打开任意文件
2. 按 `Control+Shift+Q` (Mac) 或 `Shift+Alt+Q` (Win) 启动练习
3. 单词会显示在编辑器顶部
4. 开始打字，插件会实时校验你的输入
5. 再次按快捷键暂停

### 配置

在 `Settings` → `Tools` → `Qwerty Learner` 中配置：

- **基本设置**
  - 键盘音效
  - 单词可见性（默写模式）
  - 随机模式
  - 章节循环

- **高级设置**
  - 错误高亮颜色
  - 错误延迟时间
  - 占位符样式

### 切换词库

通过 `Tools` 菜单：
- `Change Dictionary` - 切换词典
- `Change Chapter` - 切换章节

## 📕 支持的词库

### 英语词汇
- CET-4、CET-6
- TOEFL、IELTS
- GRE、GMAT、SAT
- 考研、专四、专八
- 高考 3500 词

### 编程术语
- JavaScript: Array, String, Math, Object, Promise
- Python: Built-in, String, Array, Math, Class
- Java: ArrayList, LinkedList, String, HashMap
- Linux Commands

## 🛠️ 开发

### 环境要求

- JDK 17+
- Gradle 8.5+
- IntelliJ IDEA 2023.1+

### 构建

```bash
./gradlew build
```

### 运行测试 IDE

```bash
./gradlew runIde
```

### 运行测试

```bash
./gradlew test
```

## 📝 技术栈

- **语言**: Kotlin 1.8
- **构建工具**: Gradle 8.5 (Kotlin DSL)
- **平台**: IntelliJ Platform SDK 2023.1.5
- **测试**: JUnit 5, MockK
- **序列化**: Kotlinx Serialization

## 🏗️ 项目结构

```
src/main/kotlin/com/qwerty/learner/
├── model/              # 数据模型
├── manager/            # 词库和单词管理
├── engine/             # 打字引擎核心逻辑
├── service/            # 服务（配置、音效）
├── action/             # 动作（切换、词典选择）
└── ui/                 # UI 组件
    ├── stickyline/     # 编辑器固定行
    ├── panel/          # 状态面板
    └── settings/       # 设置界面
```

## 📝 许可证

[MIT License](LICENSE)

## 🙏 致谢

- [Qwerty Learner VSCode](https://github.com/RealKai42/qwerty-learner-vscode) - 原始项目灵感
- 所有贡献者

## 📮 反馈

- [GitHub Issues](https://github.com/yourusername/qwerty-learner-idea/issues)
- Email: your@email.com
