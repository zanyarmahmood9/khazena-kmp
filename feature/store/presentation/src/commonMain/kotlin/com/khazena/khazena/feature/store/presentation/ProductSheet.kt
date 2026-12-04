package com.khazena.khazena.feature.store.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaSize
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.IconButtonStyle
import com.khazena.khazena.core.designsystem.component.KhazenaBottomSheet
import com.khazena.khazena.core.designsystem.component.KhazenaIconButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.presentation.formatGrouped
import com.khazena.khazena.core.presentation.formatIqd
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.feature.store.domain.MenuItem
import khazena.core.presentation.generated.resources.close
import khazena.feature.store.presentation.generated.resources.Res
import khazena.feature.store.presentation.generated.resources.product_cta_button
import khazena.feature.store.presentation.generated.resources.product_cta_caption
import khazena.feature.store.presentation.generated.resources.product_discount
import khazena.feature.store.presentation.generated.resources.product_member_price
import khazena.feature.store.presentation.generated.resources.product_most_ordered
import khazena.feature.store.presentation.generated.resources.product_save
import khazena.feature.store.presentation.generated.resources.product_you_save
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import khazena.core.presentation.generated.resources.Res as CoreRes

// Figma 02f·B: the product opens as a sheet over the store page.
@Composable
internal fun ProductSheet(
    item: MenuItem,
    discountPercent: Int,
    isSaved: Boolean,
    onSave: () -> Unit,
    onScanMe: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    KhazenaBottomSheet(onDismiss = onDismiss, containerColor = colors.surfaceCard) {
        val close = { hide(onDismiss) }
        Box(Modifier.fillMaxWidth().height(210.dp).clip(KhazenaRadius.block)) {
            Image(painterResource(productPhoto(item.imageKey)), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            if (item.popular) MostOrdered(Modifier.align(Alignment.TopStart).padding(start = 12.dp, top = 17.dp))
            Row(Modifier.align(Alignment.TopEnd).padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KhazenaIconButton(
                    if (isSaved) KhazenaIcons.HeartFill else KhazenaIcons.HeartLine,
                    stringResource(Res.string.product_save),
                    onSave,
                    Modifier.size(PhotoButton),
                    style = IconButtonStyle.White,
                )
                KhazenaIconButton(KhazenaIcons.X, stringResource(CoreRes.string.close), close, Modifier.size(PhotoButton), style = IconButtonStyle.White)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(item.name.localized(), style = type.headingH3, color = colors.textPrimary, modifier = Modifier.semantics { heading() })
            Text(
                (item.details?.story ?: item.description).localized(),
                style = type.bodyM.copy(fontSize = 14.sp, lineHeight = 20.sp),
                color = colors.textSecondary,
            )
        }
        PriceCard(item, discountPercent)
        PillButton(
            label = stringResource(Res.string.product_cta_button),
            icon = KhazenaIcons.QrCodeLine,
            container = colors.actionPrimary,
            content = colors.actionOnPrimary,
            // The sheet slides away before Scan Me pushes in, so the store is what's left underneath on the way back.
            onClick = {
                hide {
                    onDismiss()
                    onScanMe()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            height = KhazenaSize.button,
            textStyle = type.buttonL,
            iconSize = 18.dp,
        )
        Text(
            stringResource(Res.string.product_cta_caption),
            style = type.bodyS.copy(fontSize = 12.sp),
            color = colors.textPlaceholder,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private val PhotoButton = 38.dp

@Composable
private fun MostOrdered(modifier: Modifier) {
    Row(
        modifier.clip(KhazenaRadius.pill).background(KhazenaTheme.colors.blockSun).padding(start = 8.dp, end = 10.dp, top = 5.dp, bottom = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(KhazenaIcons.Fire), null, Modifier.size(12.dp), tint = KhazenaTheme.colors.textPrimary)
        Text(
            stringResource(Res.string.product_most_ordered),
            style = KhazenaTheme.typography.monoTag.copy(fontSize = 11.sp, letterSpacing = 0.02.em),
            color = KhazenaTheme.colors.textPrimary,
            maxLines = 1,
        )
    }
}

@Composable
private fun PriceCard(item: MenuItem, discountPercent: Int) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    Row(
        Modifier.fillMaxWidth().clip(KhazenaRadius.tile).background(colors.surfaceBackground).padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(Res.string.product_member_price), style = type.labelXSMedium, color = colors.textSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    formatIqd(item.memberPriceIqd),
                    style = type.headingH2Tight.copy(letterSpacing = (-0.02).em),
                    color = colors.textPrimary,
                    modifier = Modifier.alignByBaseline(),
                )
                Text(
                    formatGrouped(item.priceIqd),
                    style = type.labelSMedium.copy(fontSize = 14.sp, textDecoration = TextDecoration.LineThrough),
                    color = colors.textPlaceholder,
                    modifier = Modifier.alignByBaseline(),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(KhazenaIcons.CheckLine), null, Modifier.size(12.dp), tint = colors.statusSuccess)
                Text(
                    stringResource(Res.string.product_you_save, formatIqd(item.priceIqd - item.memberPriceIqd)),
                    style = type.labelXSMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary,
                )
            }
        }
        Text(
            stringResource(Res.string.product_discount, discountPercent),
            style = type.buttonM,
            color = Color.White,
            modifier = Modifier.clip(KhazenaRadius.pill).background(colors.blockInk).padding(horizontal = 12.dp, vertical = 7.dp),
        )
    }
}
