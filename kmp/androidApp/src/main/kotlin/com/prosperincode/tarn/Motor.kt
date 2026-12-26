package com.prosperincode.tarn

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import androidx.annotation.RequiresApi
import com.prosperincode.tarn.sound.Beat
import com.prosperincode.tarn.sound.Gap
import com.prosperincode.tarn.sound.Ready
import com.prosperincode.tarn.sound.Touch
import com.prosperincode.tarn.sound.Way

/**
 * What is felt under the thumb. It follows the phone's own setting for touch vibration. How, and every effect, is settled here once,
 * before play starts.
 */
class Motor(private val context: Context) {
    private val vibrator = if (Build.VERSION.SDK_INT >= 31) {
        context.getSystemService(VibratorManager::class.java).defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Vibrator::class.java)
    }
    val able = vibrator.hasVibrator()

    @SuppressLint("NewApi") // Way.of asks only on versions that have the question
    val way = Way.of(
        Build.VERSION.SDK_INT,
        beats = { vibrator.areAllPrimitivesSupported(*Beat.Kind.entries.map(::primitive).toIntArray()) },
        /* many phones cannot say. Then, and for a missing heavy click, Android has something of its own to put in its place */
        ready = { vibrator.areAllEffectsSupported(effect(Ready.TICK), effect(Ready.CLICK)) != Vibrator.VIBRATION_EFFECT_SUPPORT_NO },
    )

    @SuppressLint("NewApi") // the same
    private val effects = Touch.entries.map { t ->
        when (way) {
            Way.BEATS -> VibrationEffect.startComposition().apply { t.beats.forEach { addPrimitive(primitive(it.kind), it.strength, it.wait) } }.compose()
            Way.READY -> VibrationEffect.createPredefined(effect(t.ready))
            Way.PULSE -> if (t.pulse == 0) null else VibrationEffect.createOneShot(t.pulse.toLong(), VibrationEffect.DEFAULT_AMPLITUDE)
        }
    }
    private val gap = Gap()

    init {
        /* or it would be made by the first touch */
        if (Build.VERSION.SDK_INT >= 33) Newer.touch
    }

    /** Lets [touch] be felt, asked for at [now], in milliseconds since the phone started. */
    fun play(touch: Touch, now: Long) {
        val effect = effects[touch.ordinal]
        if (!able || effect == null || !gap.lets(touch, now)) return
        if (Build.VERSION.SDK_INT >= 33) {
            vibrator.vibrate(effect, Newer.touch)
        } else @Suppress("DEPRECATION") {
            /* older versions leave this check to the app */
            if (Settings.System.getInt(context.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) != 0) vibrator.vibrate(effect, OLD_TOUCH)
        }
    }

    /** On its own, because older phones do not have this class. */
    @RequiresApi(33)
    private object Newer {
        val touch: VibrationAttributes = VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH)
    }

    private companion object {
        val OLD_TOUCH: AudioAttributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()

        fun primitive(kind: Beat.Kind) = when (kind) {
            Beat.Kind.LOW_TICK -> VibrationEffect.Composition.PRIMITIVE_LOW_TICK
            Beat.Kind.TICK -> VibrationEffect.Composition.PRIMITIVE_TICK
            Beat.Kind.THUD -> VibrationEffect.Composition.PRIMITIVE_THUD
        }

        fun effect(ready: Ready) = when (ready) {
            Ready.TICK -> VibrationEffect.EFFECT_TICK
            Ready.CLICK -> VibrationEffect.EFFECT_CLICK
            Ready.HEAVY_CLICK -> VibrationEffect.EFFECT_HEAVY_CLICK
        }
    }
}
