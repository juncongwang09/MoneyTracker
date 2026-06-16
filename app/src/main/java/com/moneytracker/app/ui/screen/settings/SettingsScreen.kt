package com.moneytracker.app.ui.screen.settings

import android.app.Application
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.moneytracker.app.data.entity.Budget
import com.moneytracker.app.data.entity.Category
import com.moneytracker.app.ui.component.getIconByName
import com.moneytracker.app.ui.theme.ExpenseColor
import com.moneytracker.app.ui.viewmodel.BudgetInfo
import com.moneytracker.app.ui.viewmodel.MainViewModel
import com.moneytracker.app.util.DateUtils
import com.moneytracker.app.util.NotificationHelper
import kotlinx.coroutines.launch
import java.time.YearMonth

/**
 * 设置页面
 * 分类管理、预算设置、数据导出、备份、关于
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val categories by viewModel.allCategories.collectAsState()
    val budgets by viewModel.budgets.collectAsState()
    val exportResult by viewModel.exportResult.collectAsState()

    var showCategoryManager by remember { mutableStateOf(false) }
    var showBudgetManager by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

    // 导出 CSV
    val csvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        uri?.let { viewModel.exportCsv(it) }
    }

    // 备份数据库
    val backupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        uri?.let { viewModel.backupDatabase(it) }
    }

    // 恢复数据库
    val restoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { viewModel.restoreDatabase(it) }
    }

    // 导出结果 Toast
    LaunchedEffect(exportResult) {
        exportResult?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearExportResult()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ===== 分类管理 =====
        item {
            SettingsSection(title = "分类管理", icon = Icons.Default.Category) {
                showCategoryManager = true
            }
        }

        // ===== 预算管理 =====
        item {
            SettingsSection(title = "预算管理", icon = Icons.Default.MonetizationOn) {
                showBudgetManager = true
            }
        }

        // ===== 数据管理 =====
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "数据管理",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // 导出 CSV
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                csvLauncher.launch("money_tracker_${DateUtils.currentMonth()}.csv")
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("导出 CSV", style = MaterialTheme.typography.bodyLarge)
                            Text("将所有交易记录导出为 CSV 文件", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null)
                    }

                    HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp))

                    // 备份数据库
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { backupLauncher.launch("money_tracker_backup.db") }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Backup, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("备份数据", style = MaterialTheme.typography.bodyLarge)
                            Text("\u5BFC\u51FA\u6574\u4E2A\u6570\u636E\u5E93\u6587\u4EF6", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null)
                    }

                    HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp))

                    // 恢复数据库
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { restoreLauncher.launch(arrayOf("application/octet-stream")) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Upload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("恢复数据", style = MaterialTheme.typography.bodyLarge)
                            Text("\u4ECE\u5907\u4EFD\u6587\u4EF6\u6062\u590D\u6570\u636E\u5E93\uFF08\u4F1A\u8986\u76D6\u5F53\u524D\u6570\u636E\uFF09", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null)
                    }
                }
            }
        }

        // ===== 关于 =====
        item {
            SettingsSection(title = "关于", icon = Icons.Default.Info) {
                showAbout = true
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }

    // ===== 分类管理弹窗 =====
    if (showCategoryManager) {
        CategoryManagerDialog(
            categories = categories,
            onDismiss = { showCategoryManager = false },
            onAdd = { viewModel.addCategory(it) },
            onUpdate = { viewModel.updateCategory(it) },
            onDelete = { viewModel.deleteCategory(it) }
        )
    }

    // ===== 预算管理弹窗 =====
    if (showBudgetManager) {
        BudgetManagerDialog(
            categories = categories.filter { it.type == "EXPENSE" },
            budgets = budgets,
            viewModel = viewModel,
            onDismiss = { showBudgetManager = false },
            onSetBudget = { catId, limit -> viewModel.setBudget(catId, limit) },
            onDeleteBudget = { viewModel.deleteBudget(it) }
        )
    }

    // ===== 关于弹窗 =====
    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            title = { Text("\u5173\u4E8E") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("版本 1.0.0")
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("\u591a\u6512\u94b1\u591a\u770b\u62a5\u5c11\u5403\u96f6\u98df\u591a\u7761\u89c9")
                }
            },
            confirmButton = {
                TextButton(onClick = { showAbout = false }) {
                    Text("\u786E\u5B9A")
                }
            }
        )
    }
}

@Composable
private fun SettingsSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.Default.ChevronRight, contentDescription = null)
        }
    }
}

// ==================== 分类管理弹窗 ====================

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CategoryManagerDialog(
    categories: List<Category>,
    onDismiss: () -> Unit,
    onAdd: (Category) -> Unit,
    onUpdate: (Category) -> Unit,
    onDelete: (Category) -> Unit
) {
    var showAddEdit by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<Category?>(null) }
    var deleteTarget by remember { mutableStateOf<Category?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("分类管理", modifier = Modifier.weight(1f))
                IconButton(onClick = {
                    editingCategory = null
                    showAddEdit = true
                }) {
                    Icon(Icons.Default.Add, contentDescription = "添加分类")
                }
            }
        },
        text = {
            LazyColumn(modifier = Modifier.height(400.dp)) {
                val grouped = categories.groupBy { it.type }
                listOf("EXPENSE" to "支出分类", "INCOME" to "收入分类").forEach { (type, label) ->
                    item {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                    val cats = grouped[type] ?: emptyList()
                    items(cats, key = { it.id }) { category ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(category.color).copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    getIconByName(category.iconName),
                                    contentDescription = null,
                                    tint = Color(category.color),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(category.name, modifier = Modifier.weight(1f))
                            IconButton(onClick = {
                                editingCategory = category
                                showAddEdit = true
                            }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Edit, contentDescription = "编辑", modifier = Modifier.size(16.dp))
                            }
                            if (!category.isDefault) {
                                IconButton(onClick = { deleteTarget = category }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "删除", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("关闭") }
        }
    )

    // 添加/编辑弹窗
    if (showAddEdit) {
        AddEditCategoryDialog(
            category = editingCategory,
            onDismiss = { showAddEdit = false },
            onSave = { category ->
                if (editingCategory != null) {
                    onUpdate(category)
                } else {
                    onAdd(category)
                }
                showAddEdit = false
            }
        )
    }

    // 删除确认
    deleteTarget?.let { cat ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("确认删除") },
            text = { Text("\u786E\u5B9A\u8981\u5220\u9664\u5206\u7C7B\u300C${cat.name}\u300D\u5417\uFF1F\u8BE5\u5206\u7C7B\u4E0B\u7684\u4EA4\u6613\u8BB0\u5F55\u4E5F\u4F1A\u88AB\u5220\u9664\u3002") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(cat)
                    deleteTarget = null
                }) { Text("删除", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("取消") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddEditCategoryDialog(
    category: Category?,
    onDismiss: () -> Unit,
    onSave: (Category) -> Unit
) {
    var name by remember { mutableStateOf(category?.name ?: "") }
    var type by remember { mutableStateOf(category?.type ?: "EXPENSE") }
    var selectedIcon by remember { mutableStateOf(category?.iconName ?: "more_horiz") }
    var selectedColor by remember { mutableStateOf(category?.color ?: 0xFF90A4AE.toInt()) }

    val iconOptions = listOf(
        "fastfood", "directions_car", "shopping_cart", "home",
        "sports_esports", "local_hospital", "school", "phone",
        "payments", "work", "trending_up", "redeem", "more_horiz"
    )

    val colorOptions = listOf(
        0xFFE57375.toInt(), 0xFF64B5F6.toInt(), 0xFF81C784.toInt(), 0xFFFFB74D.toInt(),
        0xFFBA68C8.toInt(), 0xFF4DD0E1.toInt(), 0xFFFFF176.toInt(), 0xFFA1887F.toInt(),
        0xFF90A4AE.toInt(), 0xFF4CAF50.toInt(), 0xFF2196F3.toInt(), 0xFFFF9800.toInt(),
        0xFFF44336.toInt(), 0xFF78909C.toInt()
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (category != null) "编辑分类" else "添加分类") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("分类名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text("类型", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChipCompat("支出", type == "EXPENSE") { type = "EXPENSE" }
                    FilterChipCompat("收入", type == "INCOME") { type = "INCOME" }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("图标", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    iconOptions.forEach { iconName ->
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selectedIcon == iconName) Color(selectedColor).copy(alpha = 0.2f)
                                    else Color.Transparent
                                )
                                .clickable { selectedIcon = iconName },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                getIconByName(iconName),
                                contentDescription = null,
                                tint = if (selectedIcon == iconName) Color(selectedColor) else Color.Gray,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("颜色", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    colorOptions.forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(color))
                                .clickable { selectedColor = color },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedColor == color) {
                                Text("\u2713", color = Color.White)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            Category(
                                id = category?.id ?: 0,
                                name = name.trim(),
                                type = type,
                                iconName = selectedIcon,
                                color = selectedColor,
                                sortOrder = category?.sortOrder ?: 99,
                                isDefault = category?.isDefault ?: false
                            )
                        )
                    }
                },
                enabled = name.isNotBlank()
            ) { Text("保存") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

@Composable
private fun FilterChipCompat(text: String, selected: Boolean, onClick: () -> Unit) {
    androidx.compose.material3.FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text) }
    )
}

// ==================== 预算管理弹窗 ====================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BudgetManagerDialog(
    categories: List<Category>,
    budgets: List<Budget>,
    viewModel: MainViewModel,
    onDismiss: () -> Unit,
    onSetBudget: (Long, Double) -> Unit,
    onDeleteBudget: (Budget) -> Unit
) {
    val scope = rememberCoroutineScope()
    var budgetInfos by remember { mutableStateOf(emptyList<BudgetInfo>()) }

    LaunchedEffect(budgets, categories) {
        budgetInfos = viewModel.getBudgetInfos()
    }

    var editingCategoryId by remember { mutableStateOf<Long?>(null) }
    var budgetAmount by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("预算管理 - ${DateUtils.formatDisplayMonth(YearMonth.now())}") },
        text = {
            LazyColumn(modifier = Modifier.height(400.dp)) {
                items(budgetInfos.size) { index ->
                    val info = budgetInfos[index]
                    BudgetItem(
                        info = info,
                        onEdit = {
                            editingCategoryId = info.category.id
                            budgetAmount = info.budget.monthlyLimit.toInt().toString()
                        },
                        onDelete = { onDeleteBudget(info.budget) }
                    )
                }

                // 可添加预算的分类
                val budgetedCategoryIds = budgets.map { it.categoryId }.toSet()
                val availableCategories = categories.filter { it.id !in budgetedCategoryIds }

                if (availableCategories.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "\u8BBE\u7F6E\u65B0\u9884\u7B97",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(availableCategories.size) { index ->
                        val cat = availableCategories[index]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    editingCategoryId = cat.id
                                    budgetAmount = ""
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(cat.color).copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    getIconByName(cat.iconName),
                                    contentDescription = null,
                                    tint = Color(cat.color),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(cat.name, modifier = Modifier.weight(1f))
                            Icon(Icons.Default.Add, contentDescription = "设置预算")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("关闭") }
        }
    )

    // 编辑预算弹窗
    editingCategoryId?.let { catId ->
        val cat = categories.find { it.id == catId }
        AlertDialog(
            onDismissRequest = { editingCategoryId = null },
            title = { Text("\u8BBE\u7F6E\u300C${cat?.name ?: ""}\u300D\u6708\u5EA6\u9884\u7B97") },
            text = {
                OutlinedTextField(
                    value = budgetAmount,
                    onValueChange = { if (it.matches(Regex("^\\d*$"))) budgetAmount = it },
                    label = { Text("预算金额") },
                    prefix = { Text("¥ ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val amount = budgetAmount.toDoubleOrNull()
                        if (amount != null && amount > 0) {
                            onSetBudget(catId, amount)
                            editingCategoryId = null
                        }
                    },
                    enabled = budgetAmount.toDoubleOrNull()?.let { it > 0 } == true
                ) { Text("保存") }
            },
            dismissButton = {
                TextButton(onClick = { editingCategoryId = null }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun BudgetItem(
    info: BudgetInfo,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val progressColor = when {
        info.percentage >= 1f -> ExpenseColor
        info.percentage >= 0.8f -> Color(0xFFFF9800)
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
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
                Text(info.category.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Text(
                    "¥${DateUtils.formatAmount(info.spent)} / ¥${DateUtils.formatAmount(info.budget.monthlyLimit)}",
                    style = MaterialTheme.typography.labelMedium
                )
                IconButton(onClick = onEdit, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Edit, contentDescription = "编辑", modifier = Modifier.size(14.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "删除", modifier = Modifier.size(14.dp))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { info.percentage },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = progressColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (info.remaining > 0) "剩余 ¥${DateUtils.formatAmount(info.remaining)}" else "已超支 ¥${DateUtils.formatAmount(info.spent - info.budget.monthlyLimit)}",
                style = MaterialTheme.typography.labelSmall,
                color = if (info.remaining > 0) MaterialTheme.colorScheme.onSurfaceVariant else ExpenseColor
            )
        }
    }
}