package com.dinhlam.sharebox.ui.discover.unsplash

import com.dinhlam.sharebox.base.AsyncLoad
import com.dinhlam.sharebox.model.BoxDetail
import com.dinhlam.sharebox.base.BaseStateViewModel
import com.dinhlam.sharebox.model.UnsplashPhoto

data class UnsplashDiscoverState(
    val currentBox: BoxDetail? = null,
    val asyncLoadArchive: AsyncLoad<String> = AsyncLoad.UnInitialized,
    val query: String = "",
    val photos: List<UnsplashPhoto> = emptyList(),
    val page: Int = 0,
    val totalPages: Int = 1,
    val isLoadingMore: Boolean = false,
    val loadMoreError: String? = null,
    val searchRequestId: Long = 0,
    val downloadingPhotoId: String? = null,
    val asyncDownload: AsyncLoad<String> = AsyncLoad.UnInitialized,
    val asyncSearch: AsyncLoad<List<UnsplashPhoto>> =
        AsyncLoad.UnInitialized,
) : BaseStateViewModel.BaseState {
    val canLoadMore: Boolean
        get() = query.isNotBlank() && photos.isNotEmpty() &&
            asyncSearch is AsyncLoad.Success &&
            !isLoadingMore && page > 0 && page < totalPages

    fun shouldLoadMore(lastVisibleIndex: Int): Boolean =
        canLoadMore && loadMoreError == null && lastVisibleIndex >= 0 &&
            lastVisibleIndex >= photos.lastIndex - 4
}
