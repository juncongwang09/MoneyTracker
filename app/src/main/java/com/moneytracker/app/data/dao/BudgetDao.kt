package com.moneytracker.app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.moneytracker.app.data.entity.Budget
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {

    /** 获取某月所有预算 */
    @Query("SELECT * FROM budgets WHERE month = :month")
    fun getByMonth(month: String): Flow<List<Budget>>

    /** 获取某分类某月的预算 */
    @Query("SELECT * FROM budgets WHERE categoryId = :categoryId AND month = :month")
    fun getByCategoryAndMonth(categoryId: Long, month: String): Flow<Budget?>

    /** 同步获取某分类某月的预算 */
    @Query("SELECT * FROM budgets WHERE categoryId = :categoryId AND month = :month")
    suspend fun getByCategoryAndMonthSync(categoryId: Long, month: String): Budget?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(budget: Budget): Long

    @Update
    suspend fun update(budget: Budget)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(budget: Budget): Long

    @Delete
    suspend fun delete(budget: Budget)

    @Query("DELETE FROM budgets WHERE categoryId = :categoryId AND month = :month")
    suspend fun deleteByCategoryAndMonth(categoryId: Long, month: String)
}
