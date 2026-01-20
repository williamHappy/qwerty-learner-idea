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
        wordManager.loadChapter(1)

        assertEquals(1, wordManager.getCurrentChapter())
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
