package com.gao.metalslug.system

/**
 * Pure input snapshot consumed by the game each frame. Edge events
 * (`*Pressed`) are true only on the frame the control transitions to down.
 */
data class InputState(
    val moveLeft: Boolean = false,
    val moveRight: Boolean = false,
    val jumpPressed: Boolean = false,
    val jumpHeld: Boolean = false,
    val crouchHeld: Boolean = false,
    val fireHeld: Boolean = false,
    val grenadePressed: Boolean = false,
    val switchWeaponPressed: Boolean = false,
    val pausePressed: Boolean = false
)
