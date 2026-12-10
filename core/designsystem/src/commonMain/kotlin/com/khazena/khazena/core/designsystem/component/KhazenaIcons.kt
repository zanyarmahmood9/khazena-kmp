package com.khazena.khazena.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.khazena.khazena.core.designsystem.KhazenaTheme
import khazena.core.designsystem.generated.resources.Res
import khazena.core.designsystem.generated.resources.ic_tab_home
import khazena.core.designsystem.generated.resources.ic_tab_home_on
import khazena.core.designsystem.generated.resources.ic_tab_profile
import khazena.core.designsystem.generated.resources.ic_tab_profile_on
import khazena.core.designsystem.generated.resources.ic_tab_reports
import khazena.core.designsystem.generated.resources.ic_tab_reports_on
import khazena.core.designsystem.generated.resources.ic_tab_scan_on
import khazena.core.designsystem.generated.resources.ic_tab_search
import khazena.core.designsystem.generated.resources.ic_tab_search_on
import khazena.core.designsystem.generated.resources.ic_tab_services
import khazena.core.designsystem.generated.resources.ic_tab_services_on
import khazena.core.designsystem.generated.resources.ic_tab_store
import khazena.core.designsystem.generated.resources.ic_tab_store_on
import khazena.core.designsystem.generated.resources.ic_tab_wallet
import khazena.core.designsystem.generated.resources.ic_tab_wallet_on
import khazena.core.designsystem.generated.resources.ic_arrow_left
import khazena.core.designsystem.generated.resources.ic_arrow_left_regular
import khazena.core.designsystem.generated.resources.ic_arrow_right
import khazena.core.designsystem.generated.resources.ic_arrow_right_line
import khazena.core.designsystem.generated.resources.ic_bell
import khazena.core.designsystem.generated.resources.ic_bookmark
import khazena.core.designsystem.generated.resources.ic_caret_circle_right
import khazena.core.designsystem.generated.resources.ic_caret_down
import khazena.core.designsystem.generated.resources.ic_caret_down_small
import khazena.core.designsystem.generated.resources.ic_caret_right_line
import khazena.core.designsystem.generated.resources.ic_chart_bar
import khazena.core.designsystem.generated.resources.ic_chat_line
import khazena.core.designsystem.generated.resources.ic_check
import khazena.core.designsystem.generated.resources.ic_check_line
import khazena.core.designsystem.generated.resources.ic_clock
import khazena.core.designsystem.generated.resources.ic_clock_line
import khazena.core.designsystem.generated.resources.ic_copy
import khazena.core.designsystem.generated.resources.ic_crosshair
import khazena.core.designsystem.generated.resources.ic_dots_line
import khazena.core.designsystem.generated.resources.ic_envelope_line
import khazena.core.designsystem.generated.resources.ic_export
import khazena.core.designsystem.generated.resources.ic_facebook
import khazena.core.designsystem.generated.resources.ic_fire
import khazena.core.designsystem.generated.resources.ic_heart_fill
import khazena.core.designsystem.generated.resources.ic_heart_line
import khazena.core.designsystem.generated.resources.ic_house
import khazena.core.designsystem.generated.resources.ic_house_fill
import khazena.core.designsystem.generated.resources.ic_instagram
import khazena.core.designsystem.generated.resources.ic_link_line
import khazena.core.designsystem.generated.resources.ic_list
import khazena.core.designsystem.generated.resources.ic_lock
import khazena.core.designsystem.generated.resources.ic_magnifying_glass
import khazena.core.designsystem.generated.resources.ic_magnifying_glass_fill
import khazena.core.designsystem.generated.resources.ic_magnifying_glass_regular
import khazena.core.designsystem.generated.resources.ic_map_pin
import khazena.core.designsystem.generated.resources.ic_map_pin_line
import khazena.core.designsystem.generated.resources.ic_map_pin_marker
import khazena.core.designsystem.generated.resources.ic_navigation
import khazena.core.designsystem.generated.resources.ic_phone
import khazena.core.designsystem.generated.resources.ic_qr_code
import khazena.core.designsystem.generated.resources.ic_qr_code_line
import khazena.core.designsystem.generated.resources.ic_receipt
import khazena.core.designsystem.generated.resources.ic_scan
import khazena.core.designsystem.generated.resources.ic_scan_line
import khazena.core.designsystem.generated.resources.ic_shield_check
import khazena.core.designsystem.generated.resources.ic_shopping_bag
import khazena.core.designsystem.generated.resources.ic_star_fill
import khazena.core.designsystem.generated.resources.ic_star_small
import khazena.core.designsystem.generated.resources.ic_storefront
import khazena.core.designsystem.generated.resources.ic_tag
import khazena.core.designsystem.generated.resources.ic_tiktok
import khazena.core.designsystem.generated.resources.ic_user
import khazena.core.designsystem.generated.resources.ic_user_fill
import khazena.core.designsystem.generated.resources.ic_user_line
import khazena.core.designsystem.generated.resources.ic_wallet
import khazena.core.designsystem.generated.resources.ic_wallet_fill
import khazena.core.designsystem.generated.resources.ic_arrows_clockwise
import khazena.core.designsystem.generated.resources.ic_camera_slash
import khazena.core.designsystem.generated.resources.ic_crown
import khazena.core.designsystem.generated.resources.ic_info
import khazena.core.designsystem.generated.resources.ic_sun
import khazena.core.designsystem.generated.resources.ic_pencil
import khazena.core.designsystem.generated.resources.ic_b_user
import khazena.core.designsystem.generated.resources.ic_b_receipt
import khazena.core.designsystem.generated.resources.ic_b_heart
import khazena.core.designsystem.generated.resources.ic_b_credit_card
import khazena.core.designsystem.generated.resources.ic_b_gift
import khazena.core.designsystem.generated.resources.ic_b_globe
import khazena.core.designsystem.generated.resources.ic_b_map_pin
import khazena.core.designsystem.generated.resources.ic_b_bell
import khazena.core.designsystem.generated.resources.ic_b_chat_circle
import khazena.core.designsystem.generated.resources.ic_b_file
import khazena.core.designsystem.generated.resources.ic_b_storefront
import khazena.core.designsystem.generated.resources.ic_b_caret_right
import khazena.core.designsystem.generated.resources.ic_b_pause_circle
import khazena.core.designsystem.generated.resources.ic_b_star
import khazena.core.designsystem.generated.resources.ic_b_warning
import khazena.core.designsystem.generated.resources.ic_b_download_simple
import khazena.core.designsystem.generated.resources.ic_b_text_align_left
import khazena.core.designsystem.generated.resources.ic_b_text_align_right
import khazena.core.designsystem.generated.resources.ic_b_lightning
import khazena.core.designsystem.generated.resources.ic_b_sparkle
import khazena.core.designsystem.generated.resources.ic_b_wrench
import khazena.core.designsystem.generated.resources.ic_b_compass
import khazena.core.designsystem.generated.resources.ic_b_arrow_up
import khazena.core.designsystem.generated.resources.ic_b_funnel_simple
import khazena.core.designsystem.generated.resources.ic_b_map_trifold
import khazena.core.designsystem.generated.resources.ic_b_squares_four
import khazena.core.designsystem.generated.resources.ic_b_ticket
import khazena.core.designsystem.generated.resources.ic_b_tag
import khazena.core.designsystem.generated.resources.ic_b_scan
import khazena.core.designsystem.generated.resources.ic_b_flag
import khazena.core.designsystem.generated.resources.ic_b_phone
import khazena.core.designsystem.generated.resources.ic_b_envelope
import khazena.core.designsystem.generated.resources.ic_b_plus
import khazena.core.designsystem.generated.resources.ic_b_copy
import khazena.core.designsystem.generated.resources.ic_b_info
import khazena.core.designsystem.generated.resources.ic_b_caret_down
import khazena.core.designsystem.generated.resources.ic_hand_waving
import khazena.core.designsystem.generated.resources.ic_users_three
import khazena.core.designsystem.generated.resources.ic_camera
import khazena.core.designsystem.generated.resources.ic_trash
import khazena.core.designsystem.generated.resources.ic_sign_out
import khazena.core.designsystem.generated.resources.ic_question
import khazena.core.designsystem.generated.resources.ic_star_line
import khazena.core.designsystem.generated.resources.ic_x
import khazena.core.designsystem.generated.resources.ic_x_line
import khazena.core.designsystem.generated.resources.kmark_header
import khazena.core.designsystem.generated.resources.kmark_on_ember
import khazena.core.designsystem.generated.resources.kmark_on_ink
import khazena.core.designsystem.generated.resources.kmark_on_violet
import khazena.core.designsystem.generated.resources.kmark_watermark
import khazena.core.designsystem.generated.resources.ic_grip
import khazena.core.designsystem.generated.resources.ic_b_keyboard
import khazena.core.designsystem.generated.resources.ic_b_backspace
import khazena.core.designsystem.generated.resources.ic_b_minus
import khazena.core.designsystem.generated.resources.ic_b_arrows_left_right
import khazena.core.designsystem.generated.resources.ic_b_image
import khazena.core.designsystem.generated.resources.ic_b_calendar_blank
import khazena.core.designsystem.generated.resources.ic_b_arrows_out_cardinal
import khazena.core.designsystem.generated.resources.ic_b_upload_simple
import khazena.core.designsystem.generated.resources.ic_b_fork_knife
import khazena.core.designsystem.generated.resources.ic_b_coffee
import khazena.core.designsystem.generated.resources.ic_b_cake
import khazena.core.designsystem.generated.resources.ic_b_hamburger
import khazena.core.designsystem.generated.resources.ic_b_pizza
import khazena.core.designsystem.generated.resources.ic_b_scissors
import khazena.core.designsystem.generated.resources.ic_b_barbell
import khazena.core.designsystem.generated.resources.ic_b_percent
import khazena.core.designsystem.generated.resources.ic_b_money
import khazena.core.designsystem.generated.resources.ic_b_file_text
import khazena.core.designsystem.generated.resources.ic_b_file_arrow_up
import khazena.core.designsystem.generated.resources.ic_b_signature
import khazena.core.designsystem.generated.resources.ic_eye_slash
import khazena.core.designsystem.generated.resources.ic_plus_line
import khazena.core.designsystem.generated.resources.ic_squares_four_line
import khazena.core.designsystem.generated.resources.ic_notebook
import org.jetbrains.compose.resources.painterResource

