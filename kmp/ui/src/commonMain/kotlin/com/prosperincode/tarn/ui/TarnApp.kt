package com.prosperincode.tarn.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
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
import com.prosperincode.tarn.game.Maker
import com.prosperincode.tarn.game.Oracle
import com.prosperincode.tarn.game.Phase
import com.prosperincode.tarn.game.Session
import com.prosperincode.tarn.game.Settings
import com.prosperincode.tarn.game.Stage
import com.prosperincode.tarn.picture.LakePainter
import com.prosperincode.tarn.picture.Light
import com.prosperincode.tarn.picture.SHORES
import com.prosperincode.tarn.rules.Outlook
import com.prosperincode.tarn.rules.Sim
import com.prosperincode.tarn.sound.Senses
import com.prosperincode.tarn.sound.Silence
import com.prosperincode.tarn.ui.res.Res
import com.prosperincode.tarn.ui.res.instrument_sans_regular
import com.prosperincode.tarn.ui.res.instrument_sans_semibold
import com.prosperincode.tarn.ui.res.marcellus_regular
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.Font
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

internal val PLATE = Color(0xFF22323F)
internal val INK = Color(0xFFFBF3E8)
internal val ACCENT = Color(0xFFF7DCB9)
private val MOON_INK = Color(0xFFE6EDFB)
private fun inkOf(light: Light) = if (light == Light.MOON) MOON_INK else INK

/** The game lives outside Compose. [frame] redraws the board every frame; [turn] redraws the buttons, only when they may change. */
private class Clock(val stage: Stage, val painter: LakePainter) {
    var frame by mutableIntStateOf(0)
        private set
    var turn by mutableIntStateOf(stage.turn)
        private set
    val glass = Glass()

    /** Draws once, without moving time on. */
    fun show() {
        glass.show()
        frame++
        turn = stage.turn
    }

    /** Runs while the game is on screen and nothing covers it. */
    suspend fun run() {
        var last = 0L
        while (true) withFrameNanos { now ->
            /* the first stones wait for the lake, so nobody misses them coming up */
            if (last != 0L && glass.state != Glass.Is.STARTING) stage.tick((now - last) / 1e9f)
            last = now
            show()
        }
    }
}

private enum class Over { NOTHING, BOARDS, PICTURE }

/**
 * The lake with its board, the few buttons over it, and the two sheets.
 * [senses]: the phone's speaker and motor. [outlet]: its gallery and other apps. An iPhone has neither yet.
 * [quiet]: the phone asks for less motion.
 */
