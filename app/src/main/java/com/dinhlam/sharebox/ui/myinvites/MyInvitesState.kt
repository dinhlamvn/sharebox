package com.dinhlam.sharebox.ui.myinvites

import com.dinhlam.sharebox.base.AsyncLoad
import com.dinhlam.sharebox.base.BaseStateViewModel
import com.dinhlam.sharebox.data.local.entity.Box
import com.dinhlam.sharebox.model.BoxInvitedData
import com.dinhlam.sharebox.model.BoxTransferManifest

data class MyInvitesState(
    val loading: Boolean = true,
    val boxList: List<BoxInvitedData> = emptyList(),
    val importBox: AsyncLoad<Box> = AsyncLoad.UnInitialized,
    val exportBox: AsyncLoad<BoxTransferManifest> =
        AsyncLoad.UnInitialized,
) : BaseStateViewModel.BaseState
