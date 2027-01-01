package com.yeditepe.lostandfound.ui.report

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/**
 * Keeps listing photos in the app's OWN folder (filesDir/photos).
 *
 * Why? Read access to content:// URIs from the gallery (Photo Picker) ends
 * when the app stops. Copying the photo here as soon as it is picked keeps it
 * visible after the listing is saved and the app is reopened.
 * This folder needs no storage permission, and nothing is added to the gallery.
 */
object PhotoStorage {

    /** The filesDir/photos folder (created if missing). */
    fun photoDir(context: Context): File =
        File(context.filesDir, "photos").apply { mkdirs() }

    /** A new file name that stays unique even when several photos are copied at once. */
    private fun newPhotoFile(context: Context): File =
        File(photoDir(context), "IMG_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}.jpg")

    /**
     * Copies a photo picked from the gallery into the app's folder.
     * Returns the new file's file:// URI, or null if copying failed.
     * Runs in the background (Dispatchers.IO) so the screen does not freeze.
     */
    suspend fun copyToAppStorage(context: Context, source: Uri): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val target = newPhotoFile(context)
                val input = context.contentResolver.openInputStream(source)
                    ?: return@runCatching null
                input.use { inStream ->
                    target.outputStream().use { outStream -> inStream.copyTo(outStream) }
                }
                Uri.fromFile(target).toString()
            }.getOrNull()
        }

    /**
     * Deletes a photo removed from the form. Only touches files in the app's own
     * folder; any other URI is ignored.
     */
    fun deleteIfOwned(context: Context, uriString: String) {
        val uri = Uri.parse(uriString)
        if (uri.scheme != "file") return
        val file = File(uri.path ?: return)
        if (file.parentFile?.canonicalPath == photoDir(context).canonicalPath) {
            file.delete()
        }
    }
}
