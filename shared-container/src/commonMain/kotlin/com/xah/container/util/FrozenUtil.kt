package com.xah.container.util

import androidx.compose.runtime.Composable

// fixme:转场时保证动画流畅，必须关闭一些录制的特效（即使画面不动，只要它还留存，就会导致缓存失效,就特别吃性能）
@Composable
fun shouldFrozenRecordEffectForSharedContainer() : Boolean {
    val registry = LocalSharedRegistrySafely.current
    if(registry?.isRunning == true) {
        return true
    }
    return false
}
