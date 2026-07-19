package com.gao.metalslug.entity

/** Transient explosion visual. Expands while fading out. */
class Explosion(var x: Float, var y: Float, val maxRadius: Float, val duration: Float) {
    var life = duration

    val radius: Float get() = maxRadius * (1f - life / duration)
    val alpha: Float get() = (life / duration).coerceIn(0f, 1f)
    val alive: Boolean get() = life > 0f

    fun update(dt: Float) {
        life -= dt
    }
}
