package com.khazena.khazena.core.presentation.system

import androidx.compose.runtime.Composable

enum class PhotoSource { Camera, Gallery }

/** Opens the camera or the photo library; [onPicked] gets a `file://` key to a copy kept in the app's own storage. */
@Composable
expect fun rememberPhotoPicker(onPicked: (String) -> Unit): (PhotoSource) -> Unit

/** Deletes the files behind picked `file://` keys; bundled demo keys are left alone. */
fun deletePhotoFiles(keys: Iterable<String>) = keys.filter { it.startsWith("file://") }.forEach { deleteFile(it.removePrefix("file://")) }

internal expect fun deleteFile(path: String)
