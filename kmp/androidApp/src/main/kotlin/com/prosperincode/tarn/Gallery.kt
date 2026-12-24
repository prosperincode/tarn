package com.prosperincode.tarn

import android.app.Activity
import android.content.ClipData
import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.core.content.FileProvider
import com.prosperincode.tarn.ui.Outlet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.OutputStream

/** Puts a finished picture in the phone's gallery, or hands it to another app. The game itself never sends anything anywhere. */
class Gallery(private val activity: Activity) : Outlet {
    /* before Android 10 this needs a permission, and sharing does the same job */
    override val saves = Build.VERSION.SDK_INT >= 29

    override suspend fun save(picture: ImageBitmap): Boolean = withContext(Dispatchers.IO) {
        Build.VERSION.SDK_INT >= 29 && try {
            store(picture)
        } catch (e: IOException) {
            Log.w("Tarn", "Could not save the picture", e)
            false
        }
    }

    @RequiresApi(29)
    private fun store(picture: ImageBitmap): Boolean {
        val all = activity.contentResolver
        val about = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "Tarn ${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Tarn")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val place = all.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, about) ?: return false
        try {
            (all.openOutputStream(place) ?: throw IOException("no stream")).use { write(picture, it) }
        } catch (e: IOException) {
            all.delete(place, null, null)
            throw e
        }
        all.update(place, ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null)
        return true
    }

    override suspend fun share(picture: ImageBitmap) {
        val file = File(activity.cacheDir, "pictures/tarn.jpg")
        try {
            withContext(Dispatchers.IO) {
                file.parentFile?.mkdirs()
                file.outputStream().use { write(picture, it) }
            }
        } catch (e: IOException) {
            Log.w("Tarn", "Could not share the picture", e)
            return
        }
        val place = FileProvider.getUriForFile(activity, "${activity.packageName}.pictures", file)
        val send = Intent(Intent.ACTION_SEND).setType("image/jpeg").putExtra(Intent.EXTRA_STREAM, place).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        /* lets the phone's own sheet show the picture */
        send.clipData = ClipData.newRawUri(null, place)
        activity.startActivity(Intent.createChooser(send, null))
    }

    private fun write(picture: ImageBitmap, to: OutputStream) {
        if (!picture.asAndroidBitmap().compress(Bitmap.CompressFormat.JPEG, 92, to)) throw IOException("no picture")
    }
}
