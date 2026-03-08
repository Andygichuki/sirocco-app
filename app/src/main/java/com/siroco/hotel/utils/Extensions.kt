package com.siroco.hotel.utils

import android.widget.ImageView
import com.bumptech.glide.Glide
import java.text.SimpleDateFormat
import java.util.*

fun ImageView.loadImage(url: String) {
    Glide.with(context)
        .load(url)
        .centerCrop()
        .placeholder(android.R.drawable.ic_menu_gallery)
        .error(android.R.drawable.ic_menu_report_image)
        .into(this)
}

fun ImageView.loadCircularImage(url: String) {
    Glide.with(context)
        .load(url)
        .circleCrop()
        .placeholder(android.R.drawable.ic_menu_gallery)
        .error(android.R.drawable.ic_menu_report_image)
        .into(this)
}

fun Long.toDateString(format: String = "dd MMM yyyy"): String {
    val dateFormat = SimpleDateFormat(format, Locale.getDefault())
    return dateFormat.format(Date(this))
}

fun Double.toPrice(): String = String.format("$%.2f", this)