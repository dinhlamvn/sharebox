package com.dinhlam.sharebox.ui.trash

import com.dinhlam.sharebox.base.AsyncLoad
import com.dinhlam.sharebox.base.BaseStateViewModel
import com.dinhlam.sharebox.model.ShareDetail

data class TrashState(
    val isRefreshing: Boolean = true,
    val shares: List<ShareDetail> = emptyList(),
    val currentPage: Int = 1,
    val canLoadMore: Boolean = false,
    val asyncLoadLoadMoreShares: AsyncLoad<List<ShareDetail>> = AsyncLoad.UnInitialized,
    val currentShare: ShareDetail? = null
) : BaseStateViewModel.BaseState
