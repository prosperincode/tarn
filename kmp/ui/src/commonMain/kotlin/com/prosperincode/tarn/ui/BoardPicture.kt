package com.prosperincode.tarn.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotateRad
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Density
import com.prosperincode.tarn.game.Flight
import com.prosperincode.tarn.game.Keepsake
import com.prosperincode.tarn.game.Layout
import com.prosperincode.tarn.game.Stage.Hint
import com.prosperincode.tarn.game.Kind
import com.prosperincode.tarn.game.Pile
import com.prosperincode.tarn.game.Stage
import com.prosperincode.tarn.game.Stone
import com.prosperincode.tarn.picture.LakeFrame
import com.prosperincode.tarn.picture.LakePen
import com.prosperincode.tarn.picture.Light
import com.prosperincode.tarn.picture.Numbers
import com.prosperincode.tarn.picture.SHORES
import com.prosperincode.tarn.rules.Board.Companion.NONE
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

private val TONES = longArrayOf(0xFF4A4F57, 0xFF8B8379, 0xFF5D6A70, 0xFFA5998A, 0xFF3B4048, 0xFF74685F, 0xFF9AA0A0, 0xFFA8674C).map { Color(it) }
private val EDGE = Color(0xFF1B2731)
private val RIM = Color(0xFFFFE9C9)
private val MOSS = Color(0xFF8FA25A)
private val TUFT = Color(0xFF4C5C2A)
private val QUARTZ = Color(0xFFF2EEE8)
private val DISC = Color(0xFF121D2B)

/** The eye looks down at the lake by 0.44 radians, so heights look a little shorter. */
private const val TALL = 0.905f

/**
 * One board in plain shapes, for a phone that cannot draw the lake. Every special thing has its own shape as well as its own colour.
 * Works in pixels. Everything it needs is made once here, because making things while drawing costs late frames.
 */
internal class BoardPicture(private val stage: Stage, light: Light, private val measurer: TextMeasurer, private val serif: FontFamily, density: Density) {
    private val board = stage.session.board
    private val at = stage.at
    private val d = density.density
    private val u = at.u * d
    private val numbers = Numbers(stage, TALL, 0.2f)
    private val y0 = u * 0.1f
    private val pebbles = PlainStones(u, d)
    private val evening = PlainEvening(light, stage.session.shore, at.box * d, at.h * d, at.left * d)

    /* the picture of the board before this one, on its way out. It keeps the light of its own shore */
    private val before = PlainEvening(light, stage.shores.indices.maxBy { stage.shores[it] } + 1, at.box * d, at.h * d, at.left * d)

    /* a stone under the water, in the colour that the lake gives it, and the dark round it */
    private val hues = FloatArray(Light.SIZE).also { light.at(0f, FloatArray(SHORES) { n -> if (n == 0) 1f else 0f }, it) }
    private val bed = Color(hues[Light.AMB], hues[Light.AMB + 1], hues[Light.AMB + 2])
    private val bedEdge = Color(hues[Light.DEEP], hues[Light.DEEP + 1], hues[Light.DEEP + 2])

    /** How strongly everything but the finished cairn still shows. */
    private var fade = 1f
    private val first = board.stones.count { it > 0 }
    private val thin = Stroke(1.9f * d)
    private val thinEdge = Stroke(3.9f * d)
    private val wide = Stroke(3.4f * d)
    private val wideEdge = Stroke(5.4f * d)

    private val countRadius = max(11f * d, u * 0.17f) * 1.2f
    private val stepRadius = u * Numbers.STEP
    private val most = board.stones.sum() + 1
    private val counts = arrayOfNulls<TextLayoutResult>(most)
    private val steps = arrayOfNulls<TextLayoutResult>(most)
    private val sizing = density

    private val spireDark = pebbles.shape(-0.3f, 0.18f, -0.05f, -0.8f, 0.08f, -0.62f, 0.3f, 0.18f)
    private val spireLight = pebbles.shape(-0.05f, -0.8f, 0.08f, -0.62f, 0.3f, 0.18f, 0.04f, 0.18f)

    private fun x(cell: Int) = at.x(cell) * d
    private fun y(cell: Int) = at.y(cell) * d

