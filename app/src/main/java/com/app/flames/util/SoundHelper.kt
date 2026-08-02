package com.app.flames.util

import android.content.Context
import android.media.MediaPlayer
import com.app.flames.R

class SoundHelper(private val context: Context) {
    private var player: MediaPlayer? = null

    fun playButtonSound() {
        playSound(R.raw.sbutton)
    }

    fun playErrorSound() {
        playSound(R.raw.wrong)
    }

    private fun playSound(resId: Int) {
        try {
            player?.release()
            player = MediaPlayer.create(context, resId)
            player?.setOnCompletionListener { mp -> mp.release() }
            player?.start()
        } catch (_: Exception) {
            // Best effort
        }
    }

    fun release() {
        try {
            player?.release()
            player = null
        } catch (_: Exception) {}
    }
}
