package com.dinhlam.sharebox.ui.boxform

import com.dinhlam.sharebox.base.AsyncLoad
import com.dinhlam.sharebox.base.State
import com.dinhlam.sharebox.data.local.entity.Box
import com.dinhlam.sharebox.model.BoxDetail

data class BoxFormState(
    val currentBoxDetail: BoxDetail? = null,
    val boxPasscode: String? = null,
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    val loadFailed: Boolean = false,
    val asyncLoadSave: AsyncLoad<Box> = AsyncLoad.UnInitialized,
    val isUsePasscode: Boolean = false,
    val isPasscodeVisible: Boolean = false,
) : State
