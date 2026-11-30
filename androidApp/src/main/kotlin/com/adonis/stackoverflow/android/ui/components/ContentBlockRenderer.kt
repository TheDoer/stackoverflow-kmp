package com.adonis.stackoverflow.android.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import coil3.compose.AsyncImage
import com.adonis.stackoverflow.android.ui.theme.Dimens
import com.adonis.stackoverflow.domain.model.ContentBlock

@Composable
fun ContentBlockRenderer(
    blocks: List<ContentBlock>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        blocks.forEachIndexed { index, block ->
            when (block) {
                is ContentBlock.Paragraph -> {
                    Text(
                        text = block.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                is ContentBlock.Code -> {
                    CodeBlock(code = block.code)
                }
                is ContentBlock.Image -> {
                    AsyncImage(
                        model = block.src,
                        contentDescription = block.alt,
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Dimens.cornerRadiusSmall))
                    )
                }
            }
            if (index < blocks.lastIndex) {
                Spacer(modifier = Modifier.height(Dimens.spacingMedium))
            }
        }
    }
}

@Composable
private fun CodeBlock(code: String) {
    val scrollState = rememberScrollState()

    Text(
        text = code,
        style = MaterialTheme.typography.bodySmall.copy(
            fontFamily = FontFamily.Monospace
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(Dimens.cornerRadiusSmall)
            )
            .horizontalScroll(scrollState)
            .padding(Dimens.spacingMedium)
    )
}
