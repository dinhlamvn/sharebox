package com.dinhlam.sharebox.base

import android.os.Bundle
import androidx.viewbinding.ViewBinding

abstract class BaseStateActivity<S : State, VM : BaseStateViewModel<S>, VB : ViewBinding> :
    BaseActivity<VB>(), StateView<S> {
    abstract val viewModel: VM
    override val stateManager: StateManager<S> get() = viewModel.managedState

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onChange(::onStateChanged)
    }
}
