package com.dinhlam.sharebox.ui.boxdetail

import com.dinhlam.sharebox.base.AsyncLoad
import com.dinhlam.sharebox.base.UpdateStateEvent
import com.dinhlam.sharebox.base.UpdateStateHandler
import com.dinhlam.sharebox.base.handlerOf
import com.dinhlam.sharebox.data.repository.ShareRepository.BoxItemsPage
import com.dinhlam.sharebox.model.BoxDetail
import com.dinhlam.sharebox.model.ShareDetail
import kotlin.reflect.KClass

class BoxDetailUpdateStateHandler :
    UpdateStateHandler<BoxDetailState>() {
    override val eventHandlers: Map<KClass<out UpdateStateEvent>, (BoxDetailState, UpdateStateEvent) -> BoxDetailState> =
        mapOf(
            handlerOf<BoxDetailState, BoxDetailUpdateStateEvent.UpdateBoxDetail> { state, event ->
                val box = event.result.data ?: state.boxDetail
                state.copy(
                    asyncLoadBoxDetail = event.result,
                    boxDetail = box,
                    isOwner = box?.createdBy == event.userId,
                )
            },
            handlerOf<BoxDetailState, BoxDetailUpdateStateEvent.Unlock> { state, _ ->
                state.copy(requirePasscode = false)
            },
            handlerOf<BoxDetailState, BoxDetailUpdateStateEvent.UpdateShares> { state, event ->
                val page = event.result.data
                val shares = if (page == null) {
                    state.shares
                } else if (event.append) {
                    (state.shares + page.items).distinctBy(ShareDetail::id)
                } else {
                    page.items
                }
                state.copy(
                    shares = shares,
                    isRefreshing = !event.append && event.result is AsyncLoad.Loading,
                    isLoadingMore = event.append && event.result is AsyncLoad.Loading,
                    loadFailed = event.result is AsyncLoad.Failed,
                    nextOffset = when {
                        page != null -> page.nextOffset
                        event.append -> state.nextOffset
                        else -> null
                    },
                )
            },
            handlerOf<BoxDetailState, BoxDetailUpdateStateEvent.UpdateDeleteBox> { state, event ->
                state.copy(asyncLoadDeleteBox = event.result)
            },
            handlerOf<BoxDetailState, BoxDetailUpdateStateEvent.UpdateSearchQuery> { state, event ->
                state.copy(searchQuery = event.query, shares = emptyList(), nextOffset = null)
            }
        )

    sealed interface BoxDetailUpdateStateEvent : UpdateStateEvent {
        data class UpdateBoxDetail(val result: AsyncLoad<BoxDetail>, val userId: String) :
            BoxDetailUpdateStateEvent

        data object Unlock : BoxDetailUpdateStateEvent

        data class UpdateShares(
            val result: AsyncLoad<BoxItemsPage>,
            val append: Boolean,
        ) : BoxDetailUpdateStateEvent

        data class UpdateDeleteBox(val result: AsyncLoad<Boolean>) : BoxDetailUpdateStateEvent
        data class UpdateSearchQuery(val query: String) : BoxDetailUpdateStateEvent
    }
}