@Composable
fun TarnApp(session: Session, settings: Settings, senses: Senses = Silence, outlet: Outlet? = null, quiet: Boolean) {
    val scope = rememberCoroutineScope()
    val stage = remember(session, senses) { Stage(session, senses, Seeker(scope)) }
    var sound by remember(settings) { mutableStateOf(settings.sound) }
    var light by remember(settings) { mutableStateOf(settings.light) }
    LaunchedEffect(senses, sound) { senses.sound(sound) }
    val clock = remember(stage) { Clock(stage, LakePainter(stage, settings.light)) }
    val faces = Faces(FontFamily(Font(Res.font.marcellus_regular)), FontFamily(Font(Res.font.instrument_sans_regular), Font(Res.font.instrument_sans_semibold, FontWeight.SemiBold)))
    val studio = rememberStudio(faces.serif)
    val prints = remember(studio) { Prints(studio) }
    /* the board the player waits for */
    var wanted by remember(session) { mutableStateOf<String?>(null) }
    val maker = remember(session) {
        /* one for the player and one made ahead: more at once would only make each of them slower */
        val bench = Dispatchers.Default.limitedParallelism(2)
        /* everything but the making itself happens on the main thread, which is the one the scope uses */
        Maker(session, { key, there -> scope.launch { there(withContext(bench) { Session.boardOf(key) }) } }) { wanted = it }
    }
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    val top = insets.calculateTopPadding()
    val foot = insets.calculateBottomPadding()
    var over by remember { mutableStateOf(Over.NOTHING) }
    /* a player who goes elsewhere no longer waits for a board */
    val go = { to: Over ->
        maker.forget()
        over = to
    }
    val close = { go(Over.NOTHING) }
    val again = {
        maker.forget()
        stage.restart()
    }
    stage.quiet = quiet
    /* whatever only a screen reader needs is there only for one */
    val heard = listening()

    Box(Modifier.fillMaxSize().background(plain(light)), Alignment.TopCenter) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val w = maxWidth.value
            val h = maxHeight.value
            remember(stage, w, h, top, foot) { stage.resize(w, h, (top + 50.dp).value, foot.value) }
            /* the game waits while a sheet covers it, but the lake beside the sheet gets the window's new size */
            LaunchedEffect(clock, over) { if (over == Over.NOTHING) clock.run() }
            LaunchedEffect(clock, w, h, top, foot) { if (over != Over.NOTHING) clock.show() }
            clock.turn
            /* a sheet also covers it for a screen reader */
            Box(if (over == Over.NOTHING) Modifier.fillMaxSize() else Modifier.fillMaxSize().clearAndSetSemantics { }) {
                Lake(clock, stage.at, light, faces.serif)
                Touch(clock, Modifier.align(Alignment.TopCenter))
                Bar(faces.serif, top, Modifier.align(Alignment.TopCenter), { stage.cancel(); go(Over.BOARDS) }, again, sound) {
                    sound = !sound
                    settings.sound = sound
                }
                if (heard) BoardItems(stage, stage.at, clock.turn)
                when (stage.phase) {
                    Phase.PLAY -> Undo(clock, light, foot, Modifier.align(Alignment.BottomCenter))
                    Phase.HUSH, Phase.RELEASE -> Unit
                    Phase.KEEP -> {
                        End(
                            clock, light, faces, foot, Modifier.align(if (stage.at.aside) Alignment.BottomEnd else Alignment.BottomCenter), waiting = wanted != null, heard = heard,
                            again = again, next = { session.following.let { maker.open(it) { stage.start(it) } } }, picture = { go(Over.PICTURE) },
                        )
                        /* a sheet has other boards to ask for */
                        if (over == Over.NOTHING) MakeAhead(maker, listOf(session.following))
                    }
                }
            }
            when (over) {
                Over.NOTHING -> Unit
                Over.BOARDS -> {
                    /* a sheet may lie open past midnight, or while the phone is given another date */
                    var day by remember { mutableIntStateOf(today()) }
                    LaunchedEffect(Unit) {
                        while (true) {
                            delay(10_000)
                            day = today()
                        }
                    }
                    val album = remember(day) { session.album(day) }
                    MakeAhead(maker, listOf(album.today, album.newEndless, album.newBonus))
                    BoardsSheet(
                        album, session.key, wanted, light, prints, faces, foot, session::keepsake,
                        open = { key ->
                            maker.open(key) {
                                stage.start(key)
                                close()
                            }
                        },
                        choose = {
                            settings.light = it
                            light = it
                            clock.painter.light = it
                            clock.show()
                        },
                        leave = {
                            maker.forget()
                            day = today()
                        },
                        close = close,
                    )
                }
                Over.PICTURE -> session.keepsake(session.key)?.let { PictureSheet(it, prints, outlet, faces, foot, close) }
            }
        }
    }
}

/** The boards the player is likely to ask for next, for as long as this stands. */
@Composable
private fun MakeAhead(maker: Maker, keys: List<String>) {
    DisposableEffect(maker, keys) {
        maker.ahead(keys)
        onDispose { maker.ahead(emptyList()) }
    }
}

/**
 * Looks on another thread whether the board can still be finished, one question at a time. A newer question stops the one before it, and
 * an answer that was stopped never arrives. [scope] is the main thread's, so answers come between two frames.
 */
private class Seeker(private val scope: CoroutineScope) : Oracle {
    private val aside = Dispatchers.Default.limitedParallelism(1)
    private var job: Job? = null

    override fun ask(from: Sim, answer: (Boolean?) -> Unit) {
        job?.cancel()
        job = scope.launch { answer(withContext(aside) { Outlook.canFinish(from) { isActive } }) }
    }
}