object KhazenaIcons {
    val House = Res.drawable.ic_house
    val HouseFill = Res.drawable.ic_house_fill
    val MagnifyingGlass = Res.drawable.ic_magnifying_glass
    val MagnifyingGlassFill = Res.drawable.ic_magnifying_glass_fill
    val Wallet = Res.drawable.ic_wallet
    val WalletFill = Res.drawable.ic_wallet_fill
    val User = Res.drawable.ic_user
    val UserFill = Res.drawable.ic_user_fill
    val QrCode = Res.drawable.ic_qr_code
    val Bell = Res.drawable.ic_bell
    val ArrowLeft = Res.drawable.ic_arrow_left
    val ArrowLeftRegular = Res.drawable.ic_arrow_left_regular
    val CaretCircleRight = Res.drawable.ic_caret_circle_right
    val CaretDown = Res.drawable.ic_caret_down
    val MagnifyingGlassRegular = Res.drawable.ic_magnifying_glass_regular
    val StarSmall = Res.drawable.ic_star_small
    // Outline set used on the store screens (02c–02e).
    val QrCodeLine = Res.drawable.ic_qr_code_line
    val Fire = Res.drawable.ic_fire
    val ShieldCheck = Res.drawable.ic_shield_check
    val Lock = Res.drawable.ic_lock
    val CheckLine = Res.drawable.ic_check_line
    val Tag = Res.drawable.ic_tag
    val MapPinLine = Res.drawable.ic_map_pin_line
    val MapPinMarker = Res.drawable.ic_map_pin_marker
    val Navigation = Res.drawable.ic_navigation
    val Copy = Res.drawable.ic_copy
    val Phone = Res.drawable.ic_phone
    val CaretRightLine = Res.drawable.ic_caret_right_line
    val Instagram = Res.drawable.ic_instagram
    val Facebook = Res.drawable.ic_facebook
    val TikTok = Res.drawable.ic_tiktok
    val ArrowRightLine = Res.drawable.ic_arrow_right_line
    val UserLine = Res.drawable.ic_user_line
    val ClockLine = Res.drawable.ic_clock_line
    val Receipt = Res.drawable.ic_receipt
    val ScanLine = Res.drawable.ic_scan_line
    val ArrowRight = Res.drawable.ic_arrow_right
    val Export = Res.drawable.ic_export
    val Bookmark = Res.drawable.ic_bookmark
    val StarFill = Res.drawable.ic_star_fill
    val MapPin = Res.drawable.ic_map_pin
    val Clock = Res.drawable.ic_clock
    val Check = Res.drawable.ic_check
    val X = Res.drawable.ic_x
    val XLine = Res.drawable.ic_x_line
    val HeartFill = Res.drawable.ic_heart_fill
    val HeartLine = Res.drawable.ic_heart_line
    val ChatLine = Res.drawable.ic_chat_line
    val EnvelopeLine = Res.drawable.ic_envelope_line
    val LinkLine = Res.drawable.ic_link_line
    val DotsLine = Res.drawable.ic_dots_line
    val Storefront = Res.drawable.ic_storefront
    val ShoppingBag = Res.drawable.ic_shopping_bag
    val Scan = Res.drawable.ic_scan
    val ListBullets = Res.drawable.ic_list
    val ChartBar = Res.drawable.ic_chart_bar
    val Crosshair = Res.drawable.ic_crosshair
    val CaretDownSmall = Res.drawable.ic_caret_down_small

