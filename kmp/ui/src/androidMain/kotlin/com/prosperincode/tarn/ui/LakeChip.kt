package com.prosperincode.tarn.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.opengl.GLES30.*
import android.opengl.GLUtils
import com.prosperincode.tarn.picture.HILLS
import com.prosperincode.tarn.picture.HILL_POINTS
import com.prosperincode.tarn.picture.LakeFrame
import com.prosperincode.tarn.picture.Light
import com.prosperincode.tarn.picture.SHORES
import com.prosperincode.tarn.picture.SIDES
import com.prosperincode.tarn.picture.hillsOf
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.cos
import kotlin.math.sin

/** Draws a [LakeFrame] with OpenGL ES 3. The other half of lake.js: the shaders are the same text. Only for the drawing thread. */
internal class LakeChip(private val face: Typeface) {
    private class Program(val id: Int) {
        private fun at(name: String) = glGetUniformLocation(id, name)
        val size = at("uR")
        val box = at("uBox")
        val sun = at("uSun")
        val look = at("uCam")
        val horizon = at("uHy")
        val time = at("uT")
        val evening = at("uE")
        val dot = at("uPx")
        val glow = at("uGlow")
        val disc = at("uDisc")
        val stars = at("uStar")
        val colours = IntArray(COLOURS.size) { at(COLOURS[it]) }
        val hills = at("cHill")
        val noise = at("uN")
        val ridges = at("uRidge")
        val waves = at("uWave")
        val glyphs = at("uGlyph")
    }

    private class Batch(val array: Int, val buffer: Int)

    private lateinit var scene: Program
    private lateinit var solid: Program
    private lateinit var mark: Program
    private lateinit var solids: Batch
    private lateinit var marks: Batch
    private var whole = 0
    private var waves = 0
    private var stillWater = 0
    private var columns = 0
    private var rows = 0
    private var wave = -1
    private var w = 1
    private var h = 1

    private val room = floats(LakeFrame.SOLID * LakeFrame.MOST_SOLIDS * 2)
    private val both = FloatArray(LakeFrame.SOLID * LakeFrame.MOST_SOLIDS * 2)
    private var slopes = floats(0)

    /* the hills the chip has, by how much of each shore is in them, and room for those on the way from one shore to another */
    private val shores = FloatArray(SHORES)
    private var sides = 0
    private val between = FloatArray(HILL_POINTS * 4)
    private val ridges = floats(HILL_POINTS * 4)

    var ready = false
        private set

    fun size(w: Int, h: Int) {
        this.w = w
        this.h = h
    }

    /** Makes everything afresh. Called at the start, and again if the phone took the graphics away. */
    fun build() {
        ready = false
        /* all programs are started before any is checked, so the chip can work on them side by side */
        val made = listOf(
            start(Shaders.WHOLE_SCREEN, Shaders.NOISE), start(Shaders.WHOLE_SCREEN, Shaders.SCENE),
            start(Shaders.SOLID_CORNERS, Shaders.SOLID), start(Shaders.MARK_CORNERS, Shaders.MARK),
        )
        made.forEach(::check)
        whole = one { glGenVertexArrays(1, it, 0) }
        noise(made[0])
        scene = Program(made[1])
        solid = Program(made[2])
        mark = Program(made[3])

        texture(1, GL_CLAMP_TO_EDGE, GL_LINEAR)
        /* a row for each box, the board's own in the middle */
        glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA16F, HILL_POINTS, SIDES * 2 + 1, 0, GL_RGBA, GL_FLOAT, null)
        /* all five are worked out here, before the first picture */
        shores.fill(0f)
        check(HILLS.size == SHORES)
        texture(3, GL_CLAMP_TO_EDGE, GL_LINEAR)
        numbers()
        stillWater = texture(2, GL_CLAMP_TO_EDGE, GL_LINEAR)
        glTexImage2D(GL_TEXTURE_2D, 0, GL_RG16F, 1, 1, 0, GL_RG, GL_FLOAT, floats(2))
        waves = texture(2, GL_CLAMP_TO_EDGE, GL_LINEAR)
        columns = 0
        rows = 0
        wave = -1

