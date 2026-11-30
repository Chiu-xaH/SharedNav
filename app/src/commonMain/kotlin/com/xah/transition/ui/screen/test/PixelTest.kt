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
import com.xah.container.util.shader.PIXEL_SHADER_CODE
import com.xah.shader.skia.RuntimeShader
import com.xah.shader.skia.RuntimeShaderEffect
import org.jetbrains.compose.resources.DrawableResource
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
import kotlin.random.Random

@Composable
@Preview
fun PixelTest() {
    val randomList = remember {
        listOf(
            Res.drawable.ic_jd,
            Res.drawable.ic_xhs,
            Res.drawable.ic_amap,
            Res.drawable.ic_iqiyi,
            Res.drawable.ic_qweather,
            Res.drawable.ic_candy,
        )
    }
    var resId by remember { mutableStateOf(randomList[0]) }

    Box(modifier = Modifier.fillMaxSize()) {
        val shader = remember { RuntimeShader(PIXEL_SHADER_CODE.trimIndent()) }
        Box(modifier = Modifier.align(Alignment.Center)) {
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        shader.setFloatUniform("size", size.width,size.height)
                        renderEffect = RuntimeShaderEffect(shader)
                    }
                    .clickable {
                        resId = randomList[Random.nextInt(0,randomList.size)]
                    }
            ) {
                Image(painterResource(resId),null)
            }
        }
    }
}