package com.khazena.khazena.core.presentation.system

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

@Composable
actual fun rememberPhotoPicker(onPicked: (String) -> Unit): (PhotoSource) -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val latest by rememberUpdatedState(onPicked)
    // The camera app writes straight into this file; kept across the trip out of the app.
    var pending by rememberSaveable { mutableStateOf<String?>(null) }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        val path = pending ?: return@rememberLauncherForActivityResult
        pending = null
        if (saved) latest("file://$path") else File(path).delete()
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val file = withContext(Dispatchers.IO) {
                runCatching {
                    newPhotoFile(context).also { file ->
                        context.contentResolver.openInputStream(uri)!!.use { input -> file.outputStream().use(input::copyTo) }
                    }
                }.getOrNull()
            }
            file?.let { latest("file://${it.absolutePath}") }
        }
    }
    fun shoot() {
        val file = newPhotoFile(context)
        pending = file.absolutePath
        runCatching { camera.launch(FileProvider.getUriForFile(context, "${context.packageName}.photos", file)) }
            .onFailure { pending = null } // no camera app on this device
    }
    // The app declares CAMERA for the scanner, so the system camera app refuses to open until it is granted.
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted -> if (granted) shoot() }

    return { source ->
        when (source) {
            PhotoSource.Gallery -> gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            PhotoSource.Camera ->
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) shoot()
                else permission.launch(Manifest.permission.CAMERA)
        }
    }
}

internal fun newPhotoFile(context: Context): File =
    File(context.filesDir, "photos").apply { mkdirs() }.resolve("${UUID.randomUUID()}.jpg")

internal actual fun deleteFile(path: String) {
    File(path).delete()
}
