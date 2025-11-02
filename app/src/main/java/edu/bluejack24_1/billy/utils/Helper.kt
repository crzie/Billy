package edu.bluejack24_1.billy.utils

import android.content.ContentResolver
import android.content.Context
import android.icu.text.DecimalFormat
import android.net.Uri
import android.webkit.MimeTypeMap
import android.widget.Toast

class Helper {
    fun showToast(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    fun getRandomString(length: Int): String {
        val allowedChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz"
        return (1..length)
            .map { allowedChars.random() }
            .joinToString("")
    }

    fun getFileExtension(uri: Uri, contentResolver: ContentResolver): String? {
        val mimeType = contentResolver.getType(uri)
        return MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)
    }

    fun formatDecimal(number: Double): String {
        return DecimalFormat("#,##0.00").format(number)
    }
}