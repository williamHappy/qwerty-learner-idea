# Qwerty Learner IntelliJ IDEA 插件实施计划

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**目标：** 构建一个 IntelliJ IDEA 插件，在编辑器中提供打字练习功能，支持多种词库和配置选项。

**架构：** 使用 Kotlin 和 IntelliJ Platform SDK，通过 TypedActionHandler 拦截键盘输入，在编辑器顶部显示单词并实时校验。

**技术栈：** Kotlin 1.9.0, Gradle 8.5 (Kotlin DSL), IntelliJ Platform SDK 2023.1.5, JUnit 5, MockK

---

## 前置准备

### Task 0: 环境验证

**Step 1: 验证 JDK 版本**

运行：`java -version`
期望：JDK 17 或更高版本

**Step 2: 验证 Gradle 安装**

运行：`gradle --version`
期望：Gradle 8.5+ 或确认使用 Gradle Wrapper

**Step 3: 初始化 Git 工作树**

如果还没有创建工作树：
```bash
cd /Users/ctwang/workspace/workspace_github
git worktree add qwerty-learner-idea-dev main
cd qwerty-learner-idea-dev
```

---

## 阶段 1: 项目基础结构

### Task 1: 创建 Gradle 构建配置

**Files:**
- Create: `build.gradle.kts`
- Create: `settings.gradle.kts`
- Create: `gradle.properties`
- Create: `gradle/wrapper/gradle-wrapper.properties`
- Create: `gradle/wrapper/gradle-wrapper.jar`

**Step 1: 创建 build.gradle.kts**

```kotlin
plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "1.9.0"
    id("org.jetbrains.intellij") version "1.17.3"
}

group = "com.qwerty.learner"
version = "1.0.0"

repositories {
    mavenCentral()
}

intellij {
    version.set("2023.1.5")
    type.set("IC") // IntelliJ IDEA Community
    plugins.set(listOf())
}

dependencies {
    implementation("org.jetbrains.kotlin:kotlin-stdlib")
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.0")
    testImplementation("io.mockk:mockk:1.13.8")
}

tasks {
    // 设置 JVM 目标版本
    withType<JavaCompile> {
        sourceCompatibility = "17"
        targetCompatibility = "17"
    }
    withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
        kotlinOptions.jvmTarget = "17"
    }

    // 测试配置
    test {
        useJUnitPlatform()
    }

    // 插件配置
    patchPluginXml {
        sinceBuild.set("231")
        untilBuild.set("241.*")
    }

    signPlugin {
        certificateChain.set(System.getenv("CERTIFICATE_CHAIN"))
        privateKey.set(System.getenv("PRIVATE_KEY"))
        password.set(System.getenv("PRIVATE_KEY_PASSWORD"))
    }

    publishPlugin {
        token.set(System.getenv("PUBLISH_TOKEN"))
    }
}
```

**Step 2: 创建 settings.gradle.kts**

```kotlin
rootProject.name = "qwerty-learner-idea"
```

**Step 3: 创建 gradle.properties**

```properties
kotlin.code.style=official
intellij.publish.channels=stable
```

**Step 4: 创建 Gradle Wrapper 文件**

```bash
gradle wrapper --gradle-version 8.5
```

**Step 5: 验证构建**

运行：`./gradlew build`
期望：BUILD SUCCESSFUL

**Step 6: 提交**

```bash
git add .
git commit -m "build: add Gradle build configuration

- Configure Kotlin 1.9.0 and IntelliJ Platform 2023.1.5
- Add JUnit 5 and MockK for testing
- Set up Gradle Wrapper"
```

---

### Task 2: 创建项目目录结构

**Files:**
- Create: `src/main/kotlin/com/qwerty/learner/`
- Create: `src/main/resources/META-INF/`
- Create: `src/test/kotlin/com/qwerty/learner/`
- Create: `src/main/resources/dictionaries/`
- Create: `src/main/resources/sounds/`

**Step 1: 创建目录结构**

```bash
mkdir -p src/main/kotlin/com/qwerty/learner/{engine,ui/{stickyline,panel,settings},manager,model,service,action,util}
mkdir -p src/main/resources/META-INF
mkdir -p src/main/resources/{dictionaries,sounds,messages}
mkdir -p src/test/kotlin/com/qwerty/learner/{engine,manager,service}
```

**Step 2: 验证目录结构**

运行：`tree src/ -L 4`
期望：显示完整的目录树

**Step 3: 提交**

```bash
git add .
git commit -m "chore: add project directory structure"
```

---

### Task 3: 创建插件描述文件

**Files:**
- Create: `src/main/resources/META-INF/plugin.xml`

**Step 1: 编写 plugin.xml**

```xml
<idea-plugin require-restart="false">
    <id>com.qwerty.learner.idea</id>
    <name>Qwerty Learner</name>
    <description><![CDATA[
        为键盘工作者设计的单词记忆与英语肌肉记忆锻炼软件。
        在编辑器中进行打字练习，不影响你的代码编写。
        Words learning and English muscle memory training software for keyboard workers.
    ]]></description>
    <version>1.0.0</version>
    <vendor email="your@email.com" url="https://github.com/yourusername/qwerty-learner-idea">will</vendor>

    <depends>com.intellij.modules.platform</depends>
    <depends>com.intellij.modules.lang</depends>

    <extensions defaultExtensionNs="com.intellij">
        <!-- 应用服务 -->
        <applicationService
            serviceImplementation="com.qwerty.learner.service.UserPreferences"/>

        <!-- 项目服务 -->
        <projectService
            serviceImplementation="com.qwerty.learner.service.SoundPlayer"/>

        <!-- 配置面板 -->
        <applicationConfigurable
            parentId="tools"
            instance="com.qwerty.learner.ui.settings.QwertyLearnerConfigurable"
            id="QwertyLearnerConfigurable"
            displayName="Qwerty Learner"/>
    </extensions>

    <actions>
        <!-- 启动/暂停 -->
        <action id="QwertyLearner.Toggle"
                class="com.qwerty.learner.action.ToggleAction"
                text="Start/Pause Qwerty Learner"
                description="Start or pause typing practice">
            <keyboard-shortcut keymap="$default" first-keystroke="control shift Q"/>
            <keyboard-shortcut keymap="Mac OS X 10.5+" first-keystroke="control shift Q"/>
            <keyboard-shortcut keymap="$default" first-keystroke="shift alt Q"/>
        </action>

        <!-- 切换词典 -->
        <action id="QwertyLearner.ChangeDictionary"
                class="com.qwerty.learner.action.ChangeDictionaryAction"
                text="Change Dictionary"
                description="Change current dictionary">
            <add-to-group group-id="ToolsMenu" anchor="last"/>
        </action>

        <!-- 切换章节 -->
        <action id="QwertyLearner.ChangeChapter"
                class="com.qwerty.learner.action.ChangeChapterAction"
                text="Change Chapter"
                description="Change current chapter">
            <add-to-group group-id="ToolsMenu" anchor="last"/>
        </action>
    </actions>
</idea-plugin>
```

**Step 2: 验证插件配置**

运行：`./gradlew runIde`
期望：IDE 启动并能在插件列表中看到 Qwerty Learner

**Step 3: 停止测试 IDE**

按 `Ctrl+C` 或关闭测试 IDE 窗口

**Step 4: 提交**

```bash
git add .
git commit -m "feat: add plugin descriptor and basic actions

- Configure plugin metadata
- Add toggle, dictionary, and chapter actions
- Register application and project services"
```

---

## 阶段 2: 数据模型和词库

### Task 4: 创建数据模型

