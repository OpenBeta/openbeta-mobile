package io.openbeta.ui.common.animation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally

private const val TRANSITION_DURATION_MS = 300
private const val DEFAULT_TRANSITION_DURATION_MS = 700

fun scaleAndFadeIn() = scaleIn(
  animationSpec = tween(TRANSITION_DURATION_MS),
  initialScale = 0.5f,
) + fadeIn(
  animationSpec = tween(TRANSITION_DURATION_MS),
  initialAlpha = 0.5f,
)

fun fadeIn() = fadeIn(
  animationSpec = tween(TRANSITION_DURATION_MS),
)

fun fadeOut() = fadeOut(
  animationSpec = tween(TRANSITION_DURATION_MS),
)

fun slideOutLeft() = slideOutHorizontally(
  targetOffsetX = { fullWidth -> -fullWidth },
  animationSpec = tween(TRANSITION_DURATION_MS),
)

fun slideInLeft() = slideInHorizontally(
  initialOffsetX = { fullWidth -> fullWidth },
  animationSpec = tween(TRANSITION_DURATION_MS),
)

fun slideInRight() = slideInHorizontally(
  initialOffsetX = { fullWidth -> -fullWidth },
  animationSpec = tween(TRANSITION_DURATION_MS),
)

fun slideOutRight() = slideOutHorizontally(
  targetOffsetX = { fullWidth -> fullWidth },
  animationSpec = tween(TRANSITION_DURATION_MS),
)

fun slideInUp() = slideInVertically(
  initialOffsetY = { fullHeight -> fullHeight },
)

fun defaultFadeIn() = fadeIn(
  animationSpec = tween(DEFAULT_TRANSITION_DURATION_MS),
)

fun defaultFadeOut() = fadeOut(
  animationSpec = tween(DEFAULT_TRANSITION_DURATION_MS),
)
