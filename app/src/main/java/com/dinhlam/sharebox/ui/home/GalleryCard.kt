package com.dinhlam.sharebox.ui.home

import android.net.Uri
import android.view.LayoutInflater
import android.view.View.OnClickListener
import android.view.ViewGroup
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.dinhlam.sharebox.base.BaseListAdapter
import com.dinhlam.sharebox.base.BaseListAdapter.NoHashProp
import com.dinhlam.sharebox.databinding.ListModelGalleryCardBinding
import com.dinhlam.sharebox.imageloader.load
import com.dinhlam.sharebox.imageloader.release
import com.dinhlam.sharebox.model.ShareData

internal data class GalleryCard(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: String,
    @ColorRes val background: Int,
    @ColorRes val foreground: Int,
    val coverUri: Uri?,
    val onOpen: NoHashProp<OnClickListener>,
    val onMore: NoHashProp<OnClickListener>,
) : BaseListAdapter.BaseListModel(id) {
    override fun createViewHolder(inflater: LayoutInflater, container: ViewGroup): BaseListAdapter.BaseViewHolder<*> =
        object : BaseListAdapter.BaseViewHolderViewBinding<GalleryCard, ListModelGalleryCardBinding>(
            ListModelGalleryCardBinding.inflate(inflater, container, false)
        ) {
            override fun onBind(model: GalleryCard, position: Int) {
                binding.title.text = model.title
                binding.subtitle.text = model.subtitle
                binding.subtitle.isVisible = model.subtitle.isNotBlank()
                binding.cover.setBackgroundColor(ContextCompat.getColor(buildContext, model.background))
                binding.glyph.setIconCode(model.icon)
                binding.glyph.setIconColor(ContextCompat.getColor(buildContext, model.foreground))
                binding.root.setOnClickListener(model.onOpen.prop)
                binding.more.setOnClickListener(model.onMore.prop)

                binding.photo.release(buildContext)
                binding.photo.isVisible = model.coverUri != null
                model.coverUri?.let { binding.photo.load(buildContext, it) }
            }

            override fun onUnBind() {
                binding.photo.release(buildContext)
            }
        }
}

internal fun ShareData.galleryPhoto(): Uri? = when (this) {
    is ShareData.ShareImage -> uri
    is ShareData.ShareImages -> uris.firstOrNull()
    else -> null
}
