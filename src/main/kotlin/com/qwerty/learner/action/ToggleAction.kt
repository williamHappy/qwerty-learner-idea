package com.qwerty.learner.action

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.project.Project
import com.qwerty.learner.QwertyLearnerPlugin

class ToggleAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return

        val plugin = QwertyLearnerPlugin.getInstance(project)
        val engine = plugin.getTypingEngine()

        when (engine.getState()) {
            com.qwerty.learner.model.TypingState.IDLE,
            com.qwerty.learner.model.TypingState.PAUSED -> {
                plugin.startTyping(editor)
                showNotification(project, "开始练习", "打字练习已启动")
            }
            com.qwerty.learner.model.TypingState.ACTIVE -> {
                plugin.pauseTyping()
                showNotification(project, "暂停练习", "打字练习已暂停")
            }
        }
    }

    override fun update(e: AnActionEvent) {
        val project = e.project
        val editor = e.getData(CommonDataKeys.EDITOR)

        e.presentation.isEnabledAndVisible = project != null && editor != null
    }

    private fun showNotification(project: Project, title: String, content: String) {
        com.intellij.notification.NotificationGroupManager.getInstance()
            .getNotificationGroup("Qwerty Learner")
            ?.createNotification(content, com.intellij.notification.NotificationType.INFORMATION)
            ?.setSubtitle(title)
            ?.notify(project)
    }
}
