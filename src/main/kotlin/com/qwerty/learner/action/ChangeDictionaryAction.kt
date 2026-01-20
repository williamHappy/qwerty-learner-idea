package com.qwerty.learner.action

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.qwerty.learner.QwertyLearnerPlugin

class ChangeDictionaryAction : AnAction("Change Dictionary") {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val plugin = QwertyLearnerPlugin.getInstance(project)
        val wordManager = plugin.getWordManager()

        val dictionaries = wordManager.getAvailableDictionaries()
        val current = wordManager.currentDictionary

        JBPopupFactory.getInstance()
            .createPopupChooserBuilder(dictionaries.map { it.toString() })
            .setTitle("Select Dictionary")
            .setSelectedItem(current)
            .setItemChosenCallback { selected ->
                if (wordManager.loadDictionary(selected)) {
                    showNotification(project, "词典已切换", "当前词典: $selected")
                }
            }
            .createPopup()
            .showInFocusCenter()
    }

    private fun showNotification(project: Project, title: String, content: String) {
        com.intellij.notification.NotificationGroupManager.getInstance()
            .getNotificationGroup("Qwerty Learner")
            ?.createNotification(content, com.intellij.notification.NotificationType.INFORMATION)
            ?.setSubtitle(title)
            ?.notify(project)
    }
}
