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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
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
                        if (state.isEditing) R.string.title_edit_box else R.string.title_create_box
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    style = TextStyles.TextTitleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                BoxFormIconButton("f00c", stringResource(R.string.save), {
                    showNameError = name.trim().isEmpty()
                    if (!showNameError) onSave(name.trim(), desc.trim())
                }, canSave)
            }
            HorizontalDivider()
            if (state.loadFailed) {
                Text(stringResource(R.string.box_items_load_failed), Modifier.padding(16.dp))
            }
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            stringResource(R.string.basic_info),
                            style = TextStyles.TextTitleMedium
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = name,
                            onValueChange = { nameDraft = it; showNameError = false },
                            modifier = Modifier.fillMaxWidth(),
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
                            label = { Text(stringResource(R.string.desc)) },
                            placeholder = { Text(stringResource(R.string.desc_box_hint)) },
                            minLines = 5,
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
                        Text(
                            stringResource(R.string.passcode_desc),
                            style = TextStyles.TextBody,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .toggleable(
                                    value = state.isUsePasscode,
                                    enabled = !isSaving,
                                    role = Role.Checkbox,
                                    onValueChange = onUsePasscodeChanged,
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = state.isUsePasscode,
                                onCheckedChange = null,
                                enabled = !isSaving
                            )
                            Text(stringResource(R.string.use_passcode), style = TextStyles.TextBody)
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
private fun BoxFormIcon(code: String) {
    Text(
        code.toInt(16).toChar().toString(),
        modifier = Modifier.clearAndSetSemantics {},
        style = TextStyles.TextFontAwesomeSolid,
        fontSize = 20.sp,
    )
}
