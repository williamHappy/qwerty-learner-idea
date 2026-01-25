package com.qwerty.learner.manager

import com.qwerty.learner.model.Dictionary
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.io.File

class DictionaryRepository {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun loadDictionary(filePath: String): Dictionary? {
        return try {
            val file = File(filePath)
            if (!file.exists()) return null

            val content = file.readText()
            json.decodeFromString<Dictionary>(content)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun loadBundledDictionary(name: String): Dictionary? {
        return try {
            val resourcePath = "/dictionaries/$name.json"
            val content = this::class.java.getResourceAsStream(resourcePath)?.bufferedReader()?.readText()
                ?: return null

            json.decodeFromString<Dictionary>(content)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun getAvailableDictionaries(): List<String> {
        return try {
            val resource = this::class.java.getResource("/dictionaries")
                ?: return emptyList()

            File(resource.toURI())
                .listFiles()
                ?.filter { it.extension == "json" }
                ?.map { it.nameWithoutExtension }
                ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
