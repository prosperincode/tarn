package com.prosperincode.tarn.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prosperincode.tarn.game.Album
import com.prosperincode.tarn.game.Days
import com.prosperincode.tarn.game.Keepsake
import com.prosperincode.tarn.game.Layout
import com.prosperincode.tarn.game.Recent
import com.prosperincode.tarn.picture.Light
import kotlinx.coroutines.launch

private val FAINT = Color.White.copy(alpha = 0.1f)
private val SCRIM = Color(10, 12, 18, 128)
private val SHADE = Brush.verticalGradient(listOf(Color.Transparent, Color(8, 10, 16, 179)))

/** With the phone's text size turned up, a word that no longer fits its button gets smaller, never cut. */
internal fun fitting(size: Float) = TextAutoSize.StepBased((size * 0.4f).sp, size.sp, 0.5f.sp)

internal class Faces(val serif: FontFamily, val sans: FontFamily)

/** Finished pictures that have been drawn since the app was opened. An album may hold a thousand, so only the last ones are kept. */
internal class Prints(private val studio: Studio?) {
    /* more than any screen shows at once. Each takes 288 kB */
    private val small = Recent<Keepsake, ImageBitmap>(60)

    /** This phone cannot draw the lake, so pictures are plain. */
    var plain by mutableStateOf(studio == null)
        private set

    fun ready(k: Keepsake): ImageBitmap? = small[k]

    /** The small one for the boards sheet. */
    suspend fun small(k: Keepsake): ImageBitmap? = small[k] ?: make(k, 240, 300, 1f)?.also { small[k] = it }

    /** 1080 by 1350 dots, to keep or share. */
    suspend fun large(k: Keepsake): ImageBitmap? = make(k, 540, 675, 2f)

    private suspend fun make(k: Keepsake, w: Int, h: Int, scale: Float): ImageBitmap? {
        if (plain) return null
        return studio?.make(k, w, h, scale) ?: null.also { plain = true }
    }
}

/**
 * A panel over the game, which waits underneath. [back] is one step back for a page behind another, and null for one that lies on the game.
 * A tap beside the panel always goes to the game. [head] stands in the place of the [title], and [side] is the room beside everything.
 */
@Composable
private fun Sheet(
    title: String, faces: Faces, foot: Dp, close: () -> Unit, back: (() -> Unit)? = null, state: LazyListState = rememberLazyListState(), side: Dp = 18.dp,
    head: (@Composable () -> Unit)? = null, content: LazyListScope.() -> Unit,
) {
    OnBack(true, back ?: close)
    Box(Modifier.fillMaxSize().background(SCRIM).pointerInput(close) { detectTapGestures { close() } }, Alignment.BottomCenter) {
        BoxWithConstraints(Modifier.fillMaxSize(), Alignment.BottomCenter) {
            LazyColumn(
                Modifier.widthIn(max = Layout.BOX.dp).fillMaxWidth().heightIn(max = maxHeight * 0.92f)
                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)).background(PLATE)
                    .pointerInput(Unit) { detectTapGestures { } }
                    .semantics { paneTitle = title },
                state,
                PaddingValues(side, 22.dp, side, 26.dp + foot),
            ) {
                item { if (head != null) head() else BasicText(title, Modifier.semantics { heading() }, TextStyle(INK, 30.sp, fontFamily = faces.serif)) }
                content()
                item {
                    Wide(
                        if (back == null) "Back to the game" else "Back to the boards", PLATE, ACCENT, RoundedCornerShape(26.dp), faces,
                        Modifier.padding(18.dp - side, 18.dp, 18.dp - side, 0.dp).fillMaxWidth(), back ?: close,
                    )
                }
            }
        }
    }
}

