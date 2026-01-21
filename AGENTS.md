# AGENTS.md

本文档为在此代码库中工作的 AI 编程代理提供指导。

## 项目概述

Qwerty Learner 是一个 IntelliJ IDEA 插件，通过打字练习帮助用户记忆英语单词。

**技术栈**：Kotlin 1.9.0, Gradle 8.5+ (Kotlin DSL), IntelliJ Platform SDK 2023.1.5
**测试框架**：JUnit 5, MockK
**序列化**：Kotlinx Serialization JSON

## 构建命令

### 基本命令
```bash
# 构建项目
./gradlew build

# 构建插件分发包
./gradlew buildPlugin

# 运行测试 IDE（用于开发调试）
./gradlew runIde
```

### 测试命令
```bash
# 运行所有测试
./gradlew test

# 运行单个测试类
./gradlew test --tests "com.qwerty.learner.manager.DictionaryRepositoryTest"

# 运行单个测试方法
./gradlew test --tests "com.qwerty.learner.manager.DictionaryRepositoryTest.should load dictionary from file"

# 运行特定包的所有测试
./gradlew test --tests "com.qwerty.learner.manager.*"
```

## 代码风格指南

### 包结构
```
com.qwerty.learner/
├── model/          # 数据模型（Word, Dictionary, ValidationResult 等）
├── manager/        # 词库和单词管理
├── engine/         # 打字引擎核心逻辑
├── service/        # 服务（配置、音效、持久化）
├── action/         # 动作（切换、词典选择）
└── ui/             # UI 组件（stickyline, panel, settings）
```

### 命名规范
- **类名**：PascalCase（`DictionaryRepository`, `TypingEngine`）
- **函数/方法**：camelCase（`loadDictionary`, `playKeyPressSound`）
- **变量/属性**：camelCase（`keySoundCheckBox`, `enabled`）
- **常量**：SCREAMING_SNAKE_CASE（未大量使用，可用 private val）
- **枚举值**：SCREAMING_SNAKE_CASE（`IDLE`, `ACTIVE`, `PAUSED`）
- **私有成员**：前缀不加下划线，直接 camelCase

### 导入顺序
按以下顺序排列（每个分组内按字母序）：
1. Kotlin 标准库
2. JetBrains/IntelliJ SDK
3. 第三方库
4. 项目内部包（com.qwerty.learner.*）

**示例**：
```kotlin
import kotlinx.serialization.Serializable
import com.intellij.openapi.components.Service
import com.intellij.ui.components.JBCheckBox
import com.qwerty.learner.model.Word
```

### 类型使用
- 对公共 API 使用显式类型声明
- 对局部变量使用类型推断（`val`）
- 使用 `?` 表示可空类型（`String?`）
- 使用 `?.` 安全调用操作符
- 避免使用 `!!` 非空断言
- 使用 Elvis 操作符 `?:` 提供默认值

### 数据类与序列化
- 数据模型使用 `@Serializable data class`
- 使用 `kotlinx.serialization.json.Json` 进行序列化
- 配置：`ignoreUnknownKeys = true`, `isLenient = true`

### 错误处理
**标准模式**：
```kotlin
fun someFunction(): Result? {
    return try {
        // 操作
        result
    } catch (e: Exception) {
        e.printStackTrace()
        null  // 返回默认值
    }
}
```
- 使用 `try-catch` 包装可能失败的操作
- 记录错误（`printStackTrace()`）
- 返回有意义的默认值（null、空列表等）
- 不抛出未处理的异常

### 函数设计
- 保持函数简短（单个职责）
- 使用 `private` 内部辅助函数
- 优先使用不可变 `val` 而非可变 `var`
- 使用扩展函数扩展类功能（如 `toFile()`, `absolutePath`）

### IntelliJ 平台规范
- 使用 `@Service` 注解注册服务
- 使用 `com.intellij.openapi.project.Project` 获取项目服务
- 使用 JB 系列组件（`JBCheckBox`, `JBLabel`, `JBTextField`）
- 遵循 IntelliJ 平台的生命周期模式

## 测试规范

### 测试结构
```kotlin
class SomeTest {

    @TempDir
    lateinit var tempDir: Path

    private lateinit var subject: SubjectUnderTest
    private lateinit var mockDependency: Dependency

    @BeforeEach
    fun setup() {
        mockDependency = mockk()
        subject = SubjectUnderTest(mockDependency)
    }

    @Test
    fun `should do something when condition`() {
        // Given
        every { mockDependency.someMethod() } returns value

        // When
        val result = subject.action()

        // Then
        assertEquals(expected, result)
    }
}
```

### 测试命名
- 使用反ticks 包含描述性名称：`should load dictionary from file`
- 使用 `@BeforeEach` 初始化测试环境
- 使用 `@TempDir` 创建临时目录
- 使用 MockK 创建 mock：`mockk()`, `every { } returns`, `verify { }`

### 断言
- 使用 JUnit 5 断言：`assertEquals`, `assertNotNull`, `assertTrue`, `assertFalse`
- 验证 null 情况：`assertNull(result)`

## 开发流程

1. 在修改前理解现有代码模式
2. 遵循包结构，将代码放在正确的位置
3. 编写测试（如有单元测试）
4. 运行测试：`./gradlew test`
5. 构建验证：`./gradlew build`
6. 如有 UI 变更，运行 `./gradlew runIde` 进行可视化测试

## 注意事项

- 目标 JVM 版本：11
- 支持的 IntelliJ 版本：231.* 到 241.*
- 资源文件位于 `resources/` 目录下
- 词库 JSON 文件位于 `resources/dictionaries/`
- 音效文件位于 `resources/sounds/`
