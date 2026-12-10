package com.khazena.khazena.feature.business.profile.presentation

import androidx.compose.animation.core.animate
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.ButtonVariant
import com.khazena.khazena.core.designsystem.component.KhazenaBottomSheet
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaSheetHeader
import com.khazena.khazena.core.presentation.rememberKeyedPhotoPainter
import com.khazena.khazena.core.domain.PhotoCrop
import com.khazena.khazena.core.presentation.system.zoomAndPanFor
import androidx.compose.runtime.LaunchedEffect
import com.khazena.khazena.core.presentation.system.clampPan
import com.khazena.khazena.core.presentation.system.coverScale
import androidx.compose.ui.graphics.drawscope.translate
import com.khazena.khazena.core.presentation.system.visibleCrop
import khazena.core.presentation.generated.resources.Res as CoreRes
import khazena.core.presentation.generated.resources.close
import khazena.feature.business.profile.presentation.generated.resources.Res
import khazena.feature.business.profile.presentation.generated.resources.cancel
import khazena.feature.business.profile.presentation.generated.resources.photos_adjust_body
import khazena.feature.business.profile.presentation.generated.resources.photos_adjust_done
import khazena.feature.business.profile.presentation.generated.resources.photos_adjust_title
import khazena.feature.business.profile.presentation.generated.resources.photos_sheet_cover_kicker
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

// The cover's height on the Photos screen, both as it is now and in "What members see"; the crop frame matches it.
internal val COVER_HEIGHT = 112.dp
private const val MAX_ZOOM = 4f

/** Drag to move and pinch to zoom the cover inside a frame shaped like the cover on the Photos screen. */
@Composable
internal fun AdjustCoverSheet(key: String, initialCrop: PhotoCrop?, onDone: (PhotoCrop) -> Unit, onDismiss: () -> Unit) {
    val colors = KhazenaTheme.colors
    val painter = rememberKeyedPhotoPainter(key)
    val image = painter.intrinsicSize
    var frame by remember { mutableStateOf(Size.Zero) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    val scope = rememberCoroutineScope()
    val ready = image.isSpecified && image.width > 0 && frame.width > 0
    // Opens where the last adjustment left the photo.
    LaunchedEffect(ready) {
        if (!ready || initialCrop == null) return@LaunchedEffect
        val (startZoom, startPan) = zoomAndPanFor(initialCrop, image, frame)
        zoom = startZoom.coerceIn(1f, MAX_ZOOM)
        pan = clampPan(startPan, image, frame, zoom)
    }

    KhazenaBottomSheet(onDismiss = onDismiss) {
        val sheet = this
        Column(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            KhazenaSheetHeader(
                kicker = stringResource(Res.string.photos_sheet_cover_kicker),
                title = stringResource(Res.string.photos_adjust_title),
                closeLabel = stringResource(CoreRes.string.close),
                onClose = { sheet.hide(onDismiss) },
                body = stringResource(Res.string.photos_adjust_body),
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(COVER_HEIGHT)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.blockViolet)
                    .onSizeChanged { frame = it.toSize() }
                    .pointerInput(image, frame) {
                        if (!ready) return@pointerInput
                        detectTransformGestures { _, move, zoomChange, _ ->
                            zoom = (zoom * zoomChange).coerceIn(1f, MAX_ZOOM)
                            pan = clampPan(pan + move, image, frame, zoom)
                        }
                    }
                    .pointerInput(image, frame) {
                        if (!ready) return@pointerInput
                        // Double tap goes back to the whole photo, centred.
                        detectTapGestures(onDoubleTap = {
                            val (fromZoom, fromPan) = zoom to pan
                            scope.launch {
                                animate(0f, 1f) { t, _ ->
                                    zoom = lerp(fromZoom, 1f, t)
                                    pan = lerp(fromPan, Offset.Zero, t)
                                }
                            }
                        })
                    },
            ) {
                // Drawn at full size rather than through Image, which clips to its own bounds and would hide the edges being dragged in.
                Canvas(Modifier.fillMaxSize()) {
                    if (!ready) return@Canvas
                    val scale = coverScale(image, size) * zoom
                    val shown = Size(image.width * scale, image.height * scale)
                    translate((size.width - shown.width) / 2 + pan.x, (size.height - shown.height) / 2 + pan.y) {
                        with(painter) { draw(shown) }
                    }
                }
                ThirdsGrid(Modifier.fillMaxSize())
            }
            KhazenaButton(
                stringResource(Res.string.photos_adjust_done),
                { if (ready) sheet.hide { onDone(visibleCrop(image, frame, zoom, pan)) } },
                Modifier.fillMaxWidth(),
                enabled = ready,
            )
            KhazenaButton(stringResource(Res.string.cancel), { sheet.hide(onDismiss) }, Modifier.fillMaxWidth(), variant = ButtonVariant.Paper)
        }
    }
}

@Composable
private fun ThirdsGrid(modifier: Modifier) = Canvas(modifier) {
    val line = Color.White.copy(alpha = 0.45f)
    for (i in 1..2) {
        drawLine(line, Offset(size.width * i / 3, 0f), Offset(size.width * i / 3, size.height), strokeWidth = 1.dp.toPx())
        drawLine(line, Offset(0f, size.height * i / 3), Offset(size.width, size.height * i / 3), strokeWidth = 1.dp.toPx())
    }
}