@Composable
private fun Wide(text: String, ink: Color, plate: Color, shape: RoundedCornerShape, faces: Faces, modifier: Modifier, act: () -> Unit) {
    Box(modifier.heightIn(min = 52.dp).clip(shape).background(plate).clickable(role = Role.Button, onClick = act).padding(10.dp, 6.dp), Alignment.Center) {
        BasicText(text, style = TextStyle(ink, 16.sp, FontWeight.SemiBold, fontFamily = faces.sans, textAlign = TextAlign.Center))
    }
}

/* ---------- the boards ---------- */

/** Five tiles stand in a row, on any phone and with any size of text. */
private const val ROW = 5

/** A page behind the boards sheet: a month, or every board of one kind. */
private sealed interface Page {
    class Month(val month: Int) : Page
    class All(val title: String, val one: String, val keys: List<String>) : Page
}

/**
 * Every board there is, and the album: a finished board shows the picture the player left on it. Nothing is locked, and nothing says what is
 * missing. Behind the sheet lie the days, month by month, and every endless and bonus board.
 * [wanted]: the board the player asked for and that is still being made. [leave]: the player goes to another page, and waits no longer.
 */
@Composable
internal fun BoardsSheet(
    album: Album, here: String, wanted: String?, light: Light, prints: Prints, faces: Faces, foot: Dp, keepsake: (String) -> Keepsake?,
    open: (String) -> Unit, choose: (Light) -> Unit, leave: () -> Unit, close: () -> Unit,
) {
    var page by remember { mutableStateOf<Page?>(null) }
    /* the sheet stands where it was left when the player comes back to it */
    val sheet = rememberLazyListState()
    var unfolded by remember { mutableStateOf(emptySet<Int>()) }
    val go = { to: Page? ->
        leave()
        page = to
    }
    val tile = @Composable { key: String, label: String, spoken: String, modifier: Modifier, day: Boolean ->
        val finished = key in album.finished
        val kept = remember(key) { if (finished) keepsake(key) else null }
        Tile(label, spoken + album.found(key), kept, finished, key == here, key == wanted, day, prints, faces, modifier) { open(key) }
    }
    val numbered = @Composable { one: String, key: String, m: Modifier -> key.drop(1).let { tile(key, it, "$one $it", m, false) } }
    when (val p = page) {
        null -> Sheet("Tarn", faces, foot, close, state = sheet) {
            title("Today", faces)
            tiles(album.topDays) { key, m ->
                val day = dayLabel(key.drop(1).toInt())
                tile(key, day, if (key == album.today) "Today, $day" else day, m, false)
            }
            item {
                BasicText(
                    "The same board for everyone. A day you miss is only a day you missed.", Modifier.padding(top = 8.dp),
                    TextStyle(INK.copy(alpha = 0.78f), 14.sp, fontFamily = faces.sans, lineHeight = 21.sp),
                )
            }
            more("All days", faces) { go(Page.Month(album.opening(here))) }
            /* a tile says how far along its shore a board stands */
            for (shore in album.shores) {
                val open = shore.open || shore.number in unfolded
                if (shore.open) title(shore.name, faces)
                else item(contentType = "fold") { Fold(shore.name, open, faces) { unfolded = if (open) unfolded - shore.number else unfolded + shore.number } }
                if (open) tiles(shore.boards) { key, m -> (shore.boards.indexOf(key) + 1).let { tile(key, "$it", "${shore.name}, $it", m, false) } }
            }
            title("Endless", faces)
            tiles(album.topEndless) { key, m ->
                if (key == album.newEndless) tile(key, "New", "New endless board", m, false) else numbered("Endless board", key, m)
            }
            if (album.moreEndless) more("All endless boards", faces) { go(Page.All("Endless boards", "Endless board", album.endless)) }
            title("Light", faces)
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (l in Light.entries) LightChoice(l.title, l == light, faces, Modifier.weight(1f)) { choose(l) }
                }
            }
            /* The web game has an AD mark on the second light and on this button. Both are simply open here. Any offer that belongs
               to the free version goes in this section, and may only ever add a light or a board. */
            title("Something extra", faces)
            item { Wide("Bonus board ${album.newBonus.drop(1)}", INK, FAINT, RoundedCornerShape(14.dp), faces, Modifier.fillMaxWidth().waiting(wanted == album.newBonus)) { open(album.newBonus) } }
            if (album.bonus.isNotEmpty()) {
                item { Spacer(Modifier.size(8.dp)) }
                tiles(album.topBonus) { key, m -> numbered("Bonus board", key, m) }
            }
            if (album.moreBonus) more("All bonus boards", faces) { go(Page.All("Bonus boards", "Bonus board", album.bonus)) }
        }
        is Page.All -> Sheet(p.title, faces, foot, close, back = { go(null) }) {
            item { Spacer(Modifier.size(12.dp)) }
            tiles(p.keys) { key, m -> numbered(p.one, key, m) }
        }
        is Page.Month -> {
            val week = remember { week() }
            val name = monthLabel(p.month)
            /* the days reach a little past the edge of the heading, so that each has room for a thumb on a narrow phone */
            Sheet(name, faces, foot, close, back = { go(null) }, side = 12.dp, head = { MonthHead(name, p.month, album.months, faces) { go(Page.Month(it)) } }) {
                item {
                    Row(Modifier.padding(top = 8.dp, bottom = 4.dp).clearAndSetSemantics { }) {
                        for (day in week.letters) BasicText(
                            day, Modifier.weight(1f), TextStyle(INK.copy(alpha = 0.78f), 14.sp, fontFamily = faces.sans, textAlign = TextAlign.Center), maxLines = 1, autoSize = fitting(14f),
                        )
                    }
                }
                /* always six weeks high, so the arrows stay under the thumb from month to month */
                val days = album.calendar(p.month, week.start)
                items(6) { i ->
                    Row {
                        for (at in i * 7 until i * 7 + 7) key(p.month, at) {
                            val day = days.getOrNull(at)
                            val m = Modifier.weight(1f)
                            if (day == null) Spacer(m.day())
                            else dayLabel(day.drop(1).toInt()).let { tile(day, "${day.takeLast(2).toInt()}", if (day == album.today) "Today, $it" else it, m, true) }
                        }
                    }
                }
            }
        }
    }
}

