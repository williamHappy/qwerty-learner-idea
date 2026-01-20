package com.qwerty.learner.service

import com.intellij.openapi.components.Service
import java.io.InputStream
import javax.sound.sampled.*

@Service(Service.Level.PROJECT)
class SoundPlayer {

    private var enabled: Boolean = true

    fun setEnabled(enabled: Boolean) {
        this.enabled = enabled
    }

    fun playKeyPressSound() {
        if (!enabled) return
        playSound("/sounds/keypress.wav")
    }

    fun playCorrectSound() {
        if (!enabled) return
        playSound("/sounds/correct.wav")
    }

    fun playWrongSound() {
        if (!enabled) return
        playSound("/sounds/wrong.wav")
    }

    private fun playSound(resourcePath: String) {
        try {
            val inputStream = this::class.java.getResourceAsStream(resourcePath) ?: return
            val audioStream = AudioSystem.getAudioInputStream(inputStream)
            val clip = AudioSystem.getClip()
            clip.open(audioStream)
            clip.start()
        } catch (e: Exception) {
            // Silently fail if sound files are missing
            e.printStackTrace()
        }
    }
}
