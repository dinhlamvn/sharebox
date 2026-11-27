package com.dinhlam.sharebox.ui.boxlist

import com.dinhlam.sharebox.base.AsyncLoad
import com.dinhlam.sharebox.base.State
import com.dinhlam.sharebox.model.BoxDetail

data class BoxListState(
    val asyncLoadBoxes: AsyncLoad<List<BoxDetail>> = AsyncLoad.UnInitialized,
    val boxes: List<BoxDetail> = emptyList(),
    val searchBoxes: List<BoxDetail> = emptyList(),
    val totalBox: Int = 0,
    val currentPage: Int = 0,
    val isLoadingMore: Boolean = false,
    val isSearching: Boolean = false
) : State
