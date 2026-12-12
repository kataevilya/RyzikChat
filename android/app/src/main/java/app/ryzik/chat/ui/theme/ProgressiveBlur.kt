package app.ryzik.chat.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Keep content on its normal rendering path until edge blur is verified on devices. */
@Suppress("UNUSED_PARAMETER")
@Composable
fun Modifier.progressiveEdgeBlur(top: Boolean = true): Modifier = this
