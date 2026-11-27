package com.dinhlam.sharebox.base

import android.os.Bundle
import android.view.View
import androidx.viewbinding.ViewBinding

abstract class BaseBottomSheetStateDialogFragment<S : State, VM : BaseStateViewModel<S>, VB : ViewBinding> :
    BaseBottomSheetDialogFragment<VB>(), StateView<S> {
    abstract val viewModel: VM
    override val stateManager: StateManager<S> get() = viewModel.managedState

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        onChange(::onStateChanged)
    }
}
