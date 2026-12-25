package com.sharednav.common.modifier

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import com.sharednav.common.helper.EnableHelper
import com.sharednav.common.manager.AnimationSpecManager
import com.xah.shader.skia.RuntimeShader
import com.xah.shader.skia.RuntimeShaderEffect
import kotlin.math.ceil

/**
 * @param SCALE 效果不好，足够简单所以性能好
 * @param LAYERS 本质上通过画3*3画幅实现，所以性能不是那么好，谨慎使用
 */
enum class ScaleMirrorLowerStrategy {
    SCALE,LAYERS
}

/**
 * @param lowerStrategy 如果Shader不可用或@param useShader为false，则降级策略为
 */
fun Modifier.scaleMirror(
    scale: Float,
    useShader : Boolean = EnableHelper.canShader,
    lowerStrategy : ScaleMirrorLowerStrategy = AnimationSpecManager.scaleMirrorLowerStrategy
): Modifier =
    if(scale == 1f) {
        this
    } else if(!useShader || !EnableHelper.canShader) {
        when(lowerStrategy) {
            ScaleMirrorLowerStrategy.SCALE -> this.scale(scale)
            ScaleMirrorLowerStrategy.LAYERS -> this.lowerScaleMirror(scale)
        }
    } else {
        this.shaderScaleMirror(scale)
    }


private fun Modifier.shaderScaleMirror(
    scale: Float,
): Modifier =
    if(scale == 1f || !EnableHelper.canShader) {
        this
    } else {
        composed {
            // 绘制面
            var rect by remember { mutableStateOf<Rect?>(null) }
            this
                .graphicsLayer {
                    rect?.let { r ->
                        val runtimeShader = RuntimeShader(SHADER_CODE.trimIndent())
                        runtimeShader.setFloatUniform("size", r.width, r.height)
                        runtimeShader.setFloatUniform("scale", scale)

                        renderEffect = RuntimeShaderEffect(runtimeShader, "content")
                    }
                }
                .onGloballyPositioned { layoutCoordinates ->
                    val pos = layoutCoordinates.positionInWindow()
                    val size = layoutCoordinates.size
                    rect = Rect(
                        pos.x,
                        pos.y,
                        pos.x + size.width,
                        pos.y + size.height
                    )
                }
        }
    }

/**
 * 不使用着色器的镜像缩放
 *
 * 本质上通过画3*3画幅实现，所以性能不是那么好，谨慎使用
 */
private fun Modifier.lowerScaleMirror(
    scale: Float
): Modifier =
    if(scale == 1f) {
        this
    }  else {
        composed {
            val layer = rememberGraphicsLayer()
            this.drawWithContent {
                layer.record {
                    this@drawWithContent.drawContent()
                }

                val source = layer.size
                if(source.width <= 0 || source.height <= 0) {
                    return@drawWithContent
                }

                val tileWidth = size.width * scale
                val tileHeight = size.height * scale
                val left = (size.width - tileWidth) / 2f
                val top = (size.height - tileHeight) / 2f
                val baseX = size.width / source.width
                val baseY = size.height / source.height
                val tileCount = if(scale >= 1f) {
                    0
                } else {
                    ceil((1f - scale) / (2f * scale)).toInt().coerceAtLeast(1)
                }

                for (xi in -tileCount..tileCount) {
                    for (yi in -tileCount..tileCount) {
                        val tileLeft = left + xi * tileWidth
                        val tileTop = top + yi * tileHeight
                        val clipLeft = tileLeft.coerceAtLeast(0f)
                        val clipTop = tileTop.coerceAtLeast(0f)
                        val clipRight = (tileLeft + tileWidth).coerceAtMost(size.width)
                        val clipBottom = (tileTop + tileHeight).coerceAtMost(size.height)
                        if(clipRight <= clipLeft || clipBottom <= clipTop) {
                            continue
                        }

                        val flipX = xi % 2 != 0
                        val flipY = yi % 2 != 0
                        val scaleX = (if(flipX) -1f else 1f) * scale * baseX
                        val scaleY = (if(flipY) -1f else 1f) * scale * baseY
                        val destX = if(flipX) tileLeft + tileWidth else tileLeft
                        val destY = if(flipY) tileTop + tileHeight else tileTop

                        clipRect(clipLeft, clipTop, clipRight, clipBottom) {
                            translate(destX, destY) {
                                scale(scaleX, scaleY, pivot = Offset.Zero) {
                                    drawLayer(layer)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

private fun Modifier.scale(
    scale: Float
) : Modifier = this.drawWithContent {
    withTransform({
        scale(
            scaleX = scale,
            scaleY = scale,
            pivot = Offset(size.width / 2f, size.height / 2f)
        )
    }) {
        this@drawWithContent.drawContent()
    }
}

// 改进版 by Claude，无缝隙
private const val SHADER_CODE = """
    uniform shader content;
    uniform float2 size;
    uniform float scale;

    float mirrorFold(float v, float maxVal) {
        float period = 2.0 * maxVal;
        v = abs(v);
        v = mod(v, period);
        if (v > maxVal) v = period - v;
        return v;
    }

    half4 main(float2 fragCoord) {
        float2 center = size * 0.5;
        float2 offset = fragCoord - center;

        // 缩放
        float2 sampleCoord = center + offset / scale;

        // 镜面折叠
        sampleCoord.x = mirrorFold(sampleCoord.x, size.x);
        sampleCoord.y = mirrorFold(sampleCoord.y, size.y);

        // 收缩半像素，防止浮点误差导致边缘双线性采样混入透明像素
        sampleCoord = clamp(sampleCoord, float2(0.5), size - float2(0.5));

        return content.eval(sampleCoord);
    }
"""
