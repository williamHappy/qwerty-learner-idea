package com.qwerty.learner.engine

import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.actionSystem.TypedActionHandler
import com.intellij.openapi.project.Project
import com.intellij.openapi.actionSystem.DataContext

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
