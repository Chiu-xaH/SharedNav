package com.xah.transition.ui.screen.test

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.xah.shader.skia.RuntimeShader
import com.xah.shader.skia.RuntimeShaderEffect
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import sharednav.app.generated.resources.Res
import sharednav.app.generated.resources.ic_amap
import sharednav.app.generated.resources.ic_candy
import sharednav.app.generated.resources.ic_github
import sharednav.app.generated.resources.ic_iqiyi
import sharednav.app.generated.resources.ic_jd
import sharednav.app.generated.resources.ic_qweather
import sharednav.app.generated.resources.ic_xhs

// 底部
val shaderBottom = """
    uniform shader content;
    uniform float2 size;
    uniform float stretch;

    half4 main(float2 coord) {
        float y = clamp(coord.y, 0.0, size.y + stretch);
        float t = y / size.y;
        float k = stretch / size.y;
        float sourceY = size.y * (2.0 * t / (1.0 + sqrt(1.0 + 4.0 * k * t)));
        return content.eval(float2(coord.x, sourceY));
    }
""".trimIndent()

// 右侧：左侧固定，向右拉伸
val shaderEnd = """
    uniform shader content;
    uniform float2 size;
    uniform float stretch;

    half4 main(float2 coord) {
        float x = clamp(coord.x, 0.0, size.x + stretch);
        float t = x / size.x;
        float k = stretch / size.x;
        float sourceX = size.x * (2.0 * t / (1.0 + sqrt(1.0 + 4.0 * k * t)));
        return content.eval(float2(sourceX, coord.y));
    }
""".trimIndent()

// 左侧：右侧固定，向左拉伸
val shaderStart = """
    uniform shader content;
    uniform float2 size;
    uniform float stretch;

    half4 main(float2 coord) {
        float x = clamp(coord.x, 0.0, size.x + stretch);
        float t = (size.x + stretch - x) / size.x;
        float k = stretch / size.x;
        float sourceX = size.x * (2.0 * t / (1.0 + sqrt(1.0 + 4.0 * k * t)));
        return content.eval(float2(size.x - sourceX, coord.y));
    }
""".trimIndent()

// 顶部：底部固定，向上拉伸
val shaderTop = """
    uniform shader content;
    uniform float2 size;
    uniform float stretch;

    half4 main(float2 coord) {
        float y = clamp(coord.y, 0.0, size.y + stretch);
        float t = (size.y + stretch - y) / size.y;
        float k = stretch / size.y;
        float sourceY = size.y * (2.0 * t / (1.0 + sqrt(1.0 + 4.0 * k * t)));
        return content.eval(float2(coord.x, size.y - sourceY));
    }
""".trimIndent()

@Composable
@Preview
fun StrenchTest() {
    var show by remember { mutableStateOf(false) }
    val animation by animateFloatAsState(
        if(show) 0f else 300f
    )
    Box(modifier = Modifier.fillMaxSize()) {
        val shader = remember { RuntimeShader(shaderBottom) }
        Box(modifier = Modifier.align(Alignment.Center)) {
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        shader.setFloatUniform("size", size.width,size.height)
                        shader.setFloatUniform("stretch", animation)
                        renderEffect = RuntimeShaderEffect(shader)
                    }
                    .clickable {
                        show = !show
                    }
            ) {
                Image(painterResource(Res.drawable.ic_jd),null)
            }
        }
    }
}