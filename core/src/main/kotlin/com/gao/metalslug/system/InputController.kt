package com.gao.metalslug.system

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.gao.metalslug.util.Constants.VIRTUAL_WIDTH

/** Per-source raw button state before edge detection. */
data class RawInput(
    val left: Boolean = false,
    val right: Boolean = false,
    val jump: Boolean = false,
    val crouch: Boolean = false,
    val fire: Boolean = false,
    val grenade: Boolean = false,
    val switchW: Boolean = false,
    val pause: Boolean = false
)

/**
 * Unifies touch (virtual controls) and keyboard into a single [InputState].
 * Edge ("pressed") events are computed by comparing against the previous frame.
 */
class InputController(private val touch: TouchInput, private val key: KeyboardInput) {

    private var prevTouch = RawInput()
    private var prevKey = RawInput()

    fun poll(): InputState {
        val t = touch.snapshot()
        val k = key.snapshot()
        val state = InputState(
            moveLeft = t.left || k.left,
            moveRight = t.right || k.right,
            jumpPressed = (t.jump && !prevTouch.jump) || (k.jump && !prevKey.jump),
            jumpHeld = t.jump || k.jump,
            crouchHeld = t.crouch || k.crouch,
            fireHeld = t.fire || k.fire,
            grenadePressed = (t.grenade && !prevTouch.grenade) || (k.grenade && !prevKey.grenade),
            switchWeaponPressed = (t.switchW && !prevTouch.switchW) || (k.switchW && !prevKey.switchW),
            pausePressed = (t.pause && !prevTouch.pause) || (k.pause && !prevKey.pause)
        )
        prevTouch = t
        prevKey = k
        return state
    }

    /** Clear edge history (used when resuming from pause). */
    fun resetEdges() {
        prevTouch = RawInput()
        prevKey = RawInput()
    }
}

/** Keyboard mapping for desktop debugging. */
class KeyboardInput {
    fun snapshot(): RawInput {
        val k = Gdx.input
        return RawInput(
            left = k.isKeyPressed(Input.Keys.A) || k.isKeyPressed(Input.Keys.LEFT),
            right = k.isKeyPressed(Input.Keys.D) || k.isKeyPressed(Input.Keys.RIGHT),
            jump = k.isKeyPressed(Input.Keys.W) || k.isKeyPressed(Input.Keys.UP) || k.isKeyPressed(Input.Keys.SPACE),
            crouch = k.isKeyPressed(Input.Keys.S) || k.isKeyPressed(Input.Keys.DOWN),
            fire = k.isKeyPressed(Input.Keys.J) || k.isKeyPressed(Input.Keys.F),
            grenade = k.isKeyPressed(Input.Keys.K),
            switchW = k.isKeyPressed(Input.Keys.L),
            pause = k.isKeyPressed(Input.Keys.ESCAPE) || k.isKeyPressed(Input.Keys.BACK)
        )
    }
}
