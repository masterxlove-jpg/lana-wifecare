package com.lana.wifecare.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

object LanaSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
}

object LanaShapes {
    val small = RoundedCornerShape(12.dp)
    val medium = RoundedCornerShape(16.dp)
    val large = RoundedCornerShape(20.dp)
    val extraLarge = RoundedCornerShape(24.dp)
}

object LanaElevation {
    val none = 0.dp
    val low = 1.dp
    val medium = 2.dp
    val raised = 4.dp
}

object LanaMotion {
    const val enterMillis = 180
    const val exitMillis = 120
}
