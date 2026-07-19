package com.gao.metalslug.system

import com.badlogic.gdx.graphics.OrthographicCamera
import com.gao.metalslug.util.Constants.VIRTUAL_HEIGHT
import com.gao.metalslug.util.clamp

/** Follows the player horizontally and clamps to the level bounds. */
class CameraController(
    private val camera: OrthographicCamera,
    private val worldWidth: Float
) {
    fun update(targetX: Float) {
        val half = camera.viewportWidth / 2f
        val maxX = (worldWidth - half).coerceAtLeast(half)
        camera.position.x = clamp(targetX, half, maxX)
        camera.position.y = VIRTUAL_HEIGHT / 2f
        camera.position.z = 0f
        camera.update()
    }
}
