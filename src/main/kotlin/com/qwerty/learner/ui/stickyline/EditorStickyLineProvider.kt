package com.qwerty.learner.ui.stickyline

import com.qwerty.learner.model.Word
import com.qwerty.learner.model.ValidationResult
import com.intellij.openapi.Disposable
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.Inlay
import com.intellij.openapi.editor.InlayModel
import com.intellij.openapi.editor.markup.TextAttributes
import com.intellij.openapi.editor.impl.EditorImpl
import com.intellij.openapi.editor.impl.InlayModelImpl
import com.intellij.openapi.project.Project
import java.awt.Font
import java.awt.Graphics
import java.awt.Rectangle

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
    ) : com.intellij.openapi.editor.EditorCustomElementRenderer {

        override fun paint(
            inlay: Inlay<*>,
            g: Graphics,
            targetRegion: Rectangle,
            textAttributes: TextAttributes
        ) {
            g.font = editor.component.font
            g.color = editor.colorsScheme.defaultForeground
            g.drawString(text, targetRegion.x, targetRegion.y + g.fontMetrics.ascent)
        }

        override fun calcWidthInPixels(inlay: Inlay<*>): Int {
            val fontMetrics = editor.component.getFontMetrics(editor.component.font)
            return fontMetrics.stringWidth(text)
        }
    }
}
