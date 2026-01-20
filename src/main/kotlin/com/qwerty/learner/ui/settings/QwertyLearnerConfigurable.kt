package com.qwerty.learner.ui.settings

import com.intellij.openapi.options.Configurable
import com.intellij.openapi.components.service
import javax.swing.JComponent

class QwertyLearnerConfigurable : Configurable {

    private var settingsPanel: SettingsPanel? = null
    private val preferences = service<com.qwerty.learner.service.UserPreferences>()

    override fun getDisplayName(): String = "Qwerty Learner"

    override fun createComponent(): JComponent {
        settingsPanel = SettingsPanel(preferences.state)
        return settingsPanel!!
    }

    override fun isModified(): Boolean {
        val panel = settingsPanel ?: return false
        val state = preferences.state

        return panel.keySoundCheckBox.isSelected != state.keySound ||
                panel.wordVisibilityCheckBox.isSelected != state.wordVisibility ||
                panel.randomModeCheckBox.isSelected != state.randomMode ||
                panel.chapterCycleCheckBox.isSelected != state.chapterCycle
    }

    override fun apply() {
        settingsPanel?.applyTo(preferences.state)
    }

    override fun reset() {
        settingsPanel?.reset()
    }
}