    fun DrawScope.draw() {
        val sim = stage.session.sim
        val e = stage.evening
        fade = 1 - (e * 3).coerceIn(0f, 1f)
        with(if (stage.come > 0) before else evening) { draw(e) }
        val rested = stage.session.rested
        for (k in rested.indices) {
            val x = at.bedX(rested[k]) * d
            val y = at.bedY(rested[k]) * d
            oval(bedEdge, x, y + u * 0.02f, u * (Layout.BED + 0.01f), 0.46f, 0.65f * fade)
            oval(bed, x, y, u * Layout.BED, 0.44f, 0.4f * fade)
        }
        for (i in 0 until sim.size) if (stage.piles[i].stones.isEmpty() && i !in board.rock) hoop(x(i), y(i) + y0, u * 0.11f, 0.86f, false)
        if (board.ring != NONE) {
            hoop(x(board.ring), y(board.ring) + y0, u * 0.54f, 0.95f, false)
            hoop(x(board.ring), y(board.ring) + y0, u * 0.63f, 0.5f, false)
            hoop(x(board.ring), y(board.ring) + y0, u * 0.72f, 0.3f, false)
        }
        for (k in stage.marks.indices) {
            val m = stage.marks[k]
            val q = 1 - m.age / Stage.MARK
            if (q > 0) oval(ACCENT, m.x * d, m.y * d, u * 0.1f * (0.7f + 0.3f * q), 0.6f, q * 0.9f * fade)
        }
        val active = numbers.active
        if (active != NONE) reach(active)

        /* back to front: each row, then whatever flies between it and the next */
        var nth = 0
        for (row in 0 until board.h) {
            for (i in row * board.w until (row + 1) * board.w) {
                if (i in board.rock) translate(x(i), y(i)) {
                    drawPath(spireDark, EDGE, fade)
                    drawPath(spireLight, Color(0xFF6F7F8B), fade)
                }
                if (stage.piles[i].stones.isNotEmpty()) resting(stage.piles[i], nth++)
            }
            val from = if (row == 0) Float.NEGATIVE_INFINITY else y(row * board.w)
            val to = if (row == board.h - 1) Float.POSITIVE_INFINITY else y((row + 1) * board.w)
            for (k in stage.flights.indices) {
                val f = stage.flights[k]
                if (f.y * d + 0.5f in from..<to) flying(f)
            }
        }
        for (i in stage.piles.indices) count(stage.piles[i])
        if (active != NONE && fade > 0) for (dir in 0..3) sum(active, dir)
        if (active != NONE && stage.thumb.aim != NONE) skips(active, stage.thumb.aim)
        for (k in stage.beads.indices) {
            val b = stage.beads[k]
            oval(RIM, b.x * d, (b.y - b.z) * d, b.r * d, 1f, 0.8f * fade)
        }
    }

    private fun DrawScope.hoop(x: Float, y: Float, r: Float, strong: Float, bold: Boolean) {
        val a = strong * fade
        oval(DISC, x, y, r, 0.5f, a * 0.5f, if (bold) wideEdge else thinEdge)
        oval(ACCENT, x, y, r, 0.5f, a, if (bold) wide else thin)
    }

    private fun DrawScope.resting(p: Pile, nth: Int) {
        val x = x(p.cell) + p.dx * d
        val y = y(p.cell) + p.dy * d + y0
        val bob = if (stage.thumb.picked == p.cell) sin(stage.time * 2.6f) * 1.1f else 0f
        val sunk = stage.sunk(p, nth, first)
        val up = (p.lift + p.z * 0.8f + bob - sunk) * d
        val gap = (p.z * 0.1f).coerceIn(0f, 2f) * d
        val lean = p.lean * u * 0.05f
        if (stage.finished) {
            val e = stage.evening
            val size = lerp(1f, LakePen.cairnSize(at.box, at.h, p.stones) / at.u, e)
            translate(((at.left + at.box * LakePen.CAIRN_ACROSS) * d - x) * e, (at.h * d * LakePen.CAIRN_DOWN - y) * e) {
                scale(size, Offset(x, y)) { with(pebbles) { pile(p.stones, x, y, up, lean, gap, 0f) } }
            }
            return
        }
        oval(DISC, x, y + u * 0.03f, u * 0.5f, 0.42f, if (sunk > 0) 0f else 0.34f)
        if (sunk > 0) clipRect(bottom = y + u * 0.12f) { with(pebbles) { pile(p.stones, x, y, up, lean, gap, 0f) } }
        else with(pebbles) { pile(p.stones, x, y, up, lean, gap, 0f) }
    }

    private fun DrawScope.flying(f: Flight) {
        val x = f.x * d
        val y = f.y * d + y0
        val side = if (f.dir % 2 == 0) 1 - f.dir else 0
        val arc = sin(f.t.coerceIn(0f, 1f) * PI.toFloat())
        var lean = 0f
        if (!f.home) lean = -side * 0.55f * d * cos(f.t * PI.toFloat()) + if (f.skip == 0) f.lean * u * 0.05f * (1 - f.t) else 0f
        oval(DISC, x, y, u * 0.42f, 0.42f, 0.34f)
        with(pebbles) { pile(f.stones, x, y, f.z * d, lean, arc * 1.1f * d, if (f.home) 0f else -side * 0.1f * arc) }
    }

