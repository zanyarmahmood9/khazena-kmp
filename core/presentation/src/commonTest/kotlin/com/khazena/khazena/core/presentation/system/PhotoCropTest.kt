package com.khazena.khazena.core.presentation.system

import com.khazena.khazena.core.domain.PhotoCrop
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PhotoCropTest {
    private val square = Size(1000f, 1000f)
    private val frame = Size(400f, 200f)

    private fun assertCrop(expected: PhotoCrop, actual: PhotoCrop) {
        listOf(expected.left to actual.left, expected.top to actual.top, expected.width to actual.width, expected.height to actual.height)
            .forEach { (e, a) -> assertTrue(abs(e - a) < 1e-4f, "expected $expected, got $actual") }
    }

    @Test
    fun centredSquareInWideFrameKeepsMiddleBand() =
        assertCrop(PhotoCrop(0f, 0.25f, 1f, 0.5f), visibleCrop(square, frame, zoom = 1f, pan = Offset.Zero))

    @Test
    fun zoomKeepsSmallerCentredPart() =
        assertCrop(PhotoCrop(0.25f, 0.375f, 0.5f, 0.25f), visibleCrop(square, frame, zoom = 2f, pan = Offset.Zero))

    @Test
    fun panningDownShowsTheTop() {
        val pan = clampPan(Offset(0f, 10_000f), square, frame, zoom = 1f)
        assertEquals(Offset(0f, 100f), pan)
        assertCrop(PhotoCrop(0f, 0f, 1f, 0.5f), visibleCrop(square, frame, zoom = 1f, pan = pan))
    }

    @Test
    fun noSidewaysPanWhenPhotoFitsTheWidth() = assertEquals(0f, clampPan(Offset(50f, 0f), square, frame, zoom = 1f).x)

    @Test
    fun zoomAndPanForRestoresTheCrop() {
        val photo = Size(512f, 640f)
        val pan = clampPan(Offset(30f, 90f), photo, frame, zoom = 2.5f)
        val (zoom, restored) = zoomAndPanFor(visibleCrop(photo, frame, 2.5f, pan), photo, frame)
        assertTrue(abs(zoom - 2.5f) < 1e-3f && (restored - pan).getDistance() < 1e-2f, "got $zoom, $restored for $pan")
    }
}
