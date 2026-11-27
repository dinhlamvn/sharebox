package com.dinhlam.sharebox.ui.boxdetail

import androidx.lifecycle.SavedStateHandle
import com.dinhlam.sharebox.base.BaseStateViewModel
import com.dinhlam.sharebox.base.StateManager
import com.dinhlam.sharebox.common.AppConsts
import com.dinhlam.sharebox.common.AppExtras
import com.dinhlam.sharebox.data.repository.BoxRepository
import com.dinhlam.sharebox.data.repository.ShareRepository
import com.dinhlam.sharebox.extensions.getNonNull
import com.dinhlam.sharebox.extensions.nowUTCTimeInMillis
import com.dinhlam.sharebox.ui.boxdetail.BoxDetailUpdateStateHandler.BoxDetailUpdateStateEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import com.dinhlam.sharebox.helper.UserHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import javax.inject.Inject

@HiltViewModel
class BoxDetailStateViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val boxRepository: BoxRepository,
    private val shareRepository: ShareRepository,
    private val userHelper: UserHelper,
    val stateManager: StateManager<BoxDetailState>
) : BaseStateViewModel<BoxDetailState>(stateManager) {

    private val boxId = savedStateHandle.getNonNull<String>(AppExtras.EXTRA_BOX_ID)
    private var shareLoad: Job? = null
    private var query = ""
    private var unlocked = false

    val uiState = stateManager.state

    init {
        reloadBoxDetail(boxId)
        updateLastSeen(boxId)
    }

    private fun updateLastSeen(boxId: String) = doInBackground {
        val box = boxRepository.findOneRaw(boxId) ?: return@doInBackground
        boxRepository.update(box.copy(lastSeen = nowUTCTimeInMillis()))
    }

    fun unlock() {
        if (unlocked) return
        unlocked = true
        setState(BoxDetailUpdateStateEvent.Unlock)
        refresh()
    }

    fun loadMore() {
        if (!unlocked || shareLoad?.isActive == true) return
        val offset = currentState.nextOffset ?: return
        requestShares(offset, append = true)
    }

    fun refresh() {
        if (unlocked) requestShares(0)
    }

    fun setSearchQuery(value: String) {
        if (!unlocked || query == value) return
        query = value
        setState(BoxDetailUpdateStateEvent.UpdateSearchQuery(value))
        requestShares(0, debounce = true)
    }

    private fun requestShares(offset: Int, append: Boolean = false, debounce: Boolean = false) {
        shareLoad?.cancel()
        val search = query.trim()
        val pageSize = AppConsts.LOADING_LIMIT_ITEM_PER_PAGE
        shareLoad = suspend {
            if (debounce) delay(250)
            shareRepository.findWhereInBox(boxId, pageSize, offset, search)
        }.executeEvent { result ->
            setState(BoxDetailUpdateStateEvent.UpdateShares(result, append))
        }
    }

    fun reloadBoxDetail(id: String) {
        suspend {
            requireNotNull(boxRepository.findOne(id))
        }.executeEvent { asyncLoad ->
            setState(BoxDetailUpdateStateEvent.UpdateBoxDetail(asyncLoad, userHelper.getCurrentUserId()))
        }
    }

    fun deleteBox() = getState { state ->
        val boxId = state.boxDetail?.boxId ?: return@getState
        suspend {
            boxRepository.deleteBoxAndMoveSharesToTrash(boxId)
        }.executeEvent { asyncLoad ->
            setState(BoxDetailUpdateStateEvent.UpdateDeleteBox(asyncLoad))
        }
    }
}