        solids = batch(LakeFrame.SOLID / 4)
        marks = batch(LakeFrame.MARK / 4)
        glBlendFunc(GL_ONE, GL_ONE_MINUS_SRC_ALPHA)
        for (p in listOf(scene, solid, mark)) {
            glUseProgram(p.id)
            glUniform1i(p.noise, 0)
            glUniform1i(p.ridges, 1)
            glUniform1i(p.waves, 2)
            glUniform1i(p.glyphs, 3)
        }
        val error = glGetError()
        check(error == GL_NO_ERROR) { "OpenGL error $error" }
        ready = true
    }

    fun draw(f: LakeFrame) {
        glViewport(0, 0, w, h)
        hills(f)
        water(f)
        glDisable(GL_BLEND)
        tell(scene, f)
        glBindVertexArray(whole)
        glDrawArrays(GL_TRIANGLES, 0, 3)
        glEnable(GL_BLEND)
        tell(mark, f)
        marks(f.shade)
        val n = f.solidCount
        if (n > 0) {
            tell(solid, f)
            load(f.solids, n)
            stones(0, n)
        }
        glUseProgram(mark.id)
        marks(f.under)
        if (n > 0) {
            glUseProgram(solid.id)
            stones(n, n)
            glUseProgram(mark.id)
        }
        marks(f.over)
    }

    /* reflections first, tops before feet, so the stone nearest the water lies over the rest. Then the stones themselves */
    private fun load(from: FloatArray, n: Int) {
        val size = LakeFrame.SOLID
        for (i in 0 until n) {
            from.copyInto(both, i * size, (n - 1 - i) * size, (n - i) * size)
            both[i * size + 12] = 1f
        }
        from.copyInto(both, n * size, 0, n * size)
        room.clear()
        room.put(both, 0, n * 2 * size).flip()
        glBindBuffer(GL_ARRAY_BUFFER, solids.buffer)
        glBufferData(GL_ARRAY_BUFFER, n * 2 * size * 4, room, GL_STREAM_DRAW)
    }

    private fun stones(first: Int, count: Int) {
        glBindVertexArray(solids.array)
        glBindBuffer(GL_ARRAY_BUFFER, solids.buffer)
        val size = LakeFrame.SOLID * 4
        for (i in 0 until 4) glVertexAttribPointer(i, 4, GL_FLOAT, false, size, first * size + i * 16)
        glDrawArraysInstanced(GL_TRIANGLE_STRIP, 0, 4, count)
    }

    private fun marks(m: LakeFrame.Marks) {
        if (m.count == 0) return
        val n = m.count * LakeFrame.MARK
        room.clear()
        room.put(m.data, 0, n).flip()
        glBindVertexArray(marks.array)
        glBindBuffer(GL_ARRAY_BUFFER, marks.buffer)
        glBufferData(GL_ARRAY_BUFFER, n * 4, room, GL_STREAM_DRAW)
        glDrawArraysInstanced(GL_TRIANGLE_STRIP, 0, 4, m.count)
    }

    /* only while they change. Nothing is made for it. Those beside the board are worked out the first time a window is wide, if nobody has done it before */
    private fun hills(f: LakeFrame) {
        if (f.sides == sides && f.shores.contentEquals(shores)) return
        sides = f.sides
        f.shores.copyInto(shores)
        glActiveTexture(GL_TEXTURE1)
        for (k in -sides..sides) {
            ridges.clear()
            ridges.put(hillsOf(shores, between, k)).flip()
            glTexSubImage2D(GL_TEXTURE_2D, 0, 0, SIDES + k, HILL_POINTS, 1, GL_RGBA, GL_FLOAT, ridges)
        }
    }

    private fun water(f: LakeFrame) {
        glActiveTexture(GL_TEXTURE2)
        glBindTexture(GL_TEXTURE_2D, if (f.still) stillWater else waves)
        if (f.still || f.wave == wave && f.columns == columns && f.rows == rows) return
        if (slopes.capacity() < f.slopes.size) slopes = floats(f.slopes.size)
        slopes.clear()
        slopes.put(f.slopes).flip()
        if (f.columns != columns || f.rows != rows) glTexImage2D(GL_TEXTURE_2D, 0, GL_RG16F, f.columns, f.rows, 0, GL_RG, GL_FLOAT, slopes)
        else glTexSubImage2D(GL_TEXTURE_2D, 0, 0, 0, f.columns, f.rows, GL_RG, GL_FLOAT, slopes)
        columns = f.columns
        rows = f.rows
        wave = f.wave
    }

    private fun tell(p: Program, f: LakeFrame) {
        val l = f.light
        glUseProgram(p.id)
        glUniform2f(p.size, f.w, f.h)
        glUniform3f(p.box, f.left, f.box, f.sides.toFloat())
        glUniform2f(p.sun, LakeFrame.SUN_ACROSS, l[Light.SUN_HEIGHT])
        glUniform2f(p.look, cos(f.look), sin(f.look))
        glUniform1f(p.horizon, f.horizon)
        glUniform1f(p.time, f.time)
        glUniform1f(p.evening, f.evening)
        glUniform1f(p.dot, f.w / w)
        glUniform1f(p.glow, l[Light.GLOW])
        glUniform1f(p.disc, l[Light.DISC])
        glUniform1f(p.stars, l[Light.STARS])
        for (i in p.colours.indices) glUniform3fv(p.colours[i], 1, l, i * 3)
        glUniform3fv(p.hills, 4, l, Light.HILLS)
    }

    /* ---------- made once ---------- */

    private fun start(corners: String, dots: String): Int {
        val p = glCreateProgram()
        for ((kind, text) in listOf(GL_VERTEX_SHADER to corners, GL_FRAGMENT_SHADER to dots)) {
            val s = glCreateShader(kind)
            glShaderSource(s, text)
            glCompileShader(s)
            glAttachShader(p, s)
            /* it goes when the program does */
            glDeleteShader(s)
        }
        glLinkProgram(p)
        return p
    }

    private fun check(p: Int) {
        val ok = IntArray(1)
        glGetProgramiv(p, GL_LINK_STATUS, ok, 0)
        check(ok[0] == GL_TRUE) {
            val shaders = IntArray(2)
            val n = IntArray(1)
            glGetAttachedShaders(p, 2, n, 0, shaders, 0)
            "A shader failed. " + shaders.take(n[0]).joinToString { glGetShaderInfoLog(it) } + glGetProgramInfoLog(p)
        }
    }

    private inline fun one(make: (IntArray) -> Unit) = IntArray(1).also(make)[0]

    private fun texture(unit: Int, wrap: Int, small: Int): Int {
        val t = one { glGenTextures(1, it, 0) }
        glActiveTexture(GL_TEXTURE0 + unit)
        glBindTexture(GL_TEXTURE_2D, t)
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, wrap)
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, wrap)
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, small)
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR)
        return t
    }

    /** The noise that clouds, ripples and the skin of the stones are made from. The chip draws it once. */
    private fun noise(program: Int) {
        val size = 512
        val t = texture(0, GL_REPEAT, GL_LINEAR_MIPMAP_LINEAR)
        glTexStorage2D(GL_TEXTURE_2D, 10, GL_RGBA8, size, size)
        val screen = one { glGetIntegerv(GL_FRAMEBUFFER_BINDING, it, 0) }
        val f = one { glGenFramebuffers(1, it, 0) }
        glBindFramebuffer(GL_FRAMEBUFFER, f)
        glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, t, 0)
        glViewport(0, 0, size, size)
        glDisable(GL_BLEND)
        glBindVertexArray(whole)
        glUseProgram(program)
        glDrawArrays(GL_TRIANGLES, 0, 3)
        glBindFramebuffer(GL_FRAMEBUFFER, screen)
        glDeleteFramebuffers(1, intArrayOf(f), 0)
        glDeleteProgram(program)
        glGenerateMipmap(GL_TEXTURE_2D)
    }

    /** 0 to 31 in the game's own letters, eight to a row. */
    private fun numbers() {
        val cell = 72f
        val sheet = Bitmap.createBitmap((cell * 8).toInt(), (cell * 4).toInt(), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(sheet)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = face
            textSize = cell * 0.66f
            textAlign = Paint.Align.CENTER
            color = Color.WHITE
        }
        /* a browser's middle: the letters shrunk to one em, then halved */
        val middle = paint.fontMetrics.run { ascent / (descent - ascent) + 0.5f } * paint.textSize
        for (n in 0 until 32) canvas.drawText(n.toString(), cell * (n % 8 + 0.5f), cell * (n / 8 + 0.53f) - middle, paint)
        GLUtils.texImage2D(GL_TEXTURE_2D, 0, sheet, 0)
        sheet.recycle()
    }

    private fun batch(fours: Int): Batch {
        val b = Batch(one { glGenVertexArrays(1, it, 0) }, one { glGenBuffers(1, it, 0) })
        glBindVertexArray(b.array)
        glBindBuffer(GL_ARRAY_BUFFER, b.buffer)
        for (i in 0 until fours) {
            glEnableVertexAttribArray(i)
            glVertexAttribPointer(i, 4, GL_FLOAT, false, fours * 16, i * 16)
            glVertexAttribDivisor(i, 1)
        }
        return b
    }

    private companion object {
        /* in the order Light keeps them */
        val COLOURS = arrayOf("cSky0", "cSky1", "cSky2", "cSun", "cMist", "cDeep", "cMid", "cKey", "cAmb")
    }
}

private fun floats(n: Int): FloatBuffer = ByteBuffer.allocateDirect(n * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
