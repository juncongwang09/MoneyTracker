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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.moneytracker.app.ui.component.CuteLizard
import com.moneytracker.app.ui.component.getIconByName
import com.moneytracker.app.ui.theme.DesertSand
import com.moneytracker.app.ui.theme.ExpenseColor
import com.moneytracker.app.ui.theme.IncomeColor
import com.moneytracker.app.ui.viewmodel.BudgetInfo
import com.moneytracker.app.ui.viewmodel.MainViewModel
import com.moneytracker.app.util.DateUtils
import java.time.DayOfWeek
import java.time.LocalDate

@Composable
fun TransactionListScreen(viewModel: MainViewModel, onNavigateToAnalysis: () -> Unit = {}, onNavigateToAdd: () -> Unit = {}, onNavigateToEdit: (TransactionRecord) -> Unit = {}) {
    val allCategories by viewModel.allCategories.collectAsState()
    val thisMonthExp by viewModel.thisMonthExpense.collectAsState()
    val thisMonthInc by viewModel.thisMonthIncome.collectAsState()
    val recentTransactions by viewModel.recentTransactions.collectAsState()
    val budgets by viewModel.budgets.collectAsState()
    val categoryMap = remember(allCategories) { allCategories.associateBy { it.id } }
    var budgetInfos by remember { mutableStateOf(emptyList<BudgetInfo>()) }
    var totalBudget by remember { mutableStateOf(0.0) }
    var deleteTarget by remember { mutableStateOf<TransactionRecord?>(null) }
    LaunchedEffect(budgets, allCategories, thisMonthExp) { try { budgetInfos = viewModel.getBudgetInfos(); totalBudget = budgetInfos.fold(0.0) { acc, info -> acc + info.budget.monthlyLimit } } catch (_: Exception) {} }
    val today = LocalDate.now()
    val monthBalance = thisMonthInc - thisMonthExp
    val groupedTransactions = remember(recentTransactions) { recentTransactions.groupBy { DateUtils.millisToLocalDate(it.date) }.toSortedMap(compareByDescending { it }) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { Spacer(Modifier.height(8.dp)); Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("\u660e\u7ec6", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold); IconButton(onClick = onNavigateToAnalysis) { Icon(Icons.Default.Analytics, contentDescription = "\u5206\u6790", tint = MaterialTheme.colorScheme.primary) } } }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))) { Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) { Text("\u672c\u6708\u652f\u51fa", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant); Spacer(Modifier.height(4.dp)); Text("\u00a5${DateUtils.formatAmount(thisMonthExp)}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = ExpenseColor) } }
                    Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD))) { Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) { Text("\u672c\u6708\u6536\u5165", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant); Spacer(Modifier.height(4.dp)); Text("\u00a5${DateUtils.formatAmount(thisMonthInc)}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = IncomeColor) } }
                }
            }
            if (budgetInfos.isNotEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(Modifier.padding(16.dp)) {
                            Text("\u9884\u7b97\u6982\u89c8", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))) {
                                    Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("\u603b\u9884\u7b97", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Spacer(Modifier.height(2.dp))
                                        Text("\u00a5${DateUtils.formatAmount(totalBudget)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = ExpenseColor.copy(alpha = 0.1f))) {
                                    Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("\u603b\u82b1\u8d39", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Spacer(Modifier.height(2.dp))
                                        Text("\u00a5${DateUtils.formatAmount(thisMonthExp)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ExpenseColor)
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text("\u5404\u9879\u9884\u7b97", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            budgetInfos.forEach { info -> BudgetDetailItem(info); Spacer(Modifier.height(8.dp)) }
                        }
                    }
                }
            }
            item { Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))) { Row(Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("\u672c\u6708\u7ed3\u4f59", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant); Text("\u00a5${DateUtils.formatAmount(monthBalance)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (monthBalance >= 0) IncomeColor else ExpenseColor) } } } }
            if (groupedTransactions.isEmpty()) { item { Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) { Column(Modifier.padding(32.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) { CuteLizard(size = 56.dp); Spacer(Modifier.height(8.dp)); Text("\u8fd8\u6ca1\u6709\u8bb0\u5f55\u54e6\uff0c\u5feb\u6765\u8bb0\u4e00\u7b14\u5427\uff01", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center) } } } }
            else { groupedTransactions.forEach { (date, transactions) ->
                val isToday = date == today
                val weekday = when (date.dayOfWeek) { DayOfWeek.MONDAY -> "\u5468\u4e00"; DayOfWeek.TUESDAY -> "\u5468\u4e8c"; DayOfWeek.WEDNESDAY -> "\u5468\u4e09"; DayOfWeek.THURSDAY -> "\u5468\u56db"; DayOfWeek.FRIDAY -> "\u5468\u4e94"; DayOfWeek.SATURDAY -> "\u5468\u516d"; DayOfWeek.SUNDAY -> "\u5468\u65e5" }
                val dayExp = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
                val dayInc = transactions.filter { it.type == "INCOME" }.sumOf { it.amount }
                item { Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = if (isToday) Color(0xFFFFF3CD).copy(alpha = 0.7f) else MaterialTheme.colorScheme.surface)) { Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Row(verticalAlignment = Alignment.CenterVertically) { if (isToday) { CuteLizard(size = 28.dp); Spacer(Modifier.width(6.dp)) }; Text("${date.monthValue}\u6708${date.dayOfMonth}\u65e5 $weekday${if (isToday) " \u00b7 \u4eca\u65e5" else ""}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold) }; Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) { if (dayExp > 0) Text("-\u00a5${DateUtils.formatAmount(dayExp)}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = ExpenseColor); if (dayInc > 0) Text("+\u00a5${DateUtils.formatAmount(dayInc)}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = IncomeColor) } } } }
                items(transactions, key = { it.id }) { t -> val cat = categoryMap[t.categoryId]; val isIncome = t.type == "INCOME"; TransactionItem(transaction = t, categoryName = cat?.name ?: "\u672a\u77e5", categoryColor = cat?.color ?: 0xFF90A4AE.toInt(), categoryIcon = cat?.iconName ?: "more_horiz", isIncome = isIncome, onEdit = { onNavigateToEdit(t) }, onDelete = { deleteTarget = t }) }
            } }
            item { Spacer(Modifier.height(80.dp)) }
        }
        Button(onClick = onNavigateToAdd, modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp).height(56.dp), shape = RoundedCornerShape(28.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) { Icon(Icons.Default.Add, null, tint = MaterialTheme.colorScheme.onPrimary); Spacer(Modifier.width(8.dp)); Text("\u70b9\u51fb\u8fd9\u91cc\u8bb0\u4e00\u7b14", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
    }
    deleteTarget?.let { t -> AlertDialog(onDismissRequest = { deleteTarget = null }, title = { Text("\u786e\u8ba4\u5220\u9664") }, text = { Text("\u786e\u5b9a\u8981\u5220\u9664\u8fd9\u7b14\u8bb0\u5f55\u5417\uff1f") }, confirmButton = { TextButton(onClick = { viewModel.deleteTransaction(t); deleteTarget = null }) { Text("\u5220\u9664", color = MaterialTheme.colorScheme.error) } }, dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("\u53d6\u6d88") } }) }
}

@Composable private fun BudgetDetailItem(info: BudgetInfo) {
    val progressColor = when { info.percentage >= 1f -> ExpenseColor; info.percentage >= 0.8f -> Color(0xFFFFB300); else -> MaterialTheme.colorScheme.primary }
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) {
        Column(Modifier.padding(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(28.dp).clip(CircleShape).background(Color(info.category.color).copy(alpha = 0.15f)), contentAlignment = Alignment.Center) { Icon(getIconByName(info.category.iconName), null, tint = Color(info.category.color), modifier = Modifier.size(16.dp)) }
                    Spacer(Modifier.width(8.dp))
                    Text(info.category.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("\u00a5${DateUtils.formatAmount(info.spent)} / \u00a5${DateUtils.formatAmount(info.budget.monthlyLimit)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(progress = { info.percentage.coerceAtMost(1f) }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)), color = progressColor, trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (info.remaining > 0) "\u5269\u4f59 \u00a5${DateUtils.formatAmount(info.remaining)}" else "\u5df2\u8d85\u652f \u00a5${DateUtils.formatAmount(info.spent - info.budget.monthlyLimit)}", style = MaterialTheme.typography.labelSmall, color = if (info.percentage >= 1f) ExpenseColor else MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${(info.percentage * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = progressColor)
            }
        }
    }
}

@Composable private fun TransactionItem(transaction: TransactionRecord, categoryName: String, categoryColor: Int, categoryIcon: String, isIncome: Boolean, onEdit: () -> Unit, onDelete: () -> Unit) {
    val barColor = if (isIncome) IncomeColor else ExpenseColor
    Card(modifier = Modifier.fillMaxWidth().clickable { onEdit() }, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Row(Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.width(4.dp).height(60.dp).background(barColor))
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(DateUtils.formatTime(transaction.date), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(48.dp))
                Box(Modifier.size(36.dp).clip(CircleShape).background(Color(categoryColor).copy(alpha = 0.15f)), contentAlignment = Alignment.Center) { Icon(getIconByName(categoryIcon), null, tint = Color(categoryColor), modifier = Modifier.size(20.dp)) }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) { Text(categoryName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium); if (!transaction.note.isNullOrBlank()) Text(transaction.note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1) }
                Text("${if (isIncome) "+" else "-"}\u00a5${DateUtils.formatAmount(transaction.amount)}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = barColor)
                IconButton(onClick = onEdit, Modifier.size(28.dp)) { Icon(Icons.Default.Edit, "edit", tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), modifier = Modifier.size(16.dp)) }
                IconButton(onClick = onDelete, Modifier.size(28.dp)) { Icon(Icons.Default.Delete, "delete", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(16.dp)) }
            }
        }
    }
}
