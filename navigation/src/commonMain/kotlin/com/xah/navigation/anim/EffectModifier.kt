package com.xah.navigation.anim

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.paint
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import com.sharednav.common.manager.AnimationSpecManager
import com.sharednav.common.modifier.ScaleMirrorLowerStrategy
import com.sharednav.common.modifier.mask
import com.sharednav.common.modifier.scaleMirror
import com.xah.navigation.model.action.ActionType
import com.xah.navigation.model.anim.effect.PageEffectFrame
import com.xah.navigation.model.anim.effect.sub.BgEffectBackground
import com.xah.navigation.model.anim.effect.sub.Roll
import com.xah.navigation.model.anim.effect.sub.RollShape
import com.xah.navigation.util.LocalNavController
import kotlin.math.roundToInt

private fun Modifier.mask(effect: PageEffectFrame) : Modifier = composed {
    this.mask(
        if(isSystemInDarkTheme()) {
            effect.maskDark
        } else {
            effect.maskLight
        }
    )
}

@Composable
private fun Modifier.blurV2(value : Dp) : Modifier = composed {
    val navController = LocalNavController.current
    val enableBlur = navController.enableBlur
    val samplingRate = navController.blurSamplingRate
    return@composed if(enableBlur) {
        if(samplingRate <= 0f || samplingRate >= 1f || navController.inPredictive) {
            this.blur(value)
        } else {
            this.lowerBlur(value,samplingRate)
        }
    } else {
        this
    }
}

// TODO:fadeRadiusDp按理说应该自动计算
// 代价:观感不细腻
@Composable
private fun Modifier.lowerBlur(
    radius: Dp,
    samplingRate : Float
): Modifier {
    if(radius.value <= 0f) {
        return this
    }
    val fullLayer = rememberGraphicsLayer()
    val halfLayer = rememberGraphicsLayer()
    val navController = LocalNavController.current
    return this.drawWithContent {
        val blurRadius = radius.toPx()
        // 模糊半径低于该值时将samplingRate设置为1f,模糊半径进入淡出区间后改用全分辨率，避免最后一帧从半分辨率切回原生绘制
        val fadeRadiusDp = if(navController.inPredictive || navController.transitionEntry?.type == ActionType.POP) {
            1f
        } else {
            0f
        }

        if(blurRadius <= 0f) {
            drawContent()
            return@drawWithContent
        }

        fullLayer.record {
            this@drawWithContent.drawContent()
        }

        val sharp = if(radius.value >= fadeRadiusDp) {
            0f
        } else {
            (1f - radius.value / fadeRadiusDp).coerceIn(0f, 1f)
        }

        val renderScale = if(radius.value < fadeRadiusDp) {
            1f
        } else {
            samplingRate
        }

        if(sharp >= 1f) {
            drawLayer(fullLayer)
            return@drawWithContent
        }

        if(sharp > 0f) {
            drawLayer(fullLayer)
        }

        val halfWidth = (size.width * renderScale).roundToInt().coerceAtLeast(1)
        val halfHeight = (size.height * renderScale).roundToInt().coerceAtLeast(1)

        halfLayer.record(
            this@drawWithContent, layoutDirection, IntSize(halfWidth, halfHeight)
        ) {
            withTransform({
                scale(
                    renderScale,
                    renderScale,
                    pivot = Offset.Zero
                )
            }) {
                drawLayer(fullLayer)
            }
        }

        halfLayer.renderEffect = BlurEffect(
            blurRadius * renderScale,
            blurRadius * renderScale,
            TileMode.Clamp
        )

        if(sharp > 0f) {
            halfLayer.alpha = 1f - sharp
        }

        withTransform({
            scale(
                1f / renderScale,
                1f / renderScale,
                pivot = Offset.Zero
            )
        }) {
            drawLayer(halfLayer)
        }

        if(sharp > 0f) {
            halfLayer.alpha = 1f
        }
    }
}

private fun Modifier.innerBlur(effect : PageEffectFrame) = composed {
    this.blurV2(effect.innerBlur)
}

private fun Modifier.outerBlur(effect : PageEffectFrame) = composed {
    this.blurV2(effect.blur)
}

private fun Modifier.scale(
    enableShader : Boolean,
    effect: PageEffectFrame
) : Modifier = composed {
    val navController = LocalNavController.current
    this.scaleMirror(
        effect.scale,
        enableShader,
        if(navController.inPredictive) {
            ScaleMirrorLowerStrategy.LAYERS
        } else {
            AnimationSpecManager.scaleMirrorLowerStrategy
        }
    )
}

@Composable
internal fun Modifier.backgroundEffect(
    enableShader : Boolean,
    background : BgEffectBackground?,
    effect: PageEffectFrame
) : Modifier = this
    // 背景色
    .let {
        when(background) {
            null -> it
            is BgEffectBackground.Image -> {
                it
                    .paint(
                        painter = BitmapPainter(background.bitmap),
                        contentScale = ContentScale.Crop
                    )
                    .background(background.mask)
            }
            is BgEffectBackground.Color -> {
                it.background(background.color)
            }
        }
    }
    // 压暗
    .mask(effect)
    // 模糊
    .outerBlur(effect)
    .graphicsLayer {
        // 透明度
        alpha = effect.alpha

        // 位移
        translationX = effect.translationPercent.x * size.width
        translationY = effect.translationPercent.y * size.height
        transformOrigin = effect.position

        // 旋转
        rotationX = effect.rotate.x
        rotationY = effect.rotate.y
        rotationZ = effect.rotate.z
    }
    // 大小
    .scale(enableShader,effect)
    // 圆角
    .clip(effect.corner)

@Composable
internal fun Modifier.foregroundEffect(
    enableShader: Boolean,
    effect: PageEffectFrame,
) : Modifier = this
    // 模糊
    .outerBlur(effect)
    .graphicsLayer {
        // 形状裁剪
        clip = true
        shape = if (effect.roll != Roll.None) {
            RollShape(effect.roll, effect.corner)
        } else {
            effect.corner
        }

        // 大小
        if(!enableShader) {
            scaleX = effect.scale
            scaleY = effect.scale
        }

        // 透明度
        alpha = effect.alpha

        // 位移
        translationX = effect.translationPercent.x * size.width
        translationY = effect.translationPercent.y * size.height
        transformOrigin = effect.position

        // 旋转
        rotationX = effect.rotate.x
        rotationY = effect.rotate.y
        rotationZ = effect.rotate.z
    }
    // 大小
    .let {
        if(enableShader) {
            it.scale(true,effect)
        } else {
            it
        }
    }
    // 压暗
    .mask(effect)

internal fun Modifier.innerEffect(
    enableShader: Boolean,
    effect: PageEffectFrame,
) : Modifier = this
    // 模糊
    .innerBlur(effect)

typealias CustomEffectModifier = (progress: Float) -> Modifier