    // Two-tone tab bar icons (custom set, colours baked in).
    val TabHome = Res.drawable.ic_tab_home
    val TabHomeOn = Res.drawable.ic_tab_home_on
    val TabSearch = Res.drawable.ic_tab_search
    val TabSearchOn = Res.drawable.ic_tab_search_on
    val TabWallet = Res.drawable.ic_tab_wallet
    val TabWalletOn = Res.drawable.ic_tab_wallet_on
    val TabProfile = Res.drawable.ic_tab_profile
    val TabProfileOn = Res.drawable.ic_tab_profile_on
    val TabServices = Res.drawable.ic_tab_services
    val TabServicesOn = Res.drawable.ic_tab_services_on
    val TabReports = Res.drawable.ic_tab_reports
    val TabReportsOn = Res.drawable.ic_tab_reports_on
    val TabStore = Res.drawable.ic_tab_store
    val TabStoreOn = Res.drawable.ic_tab_store_on
    val TabScan = Res.drawable.ic_tab_scan_on
    // Scan Me (08a–08d).
    val Sun = Res.drawable.ic_sun
    val Crown = Res.drawable.ic_crown
    val CameraSlash = Res.drawable.ic_camera_slash
    val Info = Res.drawable.ic_info
    val ArrowsClockwise = Res.drawable.ic_arrows_clockwise
    // Visit confirmed (07b).
    val StarLine = Res.drawable.ic_star_line
    val Pencil = Res.drawable.ic_pencil
    // Profile (05): Phosphor bold, drawn at 18dp in 36dp tiles.
    val UserBold = Res.drawable.ic_b_user
    val ReceiptBold = Res.drawable.ic_b_receipt
    val HeartBold = Res.drawable.ic_b_heart
    val CreditCardBold = Res.drawable.ic_b_credit_card
    val GiftBold = Res.drawable.ic_b_gift
    val GlobeBold = Res.drawable.ic_b_globe
    val MapPinBold = Res.drawable.ic_b_map_pin
    val BellBold = Res.drawable.ic_b_bell
    val ChatCircleBold = Res.drawable.ic_b_chat_circle
    val FileBold = Res.drawable.ic_b_file
    val StorefrontBold = Res.drawable.ic_b_storefront
    val CaretRightBold = Res.drawable.ic_b_caret_right
    val PauseCircleBold = Res.drawable.ic_b_pause_circle
    val StarBold = Res.drawable.ic_b_star
    val WarningBold = Res.drawable.ic_b_warning
    val TagBold = Res.drawable.ic_b_tag
    val ScanBold = Res.drawable.ic_b_scan
    val FlagBold = Res.drawable.ic_b_flag
    val PhoneBold = Res.drawable.ic_b_phone
    val EnvelopeBold = Res.drawable.ic_b_envelope
    val PlusBold = Res.drawable.ic_b_plus
    val CopyBold = Res.drawable.ic_b_copy
    val InfoBold = Res.drawable.ic_b_info
    val CaretDownBold = Res.drawable.ic_b_caret_down
    val Question = Res.drawable.ic_question
    val SignOut = Res.drawable.ic_sign_out
    val Trash = Res.drawable.ic_trash
    val Camera = Res.drawable.ic_camera
    val UsersThree = Res.drawable.ic_users_three
    val HandWaving = Res.drawable.ic_hand_waving
    // Membership (06), saved places (05f–05i) and app status (08).
    val TicketBold = Res.drawable.ic_b_ticket
    val SquaresFourBold = Res.drawable.ic_b_squares_four
    val MapTrifoldBold = Res.drawable.ic_b_map_trifold
    val FunnelSimpleBold = Res.drawable.ic_b_funnel_simple
    val ArrowUpBold = Res.drawable.ic_b_arrow_up
    val CompassBold = Res.drawable.ic_b_compass
    val WrenchBold = Res.drawable.ic_b_wrench
    val SparkleBold = Res.drawable.ic_b_sparkle
    val LightningBold = Res.drawable.ic_b_lightning
    val DownloadSimpleBold = Res.drawable.ic_b_download_simple
    val TextAlignLeftBold = Res.drawable.ic_b_text_align_left
    val TextAlignRightBold = Res.drawable.ic_b_text_align_right
    // Business Services (B03).
    val Notebook = Res.drawable.ic_notebook
    val SquaresFour = Res.drawable.ic_squares_four_line
    val PlusLine = Res.drawable.ic_plus_line
    val EyeSlash = Res.drawable.ic_eye_slash
    val Grip = Res.drawable.ic_grip
    val KeyboardBold = Res.drawable.ic_b_keyboard
    val BackspaceBold = Res.drawable.ic_b_backspace
    val MinusBold = Res.drawable.ic_b_minus
    val ArrowsLeftRightBold = Res.drawable.ic_b_arrows_left_right
    val ImageBold = Res.drawable.ic_b_image
    val CalendarBold = Res.drawable.ic_b_calendar_blank
    val ArrowsOutCardinalBold = Res.drawable.ic_b_arrows_out_cardinal
    val UploadSimpleBold = Res.drawable.ic_b_upload_simple
    val ForkKnifeBold = Res.drawable.ic_b_fork_knife
    val CoffeeBold = Res.drawable.ic_b_coffee
    val CakeBold = Res.drawable.ic_b_cake
    val HamburgerBold = Res.drawable.ic_b_hamburger
    val PizzaBold = Res.drawable.ic_b_pizza
    val ScissorsBold = Res.drawable.ic_b_scissors
    val BarbellBold = Res.drawable.ic_b_barbell
    val PercentBold = Res.drawable.ic_b_percent
    val MoneyBold = Res.drawable.ic_b_money
    val FileTextBold = Res.drawable.ic_b_file_text
    val FileArrowUpBold = Res.drawable.ic_b_file_arrow_up
    val SignatureBold = Res.drawable.ic_b_signature
}

