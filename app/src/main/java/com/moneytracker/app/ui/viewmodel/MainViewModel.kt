package com.moneytracker.app.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.moneytracker.app.data.dao.CategorySum
import com.moneytracker.app.data.dao.CategorySumWithCount
import com.moneytracker.app.data.dao.AccountSum
import com.moneytracker.app.data.dao.DailySum
import com.moneytracker.app.data.db.AppDatabase
import com.moneytracker.app.data.entity.Budget
import com.moneytracker.app.data.entity.Category
import com.moneytracker.app.data.entity.TransactionRecord
import com.moneytracker.app.data.repository.MoneyRepository
import com.moneytracker.app.util.CsvExporter
import com.moneytracker.app.util.DateUtils
import com.moneytracker.app.util.NotificationHelper
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.FileInputStream
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

data class CategorySumInfo(val category: Category, val total: Double, val percentage: Float, val count: Int = 0)
data class BudgetInfo(val budget: Budget, val category: Category, val spent: Double, val remaining: Double, val percentage: Float)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val repository = MoneyRepository(database.categoryDao(), database.transactionDao(), database.budgetDao())
    private val errorHandler = CoroutineExceptionHandler { _, t -> Log.e("MainViewModel", "Coroutine error", t) }

    // ==================== 账户管理（SharedPreferences） ====================
    private val prefs = application.getSharedPreferences("money_prefs", Context.MODE_PRIVATE)
    private val defaultAccounts = listOf("系统账本", "现金", "银行卡", "微信", "支付宝")
    private val _accounts = MutableStateFlow(loadAccounts())
    val accounts: StateFlow<List<String>> = _accounts.asStateFlow()

    private fun loadAccounts(): List<String> {
        val saved = prefs.getString("accounts", null)
        return saved?.split(",")?.filter { it.isNotBlank() } ?: defaultAccounts
    }
    private val defaultAccountNames = setOf("\u7cfb\u7edf\u8d26\u672c", "\u73b0\u91d1", "\u94f6\u884c\u5361", "\u5fae\u4fe1", "\u652f\u4ed8\u5b9d")
    fun addAccount(name: String) {
        val cur = _accounts.value.toMutableList()
        if (name.isNotBlank() && name !in cur) {
            cur.add(name)
            prefs.edit().putString("accounts", cur.joinToString(",")).apply()
            _accounts.value = cur
        }
    }
    fun removeAccount(name: String) {
        if (name in defaultAccountNames) return
        val cur = _accounts.value.toMutableList()
        cur.remove(name)
        prefs.edit().putString("accounts", cur.joinToString(",")).apply()
        _accounts.value = cur
    }

    // ==================== 编辑模式 ====================
    private val _editingTransaction = MutableStateFlow<TransactionRecord?>(null)
    val editingTransaction: StateFlow<TransactionRecord?> = _editingTransaction.asStateFlow()
    fun setEditingTransaction(t: TransactionRecord?) { _editingTransaction.value = t }
    fun clearEditingTransaction() { _editingTransaction.value = null }

    // ==================== 分类 ====================
    val allCategories: StateFlow<List<Category>> = repository.getAllCategories().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val expenseCategories: StateFlow<List<Category>> = repository.getCategoriesByType("EXPENSE").stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val incomeCategories: StateFlow<List<Category>> = repository.getCategoriesByType("INCOME").stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ==================== 预算 ====================
    private val _currentMonth = MutableStateFlow(DateUtils.currentMonth())
    val budgets: StateFlow<List<Budget>> = _currentMonth.flatMapLatest { repository.getBudgetsByMonth(it) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ==================== 首页数据 ====================
    private val now = YearMonth.now()
    private val thisMonthStart = DateUtils.monthStartMillis(now)
    private val thisMonthEnd = DateUtils.monthEndMillis(now)
    private val todayStart = DateUtils.todayStartMillis()
    private val todayEnd = todayStart + 86400000L

    val thisMonthExpense: StateFlow<Double> = repository.getSumByTypeAndDateRange("EXPENSE", thisMonthStart, thisMonthEnd).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
    val thisMonthIncome: StateFlow<Double> = repository.getSumByTypeAndDateRange("INCOME", thisMonthStart, thisMonthEnd).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
    val todayExpense: StateFlow<Double> = repository.getSumByTypeAndDateRange("EXPENSE", todayStart, todayEnd).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
    val todayIncome: StateFlow<Double> = repository.getSumByTypeAndDateRange("INCOME", todayStart, todayEnd).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
    val todayTransactions: StateFlow<List<TransactionRecord>> = repository.getTransactionsByDateRange(todayStart, todayEnd).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    private val recentStart = DateUtils.dayStartMillis(LocalDate.now().minusDays(29))
    val recentTransactions: StateFlow<List<TransactionRecord>> = repository.getTransactionsByDateRange(recentStart, todayEnd).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ==================== 分析页 ====================
    private val _analysisStartDate = MutableStateFlow(YearMonth.now().atDay(1))
    private val _analysisEndDate = MutableStateFlow(LocalDate.now().plusDays(1))
    val analysisStartDate: StateFlow<LocalDate> = _analysisStartDate.asStateFlow()
    val analysisEndDate: StateFlow<LocalDate> = _analysisEndDate.asStateFlow()

    val analysisTransactions: StateFlow<List<TransactionRecord>> = combine(_analysisStartDate, _analysisEndDate) { s, e -> Pair(s, e) }.flatMapLatest { (s, e) -> repository.getTransactionsByDateRange(DateUtils.dayStartMillis(s), DateUtils.dayStartMillis(e)) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val expenseCategorySums: StateFlow<List<CategorySum>> = combine(_analysisStartDate, _analysisEndDate) { s, e -> Pair(s, e) }.flatMapLatest { (s, e) -> repository.getSumByCategoryAndDateRange("EXPENSE", DateUtils.dayStartMillis(s), DateUtils.dayStartMillis(e)) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val incomeCategorySums: StateFlow<List<CategorySum>> = combine(_analysisStartDate, _analysisEndDate) { s, e -> Pair(s, e) }.flatMapLatest { (s, e) -> repository.getSumByCategoryAndDateRange("INCOME", DateUtils.dayStartMillis(s), DateUtils.dayStartMillis(e)) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val expenseCategorySumWithCount: StateFlow<List<CategorySumWithCount>> = combine(_analysisStartDate, _analysisEndDate) { s, e -> Pair(s, e) }.flatMapLatest { (s, e) -> repository.getSumWithCountByCategory("EXPENSE", DateUtils.dayStartMillis(s), DateUtils.dayStartMillis(e)) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val dailyExpenses: StateFlow<List<DailySum>> = combine(_analysisStartDate, _analysisEndDate) { s, e -> Pair(s, e) }.flatMapLatest { (s, e) -> repository.getDailySumByType("EXPENSE", DateUtils.dayStartMillis(s), DateUtils.dayStartMillis(e)) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val dailyIncomes: StateFlow<List<DailySum>> = combine(_analysisStartDate, _analysisEndDate) { s, e -> Pair(s, e) }.flatMapLatest { (s, e) -> repository.getDailySumByType("INCOME", DateUtils.dayStartMillis(s), DateUtils.dayStartMillis(e)) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val analysisTotalIncome: StateFlow<Double> = combine(_analysisStartDate, _analysisEndDate) { s, e -> Pair(s, e) }.flatMapLatest { (s, e) -> repository.getSumByTypeAndDateRange("INCOME", DateUtils.dayStartMillis(s), DateUtils.dayStartMillis(e)) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
    val analysisTotalExpense: StateFlow<Double> = combine(_analysisStartDate, _analysisEndDate) { s, e -> Pair(s, e) }.flatMapLatest { (s, e) -> repository.getSumByTypeAndDateRange("EXPENSE", DateUtils.dayStartMillis(s), DateUtils.dayStartMillis(e)) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
    val expenseByAccount: StateFlow<List<AccountSum>> =
        combine(_analysisStartDate, _analysisEndDate) { s, e -> Pair(s, e) }
            .flatMapLatest { (s, e) -> repository.getSumByAccountAndDateRange("EXPENSE", DateUtils.dayStartMillis(s), DateUtils.dayStartMillis(e)) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val incomeByAccount: StateFlow<List<AccountSum>> =
        combine(_analysisStartDate, _analysisEndDate) { s, e -> Pair(s, e) }
            .flatMapLatest { (s, e) -> repository.getSumByAccountAndDateRange("INCOME", DateUtils.dayStartMillis(s), DateUtils.dayStartMillis(e)) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val topExpenses: StateFlow<List<TransactionRecord>> = combine(_analysisStartDate, _analysisEndDate) { s, e -> Pair(s, e) }.flatMapLatest { (s, e) -> repository.getTopExpenses(DateUtils.dayStartMillis(s), DateUtils.dayStartMillis(e), 10) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ==================== 操作反馈 ====================
    private val _saveSuccess = MutableStateFlow(false); val saveSuccess: StateFlow<Boolean> = _saveSuccess.asStateFlow()
    private val _exportResult = MutableStateFlow<String?>(null); val exportResult: StateFlow<String?> = _exportResult.asStateFlow()

    // ==================== 分类操作 ====================
    fun addCategory(cat: Category) { viewModelScope.launch(Dispatchers.IO + errorHandler) { repository.insertCategory(cat) } }
    fun updateCategory(cat: Category) { viewModelScope.launch(Dispatchers.IO + errorHandler) { repository.updateCategory(cat) } }
    fun deleteCategory(cat: Category) { viewModelScope.launch(Dispatchers.IO + errorHandler) { repository.deleteCategory(cat) } }

    // ==================== 交易操作（新增 + 编辑） ====================
    fun saveTransaction(
        id: Long? = null, amount: Double, type: String, categoryId: Long,
        account: String?, note: String?, date: LocalDate, time: LocalTime = LocalTime.now()
    ) {
        viewModelScope.launch(Dispatchers.IO + errorHandler) {
            try {
                val millis = DateUtils.dateTimeToMillis(date, time)
                if (id != null) {
                    val existing = repository.getTransactionById(id)
                    if (existing != null) repository.updateTransaction(existing.copy(amount = amount, type = type, categoryId = categoryId, account = account, note = note, date = millis))
                } else {
                    repository.insertTransaction(TransactionRecord(amount = amount, type = type, categoryId = categoryId, account = account, note = note, date = millis))
                }
                _saveSuccess.value = true
                if (type == "EXPENSE") checkBudgetAlert(categoryId)
            } catch (e: Exception) { Log.e("MainViewModel", "saveTransaction error", e) }
        }
    }

    fun deleteTransaction(t: TransactionRecord) { viewModelScope.launch(Dispatchers.IO + errorHandler) { repository.deleteTransaction(t) } }
    fun resetSaveSuccess() { _saveSuccess.value = false }

    // ==================== 预算操作 ====================
    fun setBudget(categoryId: Long, monthlyLimit: Double) { viewModelScope.launch(Dispatchers.IO + errorHandler) { repository.upsertBudget(Budget(categoryId = categoryId, monthlyLimit = monthlyLimit, month = _currentMonth.value)) } }
    fun deleteBudget(b: Budget) { viewModelScope.launch(Dispatchers.IO + errorHandler) { repository.deleteBudget(b) } }

    private suspend fun checkBudgetAlert(categoryId: Long) {
        try {
            val ctx = getApplication<Application>(); val month = _currentMonth.value
            val bd = withContext(Dispatchers.IO) { database.budgetDao().getByCategoryAndMonthSync(categoryId, month) } ?: return
            val cat = repository.getCategoryById(categoryId) ?: return
            val spent = withContext(Dispatchers.IO) { database.transactionDao().getByDateRangeSync(thisMonthStart, thisMonthEnd).filter { it.categoryId == categoryId && it.type == "EXPENSE" }.sumOf { it.amount } }
            NotificationHelper.sendBudgetAlert(ctx, cat.name, spent, bd.monthlyLimit)
        } catch (e: Exception) { Log.e("MainViewModel", "checkBudgetAlert error", e) }
    }

    // ==================== 分析页日期 ====================
    fun setAnalysisDateRange(s: LocalDate, e: LocalDate) { _analysisStartDate.value = s; _analysisEndDate.value = e.plusDays(1) }
    fun setAnalysisThisWeek() { _analysisStartDate.value = DateUtils.thisWeekMonday(); _analysisEndDate.value = LocalDate.now().plusDays(1) }
    fun setAnalysisThisMonth() { _analysisStartDate.value = YearMonth.now().atDay(1); _analysisEndDate.value = LocalDate.now().plusDays(1) }
    fun setAnalysisThisYear() { _analysisStartDate.value = DateUtils.thisYearStart(); _analysisEndDate.value = LocalDate.now().plusDays(1) }
    fun setAnalysisLastMonth() { val lm = YearMonth.now().minusMonths(1); _analysisStartDate.value = lm.atDay(1); _analysisEndDate.value = lm.plusMonths(1).atDay(1) }
    fun setAnalysisLast30Days() { _analysisStartDate.value = LocalDate.now().minusDays(29); _analysisEndDate.value = LocalDate.now().plusDays(1) }

    // ==================== 工具 ====================
    fun getCategorySumInfos(sums: List<CategorySum>, cats: List<Category>): List<CategorySumInfo> {
        val total = sums.sumOf { it.total }; val m = cats.associateBy { it.id }
        return sums.map { cs -> CategorySumInfo(m[cs.categoryId] ?: Category(0, "未知", "EXPENSE", "more_horiz", 0xFF90A4AE.toInt()), cs.total, if (total > 0) (cs.total / total).toFloat() else 0f) }
    }
    fun getCategorySumInfoWithCount(sums: List<CategorySumWithCount>, cats: List<Category>): List<CategorySumInfo> {
        val total = sums.sumOf { it.total }; val m = cats.associateBy { it.id }
        return sums.map { cs -> CategorySumInfo(m[cs.categoryId] ?: Category(0, "未知", "EXPENSE", "more_horiz", 0xFF90A4AE.toInt()), cs.total, if (total > 0) (cs.total / total).toFloat() else 0f, cs.count) }
    }
    suspend fun getBudgetInfos(): List<BudgetInfo> {
        return try {
            val month = _currentMonth.value; val ms = DateUtils.monthStartMillis(DateUtils.parseMonth(month)); val me = DateUtils.monthEndMillis(DateUtils.parseMonth(month))
            val bl = budgets.value; val cm = allCategories.value.associateBy { it.id }
            bl.mapNotNull { b -> val c = cm[b.categoryId] ?: return@mapNotNull null; val sp = withContext(Dispatchers.IO) { database.transactionDao().getByDateRangeSync(ms, me).filter { it.categoryId == b.categoryId && it.type == "EXPENSE" }.sumOf { it.amount } }; BudgetInfo(b, c, sp, (b.monthlyLimit - sp).coerceAtLeast(0.0), if (b.monthlyLimit > 0) (sp / b.monthlyLimit).toFloat().coerceAtMost(1.5f) else 0f) }
        } catch (e: Exception) { Log.e("MainViewModel", "getBudgetInfos error", e); emptyList() }
    }

    // ==================== 导出备份 ====================
    fun exportCsv(uri: Uri) { viewModelScope.launch(Dispatchers.IO + errorHandler) { try { _exportResult.value = if (CsvExporter.exportToCsv(getApplication(), uri, repository.getAllTransactionsSync(), allCategories.value)) "导出成功" else "导出失败" } catch (e: Exception) { _exportResult.value = "导出失败: ${e.message}" } } }
    fun backupDatabase(uri: Uri) { viewModelScope.launch(Dispatchers.IO + errorHandler) { try { val f = getApplication<Application>().getDatabasePath("money_tracker.db"); if (f.exists()) { getApplication<Application>().contentResolver.openOutputStream(uri)?.use { o -> FileInputStream(f).use { it.copyTo(o) } }; _exportResult.value = "备份成功" } else _exportResult.value = "数据库文件不存在" } catch (e: Exception) { _exportResult.value = "备份失败: ${e.message}" } } }
    fun restoreDatabase(uri: Uri) { viewModelScope.launch(Dispatchers.IO + errorHandler) { try { getApplication<Application>().contentResolver.openInputStream(uri)?.use { i -> FileOutputStream(getApplication<Application>().getDatabasePath("money_tracker.db")).use { i.copyTo(it) } }; _exportResult.value = "恢复成功，请重启应用" } catch (e: Exception) { _exportResult.value = "恢复失败: ${e.message}" } } }
    fun clearExportResult() { _exportResult.value = null }

    class Factory(private val app: Application) : ViewModelProvider.Factory { @Suppress("UNCHECKED_CAST") override fun <T : ViewModel> create(c: Class<T>): T = if (c.isAssignableFrom(MainViewModel::class.java)) MainViewModel(app) as T else throw IllegalArgumentException() }
}