package com.prosperincode.tarn.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.dp
import com.prosperincode.tarn.game.Layout
import com.prosperincode.tarn.game.Phase
import com.prosperincode.tarn.game.Reading
import com.prosperincode.tarn.game.Stage
import com.prosperincode.tarn.picture.LakePen
import kotlinx.coroutines.delay

/**
 * How long a new line waits before it is said, in ms. Compose tells a screen reader about words that change, never about words that were there
 * when their place appeared, so the place has to be there first.
 */
private const val SETTLES = 500L

/** False at first, and true after [ms]. */
@Composable
private fun after(ms: Long): Boolean {
    var there by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(ms)
        there = true
    }
    return there
}

/** How the board stood when it was last put into words. */
private class Last(var reading: Reading? = null)

/**
 * The board for a screen reader: one line about what happened last, and a place for each pile, each spire and the empty ring. All of it is unseen,
 * and none of it takes touches. [turn]: it only changes when that does.
 *
 * Compose has no way to move a screen reader somewhere. It stays with a node for as long as that exists, so a pile keeps its node when it moves,
 * and the cairn keeps it while the sun comes up. The cairn is then the picture, and comes after the buttons. The line is then the end line, and
 * keeps its node too: a reader remembers what comes after the bar, and nobody would tell it that something else does.
 */
@Composable
internal fun BoardItems(stage: Stage, at: Layout, turn: Int) {
    val last = remember(stage) { Last() }
    val now = remember(stage, turn) { Reading(stage.session, stage.sign, last.reading).also { last.reading = it } }
    /* the moves of a pile that was asked for them, until something happens */
    var asked by remember(now) { mutableStateOf<String?>(null) }
    val play = stage.phase == Phase.PLAY
    val kept = stage.phase == Phase.KEEP
    val there = key(now.opening, kept) { after(SETTLES) }
    Box(
        (if (kept) Modifier.end(at) else Modifier.offset(at.left.dp, at.top.dp).size(at.box.dp, LINE.dp)).semantics {
            contentDescription = if (!there) "" else if (kept) stage.session.endLine() else asked ?: now.line
            if (kept || now.aloud || asked != null) liveRegion = LiveRegionMode.Polite
        },
    )
    Box(
        Modifier.padding(top = (at.top + LINE).dp).fillMaxSize().semantics {
            isTraversalGroup = true
            traversalIndex = if (kept) 1f else 0f
        },
    ) {
        val picture = kept && after(2 * SETTLES)
        /* in an order that never changes, and with nothing between the loop and the key. Otherwise a node could be made anew, and the reader would lose it */
        for (item in now.items.filter { play || it.pile }.sortedBy { it.id }) key(item.id) {
            Box(
                (if (stage.finished) Modifier.cairn(at) else Modifier.on(item.cell, at)).semantics {
                    contentDescription = if (picture) Reading.cairn(stage.session) else item.text
                    if (play && item.id == now.moved) liveRegion = LiveRegionMode.Polite
                    traversalIndex = item.cell.toFloat()
                    /* what has no moves has this too, or a screen reader would send its two taps to the board, and pick up a pile near by */
                    if (item.answer != null) onClick("hear its moves") {
                        /* words are only said if something about them is new */
                        asked = if (asked == item.answer) "$asked " else item.answer
                        true
                    }
                    if (item.moves.isNotEmpty()) customActions = item.moves.map { (move, words) -> CustomAccessibilityAction(words) { stage.act(move) } }
                },
            )
        }
    }
}

/** How high the line is, in dp. It lies under the bar, over the hills. */
private const val LINE = 48f

/** Over the end line, which stands above its buttons. */
private fun Modifier.end(at: Layout) = offset((at.endMiddle - at.endWide / 2).dp, (at.h - at.foot - 114 - LINE).dp).size(at.endWide.dp, LINE.dp)

/** The whole place of a cell. Stones stand a little above its middle. */
private fun Modifier.on(cell: Int, at: Layout): Modifier {
    val high = at.u * at.squash
    return offset((at.x(cell) - at.u / 2).dp, (at.y(cell) - high * 0.6f - at.top - LINE).dp).size(at.u.dp, high.dp)
}

/** Where the cairn stands in the finished picture. */
private fun Modifier.cairn(at: Layout): Modifier {
    val high = at.h * 0.53f
    return offset((at.left + at.box * (LakePen.CAIRN_ACROSS - 0.3f)).dp, (at.h * LakePen.CAIRN_DOWN - high - at.top - LINE).dp).size((at.box * 0.6f).dp, high.dp)
}
