package com.qwerty.learner.model

import kotlinx.serialization.Serializable

@Serializable
data class Dictionary(
    val name: String,
    val description: String,
    val words: List<Word>
) {
    val size: Int
        get() = words.size

    fun getChapter(startIndex: Int, length: Int): List<Word> {
        val endIndex = minOf(startIndex + length, words.size)
        return if (startIndex < words.size) {
            words.subList(startIndex, endIndex)
        } else {
            emptyList()
        }
    }
}
