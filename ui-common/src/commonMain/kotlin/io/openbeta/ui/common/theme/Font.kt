package io.openbeta.ui.common.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle.Companion.Italic
import androidx.compose.ui.text.font.FontWeight
import openbeta.ui_common.generated.resources.Res
import openbeta.ui_common.generated.resources.vctr_mono_black
import openbeta.ui_common.generated.resources.vctr_mono_blackitalic
import openbeta.ui_common.generated.resources.vctr_mono_bold
import openbeta.ui_common.generated.resources.vctr_mono_bolditalic
import openbeta.ui_common.generated.resources.vctr_mono_light
import openbeta.ui_common.generated.resources.vctr_mono_lightitalic
import openbeta.ui_common.generated.resources.vctr_mono_medium
import openbeta.ui_common.generated.resources.vctr_mono_mediumitalic
import openbeta.ui_common.generated.resources.vctr_mono_regular
import openbeta.ui_common.generated.resources.vctr_mono_regularitalic
import openbeta.ui_common.generated.resources.vctr_mono_thin
import openbeta.ui_common.generated.resources.vctr_mono_thinitalic
import org.jetbrains.compose.resources.Font

internal val vctrMonoFontFamily: FontFamily
  @Composable
  get() = FontFamily(
    Font(
      resource = Res.font.vctr_mono_thin,
      weight = FontWeight.Thin,
    ),
    Font(
      resource = Res.font.vctr_mono_thinitalic,
      weight = FontWeight.Thin,
      style = Italic,
    ),
    Font(
      resource = Res.font.vctr_mono_light,
      weight = FontWeight.Light,
    ),
    Font(
      resource = Res.font.vctr_mono_lightitalic,
      weight = FontWeight.Light,
      style = Italic,
    ),
    Font(
      resource = Res.font.vctr_mono_regular,
      weight = FontWeight.Normal,
    ),
    Font(
      resource = Res.font.vctr_mono_regularitalic,
      weight = FontWeight.Normal,
      style = Italic,
    ),
    Font(
      resource = Res.font.vctr_mono_medium,
      weight = FontWeight.Medium,
    ),
    Font(
      resource = Res.font.vctr_mono_mediumitalic,
      weight = FontWeight.Medium,
      style = Italic,
    ),
    Font(
      resource = Res.font.vctr_mono_bold,
      weight = FontWeight.Bold,
    ),
    Font(
      resource = Res.font.vctr_mono_bolditalic,
      weight = FontWeight.Bold,
      style = Italic,
    ),
    Font(
      resource = Res.font.vctr_mono_black,
      weight = FontWeight.Black,
    ),
    Font(
      resource = Res.font.vctr_mono_blackitalic,
      weight = FontWeight.Black,
      style = Italic,
    ),
  )
