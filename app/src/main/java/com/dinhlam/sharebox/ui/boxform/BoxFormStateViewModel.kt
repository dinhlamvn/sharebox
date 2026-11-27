package com.dinhlam.sharebox.ui.boxform

import androidx.lifecycle.SavedStateHandle
import com.dinhlam.sharebox.base.BaseStateViewModel
import com.dinhlam.sharebox.base.StateManager
import com.dinhlam.sharebox.common.AppExtras
import com.dinhlam.sharebox.data.repository.BoxRepository
import com.dinhlam.sharebox.extensions.md5
import com.dinhlam.sharebox.helper.UserHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import javax.inject.Inject

@HiltViewModel
class BoxFormStateViewModel @Inject constructor(
    private val boxRepository: BoxRepository,
    private val userHelper: UserHelper,
    savedStateHandle: SavedStateHandle,
    val stateManager: StateManager<BoxFormState>
) : BaseStateViewModel<BoxFormState>(stateManager) {

    private val boxId = savedStateHandle.get<String>(AppExtras.EXTRA_BOX_ID)
    private var saveJob: Job? = null
    val uiState = stateManager.state

    init {
        boxId?.let(::loadBoxDetail)
    }

    private fun loadBoxDetail(id: String) {
        suspend { requireNotNull(boxRepository.findOne(id)) }.executeEvent { result ->
            setState(BoxFormUpdateStateHandler.BoxFormUpdateStateEvent.SetBoxFormDetailEvent(result))
        }
    }

    fun saveBox(name: String, description: String) {
        val state = currentState
        if (saveJob?.isActive == true || state.isLoading || state.loadFailed) return
        val passcodeHash = if (state.isUsePasscode) {
            state.boxPasscode?.md5() ?: state.currentBoxDetail?.passcode
        } else {
            null
        }
        saveJob = suspend {
            val id = boxId
            if (id == null) {
                boxRepository.insert(name, description, userHelper.getCurrentUserId(), passcodeHash)
            } else {
                val existing = requireNotNull(boxRepository.findOneRaw(id))
                boxRepository.update(existing.copy(
                    boxName = name,
                    boxDesc = description,
                    passcode = passcodeHash,
                ))
            }.let(::requireNotNull)
        }.executeEvent { result ->
            setState(BoxFormUpdateStateHandler.BoxFormUpdateStateEvent.SetBoxFormSaveEvent(result))
        }
    }

    fun toggleUsePasscode(checked: Boolean) = setState(
        BoxFormUpdateStateHandler.BoxFormUpdateStateEvent.SetBoxFormUsePasscodeEvent(
            checked
        )
    )

    fun togglePasscodeVisibility() =
        setState(BoxFormUpdateStateHandler.BoxFormUpdateStateEvent.ToggleBoxFormPasscodeVisibilityEvent)

    fun setBoxPasscode(selectedPasscode: String) = setState(
        BoxFormUpdateStateHandler.BoxFormUpdateStateEvent.SetBoxFormPasscodeEvent(selectedPasscode)
    )
}
