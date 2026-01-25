package com.qwerty.learner.manager

import com.qwerty.learner.model.Dictionary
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
        // 配置默认的 mock 返回值，避免在构造函数中调用时出错
        val defaultDict = Dictionary(name = "cet4", description = "", words = emptyList())
        every { mockRepository.loadBundledDictionary(any()) } returns defaultDict

        wordManager = WordManager(mockProject, mockRepository)
    }

    @Test
    fun `should load dictionary on init`() {
        val testDict = Dictionary(
            name = "cet4",
            description = "CET4 dictionary",
            words = listOf(
                Word("hello", phonetic = null, trans = "你好"),
                Word("world", phonetic = null, trans = "世界")
            )
        )
        every { mockRepository.loadBundledDictionary("cet4") } returns testDict

        wordManager.loadDictionary("cet4")

        assertEquals("cet4", wordManager.currentDictionary)
        verify { mockRepository.loadBundledDictionary("cet4") }
    }

    @Test
    fun `should get chapter words`() {
        val words = (1..25).map { Word("word$it", phonetic = null, trans = "词$it") }
        val testDict = Dictionary(name = "test", description = "Test dictionary", words = words)
        every { mockRepository.loadBundledDictionary("test") } returns testDict

        wordManager.loadDictionary("test")
        wordManager.setChapterLength(10)
        wordManager.loadChapter(1)

        assertEquals(1, wordManager.getCurrentChapter())
    }

    @Test
    fun `should get next word`() {
        val testDict = Dictionary(
            name = "test",
            description = "Test dictionary",
            words = listOf(
                Word("hello", phonetic = null, trans = "你好"),
                Word("world", phonetic = null, trans = "世界")
            )
        )
        every { mockRepository.loadBundledDictionary("test") } returns testDict

        wordManager.loadDictionary("test")
        val word1 = wordManager.getNextWord()
        val word2 = wordManager.getNextWord()

        assertEquals("hello", word1?.name)
        assertEquals("world", word2?.name)
    }
}
