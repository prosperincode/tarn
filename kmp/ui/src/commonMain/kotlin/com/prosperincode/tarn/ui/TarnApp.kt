package com.prosperincode.tarn.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prosperincode.tarn.game.Layout
import com.prosperincode.tarn.game.Phase
import com.prosperincode.tarn.game.Session
import com.prosperincode.tarn.game.Settings
import com.prosperincode.tarn.game.Stage
import com.prosperincode.tarn.picture.LakePainter
import com.prosperincode.tarn.picture.Light
import com.prosperincode.tarn.sound.Senses
import com.prosperincode.tarn.sound.Silence
import com.prosperincode.tarn.ui.res.Res
import com.prosperincode.tarn.ui.res.instrument_sans_semibold
import com.prosperincode.tarn.ui.res.marcellus_regular
import org.jetbrains.compose.resources.Font
import kotlin.math.sin

internal val PLATE = Color(0xFF22323F)
internal val INK = Color(0xFFFBF3E8)
internal val ACCENT = Color(0xFFF7DCB9)

/** The game lives outside Compose. [frame] redraws the board every frame; [turn] redraws the buttons, only when they may change. */
private class Clock(val stage: Stage) {
    var frame by mutableIntStateOf(0)
        private set
    var turn by mutableIntStateOf(stage.turn)
        private set
    val glass = Glass()

    /** Runs while the app is on screen. */
    suspend fun run() {
        var last = 0L
        while (true) withFrameNanos { now ->
            /* the first stones wait for the lake, so nobody misses them coming up */
            if (last != 0L && glass.state != Glass.Is.STARTING) stage.tick((now - last) / 1e9f)
            last = now
            glass.show()
            frame++
            turn = stage.turn
        }
    }
}

/**
 * The lake with its board, and the few buttons over it. The release and the boards sheet come in the last step of docs/PORTING.md.
 * [senses]: the phone's speaker and motor. An iPhone has none yet. [quiet]: the phone asks for less motion.
 */
@Composable
fun TarnApp(session: Session, settings: Settings, senses: Senses = Silence, quiet: Boolean) {
    val stage = remember(session, senses) { Stage(session, senses) }
    var sound by remember(settings) { mutableStateOf(settings.sound) }
    LaunchedEffect(senses, sound) { senses.sound(sound) }
    val clock = remember(stage) { Clock(stage) }
    val serif = FontFamily(Font(Res.font.marcellus_regular))
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    val top = insets.calculateTopPadding()
    val foot = insets.calculateBottomPadding()
    stage.quiet = quiet

    Box(Modifier.fillMaxSize().background(LAKE), Alignment.TopCenter) {
        BoxWithConstraints(Modifier.widthIn(max = 520.dp).fillMaxSize()) {
            val w = maxWidth.value
            val h = maxHeight.value
            remember(stage, w, h, top, foot) { stage.resize(w, h, (top + 50.dp).value, foot.value) }
            LaunchedEffect(clock) { clock.run() }
            clock.turn
            Lake(clock, stage.at, serif)
            Touch(clock)
            Bar(serif, top, stage::restart, sound) {
                sound = !sound
                settings.sound = sound
            }
            when (stage.phase) {
                Phase.PLAY -> Undo(clock, foot, Modifier.align(Alignment.BottomCenter))
                Phase.HUSH -> Unit
                Phase.REST -> End(clock, serif, foot, Modifier.align(Alignment.BottomCenter))
            }
        }
    }
}

private val LAKE = Brush.verticalGradient(0f to Color(0xFF3A4F60), 0.16f to Color(0xFF8199AB), 0.2f to Color(0xFF5B7288), 1f to PLATE)

@Composable
private fun Lake(clock: Clock, at: Layout, serif: FontFamily) {
    val stage = clock.stage
    val glass = clock.glass
    if (glass.state == Glass.Is.MISSING) {
        val measurer = rememberTextMeasurer()
        val density = LocalDensity.current
        val picture = remember(at, serif, density) { BoardPicture(stage, measurer, serif, density) }
        Canvas(Modifier.fillMaxSize()) {
            clock.frame
            with(picture) { draw() }
        }
        return
    }
    val painter = remember(stage) { LakePainter(stage, Light.DAWN) }
    LakeSurface(painter, glass, serif, Modifier.fillMaxSize())
    /* covers the lake until its first picture is there, then clears */
    val cover by animateFloatAsState(if (glass.state == Glass.Is.STARTING) 1f else 0f, tween(400))
    if (cover > 0) Canvas(Modifier.fillMaxSize()) { drawRect(LAKE, alpha = cover) }
}

/** Takes the thumb, and shows the one that hints. While nothing here moves it is not drawn again, which leaves the chip to the lake. */
@Composable
private fun Touch(clock: Clock) {
    val stage = clock.stage
    Canvas(
        Modifier.fillMaxSize().pointerInput(stage) {
            awaitEachGesture {
                val down = awaitFirstDown()
                stage.down(down.position.x / this.density, down.position.y / this.density)
                while (true) {
                    val c = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                    if (c == null || c.isConsumed) {
                        stage.cancel()
                        break
                    }
                    stage.move(c.position.x / this.density, c.position.y / this.density)
                    if (!c.pressed) {
                        stage.up()
                        break
                    }
                }
            }
        },
    ) {
        clock.turn
        if (stage.hints) {
            clock.frame
            ghost(stage.hint())
        }
    }
}

