package com.gao.metalslug.util

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener

/** Convenience: attach a click handler to a [TextButton]. */
fun TextButton.onClick(action: () -> Unit) {
    addListener(object : ClickListener() {
        override fun clicked(event: InputEvent?, x: Float, y: Float) { action() }
    })
}

/** Builds a minimal Scene2D [Skin] (default font + tinted button styles). No external assets. */
fun createSkin(): Skin {
    val skin = Skin()
    val font = BitmapFont()
    skin.add("default-font", font)

    val pix = Pixmap(1, 1, Pixmap.Format.RGBA8888)
    pix.setColor(Color.WHITE)
    pix.fill()
    val white = Texture(pix)
    pix.dispose()
    skin.add("white", white)

    val btn = TextButton.TextButtonStyle()
    btn.font = font
    btn.fontColor = Color.WHITE
    btn.up = skin.newDrawable("white", Color(0x2c3e50ff))
    btn.down = skin.newDrawable("white", Color(0x34495eff))
    btn.over = skin.newDrawable("white", Color(0x3d566eff))
    skin.add("default", btn)

    val lbl = Label.LabelStyle(font, Color.WHITE)
    skin.add("default", lbl)

    return skin
}
