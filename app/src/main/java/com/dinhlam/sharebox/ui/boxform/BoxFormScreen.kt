package com.dinhlam.sharebox.ui.boxform

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Switch
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dinhlam.sharebox.R
import com.dinhlam.sharebox.base.AsyncLoad
import com.dinhlam.sharebox.components.TextStyles

@Composable
fun BoxFormScreen(
    viewModel: BoxFormStateViewModel,
    onBack: () -> Unit,
    onSave: (String, String) -> Unit,
    onUsePasscodeChanged: (Boolean) -> Unit,
    onTogglePasscodeVisibility: () -> Unit,
    onSelectPasscode: () -> Unit,
    onManageMembers: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var nameDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var descDraft by rememberSaveable { mutableStateOf<String?>(null) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val passcode = state.boxPasscode.orEmpty()
    var showNameError by rememberSaveable { mutableStateOf(false) }
    val name = nameDraft ?: state.currentBoxDetail?.boxName.orEmpty()
    val desc = descDraft ?: state.currentBoxDetail?.boxDesc.orEmpty()
    val isSaving = state.asyncLoadSave is AsyncLoad.Loading
    val canSave = !isSaving && !state.isLoading && !state.loadFailed
    val nameFocus = remember { FocusRequester() }
    val save = {
        showNameError = name.isBlank()
        if (showNameError) nameFocus.requestFocus() else onSave(name.trim(), desc.trim())
    }

    Box(modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BoxFormIconButton("f060", stringResource(R.string.library_back), onBack, !isSaving)
                Text(
                    text = stringResource(
                        if (state.isEditing) R.string.title_edit_box else R.string.box_create_action
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    style = TextStyles.TextTitleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (state.isEditing) {
                    BoxFormIconButton("f00c", stringResource(R.string.save), save, canSave)
                }
            }
            HorizontalDivider()
            if (state.loadFailed) {
                Text(stringResource(R.string.box_items_load_failed), Modifier.padding(16.dp))
            }
            Column(
                Modifier
                    .weight(1f)
                    .align(Alignment.CenterHorizontally)
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (!state.isEditing) {
                    BoxGalleryPreview(name, desc, state.isUsePasscode)
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        if (state.isEditing) {
                            Text(stringResource(R.string.basic_info), style = TextStyles.TextTitleMedium)
                            Spacer(Modifier.height(8.dp))
                        }
                        OutlinedTextField(
                            value = name,
                            onValueChange = { nameDraft = it; showNameError = false },
                            modifier = Modifier.fillMaxWidth().focusRequester(nameFocus),
                            enabled = !isSaving,
                            singleLine = true,
                            textStyle = TextStyles.TextBody,
                            label = { Text(stringResource(R.string.bookmark_collection_hint_name)) },
                            isError = showNameError,
                            supportingText = if (showNameError) {
                                {
                                    Text(
                                        stringResource(R.string.error_require_name),
                                        style = TextStyles.TextCaption
                                    )
                                }
                            } else null,
                        )
                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = desc,
                            onValueChange = { descDraft = it },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isSaving,
                            textStyle = TextStyles.TextBody,
                            label = {
                                Text(stringResource(if (state.isEditing) R.string.desc else R.string.box_create_optional_description))
                            },
                            placeholder = { Text(stringResource(R.string.desc_box_hint)) },
                            minLines = if (state.isEditing) 5 else 2,
                        )
                    }
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .toggleable(
                                    value = state.isUsePasscode,
                                    enabled = !isSaving,
                                    role = if (state.isEditing) Role.Checkbox else Role.Switch,
                                    onValueChange = onUsePasscodeChanged,
                                ),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (!state.isEditing) BoxFormIcon("f023")
                            Column(Modifier.weight(1f)) {
                                Text(stringResource(R.string.use_passcode), style = TextStyles.TextBodyMedium)
                                Text(
                                    stringResource(R.string.passcode_desc),
                                    style = TextStyles.TextCaption,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (state.isEditing) {
                                Checkbox(state.isUsePasscode, onCheckedChange = null, enabled = !isSaving)
                            } else {
                                Switch(state.isUsePasscode, onCheckedChange = null, enabled = !isSaving)
                            }
                        }
                        if (state.currentBoxDetail?.isHasPasscode == true) {
                            Text(
                                stringResource(R.string.update_passcode_desc),
                                style = TextStyles.TextCaption
                            )
                        }
                        if (state.isUsePasscode) {
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    Modifier
                                        .weight(1f)
                                        .clickable(
                                            enabled = !isSaving,
                                            role = Role.Button,
                                            onClick = onSelectPasscode
                                        )
                                        .padding(vertical = 16.dp),
                                ) {
                                    Text(
                                        stringResource(R.string.bookmark_collection_hint_passcode),
                                        style = TextStyles.TextCaption,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        when {
                                            passcode.isEmpty() && state.currentBoxDetail?.isHasPasscode == true ->
                                                stringResource(R.string.box_keep_passcode)
                                            passcode.isEmpty() -> stringResource(R.string.box_create_pick_passcode)
                                            state.isPasscodeVisible -> passcode
                                            else -> "•".repeat(passcode.length)
                                        },
                                        style = TextStyles.TextBody,
                                    )
                                }
                                BoxFormIconButton(
                                    if (state.isPasscodeVisible) "f06e" else "f070",
                                    stringResource(
                                        if (state.isPasscodeVisible) R.string.box_form_hide_passcode
                                        else R.string.box_form_show_passcode
                                    ),
                                    onTogglePasscodeVisibility,
                                    !isSaving,
                                )
                            }
                        }
                    }
                }
                if (state.currentBoxDetail != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable(
                                    enabled = !isSaving,
                                    role = Role.Button,
                                    onClick = onManageMembers,
                                )
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            BoxFormIcon("f500")
                            Spacer(Modifier.width(8.dp))
                            Text(
                                stringResource(R.string.members),
                                style = TextStyles.TextBodyMedium
                            )
                        }
                    }
                }
            }
            if (!state.isEditing) {
                HorizontalDivider()
                Button(
                    onClick = save,
                    enabled = canSave,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(stringResource(R.string.box_create_action))
                }
            }
        }
        if (isSaving || state.isLoading) {
            Box(
                Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
private fun BoxGalleryPreview(name: String, description: String, locked: Boolean) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(R.string.box_create_gallery_preview),
            style = MaterialTheme.typography.labelLarge,
            color = colors.onSurfaceVariant,
        )
        OutlinedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(Brush.verticalGradient(listOf(colors.tertiaryContainer, colors.primaryContainer))),
                contentAlignment = Alignment.Center,
            ) {
                BoxFormIcon(
                    if (locked) "f023" else "f07b",
                    size = 32,
                    color = colors.onPrimaryContainer,
                )
            }
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp)) {
                Text(
                    name.trim().ifEmpty { stringResource(R.string.box_create_untitled) },
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    if (locked) stringResource(R.string.gallery_locked) else
                        description.trim().ifEmpty { stringResource(R.string.box_empty) },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun BoxFormIconButton(
    code: String,
    description: String,
    onClick: () -> Unit,
    enabled: Boolean
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .size(48.dp)
            .semantics { contentDescription = description },
    ) {
        BoxFormIcon(code)
    }
}

@Composable
private fun BoxFormIcon(
    code: String,
    size: Int = 20,
    color: androidx.compose.ui.graphics.Color = androidx.compose.material3.LocalContentColor.current,
) {
    Text(
        code.toInt(16).toChar().toString(),
        modifier = Modifier.clearAndSetSemantics {},
        style = TextStyles.TextFontAwesomeSolid,
        fontSize = size.sp,
        color = color,
    )
}
