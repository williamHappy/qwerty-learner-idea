package com.qwerty.learner.service

import com.intellij.openapi.components.Service
import com.intellij.openapi.components.SimplePersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage

@State(
    name = "QwertyLearnerSettings",
    storages = [Storage("qwerty-learner.xml")]
)
@Service(Service.Level.APPLICATION)
class UserPreferences : SimplePersistentStateComponent<UserPreferences.State>(State()) {

    data class State(
        var dictionary: String = "cet4",
        var chapter: Int = 1,
        var chapterLength: Int = 20,
        var wordVisibility: Boolean = true,
        var keySound: Boolean = true,
        var voiceType: String = "us",
        var highlightWrongColor: String = "#EE3D11",
        var highlightWrongDelay: Int = 400,
        var placeholder: String = "-",
        var randomMode: Boolean = false,
        var chapterCycle: Boolean = false,
        var wordExerciseTime: Int = 1,
        var readOnlyInterval: Int = 5000
    )
}
