package io.openbeta.shared

import androidx.compose.ui.window.ComposeUIViewController

/**
 * @return a view controller that hosts [App].
 */
@Suppress("ktlint:standard:function-naming", "detekt:FunctionNaming")
fun MainViewController() = ComposeUIViewController { App() }
