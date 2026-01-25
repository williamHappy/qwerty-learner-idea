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
        val panel = JPanel(java.awt.GridLayout(0, 2))
        panel.border = javax.swing.border.EmptyBorder(10, 10, 10, 10)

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

        panel.add(JBLabel("错误延迟:"))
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

    fun isModified(): Boolean {
        return keySoundCheckBox.isSelected != state.keySound ||
                wordVisibilityCheckBox.isSelected != state.wordVisibility ||
                randomModeCheckBox.isSelected != state.randomMode ||
                chapterCycleCheckBox.isSelected != state.chapterCycle ||
                placeholderField.text != state.placeholder ||
                wrongColorField.text != state.highlightWrongColor ||
                wrongDelayField.text != state.highlightWrongDelay.toString()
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