**Files:**
- Create: `src/main/kotlin/com/qwerty/learner/model/Word.kt`
- Create: `src/main/kotlin/com/qwerty/learner/model/Dictionary.kt`
- Create: `src/main/kotlin/com/qwerty/learner/model/TypingState.kt`
- Create: `src/main/kotlin/com/qwerty/learner/model/ValidationResult.kt`

**Step 1: 创建 Word 模型**

```kotlin
package com.qwerty.learner.model

import kotlinx.serialization.Serializable

@Serializable
data class Word(
    val name: String,
    val phonetic: String? = null,
    val trans: String,
    val usSpeech: String? = null,
    val ukSpeech: String? = null
) {
    val length: Int
        get() = name.length
}
```

**Step 2: 创建 Dictionary 模型**

```kotlin
package com.qwerty.learner.model

import kotlinx.serialization.Serializable

@Serializable
data class Dictionary(
    val name: String,
    val description: String,
    val words: List<Word>
) {
    val size: Int
        get() = words.size

    fun getChapter(startIndex: Int, length: Int): List<Word> {
        val endIndex = minOf(startIndex + length, words.size)
        return if (startIndex < words.size) {
            words.subList(startIndex, endIndex)
        } else {
            emptyList()
        }
    }
}
```

**Step 3: 创建 TypingState 枚举**

```kotlin
package com.qwerty.learner.model

enum class TypingState {
    IDLE,       // 未启动
    ACTIVE,     // 练习中
    PAUSED      // 已暂停
}
```

**Step 4: 创建 ValidationResult 模型**

```kotlin
package com.qwerty.learner.model

data class ValidationResult(
    val isCorrect: Boolean,
    val isComplete: Boolean,
    val userInput: String,
    val remaining: String,
    val errorIndex: Int? = null
) {
    companion object {
        fun correct(userInput: String, remaining: String) =
            ValidationResult(isCorrect = true, isComplete = false, userInput, remaining)

        fun complete(userInput: String) =
            ValidationResult(isCorrect = true, isComplete = true, userInput, "")

        fun wrong(userInput: String, errorIndex: Int) =
            ValidationResult(isCorrect = false, isComplete = false, userInput, "", errorIndex)
    }
}
```

**Step 5: 更新 build.gradle.kts 添加序列化支持**

在 `plugins` 块中添加：
```kotlin
plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "1.9.0"
    id("org.jetbrains.kotlin.plugin.serialization") version "1.9.0"
    id("org.jetbrains.intellij") version "1.17.3"
}
```

在 `dependencies` 块中添加：
```kotlin
dependencies {
    implementation("org.jetbrains.kotlin:kotlin-stdlib")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.0")
    testImplementation("io.mockk:mockk:1.13.8")
}
```

**Step 6: 验证编译**

运行：`./gradlew compileKotlin`
期望：BUILD SUCCESSFUL

**Step 7: 提交**

```bash
git add .
git commit -m "feat: add data models

- Add Word, Dictionary, TypingState, ValidationResult
- Add Kotlin serialization support"
```

---

### Task 5: 创建示例词库文件

**Files:**
- Create: `src/main/resources/dictionaries/cet4.json`
- Create: `src/main/resources/dictionaries/cet6.json`

**Step 1: 创建 CET-4 词库**

创建 `src/main/resources/dictionaries/cet4.json`：

```json
{
  "name": "cet4",
  "description": "大学英语四级词汇",
  "words": [
    {
      "name": "abandon",
      "phonetic": "/əˈbændən/",
      "trans": "v. 遗弃；放弃",
      "usSpeech": null,
      "ukSpeech": null
    },
    {
      "name": "ability",
      "phonetic": "/əˈbɪləti/",
      "trans": "n. 能力；本领",
      "usSpeech": null,
      "ukSpeech": null
    },
    {
      "name": "background",
      "phonetic": "/ˈbækɡraʊnd/",
      "trans": "n. 背景",
      "usSpeech": null,
      "ukSpeech": null
    },
    {
      "name": "cabbage",
      "phonetic": "/ˈkæbɪdʒ/",
      "trans": "n. 卷心菜",
      "usSpeech": null,
      "ukSpeech": null
    },
    {
      "name": "daily",
      "phonetic": "/ˈdeɪli/",
      "trans": "adj. 每日的；日常的",
      "usSpeech": null,
      "ukSpeech": null
    }
  ]
}
```

**Step 2: 创建 CET-6 词库**

创建 `src/main/resources/dictionaries/cet6.json`：

```json
{
  "name": "cet6",
  "description": "大学英语六级词汇",
  "words": [
    {
      "name": "abnormal",
      "phonetic": "/æbˈnɔːrml/",
      "trans": "adj. 反常的",
      "usSpeech": null,
      "ukSpeech": null
    },
    {
      "name": "abolish",
      "phonetic": "/əˈbɑːlɪʃ/",
      "trans": "v. 废除",
      "usSpeech": null,
      "ukSpeech": null
    }
  ]
}
```

**Step 3: 验证 JSON 格式**

运行：`cat src/main/resources/dictionaries/cet4.json | jq`
期望：正确格式化的 JSON 输出

**Step 4: 提交**

```bash
git add .
git commit -m "feat: add sample dictionaries

- Add CET-4 dictionary with 5 sample words
- Add CET-6 dictionary with 2 sample words"
```

---

### Task 6: 实现词库加载器

**Files:**
- Create: `src/main/kotlin/com/qwerty/learner/manager/DictionaryRepository.kt`
- Create: `src/test/kotlin/com/qwerty/learner/manager/DictionaryRepositoryTest.kt`

**Step 1: 编写测试**

创建 `src/test/kotlin/com/qwerty/learner/manager/DictionaryRepositoryTest.kt`：

```kotlin
package com.qwerty.learner.manager

import com.qwerty.learner.model.Word
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import java.io.File
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString

class DictionaryRepositoryTest {

    @TempDir
    lateinit var tempDir: Path

    private lateinit var repository: DictionaryRepository
    private lateinit var testDictionaryFile: File

    @BeforeEach
    fun setup() {
        repository = DictionaryRepository()
        testDictionaryFile = tempDir.resolve("test-dict.json").toFile()

        val testDict = mapOf(
            "name" to "test",
            "description" to "Test dictionary",
            "words" to listOf(
                mapOf("name" to "hello", "trans" to "你好"),
                mapOf("name" to "world", "trans" to "世界")
            )
        )

        testDictionaryFile.writeText(Json.encodeToString(testDict))
    }

    @Test
    fun `should load dictionary from file`() {
        val result = repository.loadDictionary(testDictionaryFile.absolutePath)

        assertNotNull(result)
        assertEquals("test", result.name)
        assertEquals(2, result.words.size)
        assertEquals("hello", result.words[0].name)
    }

    @Test
    fun `should return null for non-existent file`() {
        val result = repository.loadDictionary("/non/existent/file.json")

        assertNull(result)
    }

    @Test
    fun `should load bundled dictionary by name`() {
        // This test assumes cet4.json exists in resources
        val result = repository.loadBundledDictionary("cet4")

        assertNotNull(result)
        assertEquals("cet4", result.name)
    }
}
```

**Step 2: 运行测试确认失败**

运行：`./gradlew test --tests DictionaryRepositoryTest`
期望：测试失败，因为 `DictionaryRepository` 类还不存在

**Step 3: 实现 DictionaryRepository**

创建 `src/main/kotlin/com/qwerty/learner/manager/DictionaryRepository.kt`：

