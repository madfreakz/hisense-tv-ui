package com.livingroom.tvlauncher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.livingroom.tvlauncher.data.WatchNextItem
import com.livingroom.tvlauncher.ui.theme.TvPalette

@Composable
fun WatchNextShelf(
    open: Boolean,
    items: List<WatchNextItem>,
    firstItemFocusRequester: FocusRequester,
    onSelectItem: (WatchNextItem) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val playFocusSound = rememberFocusClickSound()

    AnimatedVisibility(
        visible = open,
        enter = fadeIn() + slideInVertically { it },
        exit = fadeOut() + slideOutVertically { it },
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 36.dp, vertical = 22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xDE111620))
                .border(1.dp, Color(0x29FFFFFF), RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Continue Watching",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TvPalette.TextPrimary,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = "Up or Back to close",
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Medium,
                    color = TvPalette.TextMuted,
                    maxLines = 1,
                    softWrap = false
                )
            }

            if (items.isEmpty()) {
                var focused by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (focused) Color(0x1EFFFFFF) else Color(0x0FFFFFFF))
                        .border(
                            BorderStroke(1.dp, if (focused) Color(0x99FFFFFF) else Color(0x1CFFFFFF)),
                            RoundedCornerShape(10.dp)
                        )
                        .focusRequester(firstItemFocusRequester)
                        .onFocusChanged {
                            if (it.isFocused && !focused) playFocusSound()
                            focused = it.isFocused
                        }
                        .onPreviewKeyEvent { event ->
                            if (event.type == KeyEventType.KeyDown &&
                                (event.key == Key.DirectionUp || event.key == Key.Back || event.key == Key.Escape)
                            ) {
                                onClose()
                                true
                            } else {
                                false
                            }
                        }
                        .focusable()
                        .clickable(onClick = onClose)
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "No in-progress shows yet · Play in Stremio, Prime Video, or YouTube to resume from here",
                        fontSize = 8.sp,
                        color = TvPalette.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    itemsIndexed(items, key = { _, item -> item.id }) { index, item ->
                        WatchNextPosterCard(
                            item = item,
                            playFocusSound = playFocusSound,
                            onSelect = { onSelectItem(item) },
                            onClose = onClose,
                            modifier = if (index == 0) {
                                Modifier.focusRequester(firstItemFocusRequester)
                            } else {
                                Modifier
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WatchNextPosterCard(
    item: WatchNextItem,
    playFocusSound: () -> Unit,
    onSelect: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.05f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "watchNextScale"
    )
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier = modifier
            .width(132.dp)
            .height(74.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .tvFocusGlow(focused = focused, shape = shape, elevation = 12.dp)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                )
            )
            .border(
                BorderStroke(1.dp, if (focused) Color.White else Color(0x2BFFFFFF)),
                shape
            )
            .onFocusChanged {
                if (it.isFocused && !focused) playFocusSound()
                focused = it.isFocused
            }
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown &&
                    (event.key == Key.DirectionUp || event.key == Key.Back || event.key == Key.Escape)
                ) {
                    onClose()
                    true
                } else {
                    false
                }
            }
            .focusable()
            .clickable(onClick = onSelect)
    ) {
        if (!item.posterUri.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(item.posterUri)
                    .crossfade(true)
                    .build(),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.45f to Color(0x3D070A10),
                        1.0f to Color(0xE0070A10)
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = item.title,
                fontSize = 8.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xF5FFFFFF),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.sourceLabel,
                fontSize = 6.25.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xB8FFFFFF),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (item.progressFraction != null) {
                Box(
                    modifier = Modifier
                        .padding(top = 1.dp)
                        .fillMaxWidth()
                        .height(2.dp)
                        .clip(CircleShape)
                        .background(Color(0x3DFFFFFF))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(item.progressFraction)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(Color(0xF5FFFFFF))
                    )
                }
            }
        }
    }
}
