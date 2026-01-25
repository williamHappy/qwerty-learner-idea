package com.qwerty.learner.service

import com.intellij.openapi.components.Service
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project

@State(
    name = "QwertyLearnerSettings",
    storages = [Storage("qwerty-learner.xml")]
)
@Service(Service.Level.APP)
class UserPreferences : PersistentStateComponent<UserPreferences.State> {

    private var myState = State()

    override fun getState(): State = myState

    override fun loadState(state: State) {
        myState = state
    }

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

    companion object {
        fun getInstance(): UserPreferences = service()
    }
}
