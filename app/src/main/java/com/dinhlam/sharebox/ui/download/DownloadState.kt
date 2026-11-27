package com.dinhlam.sharebox.ui.download

import com.dinhlam.sharebox.base.AsyncLoad
import com.dinhlam.sharebox.base.BaseStateViewModel
import com.dinhlam.sharebox.model.DownloadContent

data class DownloadState(
    val asyncLoadDownload: AsyncLoad<DownloadContent> = AsyncLoad.UnInitialized,
) : BaseStateViewModel.BaseState
