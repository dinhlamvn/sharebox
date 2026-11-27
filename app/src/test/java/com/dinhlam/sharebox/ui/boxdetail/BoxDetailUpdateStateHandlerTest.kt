package com.dinhlam.sharebox.ui.boxdetail

import com.dinhlam.sharebox.base.AsyncLoad
import com.dinhlam.sharebox.data.repository.ShareRepository.BoxItemsPage
import com.dinhlam.sharebox.model.ShareData
import com.dinhlam.sharebox.model.ShareDetail
import com.dinhlam.sharebox.ui.boxdetail.BoxDetailUpdateStateHandler.BoxDetailUpdateStateEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BoxDetailUpdateStateHandlerTest {
    private val handler = BoxDetailUpdateStateHandler()

    @Test
    fun searchClearsItemsAndPagination() {
        val initial = BoxDetailState(shares = listOf(share(1)), nextOffset = 20)
        val result = handler.handle(initial, BoxDetailUpdateStateEvent.UpdateSearchQuery("notes"))

        assertEquals("notes", result.searchQuery)
        assertTrue(result.shares.isEmpty())
        assertNull(result.nextOffset)
        assertTrue(result.requirePasscode)
    }

    @Test
    fun failedNextPageKeepsExistingItemsAndOffsetForRetry() {
        val initial = BoxDetailState(shares = listOf(share(1)), nextOffset = 20)
        val result = handler.handle(
            initial,
            BoxDetailUpdateStateEvent.UpdateShares(AsyncLoad.Failed(IllegalStateException()), append = true),
        )

        assertEquals(initial.shares, result.shares)
        assertEquals(initial.nextOffset, result.nextOffset)
        assertTrue(result.loadFailed)
        assertFalse(result.isLoadingMore)
    }

    @Test
    fun lastPageAppendsUniqueItemsAndClearsOffset() {
        val initial = BoxDetailState(shares = listOf(share(1)), nextOffset = 20)
        val result = handler.handle(
            initial,
            BoxDetailUpdateStateEvent.UpdateShares(
                AsyncLoad.Success(BoxItemsPage(listOf(share(1), share(2)), nextOffset = null)),
                append = true,
            ),
        )

        assertEquals(listOf(1, 2), result.shares.map(ShareDetail::id))
        assertNull(result.nextOffset)
        assertFalse(result.loadFailed)
    }

    private fun share(id: Int) = ShareDetail(
        id = id,
        shareId = id.toString(),
        shareNote = null,
        shareDate = id.toLong(),
        createdAt = id.toLong(),
        shareData = ShareData.ShareText("Example"),
        commentNumber = 0,
        likeNumber = 0,
        liked = false,
        commentDetail = null,
        boxDetail = null,
        isVideoShare = false,
        tagId = null,
        tagColor = null,
    )
}
