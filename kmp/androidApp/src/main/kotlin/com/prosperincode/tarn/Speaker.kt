package com.prosperincode.tarn

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Handler
import android.os.HandlerThread
import android.os.Process
import android.util.Log
import com.prosperincode.tarn.sound.Layer
import com.prosperincode.tarn.sound.Mixer
import com.prosperincode.tarn.sound.Note
import com.prosperincode.tarn.sound.SOUND_FILES
import com.prosperincode.tarn.sound.Senses
import com.prosperincode.tarn.sound.Timbre
import com.prosperincode.tarn.sound.Touch
import com.prosperincode.tarn.sound.readWav

/**
 * The phone's speaker and motor. The game's thread only leaves a note for [Mixer] or the [desk] and goes on.
 *
 * Everything is mixed into one stream that stays open while the game is on screen, so a sound never waits for a player to start.
 * SoundPool was the other choice. It cuts every sound at 1 MB, which is less than the drone, and starts a new player for each one.
 *
 * It plays only while the app is in front, the player has sound on, the phone is not on silent or vibrate, and no other app has
 * taken the sound over.
 */
class Speaker(private val context: Context) : Senses {
    private val audio = context.getSystemService(AudioManager::class.java)
    private val motor = Motor(context)
    private val thread = HandlerThread("Tarn senses").apply { start() }

    /** Whatever may take a moment is done here, one thing after another. */
    private val desk = Handler(thread.looper) { m ->
        motor.play(Touch.entries[m.what], m.getWhen())
        true
    }

    /* ---------- on the game's thread ---------- */

    @Volatile
    private var mixer: Mixer? = null

    @Volatile
    private var stream: Stream? = null

    @Volatile
    private var bed = Mixer.NONE

    override fun play(note: Note, wait: Float) {
        if (stream != null) mixer?.play(note, wait)
    }

    override fun drone(note: Note?) {
        bed = note?.file ?: Mixer.NONE
        if (focus == Focus.OURS) mixer?.drone = bed
    }

    override fun touch(touch: Touch) {
        desk.sendEmptyMessage(touch.ordinal)
    }

    override fun sound(on: Boolean) {
        desk.post {
            wanted = on
            settle()
        }
    }

    /* ---------- with the app ---------- */

    /** The app is in front. */
    fun show() {
        desk.post {
            shown = true
            /* Android gives the present state at once, and then every change */
            context.registerReceiver(ringer, IntentFilter(AudioManager.RINGER_MODE_CHANGED_ACTION), null, desk)
            settle()
        }
    }

    /** The app is no longer in front. */
    fun hide() {
        desk.post {
            shown = false
            context.unregisterReceiver(ringer)
            settle()
        }
    }

    fun release() {
        thread.quitSafely()
    }

    /* ---------- on the desk ---------- */

    private var rate = 0
    private var shown = false
    private var wanted = false

    /** Whose turn it is to be heard. */
    private enum class Focus {
        /** Nobody has asked yet. */
        UNASKED,

        /** The game's. */
        OURS,

        /** The player had music or a podcast on when the game opened. It goes on, and the game leaves out its drone. */
        SHARED,

        /** Another app has it. Android says when it comes back, unless it was taken for good. */
        THEIRS,
    }

    @Volatile
    private var focus = Focus.UNASKED

    private val voice = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()

    /* when another app only needs a moment, as for spoken directions, Android turns the game down by itself */
    private val asking = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
        .setAudioAttributes(voice)
        .setAcceptsDelayedFocusGain(true)
        .setOnAudioFocusChangeListener({ change ->
            if (focus != Focus.UNASKED && change != AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK) {
                focus = if (change == AudioManager.AUDIOFOCUS_GAIN) Focus.OURS else Focus.THEIRS
                settle()
            }
        }, desk)
        .build()

    private val ringer = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = settle()
    }

    /** Starts or stops the stream, whichever things call for now. */
    private fun settle() {
        val mixer = mixer ?: return
        val may = shown && wanted && audio.ringerMode == AudioManager.RINGER_MODE_NORMAL
        if (may && focus == Focus.UNASKED) {
            focus = when {
                audio.isMusicActive -> Focus.SHARED
                audio.requestAudioFocus(asking) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED -> Focus.OURS
                else -> Focus.THEIRS
            }
        }
        val heard = may && focus != Focus.THEIRS
        if (heard && stream == null) {
            mixer.clear()
            mixer.open = true
            stream = Stream(mixer, rate).apply { start() }
        }
        mixer.drone = if (heard && focus == Focus.OURS) bed else Mixer.NONE
        if (!heard) stream?.let {
            stream = null
            mixer.open = false
            it.join()
        }
        if (!may && focus != Focus.UNASKED) {
            if (focus != Focus.SHARED) audio.abandonAudioFocusRequest(asking)
            focus = Focus.UNASKED
        }
    }

    init {
        desk.post {
            /* memory is read much faster than a file, and nothing is read once play has started */
            val rate = audio.getProperty(AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE)?.toIntOrNull()?.takeIf { it > 0 } ?: 48000
            mixer = Mixer(
                SOUND_FILES.map { f ->
                    readWav(context.assets.open(f.name).use { it.readBytes() }, f.timbre == Timbre.DRONE || f.timbre == Timbre.FULL_DRONE)
                },
                rate,
                layer?.invoke(context, rate),
            ).also { this.rate = rate }
            settle()
        }
    }

    /** The phone lost this stream, for example because the output it played on is gone. */
    private fun replace(lost: Stream) {
        if (stream !== lost) return
        stream = null
        settle()
    }

    /** Plays what the mixer makes until the mixer is closed and has faded out. */
    private inner class Stream(private val mixer: Mixer, private val rate: Int) : Thread("Tarn sound") {
        private val burst = audio.getProperty(AudioManager.PROPERTY_OUTPUT_FRAMES_PER_BUFFER)?.toIntOrNull()?.takeIf { it in 32..2048 } ?: 256

        override fun run() {
            Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO)
            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(voice)
                    .setAudioFormat(AudioFormat.Builder().setSampleRate(rate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).setEncoding(AudioFormat.ENCODING_PCM_FLOAT).build())
                    .setBufferSizeInBytes(AudioTrack.getMinBufferSize(rate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_FLOAT))
                    .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
                    .build()
            } catch (e: UnsupportedOperationException) {
                Log.w("Tarn", "Playing without sound", e)
                return
            }
            val block = FloatArray(burst)
            /* as little as possible waits in the stream, because that is the delay. It grows only if the phone cannot keep up */
            track.setBufferSizeInFrames(burst * 2)
            var gaps = 0
            track.play()
            while (!mixer.silent) {
                mixer.mix(block, burst)
                if (track.write(block, 0, burst, AudioTrack.WRITE_BLOCKING) < 0) {
                    desk.postDelayed({ replace(this) }, 500)
                    break
                }
                val now = track.underrunCount
                if (now > gaps) {
                    gaps = now
                    track.setBufferSizeInFrames(track.bufferSizeInFrames + burst)
                }
            }
            /* the end of the fade is still on its way out */
            block.fill(0f)
            repeat(track.bufferSizeInFrames / burst + 1) { track.write(block, 0, burst, AudioTrack.WRITE_BLOCKING) }
            track.release()
        }
    }

    companion object {
        /** Makes more sound for the player's sample rate, for trying something out. Only a debug build sets it, before the first speaker is made. */
        var layer: ((Context, Int) -> Layer)? = null
    }
}
