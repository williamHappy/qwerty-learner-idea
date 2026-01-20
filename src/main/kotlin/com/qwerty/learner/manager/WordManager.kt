package com.qwerty.learner.manager

import com.qwerty.learner.model.Dictionary
import com.qwerty.learner.model.Word
import com.intellij.openapi.project.Project

class WordManager(
    private val project: Project,
    private val repository: DictionaryRepository = DictionaryRepository()
) {
    private var currentDictionaryData: Dictionary? = null
    var currentDictionary: String = "cet4"
        private set

    private var currentChapter: Int = 1
    private var chapterLength: Int = 20
    private var currentChapterWords: List<Word> = emptyList()
    private var wordIndex: Int = 0
    private var randomMode: Boolean = false
    private var cycleMode: Boolean = false

    init {
        loadDictionary(currentDictionary)
    }

    fun loadDictionary(name: String): Boolean {
        val dict = repository.loadBundledDictionary(name)
        return if (dict != null) {
            currentDictionaryData = dict
            currentDictionary = name
            currentChapter = 1
            loadChapter(1)
            true
        } else {
            false
        }
    }

    fun loadChapter(chapter: Int): Boolean {
        val dict = currentDictionaryData ?: return false
        val startIndex = (chapter - 1) * chapterLength

        if (startIndex >= dict.words.size) {
            return if (cycleMode) {
                loadChapter(1)
            } else {
                false
            }
        }

        currentChapter = chapter
        currentChapterWords = dict.getChapter(startIndex, chapterLength)
        wordIndex = 0

        return true
    }

    fun setChapterLength(length: Int) {
        chapterLength = length.coerceAtLeast(1)
    }

    fun setRandomMode(enabled: Boolean) {
        randomMode = enabled
    }

    fun setCycleMode(enabled: Boolean) {
        cycleMode = enabled
    }

    fun getNextWord(): Word? {
        if (currentChapterWords.isEmpty()) return null

        val word = if (randomMode) {
            currentChapterWords.random()
        } else {
            if (wordIndex >= currentChapterWords.size) {
                // End of chapter
                if (cycleMode) {
                    wordIndex = 0
                    currentChapterWords[wordIndex]
                } else {
                    return null
                }
            } else {
                currentChapterWords[wordIndex]
            }.also { wordIndex++ }
        }

        return word
    }

    fun getCurrentWord(): Word? {
        return if (wordIndex > 0 && wordIndex <= currentChapterWords.size) {
            currentChapterWords[wordIndex - 1]
        } else {
            null
        }
    }

    fun resetChapter() {
        wordIndex = 0
    }

    fun getAvailableDictionaries(): List<String> {
        return repository.getAvailableDictionaries()
    }

    fun getCurrentChapter(): Int = currentChapter

    fun getTotalChapters(): Int {
        val dict = currentDictionaryData ?: return 0
        return (dict.words.size + chapterLength - 1) / chapterLength
    }
}
