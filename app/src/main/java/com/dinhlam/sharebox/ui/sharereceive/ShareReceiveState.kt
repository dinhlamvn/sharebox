package com.dinhlam.sharebox.ui.sharereceive

import com.dinhlam.sharebox.base.AsyncLoad
import com.dinhlam.sharebox.base.BaseStateViewModel
import com.dinhlam.sharebox.model.BoxDetail
import com.dinhlam.sharebox.model.ShareData
import com.dinhlam.sharebox.model.UserDetail

data class ShareReceiveState(
    val asyncLoadArchive: AsyncLoad<Boolean> = AsyncLoad.UnInitialized,
    val activeUser: UserDetail? = null,
    val shareData: ShareData? = null,
    val note: String? = null,
    val requestPassword: Boolean = false,
    val currentBox: BoxDetail? = null,
    val boxes: List<BoxDetail> = emptyList()
) : BaseStateViewModel.BaseState
