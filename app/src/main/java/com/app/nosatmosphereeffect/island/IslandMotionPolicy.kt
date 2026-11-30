package com.app.nosatmosphereeffect.island

object IslandMotionPolicy {
    fun shouldAnimate(userEnabled: Boolean, animatorScale: Float, transitionScale: Float): Boolean =
        userEnabled &&
            animatorScale.isFinite() &&
            transitionScale.isFinite() &&
            animatorScale > 0f &&
            transitionScale > 0f
}
