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
