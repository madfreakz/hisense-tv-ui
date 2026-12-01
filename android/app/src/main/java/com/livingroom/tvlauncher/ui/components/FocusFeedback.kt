package com.livingroom.tvlauncher.ui.components

import android.view.SoundEffectConstants
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun rememberFocusClickSound(): () -> Unit {
    val view = LocalView.current
    return remember(view) {
        {
            runCatching { view.playSoundEffect(SoundEffectConstants.CLICK) }
            Unit
        }
    }
}

fun Modifier.tvFocusGlow(
    focused: Boolean,
    shape: Shape,
    glowColor: Color = Color(0x52FFFFFF),
    elevation: Dp = 14.dp
): Modifier {
    return if (focused) {
        this.shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = glowColor,
            spotColor = glowColor
        )
    } else {
        this
    }
}
