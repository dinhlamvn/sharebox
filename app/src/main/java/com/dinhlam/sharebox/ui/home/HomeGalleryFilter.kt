package com.dinhlam.sharebox.ui.home

import androidx.annotation.StringRes
import com.dinhlam.sharebox.R
import com.dinhlam.sharebox.model.ShareData

enum class HomeGalleryFilter(@StringRes val label: Int) {
    ALL(R.string.gallery_all),
    LINKS(R.string.gallery_links),
    NOTES(R.string.gallery_notes),
    PHOTOS(R.string.library_photos),
    FILES(R.string.library_files);

    fun matches(data: ShareData): Boolean = when (this) {
        ALL -> true
        LINKS -> data is ShareData.ShareUrl
        NOTES -> data is ShareData.ShareText || data is ShareData.ShareCheckList
        PHOTOS -> data is ShareData.ShareImage || data is ShareData.ShareImages
        FILES -> data is ShareData.ShareFile
    }
}