/** What stands behind the plain board, and covers the lake until it is ready. */
private fun plain(light: Light) = if (light == Light.DAWN) LAKE else NIGHT
private val LAKE = Brush.verticalGradient(0f to Color(0xFF3A4F60), 0.16f to Color(0xFF8199AB), 0.2f to Color(0xFF5B7288), 1f to PLATE)
private val NIGHT = Brush.verticalGradient(0f to Color(0xFF131D3A), 0.16f to Color(0xFF6A658F), 0.2f to Color(0xFF3B507C), 1f to Color(0xFF13213C))

@Composable
private fun Lake(clock: Clock, at: Layout, light: Light, serif: FontFamily) {
    val stage = clock.stage
    val glass = clock.glass
    if (glass.state == Glass.Is.MISSING) {
        val measurer = rememberTextMeasurer()
        val density = LocalDensity.current
        val picture = remember(at, light, serif, density) { BoardPicture(stage, light, measurer, serif, density) }
        Canvas(Modifier.fillMaxSize()) {
            clock.frame
            with(picture) { draw() }
        }
        return
    }
    LakeSurface(clock.painter, glass, serif, Modifier.fillMaxSize())
    /* covers the lake until its first picture is there, then clears */
    val cover by animateFloatAsState(if (glass.state == Glass.Is.STARTING) 1f else 0f, tween(400))
    if (cover > 0) Canvas(Modifier.fillMaxSize()) { drawRect(plain(light), alpha = cover) }
}

/**
 * Takes the thumb, and shows the one that hints. While nothing here moves it is not drawn again, which leaves the chip to the lake.
 * Only the board's box takes touches, so a hand that holds a tablet beside it is not in the way of the one that plays.
 */
@Composable
private fun Touch(clock: Clock, modifier: Modifier) {
    val stage = clock.stage
    Box(
        modifier.widthIn(max = Layout.BOX.dp).fillMaxSize().pointerInput(stage) {
            awaitEachGesture {
                val down = awaitFirstDown()
                val left = stage.at.left
                stage.down(left + down.position.x / this.density, down.position.y / this.density)
                while (true) {
                    val c = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                    if (c == null || c.isConsumed) {
                        stage.cancel()
                        break
                    }
                    stage.move(left + c.position.x / this.density, c.position.y / this.density)
                    if (!c.pressed) {
                        stage.up()
                        break
                    }
                }
            }
        },
    )
    Canvas(Modifier.fillMaxSize()) {
        clock.turn
        if (stage.hints) {
            clock.frame
            ghost(stage.hint())
        }
    }
}

@Composable
private fun Bar(serif: FontFamily, top: Dp, modifier: Modifier, boards: () -> Unit, restart: () -> Unit, sound: Boolean, toggle: () -> Unit) {
    Row(
        modifier.widthIn(max = Layout.BOX.dp).padding(top = top).fillMaxWidth().height(50.dp).padding(start = 16.dp, end = 4.dp),
        Arrangement.Start,
        Alignment.CenterVertically,
    ) {
        BasicText("Tarn", Modifier.weight(1f), style = TextStyle(INK, 21.sp, fontFamily = serif))
        Canvas(
            Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = boards).semantics { contentDescription = "Boards and album" },
        ) { fourTiles() }
        Canvas(
            Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = restart).semantics { contentDescription = "Start this board again" },
        ) { roundArrow(8.dp.toPx(), again = true) }
        Canvas(
            Modifier.size(48.dp).clip(CircleShape).toggleable(sound, role = Role.Switch) { toggle() }.semantics { contentDescription = "Sound" },
        ) { note(sound) }
    }
}

