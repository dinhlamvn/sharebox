package com.dinhlam.sharebox.ui.boxform

import com.dinhlam.sharebox.base.AsyncLoad
import com.dinhlam.sharebox.base.UpdateStateEvent
import com.dinhlam.sharebox.base.UpdateStateHandler
import com.dinhlam.sharebox.base.handlerOf
import com.dinhlam.sharebox.data.local.entity.Box
import com.dinhlam.sharebox.model.BoxDetail
import kotlin.reflect.KClass

class BoxFormUpdateStateHandler :
    UpdateStateHandler<BoxFormState>() {
    override val eventHandlers: Map<KClass<out UpdateStateEvent>, (BoxFormState, UpdateStateEvent) -> BoxFormState> =
        mapOf(
            handlerOf<BoxFormState, BoxFormUpdateStateEvent.SetBoxFormDetailEvent> { state, event ->
                state.copy(
                    currentBoxDetail = event.result.data,
                    isEditing = true,
                    isLoading = event.result is AsyncLoad.Loading,
                    loadFailed = event.result is AsyncLoad.Failed,
                    isUsePasscode = event.result.data?.isHasPasscode == true,
                )
            },
            handlerOf<BoxFormState, BoxFormUpdateStateEvent.SetBoxFormSaveEvent> { state, event ->
                state.copy(asyncLoadSave = event.result)
            },
            handlerOf<BoxFormState, BoxFormUpdateStateEvent.SetBoxFormUsePasscodeEvent> { state, event ->
                state.copy(isUsePasscode = event.checked)
            },
            handlerOf<BoxFormState, BoxFormUpdateStateEvent.ToggleBoxFormPasscodeVisibilityEvent> { state, _ ->
                state.copy(isPasscodeVisible = !state.isPasscodeVisible)
            },
            handlerOf<BoxFormState, BoxFormUpdateStateEvent.SetBoxFormPasscodeEvent> { state, event ->
                state.copy(boxPasscode = event.passcode)
            },
        )

    sealed interface BoxFormUpdateStateEvent : UpdateStateEvent {
        data class SetBoxFormDetailEvent(val result: AsyncLoad<BoxDetail>) : BoxFormUpdateStateEvent

        data class SetBoxFormSaveEvent(val result: AsyncLoad<Box>) : BoxFormUpdateStateEvent

        data class SetBoxFormUsePasscodeEvent(val checked: Boolean) : BoxFormUpdateStateEvent

        data object ToggleBoxFormPasscodeVisibilityEvent : BoxFormUpdateStateEvent

        data class SetBoxFormPasscodeEvent(val passcode: String) : BoxFormUpdateStateEvent
    }
}
