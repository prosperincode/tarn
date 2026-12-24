package com.prosperincode.tarn.ui

import android.app.ActivityManager
import android.content.Context
import android.content.res.Configuration
import android.graphics.Typeface
import android.opengl.GLSurfaceView
import android.os.Process
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.viewinterop.AndroidView
import com.prosperincode.tarn.picture.LakeFrame
import com.prosperincode.tarn.picture.LakePainter
import com.prosperincode.tarn.picture.Pacing
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
internal actual fun LakeSurface(painter: LakePainter, glass: Glass, serif: FontFamily, modifier: Modifier) {
    val context = LocalContext.current
    val able = remember(context) { canDrawLake(context) }
    if (!able) {
        SideEffect { glass.state = Glass.Is.MISSING }
        return
    }
    val face = LocalFontFamilyResolver.current.resolve(serif).value as Typeface
    AndroidView(
        factory = { LakeView(it, glass, face) },
        modifier = modifier,
        update = { view -> glass.show = { view.show(painter) } },
        onRelease = { glass.show = {} },
    )
}

internal fun canDrawLake(context: Context): Boolean =
    (context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).deviceConfigurationInfo.reqGlEsVersion >= 0x30000

/**
 * Three frames go round: the game fills one, the chip draws another, and the newest finished one waits between them. So neither
 * ever waits for the other, and a late picture never holds up the thumb.
 */
private class LakeView(context: Context, private val glass: Glass, face: Typeface) : GLSurfaceView(context), GLSurfaceView.Renderer {
    private val lock = Any()
    private var filling = LakeFrame()
    private var waiting = LakeFrame()
    private var drawing = LakeFrame()
    private var fresh = false

    private val prefs = context.getSharedPreferences("picture", Context.MODE_PRIVATE)
    private val pacing = Pacing(prefs.getFloat("dots", 2f))
    private val chip = LakeChip(face)
    private var last = 0L
    private var begun = false

    init {
        setEGLContextClientVersion(3)
        setEGLConfigChooser(8, 8, 8, 0, 0, 0)
        preserveEGLContextOnPause = true
        setRenderer(this)
        renderMode = RENDERMODE_WHEN_DIRTY
    }

    fun show(painter: LakePainter) {
        painter.paint(filling)
        synchronized(lock) {
            val f = filling
            filling = waiting
            waiting = f
            fresh = true
        }
        requestRender()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        resolution()
    }

    /* another display size in the phone's settings changes how many pixels a dp is, but not the size of this view */
    override fun onConfigurationChanged(newConfig: Configuration?) {
        super.onConfigurationChanged(newConfig)
        resolution()
    }

    /* the picture is made at this size and the phone's display hardware stretches it to the screen, which costs nothing */
    private fun resolution() {
        if (width == 0 || height == 0) return
        val density = resources.displayMetrics.density
        val k = min(density, pacing.dots) / density
        holder.setFixedSize((width * k).roundToInt(), (height * k).roundToInt())
    }

    /* ---------- on the drawing thread ---------- */

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        Process.setThreadPriority(Process.THREAD_PRIORITY_DISPLAY)
        try {
            chip.build()
        } catch (e: IllegalStateException) {
            Log.w("Tarn", "Drawing the plain board instead", e)
            post { glass.state = Glass.Is.MISSING }
        }
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) = chip.size(width, height)

    override fun onDrawFrame(gl: GL10?) {
        synchronized(lock) {
            if (fresh) {
                val f = drawing
                drawing = waiting
                waiting = f
                fresh = false
            }
        }
        if (!chip.ready || drawing.w == 0f) return
        chip.draw(drawing)
        if (!begun) {
            begun = true
            post { glass.state = Glass.Is.DRAWING }
        }
        val now = System.nanoTime()
        if (last != 0L && pacing.frame((now - last) / 1e9f)) {
            post(::resolution)
            prefs.edit().putFloat("dots", pacing.dots).apply()
        }
        last = now
    }
}
