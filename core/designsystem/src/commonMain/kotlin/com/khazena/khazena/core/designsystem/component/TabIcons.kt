package com.khazena.khazena.core.designsystem.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.Group
import androidx.compose.ui.graphics.vector.Path
import androidx.compose.ui.graphics.vector.VectorComposable
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import kotlin.math.PI
import kotlin.math.sin

// Selected tab icons drawn in parts (same paths as ic_tab_*_on) so one part can move on its own.
// Every motion starts and ends at rest, so the swap from the static drawable never jumps.
@Composable
internal fun rememberAnimatedTabPainter(icon: DrawableResource, progress: () -> Float): Painter? = when (icon) {
    KhazenaIcons.TabHomeOn -> tabPainter("home", -16f, -98f) {
        Path(HomeBody, fill = Ink)
        // Door swings open on its hinge and closes again.
        Group(pivotX = 32.33f, scaleX = 1f - 0.65f * bump(progress())) { Path(HomeDoor, fill = Accent) }
    }
    KhazenaIcons.TabSearchOn -> tabPainter("search", -108f, -98f) {
        // The glass sweeps around the end of its handle, like scanning a page.
        Group(pivotX = 141.67f, pivotY = 131.67f, rotation = 12f * wave(progress())) {
            Path(SearchLens, stroke = Ink, strokeLineWidth = 5.67f)
            Path(SearchHandle, stroke = Accent, strokeLineWidth = 6.33f, strokeLineCap = StrokeCap.Round)
        }
    }
    KhazenaIcons.TabWalletOn -> tabPainter("wallet", -200f, -98f) {
        val p = bump(progress())
        // A note peeks out of the top and the clasp slides out, then both tuck back in.
        Group(translationY = -2.5f * p) { Path(WalletNote, fill = Ink, fillAlpha = 0.55f) }
        Path(WalletBody, fill = Ink)
        Group(translationX = 2.5f * p) { Path(WalletClasp, fill = Accent) }
    }
    KhazenaIcons.TabProfileOn -> tabPainter("profile", -292f, -98f) {
        Path(ProfileBody, fill = Ink)
        // Head tilts one way, then the other, like a friendly nod.
        Group(pivotX = 312f, pivotY = 119f, rotation = 14f * wave(progress())) { Path(ProfileHead, fill = Accent) }
    }
    KhazenaIcons.TabServicesOn -> tabPainter("services", -384f, -98f) {
        // Rows shorten and stretch back one after another, like a list being written.
        ServiceRows.forEachIndexed { i, (row, color) ->
            Group(pivotX = 389.83f, scaleX = 1f - 0.4f * bump(stagger(progress(), i))) { Path(row, fill = color) }
        }
    }
    KhazenaIcons.TabReportsOn -> tabPainter("reports", -476f, -98f) {
        // Bars dip and grow back in sequence, like a chart refreshing.
        ReportBars.forEachIndexed { i, (bar, color) ->
            Group(pivotY = 132.17f, scaleY = 1f - 0.45f * bump(stagger(progress(), i))) { Path(bar, fill = color) }
        }
    }
    KhazenaIcons.TabStoreOn -> tabPainter("store", -568f, -98f) {
        Path(StoreBody, fill = Ink, pathFillType = PathFillType.EvenOdd)
        // Awning sways in the breeze from where it hangs.
        Group(pivotX = 588f, pivotY = 103.83f, rotation = 6f * wave(progress())) { Path(StoreAwning, fill = Accent) }
    }
    else -> null
}

internal fun tabMotionSpec(icon: DrawableResource): TweenSpec<Float> = when (icon) {
    KhazenaIcons.TabServicesOn, KhazenaIcons.TabReportsOn -> tween(900, easing = LinearEasing)
    else -> tween(800, easing = LinearEasing)
}

// One soft out-and-back: 0 → 1 → 0, flat at both ends.
private fun bump(p: Float): Float = sin(PI * p).toFloat().let { it * it }

// One way, then the other, then rest; faded in and out so it starts and stops softly.
private fun wave(p: Float): Float = (sin(2 * PI * p) * sin(PI * p)).toFloat()

// Part i of three starts a little after the previous one and all finish together.
private fun stagger(p: Float, i: Int): Float = ((p - i * 0.15f) / 0.7f).coerceIn(0f, 1f)

@Composable
private fun tabPainter(name: String, dx: Float, dy: Float, content: @Composable @VectorComposable () -> Unit): Painter =
    rememberVectorPainter(
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 40f,
        viewportHeight = 40f,
        name = name,
        tintColor = Color.Unspecified,
        autoMirror = false,
    ) { _, _ -> Group(translationX = dx, translationY = dy) { content() } }

private val Ink = SolidColor(Color(0xFF16121F))
private val Accent = SolidColor(Color(0xFFFF481F))

private val HomeBody = addPathNodes(
    "M36.0002 103.333L49.6668 114V129.667C49.6668 130.772 49.2278 131.832 48.4464 132.613C47.665 133.394 46.6052 133.833 45.5002 133.833H26.5002C25.3951 133.833 24.3353 133.394 23.5539 132.613C22.7725 131.832 22.3335 130.772 22.3335 129.667V114L36.0002 103.333Z",
)
private val HomeDoor = addPathNodes(
    "M39.6668 123.667C39.6668 121.642 38.0252 120 36.0002 120C33.9751 120 32.3335 121.642 32.3335 123.667V130.167C32.3335 132.192 33.9751 133.833 36.0002 133.833C38.0252 133.833 39.6668 132.192 39.6668 130.167V123.667Z",
)