@Composable
private fun Bar(serif: FontFamily, top: Dp, restart: () -> Unit, sound: Boolean, toggle: () -> Unit) {
    Row(
        Modifier.padding(top = top).fillMaxWidth().height(50.dp).padding(start = 16.dp, end = 4.dp),
        Arrangement.Start,
        Alignment.CenterVertically,
    ) {
        BasicText("Tarn", Modifier.weight(1f), style = TextStyle(INK, 21.sp, fontFamily = serif))
        Canvas(
            Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = restart).semantics { contentDescription = "Start this board again" },
        ) { roundArrow(8.dp.toPx(), again = true) }
        Canvas(
            Modifier.size(48.dp).clip(CircleShape).toggleable(sound, role = Role.Switch) { toggle() }.semantics { contentDescription = "Sound" },
        ) { note(sound) }
    }
}

/** Two joined notes. With the sound off they fade back and a line goes through them. */
private fun DrawScope.note(on: Boolean) {
    /* the web game's picture is 20 units wide, drawn at 21 */
    val u = 1.05.dp.toPx()
    val at = { x: Float, y: Float -> center + Offset((x - 10) * u, (y - 10) * u) }
    val alpha = if (on) 1f else 0.4f
    val line = 1.8f * u
    val stem = Path().apply {
        at(7.5f, 15f).let { moveTo(it.x, it.y) }
        for (p in listOf(at(7.5f, 5f), at(15.5f, 3.5f), at(15.5f, 13f))) lineTo(p.x, p.y)
    }
    drawPath(stem, INK, alpha, Stroke(line, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawCircle(INK, 2 * u, at(5.5f, 15f), alpha, Stroke(line))
    drawCircle(INK, 2 * u, at(13.5f, 13f), alpha, Stroke(line))
    if (!on) drawLine(INK, at(2.5f, 2.5f), at(17.5f, 17.5f), line, StrokeCap.Round)
}

/** One quiet control while playing, under the thumb. It warms and slowly pulses when no move is left. */
@Composable
private fun Undo(clock: Clock, foot: Dp, modifier: Modifier) {
    val stage = clock.stage
    clock.turn
    val any = stage.session.moves.isNotEmpty()
    val stuck = stage.session.stuck
    val halo = remember { Brush.radialGradient(listOf(ACCENT, ACCENT.copy(alpha = 0f))) }
    Canvas(
        modifier.padding(bottom = foot + 16.dp).size(60.dp).clip(CircleShape)
            .clickable(enabled = any, role = Role.Button, onClick = stage::undo)
            .semantics {
                contentDescription = "Undo"
                if (stuck) stateDescription = "No move is left"
            },
    ) {
        if (stuck || stage.glow > 0.01f) clock.frame
        val warm = stage.glow * (0.7f + 0.3f * sin(stage.time * 2.2f))
        drawCircle(halo, alpha = warm)
        drawCircle(PLATE, 25.dp.toPx(), alpha = 0.4f + 0.35f * stage.glow)
        drawCircle(ACCENT, 25.dp.toPx(), alpha = stage.glow, style = Stroke(2.dp.toPx()))
        roundArrow(8.5.dp.toPx(), alpha = if (any) 0.9f else 0.28f)
    }
}

/** Undo points back to the left. Start again is nearly a whole turn and points the other way, so the two never look alike. */
private fun DrawScope.roundArrow(r: Float, again: Boolean = false, alpha: Float = 1f) = scale(if (again) -1f else 1f, 1f) {
    val line = 2.1.dp.toPx()
    val c = center
    drawArc(INK, -155f, if (again) 310f else 267f, false, c - Offset(r, r), Size(r * 2, r * 2), alpha, Stroke(line, cap = StrokeCap.Round))
    val tip = Offset(c.x - r * 0.95f, c.y - r * 0.42f)
    drawLine(INK, Offset(tip.x - r * 0.08f, tip.y - r * 0.8f), tip, line, StrokeCap.Round, alpha = alpha)
    drawLine(INK, tip, Offset(tip.x + r * 0.8f, tip.y - r * 0.08f), line, StrokeCap.Round, alpha = alpha)
}

@Composable
private fun End(clock: Clock, serif: FontFamily, foot: Dp, modifier: Modifier) {
    val stage = clock.stage
    /* they fade in, and wait a moment so a quick tap on undo does not land on one of them */
    val ready = { stage.phaseTime > 0.35f }
    Column(
        modifier.graphicsLayer {
            if (stage.phaseTime < 1.2f) clock.frame
            val t = ((stage.phaseTime - 0.35f) / 0.8f).coerceIn(0f, 1f)
            alpha = 1 - (1 - t) * (1 - t) * (1 - t)
        }.padding(start = 22.dp, end = 22.dp, bottom = foot + 46.dp).widthIn(max = 330.dp),
        Arrangement.spacedBy(16.dp),
        Alignment.CenterHorizontally,
    ) {
        BasicText(stage.session.endLine(), style = TextStyle(INK, 19.sp, fontFamily = serif, textAlign = TextAlign.Center))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Choice("Again", INK, PLATE.copy(alpha = 0.6f), Modifier.weight(1f)) { if (ready()) stage.again() }
            Choice("Next", PLATE, INK, Modifier.weight(1f)) { if (ready()) stage.next() }
        }
    }
}

@Composable
private fun Choice(text: String, ink: Color, plate: Color, modifier: Modifier, act: () -> Unit) {
    val sans = FontFamily(Font(Res.font.instrument_sans_semibold, FontWeight.SemiBold))
    Box(modifier.height(52.dp).clip(RoundedCornerShape(26.dp)).background(plate).clickable(role = Role.Button, onClick = act), Alignment.Center) {
        BasicText(text, style = TextStyle(ink, 17.sp, FontWeight.SemiBold, fontFamily = sans))
    }
}
