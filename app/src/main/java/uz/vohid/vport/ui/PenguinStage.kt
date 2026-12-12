package uz.vohid.vport.ui

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

private val GREETINGS = listOf("Salom!", "Assalomu alaykum!", "Xuş kelibsiz!", "Yaxşimisiz?")

/**
 * «Ilova haqida» tepasidagi tirik pingvin: 16:9 maydonda chapdan o'ngga yuradi, to'xtab salom beradi,
 * bosilsa sakraydi. Hammasi koddan: bitta rasm siljitiladi, qiyshaytiriladi va sakratiladi.
 * Tizimda animatsiyalar o'chirilgan bo'lsa, pingvin joyida turadi.
 */
@Composable
internal fun PenguinStage(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val animationsOn = remember {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
        }.getOrDefault(true)
    }
    val x = remember { Animatable(0.12f) }     // 0..1: chapdan o'ngga
    val hop = remember { Animatable(0f) }      // yurish paytidagi dikkillash
    val jump = remember { Animatable(0f) }     // bosilganda sakrash
    val tilt = remember { Animatable(0f) }     // qiyshayish (yurish va salom)
    var facingRight by remember { mutableStateOf(true) }
    var bubble by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(animationsOn) {
        if (!animationsOn) return@LaunchedEffect
        suspend fun walkTo(target: Float) {
            val dist = abs(target - x.value)
            val steps = max(1, (dist / 0.09f).roundToInt())
            val delta = (target - x.value) / steps
            repeat(steps) { i ->
                coroutineScope {
                    launch { x.animateTo(x.value + delta, tween(420, easing = LinearEasing)) }
                    launch {
                        hop.animateTo(7f, tween(210))
                        hop.animateTo(0f, tween(210))
                    }
                    launch { tilt.animateTo(if (i % 2 == 0) 5f else -5f, tween(420)) }
                }
            }
            tilt.animateTo(0f, tween(160))
        }
        suspend fun greet() {
            bubble = GREETINGS.random()
            repeat(3) {
                tilt.animateTo(-14f, tween(150))
                tilt.animateTo(14f, tween(150))
            }
            tilt.animateTo(0f, tween(150))
            delay(900)
            bubble = null
        }
        delay(600)
        while (true) {
            facingRight = true
            walkTo(0.62f + Random.nextFloat() * 0.3f)
            greet()
            delay(900)
            facingRight = false
            walkTo(0.05f + Random.nextFloat() * 0.25f)
            delay(1100)
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(16f / 9f)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                scope.launch {
                    bubble = GREETINGS.random()
                    jump.animateTo(34f, tween(220))
                    jump.animateTo(0f, tween(260))
                }
                scope.launch {
                    delay(1400)
                    bubble = null
                }
            }
            .semantics { contentDescription = "V-Port pingvini. Bossangiz sakraydi" },
    ) {
        val sizeDp = 84.dp
        val groundDp = 22.dp
        // Muz: pingvin turadigan yupqa chiziq
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = groundDp - 6.dp, start = 24.dp, end = 24.dp)
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)),
        )
        Image(
            bitmap = ImageBitmap.imageResource(uz.vohid.vport.R.drawable.vohid_logo),
            contentDescription = null,
            filterQuality = FilterQuality.None,
            modifier = Modifier
                .size(sizeDp)
                .offset {
                    val w = constraints.maxWidth
                    val h = constraints.maxHeight
                    val pad = 24.dp.toPx()
                    val s = sizeDp.toPx()
                    val travel = w - 2 * pad - s
                    IntOffset(
                        (pad + travel * x.value).roundToInt(),
                        (h - groundDp.toPx() - s - (hop.value + jump.value).dp.toPx()).roundToInt(),
                    )
                }
                .graphicsLayer {
                    // Rasm chapga qaragan: o'ngga yurganda aylantiramiz
                    scaleX = if (facingRight) -1f else 1f
                    rotationZ = tilt.value
                    transformOrigin = TransformOrigin(0.5f, 1f)
                },
        )
        bubble?.let { text ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier.offset {
                    val w = constraints.maxWidth
                    val h = constraints.maxHeight
                    val pad = 24.dp.toPx()
                    val s = sizeDp.toPx()
                    val travel = w - 2 * pad - s
                    val bubbleW = 150.dp.toPx()
                    val cx = pad + travel * x.value + s / 2f
                    val left = (cx - bubbleW / 2f).coerceIn(8.dp.toPx(), max(8.dp.toPx(), w - bubbleW - 8.dp.toPx()))
                    val top = h - groundDp.toPx() - s - 40.dp.toPx() - (hop.value + jump.value).dp.toPx()
                    IntOffset(left.roundToInt(), max(4.dp.toPx(), top).roundToInt())
                },
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}
