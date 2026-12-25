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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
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
import com.prosperincode.tarn.game.Keepsake
import com.prosperincode.tarn.picture.Light
import com.prosperincode.tarn.rules.PathBoard
import kotlinx.coroutines.launch

private val FAINT = Color.White.copy(alpha = 0.1f)
private val SCRIM = Color(10, 12, 18, 128)
private val SHADE = Brush.verticalGradient(listOf(Color.Transparent, Color(8, 10, 16, 179)))

/** With the phone's text size turned up, a word that no longer fits its button gets smaller, never cut. */
internal fun fitting(size: Float) = TextAutoSize.StepBased((size * 0.4f).sp, size.sp, 0.5f.sp)

internal class Faces(val serif: FontFamily, val sans: FontFamily)

/** Finished pictures that have been drawn since the app was opened. */
internal class Prints(private val studio: Studio?) {
    private val small = HashMap<Keepsake, ImageBitmap>()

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

/** A panel over the game, which waits underneath. */
@Composable
private fun Sheet(title: String, faces: Faces, foot: Dp, close: () -> Unit, content: LazyListScope.() -> Unit) {
    OnBack(true, close)
    Box(Modifier.fillMaxSize().background(SCRIM).pointerInput(close) { detectTapGestures { close() } }, Alignment.BottomCenter) {
        BoxWithConstraints(Modifier.fillMaxSize(), Alignment.BottomCenter) {
            LazyColumn(
                Modifier.widthIn(max = 520.dp).fillMaxWidth().heightIn(max = maxHeight * 0.92f)
                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)).background(PLATE)
                    .pointerInput(Unit) { detectTapGestures { } }
                    .semantics { paneTitle = title },
                contentPadding = PaddingValues(18.dp, 22.dp, 18.dp, 26.dp + foot),
            ) {
                item { BasicText(title, Modifier.semantics { heading() }, TextStyle(INK, 30.sp, fontFamily = faces.serif)) }
                content()
                item {
                    Spacer(Modifier.size(18.dp))
                    Wide("Back to the game", PLATE, ACCENT, RoundedCornerShape(26.dp), faces, Modifier.fillMaxWidth(), close)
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

/**
 * Every board there is, and the album: a finished board shows the picture the player left on it. Nothing is locked.
 * [wanted]: the board the player asked for and that is still being made.
 */
@Composable
internal fun BoardsSheet(
    album: Album, here: String, wanted: String?, light: Light, prints: Prints, faces: Faces, width: Dp, foot: Dp,
    open: (String) -> Unit, choose: (Light) -> Unit, close: () -> Unit,
) {
    /* as many as fit at 62 wide or more */
    val across = ((width.value - 36 + 8) / 70).toInt().coerceAtLeast(1)
    val tile = @Composable { key: String, label: String, spoken: String, modifier: Modifier ->
        Tile(label, spoken, album.finished[key], key in album.finished, key == here, key == wanted, prints, faces, modifier) { open(key) }
    }
    Sheet("Tarn", faces, foot, close) {
        title("Today", faces)
        tiles(album.days, across) { key, m ->
            val day = dayLabel(key.drop(1).toInt())
            tile(key, day, if (key == album.days[0]) "Today, $day" else day, m)
        }
        item {
            BasicText(
                "The same board for everyone. A day you miss is only a day you missed.", Modifier.padding(top = 8.dp),
                TextStyle(INK.copy(alpha = 0.78f), 14.sp, fontFamily = faces.sans, lineHeight = 21.sp),
            )
        }
        /* a tile says how far along its shore a board stands. Boards of the first path that are still there come last */
        for (shore in album.shores) {
            val old = shore.number == PathBoard.OLD
            title(if (old) "More boards" else "The path", faces)
            tiles(shore.boards, across) { key, m -> (shore.boards.indexOf(key) + 1).let { tile(key, "$it", if (old) "More boards, $it" else "Board $it", m) } }
        }
        title("Endless", faces)
        tiles(album.endless, across) { key, m -> if (key == album.endless[0]) tile(key, "New", "New endless board", m) else tile(key, key.drop(1), "Endless board ${key.drop(1)}", m) }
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
            tiles(album.bonus, across) { key, m -> tile(key, key.drop(1), "Bonus board ${key.drop(1)}", m) }
        }
    }
}

private fun LazyListScope.title(text: String, faces: Faces) = item {
    BasicText(text, Modifier.padding(top = 18.dp, bottom = 6.dp).semantics { heading() }, TextStyle(ACCENT, 16.sp, FontWeight.SemiBold, fontFamily = faces.sans, lineHeight = 22.sp))
}

private fun LazyListScope.tiles(keys: List<String>, across: Int, tile: @Composable (String, Modifier) -> Unit) {
    val rows = keys.chunked(across)
    items(rows.size) { i ->
        Row(Modifier.padding(top = if (i > 0) 8.dp else 0.dp), Arrangement.spacedBy(8.dp)) {
            for (k in rows[i]) tile(k, Modifier.weight(1f))
            repeat(across - rows[i].size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun Tile(
    label: String, spoken: String, keepsake: Keepsake?, finished: Boolean, here: Boolean, waiting: Boolean, prints: Prints, faces: Faces, modifier: Modifier,
    open: () -> Unit,
) {
    val print by produceState(keepsake?.let(prints::ready), keepsake) { value = keepsake?.let { prints.small(it) } }
    val plain = prints.plain && keepsake != null
    Box(
        modifier.aspectRatio(0.8f).alpha(if (waiting) 0.55f else 1f)
            .drawBehind {
                /* a line round the board that is open now */
                if (here) drawRoundRect(ACCENT, Offset(-2.dp.toPx(), -2.dp.toPx()), Size(size.width + 4.dp.toPx(), size.height + 4.dp.toPx()), CornerRadius(12.dp.toPx()), Stroke(2.dp.toPx()))
            }
            .clip(RoundedCornerShape(10.dp)).background(FAINT).clickable(onClick = open)
            .clearAndSetSemantics {
                contentDescription = spoken + if (finished) ", finished" else ""
                role = Role.Button
                selected = here
                if (waiting) stateDescription = "One moment"
                onClick { open(); true }
            },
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
