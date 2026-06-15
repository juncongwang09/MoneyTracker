package com.moneytracker.app.ui.screen.analysis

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moneytracker.app.ui.component.BarChart
import com.moneytracker.app.ui.component.DateRangeSelector
import com.moneytracker.app.ui.component.PieChart
import com.moneytracker.app.ui.component.getIconByName
import com.moneytracker.app.ui.theme.ExpenseColor
import com.moneytracker.app.ui.theme.IncomeColor
import com.moneytracker.app.data.dao.AccountSum
import com.moneytracker.app.ui.viewmodel.CategorySumInfo
import com.moneytracker.app.ui.viewmodel.MainViewModel
import com.moneytracker.app.util.DateUtils

/**
 * 分析页 — 截图2 + 截图3 完全重写
 * 周/月/年/自定义选项卡 + 汇总 + 图表 + 分类占比列表 + 单笔排行
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalysisScreen(viewModel: MainViewModel) {
    val startDate by viewModel.analysisStartDate.collectAsState()
    val endDate by viewModel.analysisEndDate.collectAsState()
    val totalIncome by viewModel.analysisTotalIncome.collectAsState()
    val totalExpense by viewModel.analysisTotalExpense.collectAsState()
    val expenseCategorySums by viewModel.expenseCategorySums.collectAsState()
    val incomeCategorySums by viewModel.incomeCategorySums.collectAsState()
    val expenseSumWithCount by viewModel.expenseCategorySumWithCount.collectAsState()
    val dailyExpenses by viewModel.dailyExpenses.collectAsState()
    val dailyIncomes by viewModel.dailyIncomes.collectAsState()
    val topExpenses by viewModel.topExpenses.collectAsState()
    val expenseByAccount by viewModel.expenseByAccount.collectAsState()
    val incomeByAccount by viewModel.incomeByAccount.collectAsState()
    val allCategories by viewModel.allCategories.collectAsState()

    // 0=支出, 1=收入
    var chartType by remember { mutableIntStateOf(0) }
    // 0=周, 1=月, 2=年, 3=自定义
    var periodType by remember { mutableIntStateOf(1) }
    var showCustomDate by remember { mutableStateOf(false) }

    val balance = totalIncome - totalExpense
    val categoryMap = remember(allCategories) { allCategories.associateBy { it.id } }

    // 构建分类信息
    val expenseCategorySumInfos = remember(expenseCategorySums, allCategories) {
        viewModel.getCategorySumInfos(expenseCategorySums, allCategories)
    }
    val incomeCategorySumInfos = remember(incomeCategorySums, allCategories) {
        viewModel.getCategorySumInfos(incomeCategorySums, allCategories)
    }
    val expenseRankingInfos = remember(expenseSumWithCount, allCategories) {
        viewModel.getCategorySumInfoWithCount(expenseSumWithCount, allCategories)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // ===== 标题 =====
        Text(
            text = "统计",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        // ===== 周/月/年/自定义 选项卡 =====
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            val options = listOf("周", "月", "年", "自定义")
            options.forEachIndexed { index, label ->
                SegmentedButton(
                    selected = periodType == index,
                    onClick = {
                        periodType = index
                        when (index) {
                            0 -> { viewModel.setAnalysisThisWeek(); showCustomDate = false }
                            1 -> { viewModel.setAnalysisThisMonth(); showCustomDate = false }
                            2 -> { viewModel.setAnalysisThisYear(); showCustomDate = false }
                            3 -> { showCustomDate = true }
                        }
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size)
                ) {
                    Text(label)
                }
            }
        }

        // 自定义日期范围选择器
        if (showCustomDate) {
            DateRangeSelector(
                startDate = startDate,
                endDate = endDate,
                onDateRangeChanged = { s, e -> viewModel.setAnalysisDateRange(s, e) },
                onThisMonth = { viewModel.setAnalysisThisMonth() },
                onLastMonth = { viewModel.setAnalysisLastMonth() },
                onLast30Days = { viewModel.setAnalysisLast30Days() }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ===== 汇总卡片 =====
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SummaryItem("支出", totalExpense, ExpenseColor)
                SummaryItem("收入", totalIncome, IncomeColor)
                SummaryItem("结余", balance, if (balance >= 0) IncomeColor else ExpenseColor)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ===== 支出/收入切换 =====
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            SegmentedButton(
                selected = chartType == 0,
                onClick = { chartType = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
            ) { Text("支出") }
            SegmentedButton(
                selected = chartType == 1,
                onClick = { chartType = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
            ) { Text("收入") }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ===== 柱状图：每日趋势 =====
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (chartType == 0) "每日支出趋势" else "每日收入趋势",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                val barData = if (chartType == 0) dailyExpenses else dailyIncomes
                val barColor = if (chartType == 0) ExpenseColor else IncomeColor
                BarChart(
                    data = barData,
                    barColor = barColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ===== 饼图 =====
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (chartType == 0) "支出分类构成" else "收入分类构成",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                val pieData = if (chartType == 0) expenseCategorySumInfos else incomeCategorySumInfos
                PieChart(data = pieData, modifier = Modifier.fillMaxWidth())
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ===== 分类占比列表（截图2） =====
        if (chartType == 0 && expenseRankingInfos.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "支出分类占比",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    val totalSpent = expenseRankingInfos.sumOf { it.total }
                    expenseRankingInfos.forEach { info ->
                        CategoryRankingRow(info, totalSpent)
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // ===== 单笔支出排行（截图2） =====
        if (chartType == 0 && topExpenses.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "单笔支出排行",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // 表头
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("排名", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(36.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("项目", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("金额", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    topExpenses.forEachIndexed { index, transaction ->
                        val cat = categoryMap[transaction.categoryId]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 排名
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(36.dp),
                                color = when (index) {
                                    0 -> Color(0xFFFF6B6B)
                                    1 -> Color(0xFFFFA94D)
                                    2 -> Color(0xFFFFD43B)
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                            )
                            // 分类图标 + 名称
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(cat?.color ?: 0xFF90A4AE.toInt()).copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        getIconByName(cat?.iconName ?: "more_horiz"),
                                        contentDescription = null,
                                        tint = Color(cat?.color ?: 0xFF90A4AE.toInt()),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = cat?.name ?: "未知",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (!transaction.note.isNullOrBlank()) {
                                    Text(
                                        text = " - ${transaction.note}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            // 金额
                            Text(
                                text = "¥${DateUtils.formatAmount(transaction.amount)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = ExpenseColor
                            )
                        }
                    }
                }
            }
        }


        // ===== 账户分析 =====
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (chartType == 0) "\u652f\u51fa\u8d26\u6237\u5206\u6790" else "\u6536\u5165\u8d26\u6237\u5206\u6790",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                val accountData = if (chartType == 0) expenseByAccount else incomeByAccount
                if (accountData.isEmpty()) {
                    Text("\u6682\u65e0\u6570\u636e", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    val total = accountData.sumOf { it.total }
                    accountData.forEach { item ->
                        AccountRow(item, total)
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SummaryItem(label: String, amount: Double, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "¥${DateUtils.formatAmount(amount)}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun CategoryRankingRow(info: CategorySumInfo, totalSpent: Double) {
    val percentage = if (totalSpent > 0) info.total / totalSpent else 0.0
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 分类图标 + 名称
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(Color(info.category.color).copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                getIconByName(info.category.iconName),
                contentDescription = null,
                tint = Color(info.category.color),
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = info.category.name,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.width(56.dp)
        )
        // 百分比
        Text(
            text = "${String.format("%.2f", percentage * 100)}%",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(56.dp)
        )
        // 进度条
        LinearProgressIndicator(
            progress = { percentage.toFloat().coerceAtMost(1f) },
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = Color(info.category.color),
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
        Spacer(modifier = Modifier.width(8.dp))
        // 金额 + 笔数
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "¥${DateUtils.formatAmount(info.total)}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${info.count}笔",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AccountRow(item: AccountSum, total: Double) {
    val percentage = if (total > 0) item.total / total else 0.0
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (item.account.isBlank()) "\u672a\u5206\u7c7b" else item.account,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.width(64.dp)
        )
        LinearProgressIndicator(
            progress = { percentage.toFloat().coerceAtMost(1f) },
            modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "\u00a5${DateUtils.formatAmount(item.total)}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${(percentage * 100).toInt()}% \u00b7 ${item.count}\u7b14",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}