```kotlin
package com.qwerty.learner.manager

import com.qwerty.learner.model.Dictionary
import com.qwerty.learner.model.Word
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import kotlin.io.path.Path

class DictionaryRepository {

    private val json = Json { ignoreUnknownKeys = true }

    fun loadDictionary(filePath: String): Dictionary? {
        return try {
            val file = File(filePath)
            if (!file.exists()) return null

            val content = file.readText()
            val jsonObj = json.parseToJsonElement(content).jsonObject

            parseDictionary(jsonObj)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun loadBundledDictionary(name: String): Dictionary? {
        return try {
            val resourcePath = "/dictionaries/$name.json"
            val content = this::class.java.getResourceAsStream(resourcePath)?.bufferedReader()?.readText()
                ?: return null

            val jsonObj = json.parseToJsonElement(content).jsonObject
            parseDictionary(jsonObj)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun getAvailableDictionaries(): List<String> {
        val dictionariesPath = this::class.java.getResource("/dictionaries")?.path ?: return emptyList()

        return File(dictionariesPath)
            .listFiles()
            ?.filter { it.extension == "json" }
            ?.map { it.nameWithoutExtension }
            ?: emptyList()
    }

    private fun parseDictionary(jsonObj: JsonObject): Dictionary {
        val name = jsonObj["name"]?.jsonPrimitive?.content ?: "unknown"
        val description = jsonObj["description"]?.jsonPrimitive?.content ?: ""
        val wordsArray = jsonObj["words"]?.jsonObject ?: throw IllegalArgumentException("Missing words field")

        // Simplified parsing - in real implementation, properly deserialize
        val words = listOf<Word>() // Placeholder

        return Dictionary(name, description, words)
    }
}
```

**注意：** 上面的实现是简化的，实际需要完整的 JSON 反序列化。为了简化，我们可以直接使用 Kotlinx Serialization：

```kotlin
package com.qwerty.learner.manager

import com.qwerty.learner.model.Dictionary
import kotlinx.serialization.json.Json
import java.io.File

class DictionaryRepository {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun loadDictionary(filePath: String): Dictionary? {
        return try {
            val file = File(filePath)
            if (!file.exists()) return null

            val content = file.readText()
            json.decodeFromString<Dictionary>(content)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun loadBundledDictionary(name: String): Dictionary? {
        return try {
            val resourcePath = "/dictionaries/$name.json"
            val content = this::class.java.getResourceAsStream(resourcePath)?.bufferedReader()?.readText()
                ?: return null

            json.decodeFromString<Dictionary>(content)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun getAvailableDictionaries(): List<String> {
        return try {
            val resource = this::class.java.getResource("/dictionaries")
                ?: return emptyList()

            File(resource.toURI())
                .listFiles()
                ?.filter { it.extension == "json" }
                ?.map { it.nameWithoutExtension }
                ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
```

**Step 4: 运行测试确认通过**

运行：`./gradlew test --tests DictionaryRepositoryTest`
期望：所有测试通过

**Step 5: 提交**

```bash
git add .
git commit -m "feat: implement DictionaryRepository

- Load dictionary from file system and bundled resources
- List available dictionaries
- Add comprehensive tests"
```

---

### Task 7: 实现词库管理器

**Files:**
- Create: `src/main/kotlin/com/qwerty/learner/manager/WordManager.kt`
- Create: `src/test/kotlin/com/qwerty/learner/manager/WordManagerTest.kt`

**Step 1: 编写测试**

创建 `src/test/kotlin/com/qwerty/learner/manager/WordManagerTest.kt`：

```kotlin
package com.qwerty.learner.manager

import com.qwerty.learner.model.Word
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import io.mockk.*
import com.intellij.openapi.project.Project

class WordManagerTest {

    private lateinit var mockRepository: DictionaryRepository
    private lateinit var mockProject: Project
    private lateinit var wordManager: WordManager

    @BeforeEach
    fun setup() {
        mockRepository = mockk()
        mockProject = mockk()
        wordManager = WordManager(mockProject, mockRepository)
    }

    @Test
    fun `should load dictionary on init`() {
        val mockDict = mockk<com.qwerty.learner.model.Dictionary>()
        every { mockDict.name } returns "cet4"
        every { mockDict.words } returns listOf(
            Word("hello", null, "你好"),
            Word("world", null, "世界")
        )
        every { mockRepository.loadBundledDictionary("cet4") } returns mockDict

        wordManager.loadDictionary("cet4")

        assertEquals("cet4", wordManager.currentDictionary)
        verify { mockRepository.loadBundledDictionary("cet4") }
    }

    @Test
    fun `should get chapter words`() {
        val mockDict = mockk<com.qwerty.learner.model.Dictionary>()
        val words = (1..25).map { Word("word$it", null, "词$it") }
        every { mockDict.name } returns "test"
        every { mockDict.words } returns words
        every { mockRepository.loadBundledDictionary("test") } returns mockDict

        wordManager.loadDictionary("test")
        wordManager.setChapterLength(10)
        val chapter1 = wordManager.getChapter(1)

        assertEquals(10, chapter1.size)
        assertEquals("word1", chapter1[0].name)
    }

    @Test
    fun `should get next word`() {
        val mockDict = mockk<com.qwerty.learner.model.Dictionary>()
        every { mockDict.name } returns "test"
        every { mockDict.words } returns listOf(
            Word("hello", null, "你好"),
            Word("world", null, "世界")
        )
        every { mockRepository.loadBundledDictionary("test") } returns mockDict

        wordManager.loadDictionary("test")
        val word1 = wordManager.getNextWord()
        val word2 = wordManager.getNextWord()

        assertEquals("hello", word1?.name)
        assertEquals("world", word2?.name)
    }
}
```

**Step 2: 运行测试确认失败**

运行：`./gradlew test --tests WordManagerTest`
期望：测试失败

**Step 3: 实现 WordManager**

创建 `src/main/kotlin/com/qwerty/learner/manager/WordManager.kt`：

```kotlin
package com.qwerty.learner.manager

import com.qwerty.learner.model.Dictionary
import com.qwerty.learner.model.Word
import com.intellij.openapi.project.Project
import kotlin.random.Random

class WordManager(
    private val project: Project,
    private val repository: DictionaryRepository = DictionaryRepository()
) {
    private var currentDictionaryData: Dictionary? = null
    var currentDictionary: String = "cet4"
        private set

    private var currentChapter: Int = 1
    private var chapterLength: Int = 20
    private var currentChapterWords: List<Word> = emptyList()
    private var wordIndex: Int = 0
    private var randomMode: Boolean = false
    private var cycleMode: Boolean = false

    init {
        loadDictionary(currentDictionary)
    }

    fun loadDictionary(name: String): Boolean {
        val dict = repository.loadBundledDictionary(name)
        return if (dict != null) {
            currentDictionaryData = dict
            currentDictionary = name
            currentChapter = 1
            loadChapter(1)
            true
        } else {
            false
        }
    }

    fun loadChapter(chapter: Int): Boolean {
        val dict = currentDictionaryData ?: return false
        val startIndex = (chapter - 1) * chapterLength

        if (startIndex >= dict.words.size) {
            return if (cycleMode) {
                loadChapter(1)
            } else {
                false
            }
        }

        currentChapter = chapter
        currentChapterWords = dict.getChapter(startIndex, chapterLength)
        wordIndex = 0

        return true
    }

    fun setChapterLength(length: Int) {
        chapterLength = length.coerceAtLeast(1)
    }

    fun setRandomMode(enabled: Boolean) {
        randomMode = enabled
    }

    fun setCycleMode(enabled: Boolean) {
        cycleMode = enabled
    }

    fun getNextWord(): Word? {
        if (currentChapterWords.isEmpty()) return null

        val word = if (randomMode) {
            currentChapterWords.random()
        } else {
            if (wordIndex >= currentChapterWords.size) {
                // End of chapter
                if (cycleMode) {
                    wordIndex = 0
                    currentChapterWords[wordIndex]
                } else {
                    return null
                }
            } else {
                currentChapterWords[wordIndex]
            }.also { wordIndex++ }
        }

        return word
    }

    fun getCurrentWord(): Word? {
        return if (wordIndex > 0 && wordIndex <= currentChapterWords.size) {
            currentChapterWords[wordIndex - 1]
        } else {
            null
        }
    }

    fun resetChapter() {
        wordIndex = 0
    }

    fun getAvailableDictionaries(): List<String> {
        return repository.getAvailableDictionaries()
    }

    fun getCurrentChapter(): Int = currentChapter
    fun getTotalChapters(): Int {
        val dict = currentDictionaryData ?: return 0
        return (dict.words.size + chapterLength - 1) / chapterLength
    }
}
```

