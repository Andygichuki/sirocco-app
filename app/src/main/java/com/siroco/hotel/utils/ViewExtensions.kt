package com.siroco.hotel.utils

import android.view.View
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.view.animation.ScaleAnimation

fun View.fadeIn(duration: Long = 300) {
    this.visibility = View.VISIBLE
    val alphaAnimation = AlphaAnimation(0f, 1f)
    alphaAnimation.duration = duration
    this.startAnimation(alphaAnimation)
}

fun View.startBounceAnimation() {
    val scaleAnim = ScaleAnimation(
        1f, 0.95f, 1f, 0.95f,
        Animation.RELATIVE_TO_SELF, 0.5f,
        Animation.RELATIVE_TO_SELF, 0.5f
    )
    scaleAnim.duration = 100
    scaleAnim.repeatMode = Animation.REVERSE
    scaleAnim.repeatCount = 1
    this.startAnimation(scaleAnim)
}

fun View.bounceClick(action: () -> Unit) {
    this.setOnClickListener {
        this.startBounceAnimation()
        action()
    }
}