    private fun DrawScope.count(p: Pile) {
        val n = p.stones.size
        if (n < 2 || fade <= 0 || stage.sunk(p, 0, first) > 0 || numbers.landing(p.cell)) return
        numbers.place(p.cell, at.x(p.cell) + p.dx, at.y(p.cell) + p.dy)
        number(counts, n, numbers.x * d, numbers.y * d, countRadius, DISC, INK, fade)
    }

    /** How tall the chosen pile and the one it can land on would be together, in place of that pile's own count. */
    private fun DrawScope.sum(from: Int, dir: Int) {
        val sim = stage.session.sim
        val to = sim.land(from, dir)
        if (to == NONE) return
        val p = stage.piles[to]
        numbers.place(to, at.x(to) + p.dx, at.y(to) + p.dy)
        number(counts, sim[from] + sim[to], numbers.x * d, numbers.y * d, countRadius, DISC, INK, numbers.strength(dir) * fade)
    }

    /** What this pile could do: a mark for every skip, and a ring round each place it could come down. */
    private fun DrawScope.reach(i: Int) {
        val sim = stage.session.sim
        val n = sim[i]
        for (dir in 0..3) {
            val to = sim.land(i, dir)
            if (to == NONE) continue
            val on = dir == stage.thumb.aim
            hoop(x(to), y(to) + y0, u * if (on) 0.55f else 0.5f, if (on) 1f else 0.68f + 0.1f * sin(stage.time * 2.6f), on)
            for (k in 1 until n) {
                val c = i + (to - i) / n * k
                oval(ACCENT, x(c), y(c) + y0, u * 0.1f, 0.6f, if (on) 0.95f else 0.55f)
            }
        }
    }

    /** The skips are numbered while aiming, which ties the height of a pile to how far it goes. */
    private fun DrawScope.skips(i: Int, dir: Int) {
        val sim = stage.session.sim
        val to = sim.land(i, dir)
        val n = sim[i]
        if (to == NONE || n < 2) return
        for (k in 1..n) number(steps, k, x(numbers.cell(i, dir, k)), numbers.stepY(i, dir, k, n) * d, stepRadius, ACCENT, PLATE, fade)
    }

    private fun DrawScope.number(made: Array<TextLayoutResult?>, n: Int, x: Float, y: Float, r: Float, disc: Color, ink: Color, alpha: Float) {
        oval(disc, x, y, r, 1f, alpha)
        /* sized in pixels, not by the phone's text size: the number has to stay inside its disc */
        val t = made[n] ?: measurer.measure(n.toString(), TextStyle(ink, with(sizing) { (r * 1.45f).toSp() }, fontFamily = serif)).also { made[n] = it }
        drawText(t, topLeft = Offset(x - t.size.width / 2f, y - t.size.height / 2f), alpha = alpha)
    }
}

/** Stones in plain shapes, for cells [u] pixels wide on a screen with [d] pixels for each dp. */
private class PlainStones(private val u: Float, private val d: Float) {
    private val rim = Stroke(1.2f * d)

    private val crystal = shape(-0.17f, -0.06f, 0f, -0.42f, 0.17f, -0.06f, 0f, 0.09f)
    private val crystalLight = shape(-0.13f, -0.07f, 0f, -0.36f, 0f, 0.05f)
    private val crystalDark = shape(0.13f, -0.07f, 0f, -0.36f, 0f, 0.05f)
    private val tuft = shape(-0.035f, 0f, 0f, 0.09f, 0.035f, 0f)

    /* corners in cells */
    fun shape(vararg xy: Float) = Path().apply {
        moveTo(xy[0] * u, xy[1] * u)
        for (k in 2 until xy.size step 2) lineTo(xy[k] * u, xy[k + 1] * u)
        close()
    }

    /* the same stacking as pile() in art.js */
    fun DrawScope.pile(list: List<Stone>, x: Float, y: Float, lift: Float, lean: Float, gap: Float, turn: Float) {
        var up = 0f
        for (i in list.indices) {
            val s = list[i]
            val b = s.tall * u
            up += b * if (i == 0) 0.5f else 0.93f
            val cx = x + s.dx * u + lean * i * i * 0.5f
            val cy = y - (up + lift + gap * i) * TALL
            rotateRad(-(s.turn + turn + lean / d * i * 0.012f), Offset(cx, cy)) { stone(s, cx, cy) }
            up += b * 0.93f
        }
    }