**Step 4: 运行测试确认通过**

运行：`./gradlew test --tests WordManagerTest`
期望：所有测试通过

**Step 5: 提交**

```bash
git add .
git commit -m "feat: implement WordManager

- Load and switch dictionaries
- Chapter management with cycle mode
- Random and sequential word selection"
```

---

## 阶段 3: 核心打字引擎

### Task 8: 实现打字引擎核心逻辑

**Files:**
- Create: `src/main/kotlin/com/qwerty/learner/engine/TypingEngine.kt`
- Create: `src/test/kotlin/com/qwerty/learner/engine/TypingEngineTest.kt`

**Step 1: 编写测试**

创建 `src/test/kotlin/com/qwerty/learner/engine/TypingEngineTest.kt`：

```kotlin
package com.qwerty.learner.engine

import com.qwerty.learner.model.*
import com.qwerty.learner.manager.WordManager
import com.intellij.openapi.project.Project
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import io.mockk.*

class TypingEngineTest {

    private lateinit var mockProject: Project
    private lateinit var mockWordManager: WordManager
    private lateinit var engine: TypingEngine

    @BeforeEach
    fun setup() {
        mockProject = mockk()
        mockWordManager = mockk()
        engine = TypingEngine(mockProject, mockWordManager)
    }

    @Test
    fun `should start with idle state`() {
        assertEquals(TypingState.IDLE, engine.getState())
    }

    @Test
    fun `should transition to active on start`() {
        every { mockWordManager.getNextWord() } returns Word("hello", null, "你好")

        engine.start()

        assertEquals(TypingState.ACTIVE, engine.getState())
    }

    @Test
    fun `should validate correct input`() {
        every { mockWordManager.getNextWord() } returns Word("hello", null, "你好")

        engine.start()
        val result1 = engine.handleKeyPress('h')
        val result2 = engine.handleKeyPress('e')

        assertTrue(result1.isCorrect)
        assertTrue(result2.isCorrect)
        assertEquals("he", engine.getUserInput())
    }

    @Test
    fun `should detect wrong input`() {
        every { mockWordManager.getNextWord() } returns Word("hello", null, "你好")

        engine.start()
        val result = engine.handleKeyPress('x')

        assertFalse(result.isCorrect)
        assertNotNull(result.errorIndex)
    }

    @Test
    fun `should complete word`() {
        every { mockWordManager.getNextWord() } returns Word("hi", null, "你好")

        engine.start()
        engine.handleKeyPress('h')
        val result = engine.handleKeyPress('i')

        assertTrue(result.isComplete)
    }
}
```

**Step 2: 运行测试确认失败**

运行：`./gradlew test --tests TypingEngineTest`
期望：测试失败

**Step 3: 实现 TypingEngine**

创建 `src/main/kotlin/com/qwerty/learner/engine/TypingEngine.kt`：

```kotlin
package com.qwerty.learner.engine

import com.qwerty.learner.model.TypingState
import com.qwerty.learner.model.ValidationResult
import com.qwerty.learner.model.Word
import com.qwerty.learner.manager.WordManager
import com.intellij.openapi.project.Project
import java.util.concurrent.atomic.AtomicReference

class TypingEngine(
    private val project: Project,
    private val wordManager: WordManager
) {
    private val state = AtomicReference(TypingState.IDLE)
    private var currentWord: Word? = null
    private var userInput: String = ""
    private var wrongDelay: Int = 400
    private var clearInputJob: Thread? = null

    fun getState(): TypingState = state.get()

    fun start(): Boolean {
        if (state.get() == TypingState.ACTIVE) return false

        val word = wordManager.getNextWord() ?: return false
        currentWord = word
        userInput = ""
        state.set(TypingState.ACTIVE)

        return true
    }

    fun pause() {
        if (state.get() == TypingState.ACTIVE) {
            state.set(TypingState.PAUSED)
        }
    }

    fun resume() {
        if (state.get() == TypingState.PAUSED) {
            state.set(TypingState.ACTIVE)
        }
    }

    fun stop() {
        state.set(TypingState.IDLE)
        currentWord = null
        userInput = ""
        clearInputJob?.interrupt()
        clearInputJob = null
    }

    fun handleKeyPress(keyChar: Char): ValidationResult {
        if (state.get() != TypingState.ACTIVE) {
            return ValidationResult.correct(userInput, "")
        }

        val target = currentWord ?: return ValidationResult.correct(userInput, "")

        // Check if input matches
        val nextIndex = userInput.length
        val expectedChar = target.name.getOrNull(nextIndex)

        return if (keyChar == expectedChar) {
            // Correct input
            userInput += keyChar

            if (userInput == target.name) {
                // Word complete
                ValidationResult.complete(userInput)
            } else {
                // Still typing
                val remaining = target.name.substring(userInput.length)
                ValidationResult.correct(userInput, remaining)
            }
        } else {
            // Wrong input
            ValidationResult.wrong(userInput, nextIndex)
        }
    }

    fun getUserInput(): String = userInput

    fun getCurrentWord(): Word? = currentWord

    fun resetCurrentWord() {
        userInput = ""
        clearInputJob?.interrupt()
        clearInputJob = null
    }

    fun clearInputAfterWrong() {
        if (wrongDelay > 0) {
            clearInputJob = Thread {
                Thread.sleep(wrongDelay.toLong())
                userInput = ""
            }.apply { start() }
        }
    }

    fun onWordComplete() {
        // Move to next word
        val nextWord = wordManager.getNextWord()
        if (nextWord != null) {
            currentWord = nextWord
            userInput = ""
        } else {
            // Chapter complete
            stop()
        }
    }
}
```

**Step 4: 运行测试确认通过**

运行：`./gradlew test --tests TypingEngineTest`
期望：所有测试通过

**Step 5: 提交**

```bash
git add .
git commit -m "feat: implement TypingEngine core logic

- Handle key press validation
- State management (IDLE, ACTIVE, PAUSED)
- Word completion and transition"
```

---

## 阶段 4: 用户界面

### Task 9: 实现编辑器固定行显示

**Files:**
- Create: `src/main/kotlin/com/qwerty/learner/ui/stickyline/EditorStickyLineProvider.kt`
- Create: `src/main/kotlin/com/qwerty/learner/ui/stickyline/WordRenderer.kt`

**Step 1: 实现 WordRenderer**

创建 `src/main/kotlin/com/qwerty/learner/ui/stickyline/WordRenderer.kt`：

