package com.screenmirror.remotetv.smartremotecontrol.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Int.sdp: Dp
    @Composable
    get() {
        val screenWidth = LocalConfiguration.current.screenWidthDp
        val ratio = screenWidth / 300f
        return (this * ratio).dp
    }

val Int.ssp: TextUnit
    @Composable
    get() {
        val screenWidth = LocalConfiguration.current.screenWidthDp
        val ratio = screenWidth / 300f
        return (this * ratio).sp
    }
