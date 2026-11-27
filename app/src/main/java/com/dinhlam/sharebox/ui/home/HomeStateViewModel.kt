package com.dinhlam.sharebox.ui.home

import com.dinhlam.sharebox.base.AsyncLoad
import com.dinhlam.sharebox.base.BaseStateViewModel
import com.dinhlam.sharebox.data.repository.BoxRepository
import com.dinhlam.sharebox.data.repository.ShareRepository
import com.dinhlam.sharebox.helper.AppSettingHelper
import com.dinhlam.sharebox.helper.UserHelper
import com.dinhlam.sharebox.model.BoxDetail
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HomeStateViewModel @Inject constructor(
    private val shareRepository: ShareRepository,
    private val userHelper: UserHelper,
    private val boxRepository: BoxRepository,
    private val appSettingHelper: AppSettingHelper,
) : BaseStateViewModel<HomeState>(HomeState(userHelper.getCurrentUserId())) {

    companion object {
        private const val BOX_LIST_INIT_LOAD_SIZE_DEFAULT = 4
    }

    sealed interface Intent : BaseIntent {
        data object Refresh : Intent
        data class Like(val shareId: String) : Intent
        data class SetChooseBoxFor(val chooseBoxFor: HomeState.ChooseBoxFor?) : Intent
        data class RefreshBoxDetail(val boxDetail: BoxDetail) : Intent
    }

    override suspend fun processIntent(intent: BaseIntent) {
        when (intent) {
            is Intent.Refresh -> refreshInternal()
            is Intent.Like -> likeInternal(intent.shareId)
            is Intent.SetChooseBoxFor -> setChooseBoxForInternal(intent.chooseBoxFor)
            is Intent.RefreshBoxDetail -> refreshBoxDetailInternal(intent.boxDetail)
        }
    }

    private var searchJob: kotlinx.coroutines.Job? = null

    fun searchLibrary(query: String?) {
        val text = query.orEmpty().trim()
        searchJob?.cancel()
        setState { copy(searchQuery = text, isSearching = text.isNotEmpty(), matchingBoxes = emptyList(), matchingShares = emptyList()) }
        if (text.isEmpty()) return
        searchJob = suspend {
            val userId = userHelper.getCurrentUserId()
            boxRepository.search(text, userId).filter { it.createdBy == userId } to shareRepository.searchLibrary(text)
        }.execute { result ->
            if (searchQuery != text) this else copy(isSearching = !result.completed,
                matchingBoxes = result.data?.first.orEmpty(), matchingShares = result.data?.second.orEmpty())
        }
    }

    fun setGalleryFilter(filter: HomeGalleryFilter) = setState { copy(galleryFilter = filter) }

    fun refresh() {
        sendIntent(Intent.Refresh)
    }

    private fun refreshInternal() {
        getTotalBox()
        getListBoxes()
        getRecentlyShares()
        if (currentState.searchQuery.isNotBlank()) searchLibrary(currentState.searchQuery)
    }

    private fun getTotalBox() = suspend {
        boxRepository.count()
    }.execute { asyncLoad ->
        copy(totalBox = asyncLoad.data ?: 0)
    }

    private fun getListBoxes() = suspend {
        boxRepository.find(BOX_LIST_INIT_LOAD_SIZE_DEFAULT, 0)
    }.execute { asyncLoad ->
        copy(boxes = if (asyncLoad.completed) asyncLoad.data.orEmpty() else boxes)
    }

    private fun getRecentlyShares() {
        suspend {
            shareRepository.findRecentlyShares(
                userHelper.getCurrentUserId(),
                appSettingHelper.getNumOfRecently(),
                0
            )
        }.execute { asyncLoad ->
            val list = asyncLoad.data.orEmpty()
            copy(
                shares = if (asyncLoad.completed) list else shares,
                isRefreshing = asyncLoad is AsyncLoad.Loading
            )
        }
    }

    fun like(shareId: String) {
        sendIntent(Intent.Like(shareId))
    }

    private fun likeInternal(shareId: String) = setState {
        copy(shares = shares.map { share ->
            if (share.shareId == shareId) {
                share.copy(likeNumber = share.likeNumber + 1, liked = true)
            } else {
                share
            }
        })
    }

    fun setChooseBoxFor(chooseBoxFor: HomeState.ChooseBoxFor?) {
        sendIntent(Intent.SetChooseBoxFor(chooseBoxFor))
    }

    private fun setChooseBoxForInternal(chooseBoxFor: HomeState.ChooseBoxFor?) = setState {
        copy(chooseBoxFor = chooseBoxFor)
    }

    fun refreshBoxDetail(boxDetail: BoxDetail) {
        sendIntent(Intent.RefreshBoxDetail(boxDetail))
    }

    private fun refreshBoxDetailInternal(boxDetail: BoxDetail) = setState {
        copy(boxes = boxes.map { box ->
            if (box.boxId == boxDetail.boxId) boxDetail else box
        })
    }
}
