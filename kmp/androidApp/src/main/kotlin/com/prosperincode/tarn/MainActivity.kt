package com.prosperincode.tarn

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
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
import com.prosperincode.tarn.game.Store
import com.prosperincode.tarn.ui.TarnApp

class MainActivity : ComponentActivity() {
    private var quiet by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        /* the lake runs under the phone's own strips, so their icons are always light */
        enableEdgeToEdge(SystemBarStyle.dark(Color.TRANSPARENT), SystemBarStyle.dark(Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        val session = Session(PrefsStore(getSharedPreferences("tarn", Context.MODE_PRIVATE)))
        setContent { TarnApp(session, quiet) }
    }

    /* "Remove animations" in the phone's settings. It may have changed while the app was away */
    override fun onResume() {
        super.onResume()
        quiet = Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}

private class PrefsStore(private val prefs: SharedPreferences) : Store {
    override fun get(key: String): String? = prefs.getString(key, null)

    /* written in the background, so a save never holds up a frame. Android finishes it before it stops the app */
    override fun put(key: String, value: String) = prefs.edit().putString(key, value).apply()
}
