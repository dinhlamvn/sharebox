package com.dinhlam.sharebox.dialog.tag

import com.dinhlam.sharebox.base.AsyncLoad
import com.dinhlam.sharebox.data.local.entity.Share
import com.dinhlam.sharebox.data.local.entity.Tag
import com.dinhlam.sharebox.base.UpdateStateEvent
import com.dinhlam.sharebox.base.UpdateStateHandler
import com.dinhlam.sharebox.base.handlerOf
import com.dinhlam.sharebox.dialog.tag.TagPickerUpdateStateHandler.TagUpdateStateEvent
import kotlin.reflect.KClass

class TagPickerUpdateStateHandler : UpdateStateHandler<TagPickerState>() {

    override val eventHandlers: Map<KClass<out UpdateStateEvent>, (TagPickerState, UpdateStateEvent) -> TagPickerState>
        get() = mapOf(
            handlerOf<TagPickerState, TagUpdateStateEvent.UpdateTagIdEvent> { state, event ->
                state.copy(tagIdPicked = event.tagIdPicked)
            },
            handlerOf<TagPickerState, TagUpdateStateEvent.UpdateTagsEvent> { state, event ->
                state.copy(tags = event.tags)
            },
            handlerOf<TagPickerState, TagUpdateStateEvent.ToggleTagEvent> { state, event ->
                state.copy(tagIdPicked = event.tagId.takeUnless { it == state.tagIdPicked })
            },
            handlerOf<TagPickerState, TagUpdateStateEvent.UpdateSaveTagEvent> { state, event ->
                state.copy(asyncLoadSaveTag = event.asyncLoad)
            }
        )

    sealed interface TagUpdateStateEvent : UpdateStateEvent {
        data class UpdateTagIdEvent(val tagIdPicked: Int?) : TagUpdateStateEvent
        data class UpdateTagsEvent(val tags: List<Tag>) : TagUpdateStateEvent
        data class ToggleTagEvent(val tagId: Int) : TagUpdateStateEvent
        data class UpdateSaveTagEvent(val asyncLoad: AsyncLoad<Share>) : TagUpdateStateEvent
    }
}
