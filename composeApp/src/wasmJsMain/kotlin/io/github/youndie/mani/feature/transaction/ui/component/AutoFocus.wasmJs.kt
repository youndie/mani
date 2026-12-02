package io.github.youndie.mani.feature.transaction.ui.component

import kotlinx.browser.window

/** С мышью фокус по-прежнему ставится сразу; с пальцем — первым тапом по полю. */
internal actual fun autoFocusOnOpen(): Boolean = !window.matchMedia("(pointer: coarse)").matches
