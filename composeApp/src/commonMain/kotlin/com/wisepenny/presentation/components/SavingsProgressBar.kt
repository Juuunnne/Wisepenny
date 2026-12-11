package com.wisepenny.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.wisepenny.presentation.theme.WisepennyColors

/**
 * A thin saved-vs-target bar (DesignSystem §9.9). Track + mint fill.
 *
 * [onLightSurface] picks the track/fill pair rather than leaving it to the
 * caller: the bar sits on both dark surfaces and white hero cards, and the
 * light pairing needs a deeper mint. [WisepennyColors.AccentMint] measures
 * only 1.34:1 against the light track, so a bar drawn in it reads as a flat
 * grey line; [WisepennyColors.AccentMintDeep] clears the 3:1 WCAG 1.4.11
 * asks of non-text UI. One flag so the two can't drift apart.
 *
 * The bar is deliberately silent to a screen reader: every call site pairs it
 * with the same figure in adjacent text ("56 % Atteint", "Objectif mensuel :
 * 200 €", "3/7"), and announcing it here would read the number twice.
 * `clearAndSetSemantics` records that as a decision rather than an oversight.
 *
 * A caller that does *not* state the figure in text must not use this bar —
 * add `Modifier.progressSemantics(progress)` at that site, or give the bar a
 * `contentDescription`, otherwise the value is unreachable.
 */
@Composable
fun SavingsProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    onLightSurface: Boolean = false,
    trackColor: Color = if (onLightSurface) WisepennyColors.SurfaceLightAlt else WisepennyColors.BorderSubtle,
    fillColor: Color = if (onLightSurface) WisepennyColors.AccentMintDeep else WisepennyColors.AccentMint,
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clearAndSetSemantics {}
            .clip(RoundedCornerShape(4.dp))
            .background(trackColor),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(clamped)
                .fillMaxHeight()
                .clip(RoundedCornerShape(4.dp))
                .background(fillColor),
        )
    }
}
