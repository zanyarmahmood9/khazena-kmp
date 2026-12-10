package com.khazena.khazena.core.presentation

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.painter.Painter
import coil3.compose.AsyncImage
import coil3.compose.rememberAsyncImagePainter
import org.jetbrains.compose.resources.painterResource

/** A photo by key: a bundled demo photo, or a `file://` one the merchant took or picked. */
@Composable
fun KeyedPhoto(key: String, modifier: Modifier = Modifier, contentScale: ContentScale = ContentScale.Crop) {
    val demo = demoPhoto(key)
    if (demo != null) Image(painterResource(demo), null, modifier, contentScale = contentScale)
    else AsyncImage(key, null, modifier, contentScale = contentScale)
}

/** A painter for a photo key, for when the caller needs the photo's own size. */
@Composable
fun rememberKeyedPhotoPainter(key: String): Painter = demoPhoto(key)?.let { painterResource(it) } ?: rememberAsyncImagePainter(key)
