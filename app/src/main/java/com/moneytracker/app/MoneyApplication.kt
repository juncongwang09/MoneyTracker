package com.moneytracker.app

import android.app.Application
import com.moneytracker.app.util.NotificationHelper

/**
 * Application 入口
 * 初始化通知渠道等全局配置
 */
class MoneyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // 创建通知渠道
        NotificationHelper.createNotificationChannel(this)
    }
}
