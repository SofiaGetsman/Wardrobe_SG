package com.example.wardrobe

import android.net.Uri
import android.widget.ImageView
import java.io.File

fun ImageView.bindClothingMedia(item: ClothingItem, cropPhotos: Boolean = true) {
    val uriString = item.photoUri
    if (!uriString.isNullOrEmpty()) {
        try {
            val uri = Uri.parse(uriString)
            val missingFile = uri.scheme == "file" && uri.path?.let { !File(it).exists() } == true
            if (!missingFile) {
                scaleType = if (cropPhotos) ImageView.ScaleType.CENTER_CROP else ImageView.ScaleType.FIT_CENTER
                setImageURI(uri)
                return
            }
        } catch (_: Exception) {
        }
    }

    scaleType = ImageView.ScaleType.CENTER_INSIDE
    val resId = context.resources.getIdentifier(item.iconResName, "drawable", context.packageName)
    setImageResource(if (resId != 0) resId else R.drawable.ic_tshirt)
}