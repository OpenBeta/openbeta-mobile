package io.openbeta.features.util

import org.maplibre.android.plugins.scalebar.ScaleBarWidget

/**
 * The height of the scalebar widget in pixels.
 *
 * Using the normal height value will always return 0 because of the way the scalebar widget is measured. This adds up
 * the individual components to get the height.
 */
internal val ScaleBarWidget.trueHeight
  get() = textBarMargin + textSize + barHeight + borderWidth * 2
