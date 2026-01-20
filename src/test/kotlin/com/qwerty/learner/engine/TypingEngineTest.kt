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
