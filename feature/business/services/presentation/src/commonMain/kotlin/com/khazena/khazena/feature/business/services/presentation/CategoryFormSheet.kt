package com.khazena.khazena.feature.business.services.presentation

import com.khazena.khazena.core.designsystem.rememberHapticClick
import khazena.core.presentation.generated.resources.close
import khazena.core.presentation.generated.resources.Res as CoreRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.khazena.khazena.core.designsystem.KhazenaRadius
import com.khazena.khazena.core.designsystem.KhazenaTheme
import com.khazena.khazena.core.designsystem.component.KhazenaBottomSheet
import com.khazena.khazena.core.designsystem.component.KhazenaButton
import com.khazena.khazena.core.designsystem.component.KhazenaIcons
import com.khazena.khazena.core.designsystem.component.KhazenaSheetHeader
import com.khazena.khazena.core.designsystem.component.KhazenaTextField
import com.khazena.khazena.core.designsystem.pressScale
import com.khazena.khazena.core.designsystem.textClickable
import com.khazena.khazena.core.presentation.localized
import com.khazena.khazena.feature.business.services.domain.CategoryColour
import com.khazena.khazena.feature.business.services.domain.ServiceCategory
import khazena.feature.business.services.presentation.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** B03h "Add a category" when [existing] is null, otherwise B03i "Edit Grills." with colour, preview and delete. */
@Composable
internal fun CategoryFormSheet(
    existing: ServiceCategory?,
    serviceCount: Int,
    // Name is null when left as it was, so its translations survive.
    onSave: (name: String?, colour: CategoryColour) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = KhazenaTheme.colors
    val type = KhazenaTheme.typography
    val originalName = existing?.name?.localized().orEmpty()
    var name by rememberSaveable { mutableStateOf(originalName) }
    var colour by rememberSaveable { mutableStateOf(existing?.colour ?: CategoryColour.Sun) }
    KhazenaBottomSheet(onDismiss = onDismiss) {
        val sheet = this
        Column {
            if (existing == null) {
                KhazenaSheetHeader(
                    stringResource(Res.string.category_new_kicker),
                    stringResource(Res.string.category_new_title),
                    closeLabel = stringResource(CoreRes.string.close),
                    onClose = { sheet.hide(onDismiss) },
                    body = stringResource(Res.string.category_new_body),
                )
            } else {
                KhazenaSheetHeader(
                    stringResource(Res.string.category_edit_kicker),
                    stringResource(Res.string.category_edit_title, originalName),
                    closeLabel = stringResource(CoreRes.string.close),
                    onClose = { sheet.hide(onDismiss) },
                    body = pluralStringResource(Res.plurals.category_edit_body, serviceCount, serviceCount),
                )
            }
            Spacer(Modifier.height(18.dp))
            KhazenaTextField(
                label = stringResource(Res.string.category_name),
                value = name,
                onValueChange = { name = it.take(MAX_NAME) },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
            )
            if (existing == null) {
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(Res.string.category_suggestion_breakfast, Res.string.category_suggestion_sandwiches, Res.string.category_suggestion_salads).forEach {
                        val suggestion = stringResource(it)
                        SuggestionChip(suggestion) { name = suggestion }
                    }
                }
                Spacer(Modifier.height(88.dp))
                KhazenaButton(
                    stringResource(Res.string.category_add),
                    { sheet.hide { onSave(name.takeIf { it.trim() != originalName }, colour) } },
                    Modifier.fillMaxWidth(),
                    enabled = name.isNotBlank(),
                )
            } else {
                Spacer(Modifier.height(18.dp))
                Text(stringResource(Res.string.category_colour), style = type.labelSMedium.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CategoryColour.entries.forEach { option -> Swatch(option, option == colour) { colour = option } }
                }
                Spacer(Modifier.height(18.dp))
                // The preview row follows the name and colour as they change.
                Row(
                    Modifier.fillMaxWidth().clip(KhazenaRadius.card).background(colors.surfaceCard).padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CategoryTile(name.ifBlank { originalName }, colour)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(name.ifBlank { originalName }, style = type.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = TextUnit.Unspecified), color = colors.textPrimary, maxLines = 1)
                        Text(
                            stringResource(Res.string.category_preview, pluralStringResource(Res.plurals.services_count, serviceCount, serviceCount)).uppercase(),
                            style = type.monoKicker.copy(lineHeight = TextUnit.Unspecified),
                            color = colors.textSecondary,
                        )
                    }
                }
                Spacer(Modifier.height(22.dp))
                KhazenaButton(
                    stringResource(Res.string.category_save),
                    { sheet.hide { onSave(name.takeIf { it.trim() != originalName }, colour) } },
                    Modifier.fillMaxWidth(),
                    enabled = name.isNotBlank(),
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    Modifier.align(Alignment.CenterHorizontally).textClickable { sheet.hide(onDelete) },
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(painterResource(KhazenaIcons.Trash), null, Modifier.size(18.dp), tint = colors.statusDanger)
                    Text(stringResource(Res.string.category_delete), style = type.labelPrice.copy(fontWeight = FontWeight.SemiBold, lineHeight = TextUnit.Unspecified), color = colors.statusDanger)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    if (serviceCount > 0) pluralStringResource(Res.plurals.category_delete_note, serviceCount, serviceCount) else stringResource(Res.string.category_delete_note_empty),
                    style = type.bodyS.copy(lineHeight = TextUnit.Unspecified),
                    color = colors.textSecondary,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }
        }
    }
}

@Composable
private fun SuggestionChip(label: String, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Text(
        label,
        style = KhazenaTheme.typography.labelSMedium.copy(fontWeight = FontWeight.SemiBold, lineHeight = TextUnit.Unspecified),
        color = KhazenaTheme.colors.textPrimary,
        modifier = Modifier
            .pressScale(interaction)
            .clip(KhazenaRadius.pill)
            .background(KhazenaTheme.colors.surfaceCard)
            .clickable(interaction, null, role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
    )
}

@Composable
private fun Swatch(colour: CategoryColour, selected: Boolean, onClick: () -> Unit) {
    val check by animateFloatAsState(if (selected) 1f else 0f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium), label = "swatch")
    val label = stringResource(
        when (colour) {
            CategoryColour.Sun -> Res.string.category_colour_sun
            CategoryColour.Ember -> Res.string.category_colour_ember
            CategoryColour.Violet -> Res.string.category_colour_violet
            CategoryColour.Ink -> Res.string.category_colour_ink
        },
    )
    Box(
        Modifier
            .size(48.dp)
            .graphicsLayer {
                scaleX = 1f + 0.06f * check
                scaleY = scaleX
            }
            .clip(RoundedCornerShape(14.dp))
            .background(colour.fill())
            .selectable(selected, role = Role.RadioButton, onClick = rememberHapticClick(haptic = !selected, onClick = onClick))
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(KhazenaIcons.CheckLine),
            null,
            Modifier.size(22.dp).graphicsLayer {
                alpha = check
                scaleX = 0.5f + 0.5f * check
                scaleY = scaleX
            },
            tint = colour.onFill(),
        )
    }
}

private const val MAX_NAME = 24