```kotlin
package com.qwerty.learner.ui.stickyline

import com.qwerty.learner.model.Word
import com.qwerty.learner.model.ValidationResult
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.markup.TextAttributes
import java.awt.Color

class WordRenderer(
    private val editor: Editor
) {
    private var highlightColor: Color = Color(238, 61, 17) // #EE3D11
    private var placeholder: String = "-"

    fun setHighlightColor(color: Color) {
        this.highlightColor = color
    }

    fun setPlaceholder(placeholder: String) {
        this.placeholder = placeholder
    }

    fun renderWord(
        word: Word,
        userInput: String,
        result: ValidationResult?,
        wordVisible: Boolean = true
    ): String {
        if (!wordVisible) {
            return placeholder.repeat(word.name.length)
        }

        return buildString {
            // Correct part (green)
            if (userInput.isNotEmpty()) {
                append(userInput)
            }

            // Remaining part
            val remaining = word.name.substring(userInput.length)
            if (remaining.isNotEmpty()) {
                if (result?.isCorrect == false) {
                    // Wrong character - red
                    append(remaining.first())
                } else {
                    append(remaining)
                }
            }
        }
    }

    fun formatWithHighlight(
        word: Word,
        userInput: String,
        isError: Boolean
    ): Pair<String, TextAttributes?> {
        val attributes = if (isError) {
            TextAttributes().apply {
                foregroundColor = highlightColor
            }
        } else {
            null
        }

        return word.name to attributes
    }
}
```

**Step 2: 实现 EditorStickyLineProvider**

创建 `src/main/kotlin/com/qwerty/learner/ui/stickyline/EditorStickyLineProvider.kt`：

```kotlin
package com.qwerty.learner.ui.stickyline

import com.qwerty.learner.model.Word
import com.qwerty.learner.model.ValidationResult
import com.intellij.openapi.Disposable
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.Inlay
import com.intellij.openapi.editor.impl.EditorImpl
import com.intellij.openapi.editor.impl.InlayModelImpl
import com.intellij.openapi.project.Project
import java.awt.Font

class EditorStickyLineProvider(
    private val project: Project,
    private val editor: Editor
) : Disposable {

    private val renderer = WordRenderer(editor)
    private var currentInlay: Inlay<*>? = null
    private var wordVisible: Boolean = true

    override fun dispose() {
        clearWord()
    }

    fun showWord(
        word: Word,
        userInput: String = "",
        result: ValidationResult? = null
    ) {
        clearWord()

        val displayText = if (wordVisible) {
            buildDisplayText(word, userInput, result)
        } else {
            "-".repeat(word.name.length)
        }

        val inlayModel = editor.inlayModel
        if (inlayModel is InlayModelImpl) {
            // Create inlay at the top of the editor
            val offset = 0
            currentInlay = inlayModel.addInlineElement(
                offset,
                true,
                WordInlayRenderer(displayText, editor)
            )
        }
    }

    fun updateWord(
        word: Word,
        userInput: String,
        result: ValidationResult?
    ) {
        showWord(word, userInput, result)
    }

    fun clearWord() {
        currentInlay?.dispose()
        currentInlay = null
    }

    fun setWordVisible(visible: Boolean) {
        this.wordVisible = visible
    }

    private fun buildDisplayText(
        word: Word,
        userInput: String,
        result: ValidationResult?
    ): String {
        return buildString {
            // Correct input
            if (userInput.isNotEmpty()) {
                append(userInput)
            }

            // Remaining
            val remaining = word.name.substring(userInput.length)
            if (remaining.isNotEmpty()) {
                append(remaining)
            }
        }
    }

    private class WordInlayRenderer(
        private val text: String,
        private val editor: Editor
    ) : com.intellij.openapi.editor.Inlay<WordInlayRenderer> {

        override fun getText(): String = text

        override fun getWidth(): Int {
            val fontMetrics = editor.component.getFontMetrics(editor.font)
            return fontMetrics.stringWidth(text)
        }

        override fun getHeight(): Int {
            return editor.lineHeight
        }

        override fun getRenderer(): WordInlayRenderer = this
    }
}
```

**Step 3: 提交**

```bash
git add .
git commit -m "feat: implement editor sticky line for word display

- Render word at top of editor using inlay
- Support word visibility toggle
- Highlight user input progress"
```

---

### Task 10: 实现状态指示器面板

**Files:**
- Create: `src/main/kotlin/com/qwerty/learner/ui/panel/TypingIndicatorPanel.kt`

**Step 1: 实现状态面板**

创建 `src/main/kotlin/com/qwerty/learner/ui/panel/TypingIndicatorPanel.kt`：

```kotlin
package com.qwerty.learner.ui.panel

import com.intellij.openapi.Disposable
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.SimpleToolWindowPanel
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBProgressBar
import java.awt.BorderLayout
import java.awt.FlowLayout
import javax.swing.JPanel

class TypingIndicatorPanel(
    private val project: Project
) : SimpleToolWindowPanel(false, true), Disposable {

    private val statusLabel = JBLabel("就绪")
    private val wordLabel = JBLabel("")
    private val progressBar = JBProgressBar(0, 100)

    init {
        initComponents()
    }

    private fun initComponents() {
        val topPanel = JPanel(FlowLayout(FlowLayout.LEFT)).apply {
            add(statusLabel)
        }

        val centerPanel = JPanel(BorderLayout()).apply {
            add(wordLabel, BorderLayout.CENTER)
            add(progressBar, BorderLayout.SOUTH)
        }

        setContent(centerPanel)
        setToolbar(topPanel)
    }

    fun setStatus(text: String) {
        statusLabel.text = text
    }

    fun setWord(word: String) {
        wordLabel.text = word
    }

    fun setProgress(value: Int) {
        progressBar.value = value
    }

    override fun dispose() {
        // Cleanup if needed
    }

    class Factory : ToolWindowFactory {
        override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
            val panel = TypingIndicatorPanel(project)
            val contentManager = toolWindow.contentManager
            val content = contentManager.factory.createContent(panel, "", false)
            contentManager.addContent(content)
        }
    }
}
```

**Step 2: 更新 plugin.xml 注册 Tool Window**

在 `plugin.xml` 的 `<extensions>` 中添加：

```xml
<toolWindow id="Qwerty Learner"
            factoryClass="com.qwerty.learner.ui.panel.TypingIndicatorPanel\$Factory"
            anchor="right"/>
```

**Step 3: 提交**

```bash
git add .
git commit -m "feat: add status indicator panel

- Display current status and word
- Show progress bar
- Register as tool window"
```

---

## 阶段 5: 事件处理和集成

### Task 11: 实现键盘事件处理器

**Files:**
- Create: `src/main/kotlin/com/qwerty/learner/engine/KeyboardHandler.kt`

**Step 1: 实现 KeyboardHandler**

创建 `src/main/kotlin/com/qwerty/learner/engine/KeyboardHandler.kt`：

```kotlin
package com.qwerty.learner.engine

import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.actionSystem.TypedActionHandler
import com.intellij.openapi.project.Project

class KeyboardHandler(
    private val project: Project,
    private val originalHandler: TypedActionHandler,
    private val typingEngine: TypingEngine
) : TypedActionHandler {

    override fun execute(editor: Editor, char: Char, context: DataContext) {
        val state = typingEngine.getState()

        if (state == com.qwerty.learner.model.TypingState.ACTIVE) {
            // Handle typing practice
            val result = typingEngine.handleKeyPress(char)

            if (result.isComplete) {
                typingEngine.onWordComplete()
            } else if (!result.isCorrect) {
                typingEngine.clearInputAfterWrong()
            }

            // Don't insert character into editor
            return
        }

        // Default behavior
        originalHandler.execute(editor, char, context)
    }
}
```

**Step 2: 提交**

```bash
git add .
git commit -m "feat: implement keyboard event handler

- Intercept keyboard input when practicing
- Pass through to editor when not practicing"
```

---

### Task 12: 实现服务管理器

**Files:**
- Create: `src/main/kotlin/com/qwerty/learner/QwertyLearnerPlugin.kt`

**Step 1: 实现插件主类**

创建 `src/main/kotlin/com/qwerty/learner/QwertyLearnerPlugin.kt`：

