package com.khazena.khazena.core.presentation.system

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.khazena.khazena.core.domain.PhotoCrop
import com.khazena.khazena.core.presentation.demoPhoto
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.getDrawableResourceBytes
import org.jetbrains.compose.resources.getSystemResourceEnvironment
import kotlin.math.max

/** Crops the photo behind a key into a new `file://` photo; null if it could not be read or written. */
@Composable
expect fun rememberPhotoCropper(): suspend (key: String, crop: PhotoCrop) -> String?

// Large photos are scaled down to this before cropping; small ones are never scaled up.
internal const val MAX_PHOTO_EDGE = 2048

/** What the image loader reads for a key: a bundled demo photo's bytes, or the key itself. */
@OptIn(ExperimentalResourceApi::class)
internal suspend fun photoData(key: String): Any =
    demoPhoto(key)?.let { getDrawableResourceBytes(getSystemResourceEnvironment(), it) } ?: key

/** Scale at which [image] just covers [frame], before any zoom. */
fun coverScale(image: Size, frame: Size): Float = max(frame.width / image.width, frame.height / image.height)

/** Keeps [pan] small enough that the zoomed photo still covers the whole frame. */
fun clampPan(pan: Offset, image: Size, frame: Size, zoom: Float): Offset {
    val scale = coverScale(image, frame) * zoom
    val maxX = (image.width * scale - frame.width) / 2
    val maxY = (image.height * scale - frame.height) / 2
    return Offset(pan.x.coerceIn(-maxX, maxX), pan.y.coerceIn(-maxY, maxY))
}

/** The part of [image] visible in [frame] when it is centred, zoomed by [zoom] and moved by [pan]. */
fun visibleCrop(image: Size, frame: Size, zoom: Float, pan: Offset): PhotoCrop {
    val shownWidth = image.width * coverScale(image, frame) * zoom
    val shownHeight = image.height * coverScale(image, frame) * zoom
    return PhotoCrop(
        left = ((shownWidth - frame.width) / 2 - pan.x) / shownWidth,
        top = ((shownHeight - frame.height) / 2 - pan.y) / shownHeight,
        width = frame.width / shownWidth,
        height = frame.height / shownHeight,
    )
}

/** The zoom and pan that show [crop] of [image] in [frame]: the reverse of [visibleCrop]. */
fun zoomAndPanFor(crop: PhotoCrop, image: Size, frame: Size): Pair<Float, Offset> {
    val shownWidth = frame.width / crop.width
    val zoom = shownWidth / (image.width * coverScale(image, frame))
    val shownHeight = image.height * coverScale(image, frame) * zoom
    return zoom to Offset((shownWidth - frame.width) / 2 - crop.left * shownWidth, (shownHeight - frame.height) / 2 - crop.top * shownHeight)
}
