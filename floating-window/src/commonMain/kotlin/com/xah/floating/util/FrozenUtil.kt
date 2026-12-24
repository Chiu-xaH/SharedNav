package com.xah.floating.util

import androidx.compose.runtime.Composable
import com.xah.container.util.shouldFrozenRecordEffectForSharedContainer

// fixme:转场时保证动画流畅，必须关闭一些录制的特效（即使画面不动，只要它还留存，就会导致缓存失效,就特别吃性能）
@Composable
fun shouldFrozenRecordEffectForFloatingWindow() : Boolean {
    val floatingController = LocalFloatingControllerSafely.current
    if(floatingController?.isRunning == true) {
        return true
    }
    return shouldFrozenRecordEffectForSharedContainer()
}