```kotlin
package com.qwerty.learner

import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import com.qwerty.learner.engine.KeyboardHandler
import com.qwerty.learner.engine.TypingEngine
import com.qwerty.learner.manager.WordManager
import com.qwerty.learner.service.SoundPlayer
import com.qwerty.learner.service.UserPreferences
import com.qwerty.learner.ui.stickyline.EditorStickyLineProvider

@Service(Service.Level.PROJECT)
class QwertyLearnerPlugin(private val project: Project) {

    private val preferences = project.service<UserPreferences>()
    private val wordManager = WordManager(project)
    private val typingEngine = TypingEngine(project, wordManager)
    private val soundPlayer = project.service<SoundPlayer>()

    private val stickyLineProviders = mutableMapOf<com.intellij.openapi.editor.Editor, EditorStickyLineProvider>()

    fun startTyping(editor: com.intellij.openapi.editor.Editor) {
        typingEngine.start()
        val provider = EditorStickyLineProvider(project, editor)
        stickyLineProviders[editor] = provider

        val word = typingEngine.getCurrentWord()
        if (word != null) {
            provider.showWord(word)
        }
    }

    fun pauseTyping() {
        typingEngine.pause()
        stickyLineProviders.values.forEach { it.clearWord() }
    }

    fun stopTyping() {
        typingEngine.stop()
        stickyLineProviders.values.forEach { it.clearWord() }
        stickyLineProviders.clear()
    }

    fun handleKeyPress(char: Char): com.qwerty.learner.model.ValidationResult {
        val result = typingEngine.handleKeyPress(char)

        if (result.isComplete) {
            soundPlayer.playCorrectSound()
            typingEngine.onWordComplete()
            updateDisplay()
        } else if (!result.isCorrect) {
            soundPlayer.playWrongSound()
        } else if (preferences.keySound) {
            soundPlayer.playKeyPressSound()
        }

        return result
    }

    private fun updateDisplay() {
        val word = typingEngine.getCurrentWord() ?: return
        val input = typingEngine.getUserInput()

        stickyLineProviders.values.forEach { provider ->
            provider.updateWord(word, input, null)
        }
    }

    fun getTypingEngine() = typingEngine
    fun getWordManager() = wordManager

    companion object {
        fun getInstance(project: Project): QwertyLearnerPlugin {
            return project.service()
        }
    }
}
```

**Step 2: 提交**

```bash
git add .
git commit -m "feat: implement plugin service manager

- Integrate all components
- Manage typing session lifecycle
- Coordinate between engine, UI, and services"
```

---

## 阶段 6: 配置和持久化

### Task 13: 实现用户配置服务

**Files:**
- Create: `src/main/kotlin/com/qwerty/learner/service/UserPreferences.kt`

**Step 1: 实现配置服务**

创建 `src/main/kotlin/com/qwerty/learner/service/UserPreferences.kt`：

```kotlin
package com.qwerty.learner.service

import com.intellij.openapi.components.Service
import com.intellij.openapi.components.SimplePersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage

@State(
    name = "QwertyLearnerSettings",
    storages = [Storage("qwerty-learner.xml")]
)
@Service(Service.Level.APPLICATION)
class UserPreferences : SimplePersistentStateComponent<UserPreferences.State>(State()) {

    data class State(
        var dictionary: String = "cet4",
        var chapter: Int = 1,
        var chapterLength: Int = 20,
        var wordVisibility: Boolean = true,
        var keySound: Boolean = true,
        var voiceType: String = "us",
        var highlightWrongColor: String = "#EE3D11",
        var highlightWrongDelay: Int = 400,
        var placeholder: String = "-",
        var randomMode: Boolean = false,
        var chapterCycle: Boolean = false,
        var wordExerciseTime: Int = 1,
        var readOnlyInterval: Int = 5000
    )
}
```

**Step 2: 提交**

```bash
git add .
git commit -m "feat: implement user preferences service

- Persistent configuration with SimplePersistentStateComponent
- Store all plugin settings"
```

---

### Task 14: 实现配置界面

**Files:**
- Create: `src/main/kotlin/com/qwerty/learner/ui/settings/QwertyLearnerConfigurable.kt`
- Create: `src/main/kotlin/com/qwerty/learner/ui/settings/SettingsPanel.kt`

**Step 1: 实现 SettingsPanel**

创建 `src/main/kotlin/com/qwerty/learner/ui/settings/SettingsPanel.kt`：

```kotlin
package com.qwerty.learner.ui.settings

import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextField
import com.intellij.ui.TitledSeparator
import java.awt.BorderLayout
import java.awt.GridLayout
import javax.swing.JPanel

class SettingsPanel(private val state: com.qwerty.learner.service.UserPreferences.State) : JPanel() {

    private val keySoundCheckBox = JBCheckBox("键盘音效", state.keySound)
    private val wordVisibilityCheckBox = JBCheckBox("显示单词", state.wordVisibility)
    private val randomModeCheckBox = JBCheckBox("随机模式", state.randomMode)
    private val chapterCycleCheckBox = JBCheckBox("章节循环", state.chapterCycle)
    private val placeholderField = JBTextField(state.placeholder)
    private val wrongColorField = JBTextField(state.highlightWrongColor)
    private val wrongDelayField = JBTextField(state.highlightWrongDelay.toString())

    init {
        layout = BorderLayout()
        add(createMainPanel(), BorderLayout.CENTER)
    }

    private fun createMainPanel(): JPanel {
        val panel = JPanel GridLayout(0, 2)
        panel.border = com.intellij.ui.util.SimpleWindowResizeListener(10)

        // 基本设置
        panel.add(TitledSeparator("基本设置"))
        panel.add(JPanel())

        panel.add(JBLabel("键盘音效:"))
        panel.add(keySoundCheckBox)

        panel.add(JBLabel("显示单词:"))
        panel.add(wordVisibilityCheckBox)

        panel.add(JBLabel("随机模式:"))
        panel.add(randomModeCheckBox)

        panel.add(JBLabel("章节循环:"))
        panel.add(chapterCycleCheckBox)

        // 高级设置
        panel.add(TitledSeparator("高级设置"))
        panel.add(JPanel())

        panel.add(JBLabel("占位符:"))
        panel.add(placeholderField)

        panel.add(JBLabel("错误颜色:"))
        panel.add(wrongColorField)

        panel.add(JBLabel("错误延迟 (ms):"))
        panel.add(wrongDelayField)

        return panel
    }

    fun applyTo(state: com.qwerty.learner.service.UserPreferences.State) {
        state.keySound = keySoundCheckBox.isSelected
        state.wordVisibility = wordVisibilityCheckBox.isSelected
        state.randomMode = randomModeCheckBox.isSelected
        state.chapterCycle = chapterCycleCheckBox.isSelected
        state.placeholder = placeholderField.text
        state.highlightWrongColor = wrongColorField.text
        state.highlightWrongDelay = wrongDelayField.text.toIntOrNull() ?: 400
    }

    fun reset() {
        keySoundCheckBox.isSelected = state.keySound
        wordVisibilityCheckBox.isSelected = state.wordVisibility
        randomModeCheckBox.isSelected = state.randomMode
        chapterCycleCheckBox.isSelected = state.chapterCycle
        placeholderField.text = state.placeholder
        wrongColorField.text = state.highlightWrongColor
        wrongDelayField.text = state.highlightWrongDelay.toString()
    }
}
```

**Step 2: 实现 Configurable**

创建 `src/main/kotlin/com/qwerty/learner/ui/settings/QwertyLearnerConfigurable.kt`：

