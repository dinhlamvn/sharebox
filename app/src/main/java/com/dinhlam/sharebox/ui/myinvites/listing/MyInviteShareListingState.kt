package com.dinhlam.sharebox.ui.myinvites.listing

import com.dinhlam.sharebox.base.BaseStateViewModel
import com.dinhlam.sharebox.model.ShareDetail

data class MyInviteShareListingState(
    val isLoading: Boolean = true,
    val shares: List<ShareDetail> = emptyList()
) : BaseStateViewModel.BaseState