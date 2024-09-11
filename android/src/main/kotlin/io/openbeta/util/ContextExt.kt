package io.openbeta.util

import android.content.Context
import android.content.res.Configuration

val Context.configuration: Configuration
  get() = resources.configuration