    private fun DrawScope.stone(s: Stone, x: Float, y: Float) {
        val r = s.across * u
        val squash = if (s.kind == Kind.QUARTZ) 0.62f else 0.51f
        oval(EDGE, x, y + 1.4f * d, r + 0.8f * d, squash)
        oval(if (s.kind == Kind.MOSS) MOSS else if (s.kind == Kind.QUARTZ) QUARTZ else TONES[s.id % TONES.size], x, y, r, squash)
        drawArc(RIM, 190f, 160f, false, Offset(x - r, y - r * squash), Size(r * 2, r * 2 * squash), 0.75f, rim)
        if (s.kind == Kind.MOSS) for (t in -3..3) translate(x + t * r * 0.28f, y + r * (0.36f - t * t * 0.026f)) { drawPath(tuft, TUFT) }
        if (s.kind == Kind.QUARTZ) translate(x, y) {
            drawPath(crystal, EDGE)
            drawPath(crystalLight, Color.White)
            drawPath(crystalDark, Color(0xFFCAD8E6))
        }
    }
}

/** The finished picture's sky, sun and water in plain shapes, [w] by [h] pixels, and so far beside it on each [side]. */
private class PlainEvening(light: Light, shore: Int, w: Float, private val h: Float, private val side: Float = 0f) {
    private val round = w * 0.055f
    private val wide = w + side * 2
    private val hues = FloatArray(Light.SIZE).also { light.at(1f, FloatArray(SHORES) { n -> if (n == shore - 1) 1f else 0f }, it) }
    private fun hue(at: Int) = Color(hues[at], hues[at + 1], hues[at + 2])
    private val horizon = h * LakePen.SKY
    private val sky = Brush.verticalGradient(0f to hue(Light.SKY0), 0.58f to hue(Light.SKY1), 1f to hue(Light.SKY2), endY = horizon)
    private val water = Brush.verticalGradient(0f to hue(Light.MIST), 0.3f to hue(Light.MID), 1f to hue(Light.DEEP), startY = horizon, endY = h)
    private val sun = Offset(side + w * LakeFrame.SUN_ACROSS, horizon - w * hues[Light.SUN_HEIGHT])
    private val glow = Brush.radialGradient(listOf(hue(Light.SUN), hue(Light.SUN).copy(alpha = 0f)), sun, w * 0.5f)
    private val disc = hue(Light.SUN)

    fun DrawScope.draw(alpha: Float) {
        if (alpha <= 0) return
        drawRect(sky, Offset.Zero, Size(wide, horizon), alpha)
        drawRect(glow, Offset.Zero, Size(wide, horizon), alpha * 0.8f)
        drawCircle(disc, round, sun, alpha)
        drawRect(water, Offset(0f, horizon), Size(wide, h - horizon), alpha)
    }
}

/** A finished picture in plain shapes, for a phone that cannot draw the lake. */
internal class PlainPicture(keepsake: Keepsake, w: Float, h: Float, density: Float) {
    private val evening = PlainEvening(keepsake.light, keepsake.shore, w, h)
    private val u = LakePen.cairnSize(w, h, keepsake.stones)
    private val pebbles = PlainStones(u, density * w / 540)
    private val stones = keepsake.stones
    private val x = w * LakePen.CAIRN_ACROSS
    private val y = h * LakePen.CAIRN_DOWN

    fun DrawScope.draw() {
        with(evening) { draw(1f) }
        with(pebbles) { pile(stones, x, y, 0f, 0f, 0f, 0f) }
    }
}

private fun DrawScope.oval(c: Color, x: Float, y: Float, r: Float, squash: Float, alpha: Float = 1f, stroke: Stroke? = null) {
    val corner = Offset(x - r, y - r * squash)
    val size = Size(r * 2, r * 2 * squash)
    if (stroke == null) drawOval(c, corner, size, alpha) else drawOval(c, corner, size, alpha, stroke)
}

private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t

/** The thumb that shows the next move on the first two boards. */
internal fun DrawScope.ghost(h: Hint) {
    if (h.alpha <= 0) return
    translate(h.x * density, h.y * density) {
        scale(density * if (h.down) 0.92f else 1.06f, Offset.Zero) {
            if (h.down) drawCircle(Color.White, 25f, Offset.Zero, 0.26f * h.alpha)
            rotateRad(-0.35f, Offset.Zero) {
                drawRoundRect(Color.Black, Offset(-9f, -8f), Size(25f, 64f), CornerRadius(12f), alpha = 0.2f * h.alpha)
                drawRoundRect(Color.White, Offset(-12f, -12f), Size(24f, 62f), CornerRadius(12f), alpha = h.alpha)
                drawRoundRect(Color.Black, Offset(-7f, -8f), Size(14f, 15f), CornerRadius(7f), alpha = 0.1f * h.alpha)
            }
        }
    }
}
