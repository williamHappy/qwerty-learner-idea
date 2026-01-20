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
                mapOf("name" to "hello", "trans" to "你好", "phonetic" to null, "usSpeech" to null, "ukSpeech" to null),
                mapOf("name" to "world", "trans" to "世界", "phonetic" to null, "usSpeech" to null, "ukSpeech" to null)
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
