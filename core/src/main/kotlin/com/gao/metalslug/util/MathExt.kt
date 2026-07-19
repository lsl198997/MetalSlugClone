package com.gao.metalslug.util

import kotlin.math.max
import kotlin.math.min

/** Small math helpers used across the game. */
fun Float.clamp(min: Float, max: Float): Float = if (this < min) min else if (this > max) max else this

fun clamp(value: Float, min: Float, max: Float): Float = value.coerceIn(min, max)

fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

/** Move `current` toward `target` by at most `maxDelta`. */
fun approach(current: Float, target: Float, maxDelta: Float): Float =
    if (current < target) min(current + maxDelta, target) else max(current - maxDelta, target)
