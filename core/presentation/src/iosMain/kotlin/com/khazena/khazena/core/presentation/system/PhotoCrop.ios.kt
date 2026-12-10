package com.khazena.khazena.core.presentation.system

import com.khazena.khazena.core.domain.PhotoCrop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.size.Precision
import coil3.toBitmap
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.IRect
import org.jetbrains.skia.Image
import platform.Foundation.NSData
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUUID
import platform.Foundation.NSUserDomainMask
import platform.Foundation.create
import platform.Foundation.writeToFile
import kotlin.math.roundToInt

@Composable
actual fun rememberPhotoCropper(): suspend (key: String, crop: PhotoCrop) -> String? = remember {
    { key, crop ->
        withContext(Dispatchers.IO) {
            runCatching {
                val context = PlatformContext.INSTANCE
                val request = ImageRequest.Builder(context).data(photoData(key)).size(MAX_PHOTO_EDGE).precision(Precision.INEXACT).build()
                val source = (SingletonImageLoader.get(context).execute(request) as? SuccessResult)?.image?.toBitmap() ?: return@runCatching null
                val x = (crop.left * source.width).roundToInt().coerceIn(0, source.width - 1)
                val y = (crop.top * source.height).roundToInt().coerceIn(0, source.height - 1)
                val width = (crop.width * source.width).roundToInt().coerceIn(1, source.width - x)
                val height = (crop.height * source.height).roundToInt().coerceIn(1, source.height - y)
                val cropped = Bitmap()
                if (!source.extractSubset(cropped, IRect.makeXYWH(x, y, width, height))) return@runCatching null
                val jpeg = Image.makeFromBitmap(cropped).encodeToData(EncodedImageFormat.JPEG, 90)?.bytes ?: return@runCatching null
                val dir = NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true).firstOrNull() as? String ?: return@runCatching null
                val path = "$dir/photo-${NSUUID().UUIDString}.jpg"
                if (jpeg.toNSData().writeToFile(path, atomically = true)) "file://$path" else null
            }.getOrNull()
        }
    }
}

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private fun ByteArray.toNSData(): NSData = usePinned { NSData.create(bytes = it.addressOf(0), length = size.toULong()) }
