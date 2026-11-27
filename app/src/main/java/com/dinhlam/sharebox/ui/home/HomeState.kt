package com.dinhlam.sharebox.ui.home

import com.dinhlam.sharebox.base.AsyncLoad
import com.dinhlam.sharebox.base.BaseStateViewModel
import com.dinhlam.sharebox.model.BoxDetail
import com.dinhlam.sharebox.model.ShareDetail

data class HomeState(
    val currentUserId: String,
    val asyncLoadShares: AsyncLoad<List<ShareDetail>> = AsyncLoad.UnInitialized,
    val isRefreshing: Boolean = true,
    val shares: List<ShareDetail> = emptyList(),
    val boxes: List<BoxDetail> = emptyList(),
    val totalBox: Int = 0,
    val galleryFilter: HomeGalleryFilter = HomeGalleryFilter.ALL,
    val searchQuery: String = "",
    val isSearching: Boolean = false,
    val matchingBoxes: List<BoxDetail> = emptyList(),
    val matchingShares: List<ShareDetail> = emptyList(),
    val chooseBoxFor: ChooseBoxFor? = null,
    val asyncLoadSave: AsyncLoad<ShareDetail> = AsyncLoad.UnInitialized,
) : BaseStateViewModel.BaseState {

    sealed interface ChooseBoxFor {
        data object Detail : ChooseBoxFor
        data class Web(val link: String) : ChooseBoxFor
    }
}