/** The boards sheet in small. */
private fun DrawScope.fourTiles() {
    val u = 1.05.dp.toPx()
    val line = Stroke(1.8f * u)
    for (x in floatArrayOf(3f, 11.5f)) for (y in floatArrayOf(3f, 12f))
        drawRoundRect(INK, center + Offset((x - 10) * u, (y - 10) * u), Size(5.5f * u, (if (y < 10) 6f else 5f) * u), CornerRadius(1.5f * u), line)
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

/**
 * One quiet control while playing, under the thumb. Held, it goes on taking back moves. A thin ring stands round it when the player goes
 * on after the board was lost. It warms and slowly pulses when no move is left.
 */
@Composable
private fun Undo(clock: Clock, light: Light, foot: Dp, modifier: Modifier) {
    val stage = clock.stage
    clock.turn
    val any = stage.session.moves.isNotEmpty()
    val stuck = stage.session.stuck
    val vain = stage.vain
    val sign = stage.sign
    val ink = inkOf(light)
    val reach = with(LocalDensity.current) { 65.dp.toPx() }
    val presses = remember { MutableInteractionSource() }
    val halo = remember(ink, reach) { Brush.radialGradient(0.23f to ink, 1f to ink.copy(alpha = 0f), radius = reach) }
    Canvas(
        modifier.padding(bottom = foot + 16.dp).size(60.dp)
            /* before the clip, because the glow reaches well past the button */
            .drawBehind {
                /* the ring is only drawn again while it comes or goes */
                if (stuck || stage.glow > 0.01f || stage.ring != if (vain) 1f else 0f) clock.frame
                drawCircle(halo, reach, alpha = 0.5f * stage.glow * (0.7f + 0.3f * sin(stage.time * 2.2f)))
                if (stage.ring > 0) drawCircle(ink, 30.dp.toPx(), alpha = 0.55f * stage.ring, style = Stroke(1.5.dp.toPx()))
            }
            .clip(CircleShape)
            /* keys and screen readers come this way and take back one move. A touch is taken first by what is inside it */
            .clickable(presses, LocalIndication.current, enabled = any, role = Role.Button, onClick = stage::undo)
            .semantics {
                contentDescription = "Undo"
                if (sign != null) stateDescription = sign
            }
            .pointerInput(stage) {
                awaitEachGesture {
                    val down = awaitFirstDown().also { it.consume() }
                    val press = PressInteraction.Press(down.position)
                    if (stage.session.moves.isNotEmpty()) presses.tryEmit(press)
                    stage.undoDown()
                    while (true) {
                        val c = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                        if (c == null || c.isConsumed || off(c.position)) {
                            stage.undoCancel()
                            break
                        }
                        if (!c.pressed) {
                            stage.undoUp()
                            break
                        }
                    }
                    presses.tryEmit(PressInteraction.Release(press))
                }
            },
    ) {
        drawCircle(PLATE, 25.dp.toPx(), alpha = 0.34f)
        roundArrow(8.5.dp.toPx(), alpha = if (any) 0.82f else 0.24f, ink = ink)
    }
}

/** The thumb has slid 24 dp or more off the button. */
private fun PointerInputScope.off(at: Offset): Boolean {
    val far = 24.dp.toPx()
    return at.x <= -far || at.y <= -far || at.x >= size.width + far || at.y >= size.height + far
}

/** Undo points back to the left. Start again is nearly a whole turn and points the other way, so the two never look alike. */
private fun DrawScope.roundArrow(r: Float, again: Boolean = false, alpha: Float = 1f, ink: Color = INK) = scale(if (again) -1f else 1f, 1f) {
    val line = 2.1.dp.toPx()
    val c = center
    drawArc(ink, -155f, if (again) 310f else 267f, false, c - Offset(r, r), Size(r * 2, r * 2), alpha, Stroke(line, cap = StrokeCap.Round))
    val tip = Offset(c.x - r * 0.95f, c.y - r * 0.42f)
    drawLine(ink, Offset(tip.x - r * 0.08f, tip.y - r * 0.8f), tip, line, StrokeCap.Round, alpha = alpha)
    drawLine(ink, tip, Offset(tip.x + r * 0.8f, tip.y - r * 0.08f), line, StrokeCap.Round, alpha = alpha)
}

/** The dark of the finished picture's own water. */
private fun deep(light: Light, shore: Int): Color {
    val hues = FloatArray(Light.SIZE).also { light.at(1f, FloatArray(SHORES) { n -> if (n == shore - 1) 1f else 0f }, it) }
    return Color(hues[Light.DEEP], hues[Light.DEEP + 1], hues[Light.DEEP + 2])
}

/* how dark the shade is, how far up and down it goes at least, and the part of the way that is all dark. The same as SHADE in view.js */
private const val DARK = 0.76f
private const val HIGH = 90f
private const val CORE = 0.24f

/**
 * A soft dark over the water behind the end line, so it can be read over the brightest of it. It has no edge: it is all dark behind the letters
 * and fades out round them. With a larger text size it grows, and reaches round the corners of several lines. [row]: how high one of them is.
 */
private fun Modifier.shade(dark: Color, row: () -> Int, shown: () -> Float) = drawWithCache {
    /* half as high as what is all dark, and with the way it fades */
    val full = max((HIGH * CORE).dp.toPx(), size.height / 2 + 8.dp.toPx())
    val high = full + (HIGH * (1 - CORE)).dp.toPx()
    val core = full / high
    val last = ((size.height - row()) / 2).coerceAtLeast(0f) / full
    val wide = (size.width / 2 + 4.dp.toPx()) / core / sqrt(1 - last * last)
    val stops = Array(9) { i ->
        val t = i / 8f
        core + (1 - core) * t to dark.copy(alpha = DARK * if (t < 0.5f) 1 - 2 * t * t else 2 * (1 - t) * (1 - t))
    }
    val brush = Brush.radialGradient(*stops, center = Offset.Zero, radius = wide)
    onDrawBehind {
        translate(size.width / 2, size.height / 2) {
            scale(1f, high / wide, Offset.Zero) { drawRect(brush, Offset(-wide, -wide), Size(wide * 2, wide * 2), shown()) }
        }
    }
}

@Composable
private fun End(
    clock: Clock, light: Light, faces: Faces, foot: Dp, modifier: Modifier, waiting: Boolean, heard: Boolean, again: () -> Unit, next: () -> Unit, picture: () -> Unit,
) {
    val stage = clock.stage
    val ink = inkOf(light)
    /* they fade in, and wait a moment so a quick tap on undo does not land on one of them */
    val ready = { stage.phaseTime > 0.35f }
    val shown = {
        if (stage.phaseTime < Stage.SHOWN) clock.frame
        val t = ((stage.phaseTime - 0.35f) / 0.8f).coerceIn(0f, 1f)
        1 - (1 - t) * (1 - t) * (1 - t)
    }
    val dark = remember(light, stage.session.shore) { deep(light, stage.session.shore) }
    var row by remember { mutableIntStateOf(0) }
    /* in a wide and low window they stand beside the cairn */
    Column(
        modifier.padding(start = Layout.ASIDE_OFF.dp, end = Layout.ASIDE_OFF.dp, bottom = foot + 46.dp).widthIn(max = stage.at.endWide.dp),
        Arrangement.spacedBy(16.dp),
        Alignment.CenterHorizontally,
    ) {
        BasicText(
            /* the shade reaches past the words, so it is drawn outside their layer, which would cut it off. A screen reader has them from BoardItems */
            stage.session.endLine(), Modifier.shade(dark, { row }, shown).graphicsLayer { alpha = shown() }.then(if (heard) Modifier.clearAndSetSemantics { } else Modifier),
            TextStyle(ink, 19.sp, fontFamily = faces.serif, textAlign = TextAlign.Center), { row = it.getLineBottom(0).roundToInt() },
        )
        Row(Modifier.graphicsLayer { alpha = shown() }, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Choice("Again", ink, PLATE.copy(alpha = 0.6f), faces, Modifier.weight(1f)) { if (ready()) again() }
            Choice("Next", PLATE, ink, faces, Modifier.weight(1f).waiting(waiting)) { if (ready()) next() }
            Choice("Picture", ink, PLATE.copy(alpha = 0.6f), faces, Modifier.weight(1f)) { if (ready()) picture() }
        }
    }
}

/** A button whose board is not there yet: a little dimmed, and a screen reader says why. */
internal fun Modifier.waiting(on: Boolean): Modifier = if (on) alpha(0.55f).semantics { stateDescription = "One moment" } else this

@Composable
private fun Choice(text: String, ink: Color, plate: Color, faces: Faces, modifier: Modifier, act: () -> Unit) {
    Box(modifier.height(52.dp).clip(RoundedCornerShape(26.dp)).background(plate).clickable(role = Role.Button, onClick = act).padding(horizontal = 8.dp), Alignment.Center) {
        BasicText(text, style = TextStyle(ink, 17.sp, FontWeight.SemiBold, fontFamily = faces.sans), maxLines = 1, autoSize = fitting(17f))
    }
}
