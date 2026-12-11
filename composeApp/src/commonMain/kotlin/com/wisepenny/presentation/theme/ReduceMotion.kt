package com.wisepenny.presentation.theme

import androidx.compose.runtime.Composable

/**
 * Whether the user has asked the system to cut animation: "Supprimer les
 * animations" in Android's accessibility settings, "Réduire les animations"
 * on iOS. Both platforms expect an app to honour it — Material asks for a
 * crossfade or an instant cut, the HIG asks for a crossfade instead of
 * parallax and large slides.
 *
 * Read it where a transition is chosen, not where it is played, so the
 * decision stays in the navigation graph.
 */
@Composable
expect fun reduceMotionEnabled(): Boolean
