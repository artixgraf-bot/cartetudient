package com.local.carteetu.data

import android.content.Context
import android.net.Uri
import java.io.File

/**
 * Copie une photo choisie (galerie ou appareil photo) dans le stockage interne
 * de l'application, pour qu'elle reste disponible même après redémarrage.
 */
object ImageStorage {

    fun imagesDir(context: Context): File {
        val dir = File(context.filesDir, "card_images")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun copyToInternal(context: Context, uri: Uri, fileName: String): String? {
        return try {
            val dest = File(imagesDir(context), fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            dest.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    fun newCameraFile(context: Context, prefix: String): File {
        return File(imagesDir(context), "${prefix}_${System.currentTimeMillis()}.jpg")
    }
}
