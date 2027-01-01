package com.xah.navigation.util

import androidx.compose.runtime.Composable
import com.xah.floating.component.FloatingBackHandler
import com.xah.navigation.component.helper.NavigationBackHandler

@Composable
fun DefaultBackHandler() {
    NavigationBackHandler()
    FloatingBackHandler()
}

