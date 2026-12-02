package com.khazena.khazena.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import org.jetbrains.compose.resources.painterResource

/** The 56dp bell on both Home headers, with the unread count badge. */
@Composable
fun KhazenaNotificationsButton(unread: Int, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    Box(
        modifier
            .size(56.dp)
            .clearAndSetSemantics {
                contentDescription = label
                role = Role.Button
                onClick { onClick(); true }
            },
    ) {
        Box(
            Modifier.matchParentSize().clip(CircleShape).background(colors.surfaceCard).clickable(role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(KhazenaIcons.Bell), null, Modifier.size(28.6.dp), tint = colors.textPrimary)
        }
        if (unread > 0) {
            Box(
                Modifier
                    .offset(x = 38.dp, y = (-4).dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(colors.actionPrimary)
                    .border(2.5.dp, colors.surfaceBackground, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    unread.coerceAtMost(9).toString(),
                    style = KhazenaTheme.typography.monoTagS.copy(fontSize = 12.sp, letterSpacing = 0.sp, lineHeight = TextUnit.Unspecified),
                    color = colors.textPrimary,
                )
            }
        }
    }
}

/** The tappable search field under both Home greetings; it opens the search screen. */
@Composable
fun KhazenaSearchField(hint: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(shape)
            .background(colors.surfaceCard)
            .border(1.dp, colors.borderDefault, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 17.dp, end = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(KhazenaIcons.MagnifyingGlass), null, Modifier.size(20.dp), tint = colors.textPrimary)
        Text(
            hint,
            style = KhazenaTheme.typography.bodyM.copy(lineHeight = 19.sp),
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** The city kicker with its ember caret under both Home headers; [label] is the spoken "change city" action. */
@Composable
fun KhazenaCityToken(city: String, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = KhazenaTheme.colors
    Row(
        modifier
            .clip(KhazenaRadius.pill)
            .background(colors.surfaceBackground)
            .clickable(role = Role.Button, onClick = onClick)
            .clearAndSetSemantics { contentDescription = label }
            .padding(end = 3.dp, top = 3.dp, bottom = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(city.uppercase(), style = KhazenaTheme.typography.monoKicker.copy(lineHeight = TextUnit.Unspecified), color = colors.textPrimary, maxLines = 1)
        Box(Modifier.size(15.dp).background(colors.actionPrimary, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
            Image(painterResource(KhazenaIcons.CaretDownSmall), null, Modifier.size(9.dp))
        }
    }
}
