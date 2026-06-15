package com.moneytracker.app.ui.screen.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moneytracker.app.data.entity.TransactionRecord
import com.moneytracker.app.ui.component.getIconByName
import com.moneytracker.app.ui.theme.ExpenseColor
import com.moneytracker.app.ui.theme.IncomeColor
import com.moneytracker.app.ui.viewmodel.BudgetInfo
import com.moneytracker.app.ui.viewmodel.MainViewModel
import com.moneytracker.app.util.DateUtils
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun TransactionListScreen(
    viewModel: MainViewModel,
    onNavigateToAnalysis: () -> Unit = {},
    onNavigateToAdd: () -> Unit = {},
    onNavigateToEdit: (TransactionRecord) -> Unit = {}
) {
    val allCategories by viewModel.allCategories.collectAsState()
    val thisMonthExp by viewModel.thisMonthExpense.collectAsState()
    val thisMonthInc by viewModel.thisMonthIncome.collectAsState()
    val todayExp by viewModel.todayExpense.collectAsState()
    val todayInc by viewModel.todayIncome.collectAsState()
    val todayTransactions by viewModel.todayTransactions.collectAsState()
    val budgets by viewModel.budgets.collectAsState()
    val categoryMap = remember(allCategories) { allCategories.associateBy { it.id } }
    var budgetInfos by remember { mutableStateOf(emptyList<BudgetInfo>()) }
    var deleteTarget by remember { mutableStateOf<TransactionRecord?>(null) }

    LaunchedEffect(budgets, allCategories, thisMonthExp) {
        try { budgetInfos = viewModel.getBudgetInfos() } catch (_: Exception) {}
    }

    val today = LocalDate.now()
    val ym = YearMonth.now()
    val monthBalance = thisMonthInc - thisMonthExp
    val weekday = when (today.dayOfWeek) {
        DayOfWeek.MONDAY -> "\u5468\u4e00"
        DayOfWeek.TUESDAY -> "\u5468\u4e8c"
        DayOfWeek.WEDNESDAY -> "\u5468\u4e09"
        DayOfWeek.THURSDAY -> "\u5468\u56db"
        DayOfWeek.FRIDAY -> "\u5468\u4e94"
        DayOfWeek.SATURDAY -> "\u5468\u516d"
        DayOfWeek.SUNDAY -> "\u5468\u65e5"
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item {
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "\u672c\u6708\u652f\u51fa",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "\uff08${ym.year}.${ym.monthValue}.1-${ym.monthValue}.${ym.lengthOfMonth()}\uff09",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = onNavigateToAnalysis) {
                        Icon(Icons.Default.Analytics, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("\u56fe\u8868\u5206\u6790")
                    }
                }
            }

            // Monthly expense total
            item {
                Text(
                    "\u00a5${DateUtils.formatAmount(thisMonthExp)}",
                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 36.sp),
                    fontWeight = FontWeight.Bold
                )
            }

            // Balance
            item {
                val sign = if (monthBalance >= 0) "" else "-"
                Text(
                    "\u7edf\u4f59  ${sign}\u00a5${DateUtils.formatAmount(kotlin.math.abs(monthBalance))}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (monthBalance >= 0) IncomeColor else ExpenseColor
                )
            }

            // Budget card
            item {
                Card(
                    Modifier.fillMaxWidth(),
                    RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            "\u6708\u9884\u7b97",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        if (budgetInfos.isEmpty()) {
                            Text(
                                "\u6682\u672a\u8bbe\u7f6e\u9884\u7b97\uff0c\u524d\u5f80\u300c\u6211\u7684\u300d\u9875\u9762\u8bbe\u7f6e",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            budgetInfos.take(3).forEach { info ->
                                BudgetProgressItem(info)
                                Spacer(Modifier.height(6.dp))
                            }
                        }
                    }
                }
            }

            // Today card
            item {
                Card(
                    Modifier.fillMaxWidth(),
                    RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            "\u4eca\u5929 ${today.monthValue}\u6708${today.dayOfMonth}\u65e5\uff08$weekday\uff09",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("\u652f\u51fa", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("\u00a5${DateUtils.formatAmount(todayExp)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ExpenseColor)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("\u6536\u5165", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("\u00a5${DateUtils.formatAmount(todayInc)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = IncomeColor)
                            }
                        }
                    }
                }
            }

            // Today transactions header
            item {
                Text(
                    "\u4eca\u65e5\u4ea4\u6613",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            // Today transactions list
            val sorted = todayTransactions.sortedByDescending { it.date }
            if (sorted.isEmpty()) {
                item {
                    Text(
                        "\u4eca\u5929\u8fd8\u6ca1\u6709\u8bb0\u5f55",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                items(sorted, key = { it.id }) { t ->
                    val cat = categoryMap[t.categoryId]
                    TodayTransactionItem(
                        transaction = t,
                        categoryName = cat?.name ?: "\u672a\u77e5",
                        categoryColor = cat?.color ?: 0xFF90A4AE.toInt(),
                        categoryIcon = cat?.iconName ?: "more_horiz",
                        onEdit = { onNavigateToEdit(t) },
                        onDelete = { deleteTarget = t }
                    )
                }
            }

            // Bottom spacer
            item { Spacer(Modifier.height(80.dp)) }
        }

        // Floating add button
        Button(
            onClick = onNavigateToAdd,
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp).height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.Add, null)
            Spacer(Modifier.width(8.dp))
            Text("\u70b9\u51fb\u8fd9\u91cc\u8bb0\u4e00\u7b14", fontWeight = FontWeight.Bold)
        }
    }

    // Delete dialog
    deleteTarget?.let { t ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("\u786e\u8ba4\u5220\u9664") },
            text = { Text("\u786e\u5b9a\u8981\u5220\u9664\u8fd9\u7b14\u8bb0\u5f55\u5417\uff1f") },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteTransaction(t); deleteTarget = null }) {
                    Text("\u5220\u9664", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("\u53d6\u6d88") }
            }
        )
    }
}

@Composable
private fun BudgetProgressItem(info: BudgetInfo) {
    val progressColor = when {
        info.percentage >= 1f -> ExpenseColor
        info.percentage >= 0.8f -> Color(0xFFFF9800)
        else -> MaterialTheme.colorScheme.primary
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(info.category.name, style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(48.dp))
        LinearProgressIndicator(
            progress = { info.percentage.coerceAtMost(1f) },
            modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = progressColor,
            trackColor = MaterialTheme.colorScheme.surface
        )
        Spacer(Modifier.width(8.dp))
        Text(
            "\u00a5${DateUtils.formatAmount(info.spent)}",
            style = MaterialTheme.typography.labelSmall,
            color = if (info.percentage >= 1f) ExpenseColor else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TodayTransactionItem(
    transaction: TransactionRecord,
    categoryName: String,
    categoryColor: Int,
    categoryIcon: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Column {
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                DateUtils.formatTime(transaction.date),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(48.dp)
            )
            Box(
                Modifier.size(36.dp).clip(CircleShape).background(Color(categoryColor).copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(getIconByName(categoryIcon), null, tint = Color(categoryColor), modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(categoryName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                if (!transaction.note.isNullOrBlank()) {
                    Text(
                        transaction.note,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
            Text(
                "-\u00a5${DateUtils.formatAmount(transaction.amount)}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = ExpenseColor
            )
            IconButton(onClick = onEdit, Modifier.size(28.dp)) {
                Icon(Icons.Default.Edit, "edit", tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
            }
            IconButton(onClick = onDelete, Modifier.size(28.dp)) {
                Icon(Icons.Default.Delete, "delete", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
    }
}