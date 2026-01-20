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