private val SearchLens = addPathNodes(
    "M135.833 115.5C135.833 121.207 131.207 125.833 125.5 125.833C119.793 125.833 115.167 121.207 115.167 115.5C115.167 109.793 119.793 105.167 125.5 105.167C131.207 105.167 135.833 109.793 135.833 115.5Z",
)
private val SearchHandle = addPathNodes("M134 124L141.667 131.667")

private val WalletNote = addPathNodes(
    "M224.667 103H212C209.975 103 208.333 104.642 208.333 106.667V107.667C208.333 109.692 209.975 111.333 212 111.333H224.667C226.692 111.333 228.333 109.692 228.333 107.667V106.667C228.333 104.642 226.692 103 224.667 103Z",
)
private val WalletBody = addPathNodes(
    "M228.333 108.333H211.667C207.801 108.333 204.667 111.467 204.667 115.333V125.667C204.667 129.533 207.801 132.667 211.667 132.667H228.333C232.199 132.667 235.333 129.533 235.333 125.667V115.333C235.333 111.467 232.199 108.333 228.333 108.333Z",
)
private val WalletClasp = addPathNodes(
    "M230.833 116.333H225.5C223.015 116.333 221 118.348 221 120.833C221 123.319 223.015 125.333 225.5 125.333H230.833C233.319 125.333 235.333 123.319 235.333 120.833C235.333 118.348 233.319 116.333 230.833 116.333Z",
)

private val ProfileHead = addPathNodes(
    "M312 118C316.05 118 319.333 114.717 319.333 110.667C319.333 106.617 316.05 103.333 312 103.333C307.95 103.333 304.667 106.617 304.667 110.667C304.667 114.717 307.95 118 312 118Z",
)
private val ProfileBody = addPathNodes(
    "M298.333 130.667C298.333 127.572 299.773 124.605 302.336 122.417C304.899 120.229 308.376 119 312 119C315.625 119 319.101 120.229 321.664 122.417C324.227 124.605 325.667 127.572 325.667 130.667V131.333C325.667 131.996 325.403 132.632 324.935 133.101C324.466 133.57 323.83 133.833 323.167 133.833H300.833C300.17 133.833 299.535 133.57 299.066 133.101C298.597 132.632 298.333 131.996 298.333 131.333V130.667Z",
)

private val ServiceRows = listOf(
    addPathNodes("M414.833 104.667H393.167C391.326 104.667 389.833 106.159 389.833 108C389.833 109.841 391.326 111.333 393.167 111.333H414.833C416.674 111.333 418.167 109.841 418.167 108C418.167 106.159 416.674 104.667 414.833 104.667Z") to Ink,
    addPathNodes("M407.333 114.667H393.167C391.326 114.667 389.833 116.159 389.833 118C389.833 119.841 391.326 121.333 393.167 121.333H407.333C409.174 121.333 410.667 119.841 410.667 118C410.667 116.159 409.174 114.667 407.333 114.667Z") to Ink,
    addPathNodes("M399.833 124.667H393.167C391.326 124.667 389.833 126.159 389.833 128C389.833 129.841 391.326 131.333 393.167 131.333H399.833C401.674 131.333 403.167 129.841 403.167 128C403.167 126.159 401.674 124.667 399.833 124.667Z") to Accent,
)

private val ReportBars = listOf(
    addPathNodes("M489.5 121.833C489.5 119.716 487.784 118 485.667 118C483.55 118 481.833 119.716 481.833 121.833V128.333C481.833 130.45 483.55 132.167 485.667 132.167C487.784 132.167 489.5 130.45 489.5 128.333V121.833Z") to Ink,
    addPathNodes("M499.833 108.5C499.833 106.383 498.117 104.667 496 104.667C493.883 104.667 492.167 106.383 492.167 108.5V128.333C492.167 130.45 493.883 132.167 496 132.167C498.117 132.167 499.833 130.45 499.833 128.333V108.5Z") to Accent,
    addPathNodes("M510.167 116C510.167 113.883 508.45 112.167 506.333 112.167C504.216 112.167 502.5 113.883 502.5 116V128.333C502.5 130.45 504.216 132.167 506.333 132.167C508.45 132.167 510.167 130.45 510.167 128.333V116Z") to Ink,
)

private val StoreAwning = addPathNodes(
    "M577.167 103.833H598.833L603 111.333C603.001 112.435 602.639 113.506 601.968 114.381C601.298 115.255 600.358 115.884 599.294 116.169C598.23 116.454 597.101 116.379 596.084 115.957C595.066 115.535 594.216 114.788 593.667 113.833C593.238 114.753 592.555 115.532 591.699 116.077C590.843 116.622 589.849 116.912 588.833 116.912C587.818 116.912 586.824 116.622 585.968 116.077C585.112 115.532 584.429 114.753 584 113.833C583.669 115.292 582.771 116.559 581.505 117.356C580.239 118.153 578.709 118.415 577.25 118.083C575.791 117.752 574.524 116.854 573.727 115.589C572.93 114.323 572.669 112.792 573 111.333L577.167 103.833Z",
)
private val StoreBody = addPathNodes(
    "M576.333 117.167H599.667V130.5C599.667 131.384 599.316 132.232 598.691 132.857C598.065 133.482 597.218 133.833 596.333 133.833H579.667C578.783 133.833 577.935 133.482 577.31 132.857C576.685 132.232 576.333 131.384 576.333 130.5V117.167ZM584.667 123C584.667 122.116 585.018 121.268 585.643 120.643C586.268 120.018 587.116 119.667 588 119.667C588.884 119.667 589.732 120.018 590.357 120.643C590.982 121.268 591.333 122.116 591.333 123V133.833H584.667V123Z",
)
