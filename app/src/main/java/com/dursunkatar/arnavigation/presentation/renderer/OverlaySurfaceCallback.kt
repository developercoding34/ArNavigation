package com.dursunkatar.arnavigation.presentation.renderer

import android.view.SurfaceHolder
import android.view.SurfaceView

/**
 * Handles SurfaceView lifecycle for the AR overlay.
 */
class OverlaySurfaceCallback(
    private val renderer: AROverlayRenderer,
    private val surfaceView: SurfaceView
) : SurfaceHolder.Callback {

    override fun surfaceCreated(holder: SurfaceHolder) {
        renderer.attachSurface(surfaceView)
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        // Re-render on size change
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        renderer.detachSurface()
    }
}
