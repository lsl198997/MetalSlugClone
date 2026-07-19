package com.gao.metalslug.system

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Circle
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.math.Vector3
import com.gao.metalslug.util.Constants.VIRTUAL_HEIGHT
import com.gao.metalslug.util.Constants.VIRTUAL_WIDTH
import com.gao.metalslug.util.Palette

/**
 * On-screen virtual controls (landscape). Left half = joystick + jump/crouch,
 * right half = fire / grenade / switch + a pause button. Touch points are
 * unprojected through the UI camera into virtual coordinates.
 */
class TouchInput(private val uiCamera: OrthographicCamera) {

    private val joystick = Vector2(130f, 330f)
    private val joyRadius = 78f
    private val jumpBtn = Circle(330f, 360f, 44f)
    private val crouchBtn = Circle(330f, 268f, 40f)
    private val fireBtn = Circle(625f, 360f, 54f)
    private val grenadeBtn = Circle(738f, 282f, 42f)
    private val switchBtn = Circle(738f, 388f, 38f)
    private val pauseBtn = Circle(762f, 408f, 24f)

    fun snapshot(): RawInput {
        var left = false
        var right = false
        var jump = false
        var crouch = false
        var fire = false
        var grenade = false
        var switchW = false
        var pause = false

        val pointers = Gdx.input.pointerCount
        for (i in 0 until pointers) {
            if (!Gdx.input.isTouched(i)) continue
            val v = unproject(Gdx.input.getX(i), Gdx.input.getY(i))
            when {
                jumpBtn.contains(v) -> jump = true
                crouchBtn.contains(v) -> crouch = true
                fireBtn.contains(v) -> fire = true
                grenadeBtn.contains(v) -> grenade = true
                switchBtn.contains(v) -> switchW = true
                pauseBtn.contains(v) -> pause = true
                v.x < VIRTUAL_WIDTH / 2f -> {
                    val dx = v.x - joystick.x
                    when {
                        dx < -joyRadius * 0.3f -> left = true
                        dx > joyRadius * 0.3f -> right = true
                    }
                }
            }
        }
        return RawInput(left, right, jump, crouch, fire, grenade, switchW, pause)
    }

    private fun unproject(screenX: Int, screenY: Int): Vector2 {
        val v = Vector3(screenX.toFloat(), screenY.toFloat(), 0f)
        uiCamera.unproject(v)
        return Vector2(v.x, v.y)
    }

    /** Draw the controls in UI space (caller sets the camera projection first). */
    fun draw(shape: ShapeRenderer, font: BitmapFont, batch: SpriteBatch) {
        shape.begin(ShapeRenderer.ShapeType.Filled)
        drawBtn(shape, joystick.x, joystick.y, joyRadius, Palette.TOUCH_BG)
        drawBtn(shape, jumpBtn.x, jumpBtn.y, jumpBtn.radius, Palette.TOUCH_BG)
        drawBtn(shape, crouchBtn.x, crouchBtn.y, crouchBtn.radius, Palette.TOUCH_BG)
        drawBtn(shape, fireBtn.x, fireBtn.y, fireBtn.radius, Palette.TOUCH_BG)
        drawBtn(shape, grenadeBtn.x, grenadeBtn.y, grenadeBtn.radius, Palette.TOUCH_BG)
        drawBtn(shape, switchBtn.x, switchBtn.y, switchBtn.radius, Palette.TOUCH_BG)
        drawBtn(shape, pauseBtn.x, pauseBtn.y, pauseBtn.radius, Palette.TOUCH_BG)
        shape.end()

        shape.begin(ShapeRenderer.ShapeType.Line)
        shape.color = Palette.TOUCH_EDGE
        shape.circle(joystick.x, joystick.y, joyRadius)
        shape.circle(jumpBtn.x, jumpBtn.y, jumpBtn.radius)
        shape.circle(crouchBtn.x, crouchBtn.y, crouchBtn.radius)
        shape.circle(fireBtn.x, fireBtn.y, fireBtn.radius)
        shape.circle(grenadeBtn.x, grenadeBtn.y, grenadeBtn.radius)
        shape.circle(switchBtn.x, switchBtn.y, switchBtn.radius)
        shape.circle(pauseBtn.x, pauseBtn.y, pauseBtn.radius)
        shape.end()

        batch.begin()
        font.color = Palette.TOUCH_EDGE
        font.draw(batch, "JUMP", jumpBtn.x - 18f, jumpBtn.y + 5f)
        font.draw(batch, "CR", crouchBtn.x - 12f, crouchBtn.y + 5f)
        font.draw(batch, "FIRE", fireBtn.x - 18f, fireBtn.y + 5f)
        font.draw(batch, "GRN", grenadeBtn.x - 14f, grenadeBtn.y + 5f)
        font.draw(batch, "WPN", switchBtn.x - 14f, switchBtn.y + 5f)
        font.draw(batch, "II", pauseBtn.x - 6f, pauseBtn.y + 5f)
        batch.end()
    }

    private fun drawBtn(shape: ShapeRenderer, x: Float, y: Float, r: Float, color: com.badlogic.gdx.graphics.Color) {
        shape.color = color
        shape.circle(x, y, r)
    }
}
