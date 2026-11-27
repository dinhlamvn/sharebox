package com.dinhlam.sharebox.ui.boxdetail

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dinhlam.sharebox.R
import com.dinhlam.sharebox.base.AsyncLoad
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.dinhlam.sharebox.components.TextStyles
import com.dinhlam.sharebox.extensions.ListItem
import com.dinhlam.sharebox.model.ShareDetail

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BoxDetailScreen(
    viewModel: BoxDetailStateViewModel,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onTransfer: () -> Unit,
    onRefresh: () -> Unit,
    onOpenShare: (ShareDetail) -> Unit,
    onShowMore: (ShareDetail) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val boxDetail = state.boxDetail
    var searchInput by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(state.searchQuery))
    }
    val searchQuery = searchInput.text
    val canAccessBox = boxDetail != null && !state.requirePasscode
    LaunchedEffect(canAccessBox) {
        if (canAccessBox) viewModel.setSearchQuery(searchQuery)
    }

    Box(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BoxIconButton("f060", stringResource(R.string.library_back), onBack)
                Text(
                    boxDetail?.boxName.orEmpty(),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                BoxIconButton(
                    "f362", stringResource(R.string.transfer_title), onTransfer,
                    enabled = canAccessBox
                )
                if (state.isOwner && canAccessBox) {
                    BoxIconButton("f044", stringResource(R.string.title_edit_box), onEdit)
                    BoxIconButton("f2ed", stringResource(R.string.delete), onDelete)
                }
            }
            if (canAccessBox) {
                BasicTextField(
                    value = searchInput,
                    onValueChange = { input ->
                        searchInput = input
                        viewModel.setSearchQuery(input.text)
                    },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 16.sp
                    ),
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .padding(top = 8.dp)
                        .fillMaxWidth()
                        .height(52.dp)
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant,
                            RoundedCornerShape(12.dp)
                        ),
                    decorationBox = { input ->
                        Row(
                            Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "\uf002", fontFamily = FontFamily(Font(R.font.font_awesome_6_solid)),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.width(12.dp))
                            Box(Modifier.weight(1f)) {
                                if (searchQuery.isEmpty()) Text(
                                    stringResource(R.string.search_hint),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                input()
                            }
                            if (searchQuery.isNotEmpty()) {
                                BoxIconButton(
                                    "f00d",
                                    stringResource(R.string.box_detail_clear_search),
                                    {
                                        searchInput = TextFieldValue()
                                        viewModel.setSearchQuery("")
                                    }
                                )
                            }
                        }
                    },
                )
                Spacer(Modifier.height(16.dp))
                HorizontalDivider()
                PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier.weight(1f),
                ) {
                    LazyColumn(Modifier.fillMaxSize()) {
                        items(state.shares, key = ShareDetail::id) { share ->
                            share.ListItem(onShowMore = onShowMore, onOpenShare = onOpenShare)
                            HorizontalDivider()
                        }
                        if (state.loadFailed || (!state.isRefreshing && state.shares.isEmpty() && state.nextOffset == null)) {
                            item {
                                Text(
                                    stringResource(
                                        when {
                                            state.loadFailed -> R.string.box_items_load_failed
                                            searchQuery.isBlank() -> R.string.box_empty
                                            else -> R.string.no_result
                                        }
                                    ),
                                    modifier = Modifier.padding(24.dp),
                                )
                            }
                        }
                        if (state.loadFailed && state.nextOffset == null) {
                            item {
                                TextButton(onClick = onRefresh, modifier = Modifier.padding(horizontal = 16.dp)) {
                                    Text(stringResource(R.string.box_retry_load))
                                }
                            }
                        }
                        if (state.nextOffset != null && !state.isRefreshing) {
                            item {
                                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    TextButton(
                                        onClick = viewModel::loadMore,
                                        enabled = !state.isLoadingMore,
                                    ) {
                                        Text(stringResource(
                                            if (state.isLoadingMore) R.string.loading
                                            else R.string.box_load_more
                                        ))
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (state.asyncLoadBoxDetail is AsyncLoad.Failed) {
                Text(stringResource(R.string.box_items_load_failed), Modifier.padding(24.dp))
            }
        }
        if (state.asyncLoadDeleteBox is AsyncLoad.Loading || state.asyncLoadBoxDetail is AsyncLoad.Loading) {
            Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
private fun BoxIconButton(
    code: String,
    description: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(48.dp)) {
        Text(
            Integer.parseInt(code, 16).toChar().toString(),
            modifier = Modifier.semantics { contentDescription = description },
            style = TextStyles.TextFontAwesomeRegular
        )
    }
}
