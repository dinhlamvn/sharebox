package com.dinhlam.sharebox.dialog.tag

import com.dinhlam.sharebox.base.BaseStateViewModel
import com.dinhlam.sharebox.base.StateManager
import com.dinhlam.sharebox.data.repository.ShareRepository
import com.dinhlam.sharebox.data.repository.TagRepository
import com.dinhlam.sharebox.dialog.tag.TagPickerUpdateStateHandler.TagUpdateStateEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TagPickerStateViewModel @Inject constructor(
    private val shareRepository: ShareRepository,
    private val tagRepository: TagRepository,
    tagPickerStateManager: StateManager<TagPickerState>
) : BaseStateViewModel<TagPickerState>(tagPickerStateManager) {

    init {
        onChange(TagPickerState::shareId, ::loadShareSelectedTag)
        getTags()
    }

    private fun loadShareSelectedTag(shareId: String) {
        suspend {
            val share = shareRepository.findOneRaw(shareId)
            share?.tagId
        }.executeEvent { asyncLoad ->
            setState(TagUpdateStateEvent.UpdateTagIdEvent(asyncLoad.data))
        }
    }

    private fun getTags() = suspend {
        tagRepository.readAll()
    }.executeEvent { asyncLoad ->
        setState(TagUpdateStateEvent.UpdateTagsEvent(asyncLoad.data.orEmpty()))
    }

    fun setSelectedTag(tagId: Int) {
        setState(TagUpdateStateEvent.ToggleTagEvent(tagId))
    }

    fun saveShareTag() = getState { state ->
        suspend {
            val share = shareRepository.findOneRaw(state.shareId)!!
            shareRepository.update(share.copy(tagId = state.tagIdPicked))!!
        }.executeEvent { asyncLoad ->
            setState(TagUpdateStateEvent.UpdateSaveTagEvent(asyncLoad))
        }
    }
}