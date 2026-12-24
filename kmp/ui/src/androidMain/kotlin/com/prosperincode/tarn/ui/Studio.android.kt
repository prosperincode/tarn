package com.prosperincode.tarn.ui

import android.graphics.Bitmap
import android.graphics.Typeface
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.GLES30.*
import android.os.Handler
import android.os.HandlerThread
import android.os.Process
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.font.FontFamily
import com.prosperincode.tarn.game.Keepsake
import com.prosperincode.tarn.picture.KeepsakePainter
import com.prosperincode.tarn.picture.LakeFrame
import kotlinx.coroutines.suspendCancellableCoroutine
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.coroutines.resume

@Composable
internal actual fun rememberStudio(serif: FontFamily): Studio? {
    val context = LocalContext.current
    val face = LocalFontFamilyResolver.current.resolve(serif).value as Typeface
    val studio = remember(context) { if (canDrawLake(context)) DarkRoom(face) else null }
    DisposableEffect(studio) { onDispose { studio?.close() } }
    return studio
}

/**
 * A second lake that is never on screen, with a thread and a graphics context of its own. Nothing of it exists until the first
 * picture is asked for, which only happens while a sheet covers the game. The context asks the chip to put the screen first.
 */
private class DarkRoom(face: Typeface) : Studio {
    private val thread = HandlerThread("Tarn pictures", Process.THREAD_PRIORITY_BACKGROUND)
    private val desk by lazy {
        thread.start()
        Handler(thread.looper)
    }
    private var used = false

    override suspend fun make(keepsake: Keepsake, w: Int, h: Int, scale: Float): ImageBitmap? {
        used = true
        return suspendCancellableCoroutine { done ->
            desk.post {
                /* the sheet may have been closed while this one waited its turn */
                if (done.isActive) done.resume(draw(keepsake, w, h, scale)?.asImageBitmap())
            }
        }
    }

    fun close() {
        if (used) desk.post {
            stop()
            thread.quitSafely()
        }
    }

    /* ---------- on its own thread ---------- */

    private val chip = LakeChip(face)
    private val painter = KeepsakePainter()
    private val frame = LakeFrame()
    private var display: EGLDisplay = EGL14.EGL_NO_DISPLAY
    private var context: EGLContext = EGL14.EGL_NO_CONTEXT
    private var failed = false

    private fun draw(k: Keepsake, w: Int, h: Int, scale: Float): Bitmap? {
        if (failed) return null
        return try {
            if (!chip.ready) start()
            val wide = (w * scale).toInt()
            val high = (h * scale).toInt()
            painter.paint(k, w.toFloat(), h.toFloat(), frame)
            develop(wide, high)
        } catch (e: IllegalStateException) {
            Log.w("Tarn", "Drawing plain pictures instead", e)
            failed = true
            stop()
            null
        }
    }

    private fun develop(w: Int, h: Int): Bitmap {
        val ids = IntArray(2)
        glGenFramebuffers(1, ids, 0)
        glGenRenderbuffers(1, ids, 1)
        try {
            glBindRenderbuffer(GL_RENDERBUFFER, ids[1])
            glRenderbufferStorage(GL_RENDERBUFFER, GL_RGBA8, w, h)
            glBindFramebuffer(GL_FRAMEBUFFER, ids[0])
            glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_RENDERBUFFER, ids[1])
            check(glCheckFramebufferStatus(GL_FRAMEBUFFER) == GL_FRAMEBUFFER_COMPLETE) { "no room for a picture" }
            chip.size(w, h)
            chip.draw(frame)
            val dots = ByteBuffer.allocateDirect(w * h * 4).order(ByteOrder.nativeOrder())
            glReadPixels(0, 0, w, h, GL_RGBA, GL_UNSIGNED_BYTE, dots)
            val error = glGetError()
            check(error == GL_NO_ERROR) { "OpenGL error $error" }
            /* the chip counts rows from the bottom */
            val upright = ByteBuffer.allocateDirect(w * h * 4)
            for (row in h - 1 downTo 0) {
                dots.limit((row + 1) * w * 4).position(row * w * 4)
                upright.put(dots)
            }
            upright.flip()
            return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
                copyPixelsFromBuffer(upright)
                setHasAlpha(false)
                prepareToDraw()
            }
        } finally {
            glBindFramebuffer(GL_FRAMEBUFFER, 0)
            glDeleteFramebuffers(1, ids, 0)
            glDeleteRenderbuffers(1, ids, 1)
        }
    }

    private fun start() {
        display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
        val version = IntArray(2)
        check(EGL14.eglInitialize(display, version, 0, version, 1)) { "no display" }
        val configs = arrayOfNulls<EGLConfig>(1)
        val found = IntArray(1)
        val wanted = intArrayOf(
            EGL14.EGL_RENDERABLE_TYPE, ES3, EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT,
            EGL14.EGL_RED_SIZE, 8, EGL14.EGL_GREEN_SIZE, 8, EGL14.EGL_BLUE_SIZE, 8, EGL14.EGL_ALPHA_SIZE, 8, EGL14.EGL_NONE,
        )
        check(EGL14.eglChooseConfig(display, wanted, 0, configs, 0, 1, found, 0) && found[0] > 0) { "no such picture" }
        val behind = "EGL_IMG_context_priority" in EGL14.eglQueryString(display, EGL14.EGL_EXTENSIONS)
        val asks = intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 3) + (if (behind) intArrayOf(PRIORITY, LOW) else intArrayOf()) + EGL14.EGL_NONE
        context = EGL14.eglCreateContext(display, configs[0], EGL14.EGL_NO_CONTEXT, asks, 0)
        check(context != EGL14.EGL_NO_CONTEXT) { "no second context" }
        val surface = EGL14.eglCreatePbufferSurface(display, configs[0], intArrayOf(EGL14.EGL_WIDTH, 1, EGL14.EGL_HEIGHT, 1, EGL14.EGL_NONE), 0)
        check(EGL14.eglMakeCurrent(display, surface, surface, context)) { "no surface" }
        /* goes when the context does */
        EGL14.eglDestroySurface(display, surface)
        chip.build()
    }

    /* the display itself is shared with the rest of the app, so it stays */
    private fun stop() {
        if (context == EGL14.EGL_NO_CONTEXT) return
        EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
        EGL14.eglDestroyContext(display, context)
        context = EGL14.EGL_NO_CONTEXT
        EGL14.eglReleaseThread()
    }

    private companion object {
        /* not named in EGL14 */
        const val ES3 = 0x40
        const val PRIORITY = 0x3100
        const val LOW = 0x3103
    }
}
