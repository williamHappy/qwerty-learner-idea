package com.qwerty.learner.action

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.qwerty.learner.QwertyLearnerPlugin

class ChangeChapterAction : AnAction("Change Chapter") {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val plugin = QwertyLearnerPlugin.getInstance(project)
        val wordManager = plugin.getWordManager()

        val totalChapters = wordManager.getTotalChapters()
        val currentChapter = wordManager.getCurrentChapter()
        val chapters = (1..totalChapters).map { "Chapter $it" }.toList()

        JBPopupFactory.getInstance()
            .createPopupChooserBuilder(chapters)
            .setTitle("Select Chapter")
            .setSelectedItem("Chapter $currentChapter")
            .setItemChosenCallback { selected ->
                val chapterNum = selected.removePrefix("Chapter ").toInt()
                if (wordManager.loadChapter(chapterNum)) {
                    showNotification(project, "章节已切换", "当前章节: $selected")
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
