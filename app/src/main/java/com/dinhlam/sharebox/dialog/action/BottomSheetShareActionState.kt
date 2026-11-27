package com.dinhlam.sharebox.dialog.action

import com.dinhlam.sharebox.base.AsyncLoad
import com.dinhlam.sharebox.base.BaseStateViewModel
import com.dinhlam.sharebox.model.ShareDetail

data class BottomSheetShareActionState(
    val shareId: String,
    val shareDetail: ShareDetail? = null,
    val actions: List<Action> = emptyList(),
    val asyncUpdate: AsyncLoad<ShareDetail?> = AsyncLoad.UnInitialized,
): BaseStateViewModel.BaseState {

    data class Action(
        val actionId: ActionId,
        val icon: String,
        val text: String,
    )

    enum class ActionId {
        SHARE_TO,
        PUBLISH_TO_SHARED_BOX,
        EDIT_NOTE,
        MOVE_TO_OTHER_BOX,
        COPY,
        DOWNLOAD,
        EDIT_CHECK_LIST,
        TAGS,
        VIEW_TAGS,
        COPY_BOX_ID,
        MOVE_TO_TRASH
    }
}
