package com.example.data.media

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class StoredPhoto(
    val filePath: String,
    val width: Int,
    val height: Int
)

class PhotoStorageHelper(private val context: Context) {

    private val studioDir: File
        get() = File(context.filesDir, "studio_images").apply { if (!exists()) mkdirs() }

    /**
     * Copies a photo selected via the zero-permission Android Photo Picker into
     * app-private storage so chat threads keep working across restarts.
     */
    suspend fun persistPickedPhoto(sourceUri: Uri): Result<StoredPhoto> =
        withContext(Dispatchers.IO) {
            runCatching {
                val target = File(studioDir, "jonti_${UUID.randomUUID()}.jpg")
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(target).use { output ->
                        input.copyTo(output)
                    }
                } ?: error("Unable to read selected image.")

                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(target.absolutePath, bounds)

                StoredPhoto(
                    filePath = target.absolutePath,
                    width = bounds.outWidth.coerceAtLeast(0),
                    height = bounds.outHeight.coerceAtLeast(0)
                )
            }
        }

    /**
     * Saves a photo to the device gallery under Pictures/JONTI AI using MediaStore
     * without requiring broad storage permissions on Android 10+.
     */
    suspend fun saveToGallery(filePath: String): Result<Uri> =
        withContext(Dispatchers.IO) {
            runCatching {
                val source = File(filePath)
                require(source.exists()) { "Image file no longer exists." }

                val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                val displayName = "JONTI_AI_$timeStamp.jpg"

                val contentValues = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(
                            MediaStore.Images.Media.RELATIVE_PATH,
                            "${Environment.DIRECTORY_PICTURES}/JONTI AI"
                        )
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                }

                val resolver = context.contentResolver
                val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                } else {
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                }

                val itemUri = resolver.insert(collection, contentValues)
                    ?: error("Could not create MediaStore entry.")

                try {
                    resolver.openOutputStream(itemUri)?.use { out ->
                        source.inputStream().use { input ->
                            input.copyTo(out)
                        }
                    } ?: error("Could not open gallery output stream.")

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        contentValues.clear()
                        contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                        resolver.update(itemUri, contentValues, null, null)
                    }
                    itemUri
                } catch (e: Exception) {
                    resolver.delete(itemUri, null, null)
                    throw e
                }
            }
        }

    fun buildShareIntent(filePath: String): Result<Intent> = runCatching {
        val file = File(filePath)
        require(file.exists()) { "Image file not found." }
        val authority = "${context.packageName}.fileprovider"
        val contentUri = FileProvider.getUriForFile(context, authority, file)
        Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, contentUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun readDimensions(filePath: String): Pair<Int, Int> {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(filePath, bounds)
        return bounds.outWidth.coerceAtLeast(0) to bounds.outHeight.coerceAtLeast(0)
    }

    fun ensureReadableBitmapPreview(filePath: String): Bitmap? {
        val options = BitmapFactory.Options().apply { inSampleSize = 2 }
        return BitmapFactory.decodeFile(filePath, options)
    }
}
