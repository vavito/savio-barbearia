package br.com.saviobarbearia.core.ui.theme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview

@Preview(widthDp = 360)
@Composable
private fun MotionTokensPreview() {
    var mode by remember { mutableStateOf(MotionMode.Normal) }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduced = mode == MotionMode.Reduced
    val progress by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = if (pressed || reduced) {
            MotionTokens.fade(if (pressed) MotionTokens.Instant else MotionTokens.Medium)
        } else {
            MotionTokens.softSpring()
        },
        label = "Resposta ao toque",
    )
    BarbeariaTheme {
        Surface {
            Column(Modifier.padding(BarbeariaSpacing.screenHorizontal)) {
                Text(if (reduced) "Movimento reduzido" else "Movimento normal")
                Switch(
                    checked = reduced,
                    onCheckedChange = { mode = if (it) MotionMode.Reduced else MotionMode.Normal },
                )
                Button(
                    onClick = {},
                    interactionSource = interaction,
                    modifier = Modifier.graphicsLayer {
                        if (reduced) {
                            alpha = 1f - 0.18f * progress
                        } else {
                            scaleX = 1f + (MotionTokens.ButtonPressedScale - 1f) * progress
                            scaleY = scaleX
                        }
                    },
                ) { Text("Pressione para comparar") }
            }
        }
    }
}