```kotlin
package com.qwerty.learner.ui.settings

import com.intellij.openapi.options.Configurable
import com.intellij.openapi.components.service
import javax.swing.JComponent

class QwertyLearnerConfigurable : Configurable {

    private var settingsPanel: SettingsPanel? = null
    private val preferences = service<com.qwerty.learner.service.UserPreferences>()

    override fun getDisplayName(): String = "Qwerty Learner"

    override fun createComponent(): JComponent {
        settingsPanel = SettingsPanel(preferences.state)
        return settingsPanel!!
    }

    override fun isModified(): Boolean {
        val panel = settingsPanel ?: return false
        val state = preferences.state

        return panel.keySoundCheckBox.isSelected != state.keySound ||
                panel.wordVisibilityCheckBox.isSelected != state.wordVisibility ||
                panel.randomModeCheckBox.isSelected != state.randomMode ||
                panel.chapterCycleCheckBox.isSelected != state.chapterCycle
    }

    override fun apply() {
        settingsPanel?.applyTo(preferences.state)
    }

    override fun reset() {
        settingsPanel?.reset()
    }
}
```

**Step 3: 提交**

```bash
git add .
git commit -m "feat: implement settings UI

- Add configurable panel in IDE settings
- Support all user preferences
- Apply and reset functionality"
```

---

## 阶段 7: 动作和命令

### Task 15: 实现切换动作

**Files:**
- Create: `src/main/kotlin/com/qwerty/learner/action/ToggleAction.kt`

**Step 1: 实现 ToggleAction**

创建 `src/main/kotlin/com/qwerty/learner/action/ToggleAction.kt`：

```kotlin
package com.qwerty.learner.action

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.project.Project
import com.qwerty.learner.QwertyLearnerPlugin

class ToggleAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return

        val plugin = QwertyLearnerPlugin.getInstance(project)
        val engine = plugin.getTypingEngine()

        when (engine.getState()) {
            com.qwerty.learner.model.TypingState.IDLE,
            com.qwerty.learner.model.TypingState.PAUSED -> {
                plugin.startTyping(editor)
                showNotification(project, "开始练习", "打字练习已启动")
            }
            com.qwerty.learner.model.TypingState.ACTIVE -> {
                plugin.pauseTyping()
                showNotification(project, "暂停练习", "打字练习已暂停")
            }
        }
    }

    override fun update(e: AnActionEvent) {
        val project = e.project
        val editor = e.getData(CommonDataKeys.EDITOR)

        e.presentation.isEnabledAndVisible = project != null && editor != null
    }

    private fun showNotification(project: Project, title: String, content: String) {
        com.intellij.notification.NotificationGroupManager.getInstance()
            .getNotificationGroup("Qwerty Learner")
            .createNotification(content, com.intellij.notification.NotificationType.INFORMATION)
            .setSubtitle(title)
            .notify(project)
    }
}
```

**Step 2: 更新 plugin.xml 添加通知组**

在 `plugin.xml` 的 `<extensions>` 中添加：

```xml
<notificationGroup id="Qwerty Learner" displayType="BALLOON"/>
```

**Step 3: 提交**

```bash
git add .
git commit -m "feat: implement toggle action

- Start or pause typing practice
- Show notifications for state changes"
```

---

### Task 16: 实现词典和章节切换动作

**Files:**
- Create: `src/main/kotlin/com/qwerty/learner/action/ChangeDictionaryAction.kt`
- Create: `src/main/kotlin/com/qwerty/learner/action/ChangeChapterAction.kt`

**Step 1: 实现词典切换**

创建 `src/main/kotlin/com/qwerty/learner/action/ChangeDictionaryAction.kt`：

```kotlin
package com.qwerty.learner.action

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.qwerty.learner.QwertyLearnerPlugin

class ChangeDictionaryAction : AnAction("Change Dictionary") {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val plugin = QwertyLearnerPlugin.getInstance(project)
        val wordManager = plugin.getWordManager()

        val dictionaries = wordManager.getAvailableDictionaries()
        val current = wordManager.currentDictionary

        JBPopupFactory.getInstance()
            .createPopupChooserBuilder(dictionaries.map { it.toString() })
            .setTitle("Select Dictionary")
            .setSelectedItem(current)
            .setItemChosenCallback { selected ->
                if (wordManager.loadDictionary(selected)) {
                    showNotification(project, "词典已切换", "当前词典: $selected")
                }
            }
            .createPopup()
            .showInFocusCenter()
    }

    private fun showNotification(project: Project, title: String, content: String) {
        com.intellij.notification.NotificationGroupManager.getInstance()
            .getNotificationGroup("Qwerty Learner")
            .createNotification(content, com.intellij.notification.NotificationType.INFORMATION)
            .setSubtitle(title)
            .notify(project)
    }
}
```

**Step 2: 实现章节切换**

创建 `src/main/kotlin/com/qwerty/learner/action/ChangeChapterAction.kt`：

```kotlin
package com.qwerty.learner.action

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.qwerty.learner.QwertyLearnerPlugin

class ChangeChapterAction : AnAction("Change Chapter") {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val plugin = QwertyLearnerPlugin.getInstance(project)
        val wordManager = plugin.getWordManager()

        val totalChapters = wordManager.getTotalChapters()
        val currentChapter = wordManager.getCurrentChapter()
        val chapters = (1..totalChapters).map { "Chapter $it" }.toList()

        JBPopupFactory.getInstance()
            .createPopupChooserBuilder(chapters)
            .setTitle("Select Chapter")
            .setSelectedItem("Chapter $currentChapter")
            .setItemChosenCallback { selected ->
                val chapterNum = selected.removePrefix("Chapter ").toInt()
                if (wordManager.loadChapter(chapterNum)) {
                    showNotification(project, "章节已切换", "当前章节: $selected")
                }
            }
            .createPopup()
            .showInFocusCenter()
    }

    private fun showNotification(project: Project, title: String, content: String) {
        com.intellij.notification.NotificationGroupManager.getInstance()
            .getNotificationGroup("Qwerty Learner")
            .createNotification(content, com.intellij.notification.NotificationType.INFORMATION)
            .setSubtitle(title)
            .notify(project)
    }
}
```

**Step 3: 提交**

```bash
git add .
git commit -m "feat: implement dictionary and chapter change actions

- Switch between dictionaries
- Navigate to specific chapters
- Popup menu selection UI"
```

---

## 阶段 8: 音效支持

### Task 17: 实现音效播放器

**Files:**
- Create: `src/main/kotlin/com/qwerty/learner/service/SoundPlayer.kt`
- Create: `src/main/resources/sounds/keypress.mp3` (需要添加实际音频文件)
- Create: `src/main/resources/sounds/correct.mp3`
- Create: `src/main/resources/sounds/wrong.mp3`

**Step 1: 实现 SoundPlayer**

创建 `src/main/kotlin/com/qwerty/learner/service/SoundPlayer.kt`：

```kotlin
package com.qwerty.learner.service

import com.intellij.openapi.components.Service
import java.io.InputStream
import javax.sound.sampled.*

@Service(Service.Level.PROJECT)
class SoundPlayer {

    private var enabled: Boolean = true

    fun setEnabled(enabled: Boolean) {
        this.enabled = enabled
    }

    fun playKeyPressSound() {
        if (!enabled) return
        playSound("/sounds/keypress.mp3")
    }

    fun playCorrectSound() {
        if (!enabled) return
        playSound("/sounds/correct.mp3")
    }

    fun playWrongSound() {
        if (!enabled) return
        playSound("/sounds/wrong.mp3")
    }

    private fun playSound(resourcePath: String) {
        try {
            val inputStream = this::class.java.getResourceAsStream(resourcePath) ?: return
            val audioStream = AudioSystem.getAudioInputStream(inputStream)
            val clip = AudioSystem.getClip()
            clip.open(audioStream)
            clip.start()
        } catch (e: Exception) {
            // Silently fail if sound files are missing
            e.printStackTrace()
        }
    }
}
```

