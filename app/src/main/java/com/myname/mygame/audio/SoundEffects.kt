package com.myname.mygame.audio

import android.media.AudioManager
import android.media.ToneGenerator

/**
 * Lightweight sound effect helper built with Android's ToneGenerator.
 * Plays clean arcade tones without needing external audio files.
 */
class SoundEffects {

    private var toneGenerator: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 65)
    } catch (_: RuntimeException) {
        null
    }

    /** Plays a short bright beep when the player taps the moving ball. */
    fun playTap(soundEnabled: Boolean) {
        if (!soundEnabled) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 60)
        } catch (_: RuntimeException) {
            // Ignore audio hardware failures on emulators without sound
        }
    }

    /** Plays a pleasant chime when a 30-second game round finishes. */
    fun playGameOver(soundEnabled: Boolean) {
        if (!soundEnabled) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 180)
        } catch (_: RuntimeException) {
            // Ignore audio hardware failures
        }
    }

    /** Releases native audio resources when the activity is destroyed. */
    fun release() {
        try {
            toneGenerator?.release()
        } catch (_: RuntimeException) {
            // Ignore release errors
        } finally {
            toneGenerator = null
        }
    }
}
