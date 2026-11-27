package com.dinhlam.sharebox.ui.downloadpopup

import com.dinhlam.sharebox.base.AsyncLoad
import com.dinhlam.sharebox.base.BaseStateViewModel
import com.dinhlam.sharebox.model.DownloadContent

data class BottomSheetDownloadState(
    val asyncLoadDownload: AsyncLoad<DownloadContent> = AsyncLoad.UnInitialized,
) : BaseStateViewModel.BaseState
