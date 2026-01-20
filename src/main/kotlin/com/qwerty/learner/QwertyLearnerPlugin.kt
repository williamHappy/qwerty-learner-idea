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
        } else if (preferences.state.keySound) {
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
