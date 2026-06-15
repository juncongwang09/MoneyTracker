package com.moneytracker.app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.moneytracker.app.data.entity.TransactionRecord
import kotlinx.coroutines.flow.Flow

/** 按分类汇总结果 */
data class CategorySum(
    val categoryId: Long,
    val total: Double
)

/** 按分类汇总 + 笔数（截图2 分类占比列表） */
data class CategorySumWithCount(
    val categoryId: Long,
    val total: Double,
    val count: Int
)

/** 按日汇总结果 */
data class AccountSum(
    val account: String,
    val total: Double,
    val count: Int
)

data class DailySum(
    val dayMillis: Long,
    val total: Double
)

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions WHERE date >= :startMillis AND date < :endMillis ORDER BY date DESC, createdAt DESC")
    fun getByDateRange(startMillis: Long, endMillis: Long): Flow<List<TransactionRecord>>

    @Query("SELECT * FROM transactions WHERE date >= :startMillis AND date < :endMillis ORDER BY date DESC")
    suspend fun getByDateRangeSync(startMillis: Long, endMillis: Long): List<TransactionRecord>

    @Query("""
        SELECT * FROM transactions 
        WHERE note LIKE '%' || :keyword || '%' 
           OR account LIKE '%' || :keyword || '%'
        ORDER BY date DESC
    """)
    fun search(keyword: String): Flow<List<TransactionRecord>>

    @Query("SELECT * FROM transactions WHERE categoryId = :categoryId AND date >= :startMillis AND date < :endMillis ORDER BY date DESC")
    fun getByCategoryAndDateRange(categoryId: Long, startMillis: Long, endMillis: Long): Flow<List<TransactionRecord>>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM transactions WHERE type = :type AND date >= :startMillis AND date < :endMillis")
    fun getSumByTypeAndDateRange(type: String, startMillis: Long, endMillis: Long): Flow<Double>

    @Query("SELECT categoryId, SUM(amount) as total FROM transactions WHERE type = :type AND date >= :startMillis AND date < :endMillis GROUP BY categoryId ORDER BY total DESC")
    fun getSumByCategoryAndDateRange(type: String, startMillis: Long, endMillis: Long): Flow<List<CategorySum>>

    /** 分类汇总 + 笔数（用于截图2 分类占比列表） */
    @Query("SELECT categoryId, SUM(amount) as total, COUNT(*) as count FROM transactions WHERE type = :type AND date >= :startMillis AND date < :endMillis GROUP BY categoryId ORDER BY total DESC")
    fun getSumWithCountByCategory(type: String, startMillis: Long, endMillis: Long): Flow<List<CategorySumWithCount>>

    @Query("""
        SELECT (date / 86400000 * 86400000) as dayMillis, SUM(amount) as total 
        FROM transactions 
        WHERE type = :type AND date >= :startMillis AND date < :endMillis 
        GROUP BY dayMillis 
        ORDER BY dayMillis ASC
    """)
    fun getDailySumByType(type: String, startMillis: Long, endMillis: Long): Flow<List<DailySum>>

    /** 单笔支出排行（截图2） */
    @Query("SELECT * FROM transactions WHERE type = 'EXPENSE' AND date >= :startMillis AND date < :endMillis ORDER BY amount DESC LIMIT :limit")
    fun getTopExpenses(startMillis: Long, endMillis: Long, limit: Int = 10): Flow<List<TransactionRecord>>

    /** 按账户汇总（用于账户分析） */
    @Query("SELECT COALESCE(account, '') as account, SUM(amount) as total, COUNT(*) as count FROM transactions WHERE type = :type AND date >= :startMillis AND date < :endMillis GROUP BY account ORDER BY total DESC")
    fun getSumByAccountAndDateRange(type: String, startMillis: Long, endMillis: Long): Flow<List<AccountSum>>

    @Query("SELECT DISTINCT categoryId FROM transactions WHERE type = :type ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentCategoryIds(type: String, limit: Int = 6): Flow<List<Long>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionRecord): Long

    @Update
    suspend fun update(transaction: TransactionRecord)

    @Delete
    suspend fun delete(transaction: TransactionRecord)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: Long): TransactionRecord?

    @Query("SELECT * FROM transactions ORDER BY date DESC")
    suspend fun getAllSync(): List<TransactionRecord>
}