package com.lana.wifecare.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.ui.graphics.vector.ImageVector

object AppRoute {
    const val DASHBOARD = "dashboard"
    const val PROFILE = "profile"
    const val CYCLE = "cycle"
    const val ANNIVERSARY = "anniversary"
    const val TOOLKIT = "toolkit"
    const val SETTINGS = "settings"
}

data class NavItem(
    val route: String,
    val label: String,
    val emoji: String,
    val iconSelected: ImageVector,
    val iconUnselected: ImageVector
)

val navItems = listOf(
    NavItem(AppRoute.DASHBOARD,   "Trang chủ", "🏠", Icons.Filled.Home,         Icons.Outlined.Home),
    NavItem(AppRoute.PROFILE,     "Vợ Yêu",    "👸", Icons.Filled.Favorite,     Icons.Outlined.FavoriteBorder),
    NavItem(AppRoute.CYCLE,       "Chu Kỳ",    "🩸", Icons.Filled.MonitorHeart, Icons.Outlined.MonitorHeart),
    NavItem(AppRoute.ANNIVERSARY, "Kỷ Niệm",   "🎉", Icons.Filled.Celebration,  Icons.Outlined.Celebration),
    NavItem(AppRoute.TOOLKIT,     "Bí Kíp",    "💌", Icons.Filled.AutoAwesome,  Icons.Outlined.AutoAwesome)
)
