package com.gao.metalslug.entity

import com.badlogic.gdx.math.Rectangle
import com.gao.metalslug.util.WeaponType

/** A weapon pickup placed in the level. Collected on player overlap. */
class WeaponCrate(val x: Float, val y: Float, val type: WeaponType) {
    var alive = true
    val width = 30f
    val height = 30f

    fun rect(): Rectangle = Rectangle(x - width / 2f, y, width, height)
}
