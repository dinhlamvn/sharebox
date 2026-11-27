package com.dinhlam.sharebox.base

import android.os.Bundle

abstract class ComposeStateActivity<S : State> :
    ComposeActivity(), StateView<S> {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onChange(::onStateChanged)
    }
}