object KhazenaLogo {
    val MarkOnPaper = Res.drawable.kmark_header
    val MarkOnViolet = Res.drawable.kmark_on_violet
    val MarkOnInk = Res.drawable.kmark_on_ink
    val MarkOnEmber = Res.drawable.kmark_on_ember
    val Watermark = Res.drawable.kmark_watermark
}

// The mark as the native launch screens and the Lottie's first frame draw it, so launch → app has no visible jump.
@Composable
fun KhazenaLaunchMark(modifier: Modifier = Modifier) = Image(
    painterResource(KhazenaLogo.MarkOnEmber),
    contentDescription = null,
    modifier = modifier.size(102.dp, 115.6.dp),
    colorFilter = ColorFilter.tint(Color(0xFFDA3F1F)),
)

@Preview(name = "Icons", widthDp = 390)
@Composable
private fun IconsPreview() = PreviewSurface {
    val icons = with(KhazenaIcons) {
        listOf(
            House, HouseFill, MagnifyingGlass, MagnifyingGlassFill, Wallet, WalletFill, User, UserFill, QrCode, Bell, ArrowLeft,
            ArrowRight, Export, Bookmark, StarFill, MapPin, Clock, Check, X, HeartFill, Storefront, ShoppingBag, Scan, ListBullets, ChartBar, Crosshair,
        )
    }
    icons.chunked(8).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            row.forEach { Icon(painterResource(it), null, Modifier.size(24.dp), tint = KhazenaTheme.colors.textPrimary) }
        }
    }
}

@Preview(name = "Logo", widthDp = 390)
@Composable
private fun LogoPreview() = PreviewSurface {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        listOf(KhazenaLogo.MarkOnPaper, KhazenaLogo.MarkOnViolet, KhazenaLogo.MarkOnInk).forEach {
            Image(painterResource(it), null, Modifier.size(64.dp))
        }
    }
    Text("K mark on Paper · Violet · Ink", style = KhazenaTheme.typography.bodyS, color = KhazenaTheme.colors.textSecondary)
}