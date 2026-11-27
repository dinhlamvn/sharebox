package com.dinhlam.sharebox.ui.sharedbox

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dinhlam.sharebox.R
import com.dinhlam.sharebox.components.TextStyles

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SharedBoxesWelcome(onBack: () -> Unit, onSignIn: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val back = stringResource(R.string.library_back)
    Scaffold(topBar = {
        TopAppBar(
            title = { Text(stringResource(R.string.shared_boxes_title)) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.semantics { contentDescription = back }) {
                    WelcomeGlyph("\uf060", colors.primary)
                }
            },
        )
    }) { insets ->
        Column(
            Modifier
                .padding(insets)
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(colors.surface, colors.primaryContainer, colors.surface), endY = 900f))
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.widthIn(max = 470.dp).fillMaxWidth()) {
                WelcomeAlbum()
                Spacer(Modifier.height(23.dp))
                Text(
                    stringResource(R.string.shared_welcome_headline),
                    style = MaterialTheme.typography.displaySmall,
                    color = colors.onSurface,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    stringResource(R.string.shared_welcome_body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurfaceVariant,
                )
                Spacer(Modifier.height(25.dp))
                Button(
                    onClick = onSignIn,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.shared_welcome_sign_in))
                        WelcomeGlyph("\uf061", colors.onPrimary)
                    }
                }
                Spacer(Modifier.height(13.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    WelcomeGlyph("\uf023", colors.onSurfaceVariant)
                    Text(
                        stringResource(R.string.shared_welcome_privacy),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeAlbum() {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier.fillMaxWidth().aspectRatio(1.38f).padding(horizontal = 9.dp, vertical = 10.dp)
            .clearAndSetSemantics {},
    ) {
        AlbumPhoto(R.drawable.shared_welcome_market, 0.62f, 0.74f, Alignment.CenterEnd, 12f)
        AlbumPhoto(R.drawable.shared_welcome_coast, 0.76f, 0.88f, Alignment.CenterStart, -8f,
            caption = stringResource(R.string.shared_welcome_sample_box))
        Surface(
            modifier = Modifier.align(Alignment.BottomEnd).offset(x = (-14).dp, y = (-7).dp).rotate(9f).size(52.dp),
            shape = RoundedCornerShape(17.dp),
            color = colors.primary,
            shadowElevation = 5.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                WelcomeGlyph("\uf0c0", colors.onPrimary)
            }
        }
    }
}

@Composable
private fun BoxScope.AlbumPhoto(
    image: Int,
    width: Float,
    height: Float,
    alignment: Alignment,
    angle: Float,
    caption: String? = null,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.align(alignment).fillMaxWidth(width).fillMaxHeight(height).rotate(angle),
        shape = RoundedCornerShape(22.dp),
        color = colors.secondaryContainer,
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline),
        shadowElevation = 7.dp,
    ) {
        Column(Modifier.padding(7.dp)) {
            Image(
                painterResource(image),
                contentDescription = null,
                modifier = Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(15.dp)),
                contentScale = ContentScale.Crop,
            )
            if (caption != null) {
                Text(
                    caption,
                    modifier = Modifier.padding(start = 7.dp, top = 5.dp, bottom = 2.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSecondaryContainer,
                )
            }
        }
    }
}

@Composable
private fun WelcomeGlyph(code: String, color: Color) {
    Text(
        code,
        modifier = Modifier.clearAndSetSemantics {},
        style = TextStyles.TextFontAwesomeSolid,
        fontSize = 16.sp,
        color = color,
    )
}
