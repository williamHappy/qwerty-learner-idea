package com.qwerty.learner.ui.panel

import com.intellij.openapi.Disposable
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.SimpleToolWindowPanel
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.components.JBLabel
import java.awt.BorderLayout
import java.awt.FlowLayout
import javax.swing.JComponent
import javax.swing.JPanel
import javax.swing.JProgressBar

class TypingIndicatorPanel(
    private val project: Project
) : SimpleToolWindowPanel(false, true), Disposable {

    private val statusLabel = JBLabel("就绪")
    private val wordLabel = JBLabel("")
    private val progressBar = JProgressBar(0, 100)

    init {
        initComponents()
    }

    private fun initComponents() {
        val topPanel = JPanel(FlowLayout(FlowLayout.LEFT)).apply {
            add(statusLabel)
        }

        val centerPanel = JPanel(BorderLayout()).apply {
            add(wordLabel, BorderLayout.CENTER)
            add(progressBar, BorderLayout.SOUTH)
        }

        setContent(centerPanel)
        setToolbar(topPanel)
    }

    fun setStatus(text: String) {
        statusLabel.text = text
    }

    fun setWord(word: String) {
        wordLabel.text = word
    }

    fun setProgress(value: Int) {
        progressBar.value = value
    }

    override fun dispose() {
        // Cleanup if needed
    }

    class Factory : ToolWindowFactory {
        override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
            val panel = TypingIndicatorPanel(project)
            val contentManager = toolWindow.contentManager
            val content = contentManager.factory.createContent(panel, "", false)
            contentManager.addContent(content)
        }
    }
}