private fun LazyListScope.title(text: String, faces: Faces) = item(contentType = "title") {
    BasicText(text, Modifier.padding(top = 18.dp, bottom = 6.dp).semantics { heading() }, TextStyle(ACCENT, 16.sp, FontWeight.SemiBold, fontFamily = faces.sans, lineHeight = 22.sp))
}

private fun LazyListScope.tiles(keys: List<String>, tile: @Composable (String, Modifier) -> Unit) {
    val rows = keys.chunked(ROW)
    items(rows.size, contentType = { "tiles" }) { i ->
        Row(Modifier.padding(top = if (i > 0) 8.dp else 0.dp), Arrangement.spacedBy(8.dp)) {
            /* a row that comes into sight takes the place of one that went, and must not show its pictures */
            for (k in rows[i]) key(k) { tile(k, Modifier.weight(1f)) }
            repeat(ROW - rows[i].size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

private fun LazyListScope.more(text: String, faces: Faces, act: () -> Unit) = item(contentType = "more") {
    Wide(text, INK, FAINT, RoundedCornerShape(14.dp), faces, Modifier.padding(top = 8.dp).fillMaxWidth(), act)
}

/** The name of a shore further on. A tap opens it, and another one folds it up again. */
@Composable
private fun Fold(name: String, open: Boolean, faces: Faces, act: () -> Unit) {
    Row(
        Modifier.padding(top = 18.dp, bottom = if (open) 8.dp else 0.dp).fillMaxWidth().heightIn(min = 52.dp).clip(RoundedCornerShape(14.dp)).background(FAINT)
            .clickable(role = Role.Button, onClick = act)
            .semantics {
                heading()
                if (open) collapse { act(); true } else expand { act(); true }
            }
            .padding(14.dp, 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(name, Modifier.weight(1f), TextStyle(ACCENT, 16.sp, FontWeight.SemiBold, fontFamily = faces.sans))
        Canvas(Modifier.size(20.dp)) { arrow(if (open) 270f else 90f, 5.5.dp.toPx(), ACCENT) }
    }
}

/** An open arrow that points right, turned by so many [degrees]. */
private fun DrawScope.arrow(degrees: Float, reach: Float, ink: Color) = rotate(degrees) {
    val line = 1.8.dp.toPx()
    val tip = center + Offset(reach / 2, 0f)
    drawLine(ink, tip - Offset(reach, reach), tip, line, StrokeCap.Round)
    drawLine(ink, tip - Offset(reach, -reach), tip, line, StrokeCap.Round)
}

/** The month's name between two arrows. At the first and the last month one of them is not there. */
@Composable
private fun MonthHead(name: String, month: Int, months: IntRange, faces: Faces, go: (Int) -> Unit) {
    val step = @Composable { by: Int, word: String ->
        val to = Days.month(month, by)
        if (to !in months) Spacer(Modifier.size(48.dp))
        else Canvas(Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button) { go(to) }.semantics { contentDescription = "$word, ${monthLabel(to)}" }) {
            arrow(if (by < 0) 180f else 0f, 7.dp.toPx(), INK)
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        step(-1, "Earlier")
        BasicText(
            name, Modifier.weight(1f).semantics { heading() }, TextStyle(INK, 30.sp, fontFamily = faces.serif, textAlign = TextAlign.Center),
            maxLines = 1, autoSize = fitting(30f),
        )
        step(1, "Later")
    }
}

/** The room a day takes in a month: its tile, and enough round it for a thumb. */
private fun Modifier.day() = padding(DAY).aspectRatio(0.8f)
private val DAY = 4.dp

/** [day]: one of a month. It stands closer to the others, and is only a number until it is finished. */
@Composable
private fun Tile(
    label: String, spoken: String, keepsake: Keepsake?, finished: Boolean, here: Boolean, waiting: Boolean, day: Boolean, prints: Prints, faces: Faces, modifier: Modifier,
    open: () -> Unit,
) {
    val print by produceState(keepsake?.let(prints::ready), keepsake) { value = keepsake?.let { prints.small(it) } }
    val plain = prints.plain && keepsake != null
    val act = Modifier.clickable(onClick = open).clearAndSetSemantics {
        contentDescription = spoken
        role = Role.Button
        selected = here
        if (waiting) stateDescription = "One moment"
        onClick { open(); true }
    }
    Box(
        modifier.alpha(if (waiting) 0.55f else 1f)
            .then(if (day) Modifier.clip(RoundedCornerShape(12.dp)).then(act).day() else Modifier.aspectRatio(0.8f))
            .drawBehind {
                /* a line round the board that is open now */
                if (here) drawRoundRect(ACCENT, Offset(-2.dp.toPx(), -2.dp.toPx()), Size(size.width + 4.dp.toPx(), size.height + 4.dp.toPx()), CornerRadius(12.dp.toPx()), Stroke(2.dp.toPx()))
            }
            .clip(RoundedCornerShape(10.dp)).then(if (day) Modifier else Modifier.background(FAINT).then(act)),
    ) {
        val p = print
        if (p != null) Image(p, null, Modifier.fillMaxSize())
        else if (plain) PlainPrint(keepsake, Modifier.fillMaxSize())
        else if (finished) Canvas(Modifier.fillMaxSize()) {
            /* a small cairn until the picture is there, or for good if the board was finished before pictures were kept */
            for (i in 0..2) (size.width * (0.2f - i * 0.045f)).let { r ->
                val y = size.height * (0.52f - i * 0.12f)
                drawOval(INK, Offset(center.x - r, y - size.height * 0.055f), Size(r * 2, size.height * 0.11f), 0.7f)
            }
        }
        BasicText(
            label,
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().then(if (p != null || plain) Modifier.background(SHADE) else Modifier).padding(2.dp, 12.dp, 2.dp, 4.dp),
            TextStyle(if (p != null || plain) Color.White else INK, 15.sp, fontFamily = faces.sans, textAlign = TextAlign.Center),
            maxLines = 1, autoSize = fitting(15f),
        )
    }
}

@Composable
private fun PlainPrint(keepsake: Keepsake, modifier: Modifier) {
    BoxWithConstraints(modifier) {
        val w = constraints.maxWidth.toFloat()
        val h = constraints.maxHeight.toFloat()
        val density = maxWidth.value.let { if (it > 0) w / it else 1f }
        val picture = remember(keepsake, w, h) { PlainPicture(keepsake, w, h, density) }
        Canvas(Modifier.fillMaxSize()) { with(picture) { draw() } }
    }
}

/** The light in use has a full plate and a tick, so it is never only a colour that says so. */
@Composable
private fun LightChoice(text: String, on: Boolean, faces: Faces, modifier: Modifier, act: () -> Unit) {
    val ink = if (on) PLATE else INK
    Row(
        modifier.heightIn(min = 52.dp).clip(RoundedCornerShape(14.dp)).background(if (on) ACCENT else FAINT)
            .selectable(on, role = Role.RadioButton, onClick = act).padding(10.dp, 6.dp),
        Arrangement.Center, Alignment.CenterVertically,
    ) {
        if (on) Canvas(Modifier.padding(end = 8.dp).size(14.dp)) {
            val line = 2.dp.toPx()
            val turn = Offset(size.width * 0.38f, size.height * 0.85f)
            drawLine(ink, Offset(size.width * 0.05f, size.height * 0.55f), turn, line, StrokeCap.Round)
            drawLine(ink, turn, Offset(size.width * 0.95f, size.height * 0.15f), line, StrokeCap.Round)
        }
        BasicText(text, style = TextStyle(ink, 16.sp, fontFamily = faces.sans, textAlign = TextAlign.Center), maxLines = 1, autoSize = fitting(16f))
    }
}

/* ---------- one picture ---------- */

/** The finished picture on its own. */
@Composable
internal fun PictureSheet(keepsake: Keepsake, prints: Prints, outlet: Outlet?, faces: Faces, foot: Dp, close: () -> Unit) {
    val print by produceState<ImageBitmap?>(null, keepsake) { value = prints.large(keepsake) }
    var saved by remember { mutableStateOf<Boolean?>(null) }
    val scope = rememberCoroutineScope()
    val p = print
    Sheet("Your picture", faces, foot, close) {
        item {
            Box(
                Modifier.padding(top = 18.dp).fillMaxWidth().aspectRatio(0.8f).clip(RoundedCornerShape(12.dp)).background(FAINT)
                    .semantics { contentDescription = "Your cairn of ${keepsake.stones.size} stones on the lake" },
            ) {
                if (p != null) Image(p, null, Modifier.fillMaxSize()) else if (prints.plain) PlainPrint(keepsake, Modifier.fillMaxSize())
            }
        }
        if (outlet != null && !prints.plain) item {
            Row(Modifier.padding(top = 18.dp), Arrangement.spacedBy(8.dp)) {
                val shape = RoundedCornerShape(14.dp)
                if (outlet.saves) Wide(if (saved == null) "Save" else if (saved == true) "Saved" else "Could not save", INK, FAINT, shape, faces, Modifier.weight(1f)) {
                    if (p != null && saved != true) scope.launch { saved = outlet.save(p) }
                }
                Wide("Share", INK, FAINT, shape, faces, Modifier.weight(1f)) { if (p != null) scope.launch { outlet.share(p) } }
            }
        }
    }
}
