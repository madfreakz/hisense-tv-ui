package com.livingroom.tvlauncher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class UtilityAction(val label: String) {
    ALL_APPS("All Apps"),
    HDMI_1("HDMI 1"),
    HDMI_2("HDMI 2"),
    BLUETOOTH("Bluetooth Audio"),
    TV_SETTINGS("TV Settings")
}

@Composable
fun WhisperTopHandle(
    visible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .padding(top = 8.dp)
                .clickable(onClick = onClick)
                .padding(horizontal = 9.dp, vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(24.dp)
                    .height(2.5.dp)
                    .clip(CircleShape)
                    .background(Color(0x57FFFFFF))
            )
        }
    }
}

@Composable
fun UtilityDrawer(
    open: Boolean,
    firstItemFocusRequester: FocusRequester,
    onAction: (UtilityAction) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = open,
        enter = fadeIn() + slideInVertically { -it },
        exit = fadeOut() + slideOutVertically { -it },
        modifier = modifier.padding(top = 17.dp)
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xBD12161E))
                .border(1.dp, Color(0x29FFFFFF), RoundedCornerShape(12.dp))
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UtilityAction.entries.forEachIndexed { idx, action ->
                val playFocusSound = rememberFocusClickSound()
                var focused by remember { mutableStateOf(false) }
                val baseModifier = if (idx == 0) {
                    Modifier.focusRequester(firstItemFocusRequester)
                } else {
                    Modifier
                }
                val pillShape = RoundedCornerShape(7.dp)
                Box(
                    modifier = baseModifier
                        .tvFocusGlow(focused = focused, shape = pillShape, elevation = 8.dp)
                        .clip(pillShape)
                        .background(if (focused) Color(0xF0FFFFFF) else Color.Transparent)
                        .onFocusChanged {
                            if (it.isFocused && !focused) playFocusSound()
                            focused = it.isFocused
                        }
                        .onPreviewKeyEvent { event ->
                            if (event.type == KeyEventType.KeyDown &&
                                (event.key == Key.DirectionDown || event.key == Key.Back || event.key == Key.Escape)
                            ) {
                                onClose()
                                true
                            } else {
                                false
                            }
                        }
                        .focusable()
                        .clickable { onAction(action) }
                        .padding(horizontal = 9.dp, vertical = 5.5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = action.label,
                        fontSize = 7.75.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (focused) Color(0xFF0F172A) else Color(0xC7FFFFFF)
                    )
                }
            }
        }
    }
}
