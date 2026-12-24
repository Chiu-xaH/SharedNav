package com.xah.navigation.util

import androidx.compose.runtime.Composable
import com.xah.container.util.shouldFrozenRecordEffectForSharedContainer
import com.xah.floating.util.shouldFrozenRecordEffectForFloatingWindow

// fixme:转场时保证动画流畅，必须关闭一些录制的特效（即使画面不动，只要它还留存，就会导致缓存失效,就特别吃性能）
@Composable
fun shouldFrozenRecordEffect() : Boolean {
    val navController = LocalNavControllerSafely.current
    val destination = LocalNavStackEntry.current

    if(navController?.previousIsAlive == true && navController.current != destination) {
        return true
    }
    if(navController?.isTransitioning == true) {
        return true
    }
    if(shouldFrozenRecordEffectForFloatingWindow()) {
        return true
    }
    if(shouldFrozenRecordEffectForSharedContainer()) {
        return true
    }
    return false
}