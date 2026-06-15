package com.moneytracker.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * 底部导航页面定义
 */
sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object Add : Screen("add", "记账", Icons.Default.Add)
    data object List : Screen("list", "明细", Icons.Default.List)
    data object Analysis : Screen("analysis", "分析", Icons.Default.Analytics)
    data object Settings : Screen("settings", "我的", Icons.Default.Person)

    companion object {
        val bottomNavItems = listOf(Add, List, Analysis, Settings)
    }
}
