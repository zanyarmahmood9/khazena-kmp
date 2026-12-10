package com.khazena.khazena.core.presentation.system

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUUID
import platform.Foundation.NSUserDomainMask
import platform.Foundation.writeToFile
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.darwin.NSObject

@Composable
actual fun rememberPhotoPicker(onPicked: (String) -> Unit): (PhotoSource) -> Unit {
    val latest by rememberUpdatedState(onPicked)
    // The picker holds its delegate weakly, so the composition keeps it alive.
    val delegate = remember { PickerDelegate { latest(it) } }
    return remember {
        { source ->
            val type = when (source) {
                PhotoSource.Camera -> UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera
                PhotoSource.Gallery -> UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypePhotoLibrary
            }
            if (UIImagePickerController.isSourceTypeAvailable(type)) {
                val picker = UIImagePickerController().apply {
                    sourceType = type
                    this.delegate = delegate
                }
                topController()?.presentViewController(picker, animated = true, completion = null)
            }
        }
    }
}

private class PickerDelegate(private val onPicked: (String) -> Unit) :
    NSObject(), UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {

    override fun imagePickerController(picker: UIImagePickerController, didFinishPickingMediaWithInfo: Map<Any?, *>) {
        picker.dismissViewControllerAnimated(true, null)
        val image = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage ?: return
        val data = UIImageJPEGRepresentation(image, 0.85) ?: return
        val dir = NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true).firstOrNull() as? String ?: return
        val path = "$dir/photo-${NSUUID().UUIDString}.jpg"
        if (data.writeToFile(path, atomically = true)) onPicked("file://$path")
    }

    override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
        picker.dismissViewControllerAnimated(true, null)
    }
}

@OptIn(ExperimentalForeignApi::class)
internal actual fun deleteFile(path: String) {
    NSFileManager.defaultManager.removeItemAtPath(path, null)
}
