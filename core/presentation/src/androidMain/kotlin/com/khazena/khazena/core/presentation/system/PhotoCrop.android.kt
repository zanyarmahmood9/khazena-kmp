package com.khazena.khazena.core.presentation.system

import com.khazena.khazena.core.domain.PhotoCrop
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.size.Precision
import coil3.request.allowHardware
import coil3.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Composable
actual fun rememberPhotoCropper(): suspend (key: String, crop: PhotoCrop) -> String? {
    val context = LocalContext.current.applicationContext
    return remember(context) {
        { key, crop ->
            withContext(Dispatchers.IO) {
                runCatching {
                    // Software bitmap, so its pixels can be cut; Coil applies EXIF rotation as it does on screen.
                    val request = ImageRequest.Builder(context).data(photoData(key)).size(MAX_PHOTO_EDGE).precision(Precision.INEXACT).allowHardware(false).build()
                    val source = (SingletonImageLoader.get(context).execute(request) as? SuccessResult)?.image?.toBitmap() ?: return@runCatching null
                    val x = (crop.left * source.width).roundToInt().coerceIn(0, source.width - 1)
                    val y = (crop.top * source.height).roundToInt().coerceIn(0, source.height - 1)
                    val width = (crop.width * source.width).roundToInt().coerceIn(1, source.width - x)
                    val height = (crop.height * source.height).roundToInt().coerceIn(1, source.height - y)
                    val file = newPhotoFile(context)
                    file.outputStream().use { Bitmap.createBitmap(source, x, y, width, height).compress(Bitmap.CompressFormat.JPEG, 90, it) }
                    "file://${file.absolutePath}"
                }.getOrNull()
            }
        }
    }
}
