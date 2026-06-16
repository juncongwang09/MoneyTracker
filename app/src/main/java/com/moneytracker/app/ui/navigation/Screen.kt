package com.moneytracker.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Face
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * 底部导航页面定义
 * 图标使用可爱风格：记账(✏️), 明细(📋), 分析(📊), 我的(😊)
 */
sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object Add : Screen("add", "\u8bb0\u8d26", Icons.Default.Create)
    data object List : Screen("list", "\u660e\u7ec6", Icons.Default.List)
    data object Analysis : Screen("analysis", "\u5206\u6790", Icons.Default.BarChart)
    data object Settings : Screen("settings", "\u6211\u7684", Icons.Default.Face)

    companion object {
        val bottomNavItems = listOf(Add, List, Analysis, Settings)
    }
}
