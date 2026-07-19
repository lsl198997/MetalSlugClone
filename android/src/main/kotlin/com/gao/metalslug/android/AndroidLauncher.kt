package com.gao.metalslug.android

import android.os.Bundle
import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import com.gao.metalslug.MetalSlugGame

/** Android entry point. Configures a landscape, immersive, fullscreen libGDX app. */
class AndroidLauncher : AndroidApplication() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val config = AndroidApplicationConfiguration().apply {
            useImmersiveMode = true
            // Status bar hidden; landscape is forced via AndroidManifest screenOrientation.
            // Touch & keyboard input is handled inside the game via Gdx.input.
        }
        initialize(MetalSlugGame(), config)
    }
}
