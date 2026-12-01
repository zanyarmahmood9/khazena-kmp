package com.khazena.khazena.feature.membership.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.KhazenaBottomSheet
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.textClickable
import com.khazena.khazena.core.presentation.formatDiscount
import com.khazena.khazena.core.presentation.formatGrouped
import khazena.core.presentation.generated.resources.close
import khazena.feature.membership.presentation.generated.resources.Res
import khazena.feature.membership.presentation.generated.resources.plans_or
import khazena.feature.membership.presentation.generated.resources.premium_body
import khazena.feature.membership.presentation.generated.resources.premium_from
import khazena.feature.membership.presentation.generated.resources.premium_kicker
import khazena.feature.membership.presentation.generated.resources.premium_not_now
import khazena.feature.membership.presentation.generated.resources.premium_see_plans
import khazena.feature.membership.presentation.generated.resources.premium_tag
import khazena.feature.membership.presentation.generated.resources.premium_title
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import khazena.core.presentation.generated.resources.Res as CoreRes

// shortcut: the cheapest plan is fixed here to match the demo plans; read it from the repository with the backend.
private const val FROM_PRICE_IQD = 45_000L
private const val FROM_MONTHS = 6

/** Shown instead of Scan Me when the member has no Premium (Figma 07 · Premium required). */
@Composable
fun PremiumRequiredSheet(onSeePlans: () -> Unit, onInviteCode: () -> Unit, onDismiss: () -> Unit) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    KhazenaBottomSheet(onDismiss = onDismiss) {
        val sheet = this
        Box(Modifier.fillMaxWidth().height(130.dp).clip(KhazenaRadius.block).background(colors.blockSun)) {
            Text(
                stringResource(Res.string.premium_tag).uppercase(),
                style = type.monoTagS,
                color = colors.textOnDark,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = 18.dp, y = (-18).dp)
                    .rotate(-6f)
                    .clip(KhazenaRadius.pill)
                    .background(colors.blockInk)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
            Box(Modifier.align(Alignment.BottomStart).offset(30.dp, (-26).dp).rotate(-25f).size(22.dp, 7.dp).background(colors.blockEmber, KhazenaRadius.pill))
            Box(Modifier.align(Alignment.TopStart).offset(80.dp, 14.dp).size(12.dp, 7.dp).background(colors.surfaceCard, KhazenaRadius.pill))
            Box(Modifier.align(Alignment.BottomEnd).offset((-24).dp, (-14).dp).rotate(30f).size(14.dp, 7.dp).background(colors.blockInk, KhazenaRadius.pill))
            Box(
                Modifier.align(Alignment.Center).rotate(4f).size(84.dp, 100.dp).clip(RoundedCornerShape(14.dp)).background(colors.surfaceCard),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(KhazenaIcons.QrCode), null, Modifier.size(56.dp), tint = colors.borderStrong)
                Box(Modifier.size(38.dp).background(colors.blockEmber, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(painterResource(KhazenaIcons.Lock), null, Modifier.size(18.dp), tint = colors.textOnDark)
                }
            }
            Text(
                formatDiscount(30),
                style = type.monoTagS,
                color = colors.textOnViolet,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = (-16).dp, y = 14.dp)
                    .rotate(-6f)
                    .clip(KhazenaRadius.pill)
                    .background(colors.blockViolet)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            )
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceCard)
                    .clickable(role = Role.Button) { sheet.hide(onDismiss) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(KhazenaIcons.X), stringResource(CoreRes.string.close), Modifier.size(16.dp), tint = colors.textPrimary)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(Res.string.premium_kicker).uppercase(), style = type.monoKicker, color = colors.textSecondary)
            Text(stringResource(Res.string.premium_title), style = type.headingH2Tight, color = colors.textPrimary, modifier = Modifier.semantics { heading() })
            Text(stringResource(Res.string.premium_body), style = type.bodyM, color = colors.textSecondary)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            KhazenaButton(stringResource(Res.string.premium_see_plans), { sheet.hide(onSeePlans) }, Modifier.fillMaxWidth())
            Text(
                stringResource(Res.string.premium_from, formatGrouped(FROM_PRICE_IQD) + " IQD", FROM_MONTHS).uppercase(),
                style = type.monoKicker,
                color = colors.textSecondary,
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            HorizontalDivider(Modifier.weight(1f), thickness = 1.dp, color = colors.borderDefault)
            Text(stringResource(Res.string.plans_or).uppercase(), style = type.monoKicker, color = colors.textSecondary)
            HorizontalDivider(Modifier.weight(1f), thickness = 1.dp, color = colors.borderDefault)
        }
        InviteCodeCard { sheet.hide(onInviteCode) }
        Text(
            stringResource(Res.string.premium_not_now),
            style = type.labelMSemiBold.copy(fontWeight = FontWeight.SemiBold, textDecoration = TextDecoration.Underline),
            color = colors.textPrimary,
            modifier = Modifier.align(Alignment.CenterHorizontally).textClickable { sheet.hide(onDismiss) }.padding(8.dp),
        )
    }
}
