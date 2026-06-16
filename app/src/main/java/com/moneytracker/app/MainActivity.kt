package com.moneytracker.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import com.moneytracker.app.ui.navigation.AppNavigation
import com.moneytracker.app.ui.theme.MoneyTrackerTheme
import com.moneytracker.app.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel = ViewModelProvider(
            this,
            MainViewModel.Factory(application)
        )[MainViewModel::class.java]

        setContent {
            // 使用可爱小蜥蜴主题（动态取色已在 Theme.kt 中关闭）
            MoneyTrackerTheme {
                AppNavigation(viewModel = viewModel)
            }
        }
    }
}
