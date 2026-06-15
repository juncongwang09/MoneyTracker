package com.moneytracker.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.moneytracker.app.data.dao.BudgetDao
import com.moneytracker.app.data.dao.CategoryDao
import com.moneytracker.app.data.dao.TransactionDao
import com.moneytracker.app.data.entity.Budget
import com.moneytracker.app.data.entity.Category
import com.moneytracker.app.data.entity.TransactionRecord
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Category::class, TransactionRecord::class, Budget::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "money_tracker.db"
                )
                    .addCallback(SeedCallback())
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }

    /**
     * 首次创建数据库时插入预置分类
     */
    private class SeedCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    seedCategories(database.categoryDao())
                }
            }
        }

        private suspend fun seedCategories(dao: CategoryDao) {
            val defaultCategories = listOf(
                // ====== 支出分类 ======
                Category(name = "餐饮", type = "EXPENSE", iconName = "fastfood", color = 0xFFE57375.toInt(), sortOrder = 0, isDefault = true),
                Category(name = "交通", type = "EXPENSE", iconName = "directions_car", color = 0xFF64B5F6.toInt(), sortOrder = 1, isDefault = true),
                Category(name = "购物", type = "EXPENSE", iconName = "shopping_cart", color = 0xFF81C784.toInt(), sortOrder = 2, isDefault = true),
                Category(name = "住房", type = "EXPENSE", iconName = "home", color = 0xFFFFB74D.toInt(), sortOrder = 3, isDefault = true),
                Category(name = "娱乐", type = "EXPENSE", iconName = "sports_esports", color = 0xFFBA68C8.toInt(), sortOrder = 4, isDefault = true),
                Category(name = "医疗", type = "EXPENSE", iconName = "local_hospital", color = 0xFF4DD0E1.toInt(), sortOrder = 5, isDefault = true),
                Category(name = "教育", type = "EXPENSE", iconName = "school", color = 0xFFFFF176.toInt(), sortOrder = 6, isDefault = true),
                Category(name = "通讯", type = "EXPENSE", iconName = "phone", color = 0xFFA1887F.toInt(), sortOrder = 7, isDefault = true),
                Category(name = "其他支出", type = "EXPENSE", iconName = "more_horiz", color = 0xFF90A4AE.toInt(), sortOrder = 8, isDefault = true),
                // ====== 收入分类 ======
                Category(name = "工资", type = "INCOME", iconName = "payments", color = 0xFF4CAF50.toInt(), sortOrder = 0, isDefault = true),
                Category(name = "兼职", type = "INCOME", iconName = "work", color = 0xFF2196F3.toInt(), sortOrder = 1, isDefault = true),
                Category(name = "理财", type = "INCOME", iconName = "trending_up", color = 0xFFFF9800.toInt(), sortOrder = 2, isDefault = true),
                Category(name = "红包", type = "INCOME", iconName = "redeem", color = 0xFFF44336.toInt(), sortOrder = 3, isDefault = true),
                Category(name = "其他收入", type = "INCOME", iconName = "more_horiz", color = 0xFF78909C.toInt(), sortOrder = 4, isDefault = true),
            )
            dao.insertAll(defaultCategories)
        }
    }
}
