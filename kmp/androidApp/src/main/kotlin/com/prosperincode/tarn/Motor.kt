package com.prosperincode.tarn

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import androidx.annotation.RequiresApi

/** Short vibrations under the thumb. They follow the phone's own setting for touch vibration. */
class Motor(private val context: Context) {
    private val vibrator = if (Build.VERSION.SDK_INT >= 31) {
        context.getSystemService(VibratorManager::class.java).defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Vibrator::class.java)
    }
    private val able = vibrator.hasVibrator()

    /* every length the game uses, made before play starts */
    private val once = List(LONGEST) { VibrationEffect.createOneShot(it + 1L, VibrationEffect.DEFAULT_AMPLITUDE) }

    /** Vibrates for [on] milliseconds. With [again], it then waits for [off] and vibrates once more. */
    fun buzz(on: Int, off: Int = 0, again: Int = 0) {
        if (!able) return
        val effect = if (again == 0) once[on.coerceIn(1, LONGEST) - 1] else VibrationEffect.createWaveform(longArrayOf(0, on.toLong(), off.toLong(), again.toLong()), -1)
        if (Build.VERSION.SDK_INT >= 33) {
            vibrator.vibrate(effect, Touch.now)
        } else @Suppress("DEPRECATION") {
            /* older versions leave this check to the app */
            if (Settings.System.getInt(context.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) != 0) vibrator.vibrate(effect, OLD_TOUCH)
        }
    }

    /** On its own, because older phones do not have this class. */
    @RequiresApi(33)
    private object Touch {
        val now: VibrationAttributes = VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH)
    }

    private companion object {
        const val LONGEST = 24
        val OLD_TOUCH: AudioAttributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
    }
}
