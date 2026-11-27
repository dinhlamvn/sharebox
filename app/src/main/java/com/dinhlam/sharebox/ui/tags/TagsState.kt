package com.dinhlam.sharebox.ui.tags

import com.dinhlam.sharebox.base.AsyncLoad
import com.dinhlam.sharebox.base.BaseStateViewModel
import com.dinhlam.sharebox.data.local.entity.Tag
import com.dinhlam.sharebox.model.ShareDetail

data class TagsState(
    val tags: List<Tag> = emptyList(),
    val tagActive: Tag? = null,
    val shares: List<ShareDetail> = emptyList(),
    val asyncLoadShare: AsyncLoad<List<ShareDetail>> = AsyncLoad.UnInitialized,
) : BaseStateViewModel.BaseState
