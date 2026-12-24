package com.prosperincode.tarn

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.media.AudioManager
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.prosperincode.tarn.game.Session
import com.prosperincode.tarn.game.Settings as Choices
import com.prosperincode.tarn.game.Store
import com.prosperincode.tarn.ui.TarnApp

class MainActivity : ComponentActivity() {
    private var quiet by mutableStateOf(false)
    private lateinit var speaker: Speaker

    override fun onCreate(savedInstanceState: Bundle?) {
        /* the lake runs under the phone's own strips, so their icons are always light */
        enableEdgeToEdge(SystemBarStyle.dark(Color.TRANSPARENT), SystemBarStyle.dark(Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        val store = PrefsStore(getSharedPreferences("tarn", Context.MODE_PRIVATE))
        val session = Session(store)
        val choices = Choices(store)
        speaker = Speaker(applicationContext)
        /* the volume keys change the game, not the ringer */
        volumeControlStream = AudioManager.STREAM_MUSIC
        val gallery = Gallery(this)
        setContent { TarnApp(session, choices, speaker, gallery, quiet) }
    }

    /* onStop would be too late: it waits until the next screen has settled, which can take seconds */
    override fun onPause() {
        speaker.hide()
        super.onPause()
    }

    override fun onDestroy() {
        speaker.release()
        super.onDestroy()
    }

    override fun onResume() {
        super.onResume()
        /* "Remove animations" in the phone's settings. It may have changed while the app was away */
        quiet = Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        speaker.show()
    }
}

private class PrefsStore(private val prefs: SharedPreferences) : Store {
    override fun get(key: String): String? = prefs.getString(key, null)

    /* written in the background, so a save never holds up a frame. Android finishes it before it stops the app */
    override fun put(key: String, value: String) = prefs.edit().putString(key, value).apply()
    override fun keys(): Set<String> = prefs.all.keys
}
