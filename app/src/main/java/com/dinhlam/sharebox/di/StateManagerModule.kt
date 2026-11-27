package com.dinhlam.sharebox.di

import androidx.lifecycle.SavedStateHandle
import com.dinhlam.sharebox.base.StateManager
import com.dinhlam.sharebox.base.StateManagerReal
import com.dinhlam.sharebox.common.AppExtras
import com.dinhlam.sharebox.dialog.tag.TagPickerState
import com.dinhlam.sharebox.dialog.tag.TagPickerUpdateStateHandler
import com.dinhlam.sharebox.di.qualifier.BoxListStateManager
import com.dinhlam.sharebox.extensions.getNonNull
import com.dinhlam.sharebox.ui.boxdetail.BoxDetailState
import com.dinhlam.sharebox.ui.boxdetail.BoxDetailUpdateStateHandler
import com.dinhlam.sharebox.ui.boxform.BoxFormState
import com.dinhlam.sharebox.ui.boxform.BoxFormUpdateStateHandler
import com.dinhlam.sharebox.ui.boxlist.BoxListState
import com.dinhlam.sharebox.ui.boxlist.BoxListUpdateStateHandler
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
object StateManagerModule {

    @Provides
    @ViewModelScoped
    @BoxListStateManager
    fun provideBoxListStateManager(): StateManager<BoxListState> =
        StateManagerReal(BoxListState(), BoxListUpdateStateHandler())

    @Provides
    @ViewModelScoped
    fun provideBoxDetailStateManager(): StateManager<BoxDetailState> =
        StateManagerReal(BoxDetailState(), BoxDetailUpdateStateHandler())

    @Provides
    @ViewModelScoped
    fun provideTagPickerStateManager(savedStateHandle: SavedStateHandle): StateManager<TagPickerState> =
        StateManagerReal(
            TagPickerState(savedStateHandle.getNonNull(AppExtras.EXTRA_SHARE_ID)),
            TagPickerUpdateStateHandler()
        )

    @Provides
    @ViewModelScoped
    fun provideBoxFormStateManager(): StateManager<BoxFormState> =
        StateManagerReal(BoxFormState(), BoxFormUpdateStateHandler())
}