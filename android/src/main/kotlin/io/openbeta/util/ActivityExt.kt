package io.openbeta.util

import androidx.activity.ComponentActivity
import androidx.core.view.WindowCompat

val ComponentActivity.insetsController
  get() = WindowCompat.getInsetsController(window, window.decorView)
