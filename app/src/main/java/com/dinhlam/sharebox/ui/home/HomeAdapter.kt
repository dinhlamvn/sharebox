package com.dinhlam.sharebox.ui.home

import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.dinhlam.sharebox.R
import com.dinhlam.sharebox.base.BaseListAdapter
import com.dinhlam.sharebox.extensions.buildListItemListModel
import com.dinhlam.sharebox.extensions.castNonNull
import com.dinhlam.sharebox.extensions.dp
import com.dinhlam.sharebox.listmodel.*
import com.dinhlam.sharebox.model.ShareData
import com.dinhlam.sharebox.model.Spacing
import javax.inject.Inject

class HomeAdapter @Inject constructor(fragment: Fragment) : BaseListAdapter() {
    private val home: HomeFragment = fragment.castNonNull()

    override fun buildListModels() {
        val state = home.viewModel.currentState
        val searching = state.searchQuery.isNotBlank()
        if (state.isRefreshing || state.isSearching) LoadingListModel("library_loading", height = 48.dp).attachTo(this)
        val filtering = state.galleryFilter != HomeGalleryFilter.ALL
        val boxes = when {
            filtering -> emptyList()
            searching -> state.matchingBoxes
            else -> state.boxes
        }
        val shares = (if (searching) state.matchingShares else state.shares)
            .filter { state.galleryFilter.matches(it.shareData) }
        val coverPhotos = state.shares
            .filter { it.boxDetail?.isHasPasscode == false }
            .groupBy { it.boxDetail?.boxId }
            .mapValues { (_, items) -> items.firstNotNullOfOrNull { it.shareData.galleryPhoto() } }

        if (searching) {
            heading("results", home.getString(R.string.library_search_results))
            if (boxes.isEmpty() && shares.isEmpty() && !state.isSearching) {
                message("no_matches", home.getString(R.string.library_no_matches))
            }
        } else if (filtering) {
            heading("type", home.getString(state.galleryFilter.label))
        } else if (boxes.isEmpty() && state.shares.isEmpty() && !state.isRefreshing) {
            LibraryEmptyListModel(NoHashProp(View.OnClickListener { home.requestArchiveFile() })).attachTo(this)
            return
        } else {
            TextPairListModel("folders", height = 56.dp,
                padding = Spacing.Horizontal(24.dp, 24.dp),
                text1 = home.getString(R.string.gallery_boxes), textAppearance1 = R.style.TextTitleMedium,
                text2 = home.getString(R.string.library_all_folders, state.totalBox),
                textAppearance2 = R.style.TextCaptionMedium, textColor2 = R.color.md_theme_primary,
                actionClick2 = NoHashProp(View.OnClickListener { home.requestViewAllBox() })
            ).attachTo(this)
        }
        boxes.forEach { box ->
            GalleryCard(
                id = "box_${box.boxId}",
                title = box.boxName,
                subtitle = when {
                    box.isHasPasscode -> home.getString(R.string.gallery_locked)
                    else -> box.boxDesc.orEmpty()
                },
                icon = if (box.isHasPasscode) "f023" else "f07b",
                background = R.color.md_theme_primaryContainer,
                foreground = R.color.md_theme_onPrimaryContainer,
                coverUri = coverPhotos[box.boxId].takeUnless { box.isHasPasscode },
                onOpen = NoHashProp(View.OnClickListener { home.openBox(box.boxId) }),
                onMore = NoHashProp(View.OnClickListener { home.showBoxOption(box) }),
            ).attachTo(this)
        }
        if (!searching && !filtering) heading("recent", home.getString(R.string.gallery_recent))
        if (shares.isEmpty() && !searching && !state.isRefreshing) {
            val message = if (!filtering) {
                R.string.library_no_recent
            } else {
                R.string.gallery_no_filter_results
            }
            message("no_recent", home.getString(message))
        }
        shares.forEach { share ->
            val item = share.buildListItemListModel(home::showMore, home::openShare)
            val (background, foreground) = when (share.shareData) {
                is ShareData.ShareUrl -> R.color.md_theme_primaryContainer to R.color.md_theme_onPrimaryContainer
                is ShareData.ShareFile -> R.color.md_theme_tertiaryContainer to R.color.md_theme_onTertiaryContainer
                else -> R.color.md_theme_secondaryContainer to R.color.md_theme_onSecondaryContainer
            }
            val fallbackTitle = when (share.shareData) {
                is ShareData.ShareImage -> R.string.library_photo
                is ShareData.ShareImages -> R.string.library_photos
                is ShareData.ShareCheckList -> R.string.library_checklist
                else -> R.string.library_files
            }
            GalleryCard(
                id = item.id,
                title = item.title?.takeIf(String::isNotBlank) ?: home.getString(fallbackTitle),
                subtitle = share.boxDetail?.boxName ?: item.subtitle.orEmpty(),
                icon = item.icon,
                background = background,
                foreground = foreground,
                coverUri = share.shareData.galleryPhoto(),
                onOpen = item.onClick,
                onMore = item.onMore,
            ).attachTo(this)
        }
    }

    private fun heading(id: String, text: String) {
        TextListModel(id, text, height = 56.dp, gravity = Gravity.START or Gravity.CENTER_VERTICAL,
            textAppearance = R.style.TextTitleMedium, padding = Spacing.Horizontal(24.dp, 24.dp)).attachTo(this)
    }

    private fun message(id: String, text: String) {
        TextListModel(id, text, height = ViewGroup.LayoutParams.WRAP_CONTENT, gravity = Gravity.START,
            padding = Spacing.All(24.dp)).attachTo(this)
    }
}
