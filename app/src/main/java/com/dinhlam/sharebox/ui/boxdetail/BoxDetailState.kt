package com.dinhlam.sharebox.ui.boxdetail

import com.dinhlam.sharebox.base.AsyncLoad
import com.dinhlam.sharebox.base.State
import com.dinhlam.sharebox.model.BoxDetail
import com.dinhlam.sharebox.model.ShareDetail

data class BoxDetailState(
    val boxDetail: BoxDetail? = null,
    val asyncLoadBoxDetail: AsyncLoad<BoxDetail> = AsyncLoad.UnInitialized,
    val requirePasscode: Boolean = true,
    val isRefreshing: Boolean = true,
    val shares: List<ShareDetail> = emptyList(),
    val nextOffset: Int? = null,
    val isLoadingMore: Boolean = false,
    val loadFailed: Boolean = false,
    val asyncLoadDeleteBox: AsyncLoad<Boolean> = AsyncLoad.UnInitialized,
    val searchQuery: String = "",
    val isOwner: Boolean = false,
) : State
