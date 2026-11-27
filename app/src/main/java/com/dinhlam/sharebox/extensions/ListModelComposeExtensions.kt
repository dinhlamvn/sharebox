package com.dinhlam.sharebox.extensions

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dinhlam.sharebox.R
import com.dinhlam.sharebox.components.TextStyles
import com.dinhlam.sharebox.model.ShareData
import com.dinhlam.sharebox.model.ShareDetail

@Composable
fun ShareDetail.ListItem(
    modifier: Modifier = Modifier,
    onShowMore: (ShareDetail) -> Unit = {},
    onOpenShare: (ShareDetail) -> Unit = {},
) {
    fun getRecentlyIcon(shareData: ShareData): String {
        return when (shareData) {
            is ShareData.ShareText -> "f249"
            is ShareData.ShareUrl -> "f0c1"
            is ShareData.ShareImage -> "f03e"
            is ShareData.ShareImages -> "f302"
            is ShareData.ShareFile -> "f15c"
            is ShareData.ShareCheckList -> "f0ae"
            is ShareData.ShareNotification -> "f0f3"
        }
    }

    fun getRecentlyTitle(shareDetail: ShareDetail): String? {
        return when (val shareData = shareDetail.shareData) {
            is ShareData.ShareText -> shareData.text
            is ShareData.ShareUrl -> shareData.url
            is ShareData.ShareImage -> shareDetail.shareNote
            is ShareData.ShareImages -> shareDetail.shareNote
            is ShareData.ShareFile -> shareData.fileName
            is ShareData.ShareCheckList -> shareDetail.shareNote
            is ShareData.ShareNotification -> buildString {
                append(shareData.appName)
                append(": ")
                append(shareData.title)
            }
        }
    }

    fun getRecentlySubtitle(shareDetail: ShareDetail): String {
        return when (val shareData = shareDetail.shareData) {
            is ShareData.ShareText -> shareDetail.shareNote.takeIfNotNullOrBlank()
                ?: shareDetail.createdAt.format("yyyy MMM d, HH:mm")

            is ShareData.ShareUrl -> shareDetail.shareNote.takeIfNotNullOrBlank()
                ?: shareDetail.createdAt.format("yyyy MMM d, HH:mm")

            is ShareData.ShareImage -> shareDetail.createdAt.format("yyyy MMM d, HH:mm")
            is ShareData.ShareImages -> shareDetail.createdAt.format("yyyy MMM d, HH:mm")
            is ShareData.ShareFile -> buildString {
                append(shareData.fileSize.asHumanReadableSize())
                append(" - ")
                append(shareDetail.createdAt.format("yyyy MMM d, HH:mm"))
            }

            is ShareData.ShareCheckList -> shareData.checkListDataList.run {
                val totalDone = count { checkListData -> checkListData.done }
                val totalUnDone = count { checkListData -> !checkListData.done }
                "%d tasks [%d ⓥ, %d ⓧ] - %s".format(
                    size,
                    totalDone,
                    totalUnDone,
                    shareDetail.createdAt.format("yyyy MMM d, HH:mm")
                )
            }

            is ShareData.ShareNotification -> shareData.content
        }
    }


    val share = this
    val icon = getRecentlyIcon(shareData)
    val title = getRecentlyTitle(this)?.takeIfNotNullOrBlank() ?: stringResource(
        when (icon) {
            "f03e" -> R.string.library_photo
            "f302" -> R.string.library_photos
            "f0ae" -> R.string.library_checklist
            else -> R.string.library_files
        }
    )
    val moreDescription = stringResource(R.string.library_more)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onOpenShare(share) }
            .heightIn(min = 80.dp)
            .padding(start = 24.dp, end = 12.dp, top = 16.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(48.dp).background(
                MaterialTheme.colorScheme.primaryContainer,
                RoundedCornerShape(12.dp),
            ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = icon.toInt(16).toChar().toString(),
                modifier = Modifier.clearAndSetSemantics {},
                style = TextStyles.TextFontAwesomeSolid,
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.width(16.dp))
        Column(
            modifier = Modifier.weight(1f).padding(end = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                style = TextStyles.TextBody,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = getRecentlySubtitle(share),
                style = TextStyles.TextCaption,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        tagColor?.let { color ->
            Text(
                text = "\uf02b",
                modifier = Modifier.padding(end = 4.dp).clearAndSetSemantics {},
                style = TextStyles.TextFontAwesomeSolid,
                fontSize = 16.sp,
                color = Color(color.asColorInt()),
            )
        }
        IconButton(
            onClick = { onShowMore(share) },
            modifier = Modifier.size(48.dp).semantics { contentDescription = moreDescription },
        ) {
            Text(
                text = "\uf142",
                modifier = Modifier.clearAndSetSemantics {},
                style = TextStyles.TextFontAwesomeSolid,
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