**注意：** 由于 MP3 格式可能不被 Java 内置支持，可以使用 WAV 格式或使用第三方库。这里简化为 WAV：

```kotlin
private fun playSound(resourcePath: String) {
    try {
        val inputStream = this::class.java.getResourceAsStream(resourcePath) ?: return
        val audioStream = AudioSystem.getAudioInputStream(inputStream)
        val clip = AudioSystem.getClip()
        clip.open(audioStream)
        clip.start()
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
```

**Step 2: 添加占位音频文件**

创建空白的音频文件（实际项目中需要真实的音频文件）：

```bash
# This is a placeholder - real audio files should be added
touch src/main/resources/sounds/keypress.wav
touch src/main/resources/sounds/correct.wav
touch src/main/resources/sounds/wrong.wav
```

**Step 3: 提交**

```bash
git add .
git commit -m "feat: implement sound player service

- Play keyboard, correct, and wrong sounds
- Placeholder audio files (to be replaced)"
```

---

## 阶段 9: 测试和文档

### Task 18: 完善测试覆盖率

**Files:**
- Modify: 所有已创建的测试文件

**Step 1: 运行所有测试**

运行：`./gradlew test`
期望：大多数测试通过，查看报告识别缺失的测试

**Step 2: 添加缺失的测试**

根据测试报告，添加遗漏的测试用例

**Step 3: 检查测试覆盖率**

运行：`./gradlew test jacocoTestReport`
期望：生成覆盖率报告

**Step 4: 提交**

```bash
git add .
git commit -m "test: improve test coverage

- Add missing test cases
- Improve coverage to >80%"
```

---

### Task 19: 编写 README

**Files:**
- Create: `README.md`

**Step 1: 创建 README**

```bash
cat > README.md << 'EOF'
# Qwerty Learner for IntelliJ IDEA

> 为键盘工作者设计的单词记忆与英语肌肉记忆锻炼软件

[![Version](https://img.shields.io/jetbrains/plugin/v/PLUGIN_ID.svg)](https://plugins.jetbrains.com/plugin/PLUGIN_ID)
[![Downloads](https://img.shields.io/jetbrains/plugin/d/PLUGIN_ID.svg)](https://plugins.jetbrains.com/plugin/PLUGIN_ID)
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

1. 打开 IntelliJ IDEA
2. 进入 `Settings` → `Plugins`
3. 搜索 "Qwerty Learner"
4. 点击 `Install`

## 🎛 使用说明

### 快捷键

| 功能 | macOS | Windows/Linux |
|------|-------|---------------|
| 启动/暂停 | ⌃ ⇧ Q | ⇧ ⌥ Q |
| 章节循环 | ⌃ ⇧ C | ⇧ ⌥ C |

### 基本用法

1. 打开任意文件
2. 按 `Control+Shift+Q` (Mac) 或 `Shift+Alt+Q` (Win) 启动练习
3. 单词会显示在编辑器顶部
4. 开始打字，插件会实时校验你的输入
5. 再次按快捷键暂停

### 配置

在 `Settings` → `Tools` → `Qwerty Learner` 中配置：

- 键盘音效
- 单词可见性（默写模式）
- 错误高亮颜色
- 占位符样式
- 随机模式
- 章节循环

### 切换词库

通过 `Tools` 菜单或命令面板（⌘ ⇧ P / ⌃ ⇧ P）：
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

## 📝 许可证

[MIT License](LICENSE)

## 🙏 致谢

- [Qwerty Learner VSCode](https://github.com/RealKai42/qwerty-learner-vscode) - 原始项目灵感
- 所有贡献者

## 📮 反馈

- [GitHub Issues](https://github.com/yourusername/qwerty-learner-idea/issues)
- Email: your@email.com
EOF
```

**Step 2: 提交**

```bash
git add .
git commit -m "docs: add comprehensive README

- Feature overview
- Installation and usage instructions
- Development guide"
```

---

### Task 20: 创建 CHANGELOG

**Files:**
- Create: `CHANGELOG.md`

**Step 1: 创建 CHANGELOG**

```bash
cat > CHANGELOG.md << 'EOF'
# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- Initial release of Qwerty Learner for IntelliJ IDEA
- Core typing practice engine with real-time validation
- Multiple dictionary support (CET-4, CET-6, TOEFL, etc.)
- Chapter system with navigation
- Editor sticky line for word display
- Keyboard sound effects
- Settings panel with configuration options
- Toggle, change dictionary, and change chapter actions
- User preferences persistence

## [1.0.0] - 2026-01-18

### Added
- Initial release
- Basic typing practice functionality
- CET-4 and CET-6 dictionaries
- Word visibility toggle (dictation mode)
- Keyboard shortcut support (Ctrl+Shift+Q / Shift+Alt+Q)
- Error highlighting with configurable color
- Chapter cycle mode
- Random word order mode
EOF
```

**Step 2: 提交**

```bash
git add .
git commit -m "docs: add CHANGELOG

- Document version history
- Follow Keep a Changelog format"
```

---

## 阶段 10: 发布准备

### Task 21: 最终检查清单

**Step 1: 运行完整测试套件**

```bash
./gradlew clean build test
```

期望：所有测试通过，构建成功

**Step 2: 验证插件功能**

启动测试 IDE 并手动验证：
- ✓ 快捷键启动/暂停
- ✓ 单词正确显示
- ✓ 输入校验正确
- ✓ 词典切换
- ✓ 章节切换
- ✓ 配置保存和加载
- ✓ 通知显示

**Step 3: 检查插件包**

运行：`./gradlew buildPlugin`
期望：生成 `build/distributions/qwerty-learner-idea-1.0.0.zip`

**Step 4: 提交最终版本**

```bash
git add .
git commit -m "chore: prepare for v1.0.0 release

- All tests passing
- Manual testing completed
- Plugin package verified"
```

---

### Task 22: 创建 GitHub Release

**Step 1: 创建标签**

```bash
git tag -a v1.0.0 -m "Release v1.0.0"
git push origin v1.0.0
```

**Step 2: 构建发布包**

```bash
./gradlew buildPlugin
```

**Step 3: 上传到 JetBrains Marketplace（手动）**

1. 访问 https://plugins.jetbrains.com/
2. 登录并上传插件包
3. 填写插件信息
4. 等待审核

**Step 4: 创建 GitHub Release**

在 GitHub 上创建 release，上传构建的插件包

---

## 总结

本实施计划包含 22 个任务，涵盖了从项目初始化到发布的完整流程：

1. ✅ 项目基础结构 (Tasks 1-3)
2. ✅ 数据模型和词库 (Tasks 4-7)
3. ✅ 核心打字引擎 (Task 8)
4. ✅ UI 组件 (Tasks 9-10)
5. ✅ 事件处理和集成 (Tasks 11-12)
6. ✅ 配置和持久化 (Tasks 13-14)
7. ✅ 动作和命令 (Tasks 15-16)
8. ✅ 音效支持 (Task 17)
9. ✅ 测试和文档 (Tasks 18-20)
10. ✅ 发布准备 (Tasks 21-22)

### 关键原则

- **TDD**: 测试先行，频繁重构
- **DRY**: 避免重复代码
- **YAGNI**: 只实现必需的功能
- **频繁提交**: 每个小任务都提交

### 下一步

选择执行方式：
1. **Subagent-Driven** - 在当前会话中使用 superpowers:subagent-driven-development
2. **Parallel Session** - 在新会话中使用 superpowers:executing-plans
