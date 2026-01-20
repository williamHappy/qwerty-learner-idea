package com.qwerty.learner.model

import kotlinx.serialization.Serializable

@Serializable
data class Word(
    val name: String,
    val phonetic: String? = null,
    val trans: String,
    val usSpeech: String? = null,
    val ukSpeech: String? = null
) {
    val length: Int
        get() = name.length
}
