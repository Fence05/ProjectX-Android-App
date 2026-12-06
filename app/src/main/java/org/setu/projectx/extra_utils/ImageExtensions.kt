package org.setu.projectx.extra_utils

import android.R
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.ImageView

fun ImageView.setImageSafely(uri: Uri?) {
    // if image null then show default icon
    if (uri == null) {
        setImageResource(R.drawable.ic_menu_gallery)
        return
    }
    try {
        // hand it over to androids decoder
        // backets is to not decode the pixels
        // loads the image basically
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, options)
        }
        //uses loaded image to see if too big, if yes then leave blank
        if (options.outWidth > 4096 || options.outHeight > 4096 || (options.outWidth.toLong() * options.outHeight > 16_000_000L)) {
            setImageDrawable(null)
        } else {
            setImageURI(uri)
        }
    } catch (_: Throwable) {
        setImageDrawable(null)
    }
}
