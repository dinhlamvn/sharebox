package com.dinhlam.sharebox.dialog.tag

import com.dinhlam.sharebox.base.AsyncLoad
import com.dinhlam.sharebox.base.State
import com.dinhlam.sharebox.data.local.entity.Share
import com.dinhlam.sharebox.data.local.entity.Tag

data class TagPickerState(
    val shareId: String,
    val tags: List<Tag> = emptyList(),
    val tagIdPicked: Int? = null,
    val asyncLoadSaveTag: AsyncLoad<Share> = AsyncLoad.UnInitialized
) : State
