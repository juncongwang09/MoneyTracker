package com.moneytracker.app.data.repository

import com.moneytracker.app.data.dao.BudgetDao
import com.moneytracker.app.data.dao.CategoryDao
import com.moneytracker.app.data.dao.CategorySum
import com.moneytracker.app.data.dao.CategorySumWithCount
import com.moneytracker.app.data.dao.AccountSum
import com.moneytracker.app.data.dao.DailySum
import com.moneytracker.app.data.dao.TransactionDao
import com.moneytracker.app.data.entity.Budget
import com.moneytracker.app.data.entity.Category
import com.moneytracker.app.data.entity.TransactionRecord
import kotlinx.coroutines.flow.Flow

class MoneyRepository(
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao
) {
    // ==================== 分类 ====================
    fun getAllCategories(): Flow<List<Category>> = categoryDao.getAll()
    fun getCategoriesByType(type: String): Flow<List<Category>> = categoryDao.getByType(type)
    suspend fun getCategoryById(id: Long): Category? = categoryDao.getById(id)
    suspend fun insertCategory(category: Category): Long = categoryDao.insert(category)
    suspend fun updateCategory(category: Category) = categoryDao.update(category)
    suspend fun deleteCategory(category: Category) = categoryDao.delete(category)

    // ==================== 交易记录 ====================
    fun getTransactionsByDateRange(startMillis: Long, endMillis: Long): Flow<List<TransactionRecord>> =
        transactionDao.getByDateRange(startMillis, endMillis)

    suspend fun getTransactionsByDateRangeSync(startMillis: Long, endMillis: Long): List<TransactionRecord> =
        transactionDao.getByDateRangeSync(startMillis, endMillis)

    fun searchTransactions(keyword: String): Flow<List<TransactionRecord>> =
        transactionDao.search(keyword)

    fun getSumByTypeAndDateRange(type: String, startMillis: Long, endMillis: Long): Flow<Double> =
        transactionDao.getSumByTypeAndDateRange(type, startMillis, endMillis)

    fun getSumByCategoryAndDateRange(type: String, startMillis: Long, endMillis: Long): Flow<List<CategorySum>> =
        transactionDao.getSumByCategoryAndDateRange(type, startMillis, endMillis)

    fun getSumWithCountByCategory(type: String, startMillis: Long, endMillis: Long): Flow<List<CategorySumWithCount>> =
        transactionDao.getSumWithCountByCategory(type, startMillis, endMillis)

    fun getSumByAccountAndDateRange(type: String, startMillis: Long, endMillis: Long): Flow<List<AccountSum>> =
        transactionDao.getSumByAccountAndDateRange(type, startMillis, endMillis)

    fun getDailySumByType(type: String, startMillis: Long, endMillis: Long): Flow<List<DailySum>> =
        transactionDao.getDailySumByType(type, startMillis, endMillis)

    fun getTopExpenses(startMillis: Long, endMillis: Long, limit: Int = 10): Flow<List<TransactionRecord>> =
        transactionDao.getTopExpenses(startMillis, endMillis, limit)

    fun getRecentCategoryIds(type: String, limit: Int = 6): Flow<List<Long>> =
        transactionDao.getRecentCategoryIds(type, limit)

    suspend fun insertTransaction(transaction: TransactionRecord): Long =
        transactionDao.insert(transaction)

    suspend fun updateTransaction(transaction: TransactionRecord) =
        transactionDao.update(transaction)

    suspend fun deleteTransaction(transaction: TransactionRecord) =
        transactionDao.delete(transaction)

    suspend fun deleteTransactionById(id: Long) =
        transactionDao.deleteById(id)

    suspend fun getTransactionById(id: Long): TransactionRecord? =
        transactionDao.getById(id)

    suspend fun getAllTransactionsSync(): List<TransactionRecord> =
        transactionDao.getAllSync()

    // ==================== 预算 ====================
    fun getBudgetsByMonth(month: String): Flow<List<Budget>> =
        budgetDao.getByMonth(month)

    fun getBudgetByCategoryAndMonth(categoryId: Long, month: String): Flow<Budget?> =
        budgetDao.getByCategoryAndMonth(categoryId, month)

    suspend fun upsertBudget(budget: Budget): Long =
        budgetDao.upsert(budget)

    suspend fun deleteBudget(budget: Budget) =
        budgetDao.delete(budget)

    suspend fun getBudgetByCategoryAndMonthSync(categoryId: Long, month: String): Budget? =
        budgetDao.getByCategoryAndMonthSync(categoryId, month)
}