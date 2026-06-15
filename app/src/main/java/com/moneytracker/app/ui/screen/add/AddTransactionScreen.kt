package com.moneytracker.app.ui.screen.add

import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Note
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moneytracker.app.ui.component.CategoryPicker
import com.moneytracker.app.ui.component.DateTimePickerDialog
import com.moneytracker.app.ui.component.NumberPad
import com.moneytracker.app.ui.theme.ExpenseColor
import com.moneytracker.app.ui.theme.IncomeColor
import com.moneytracker.app.ui.viewmodel.MainViewModel
import com.moneytracker.app.util.DateUtils
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    viewModel: MainViewModel,
    onNavigateToList: () -> Unit = {}
) {
    val context = LocalContext.current
    val expenseCategories by viewModel.expenseCategories.collectAsState()
    val incomeCategories by viewModel.incomeCategories.collectAsState()
    val saveSuccess by viewModel.saveSuccess.collectAsState()
    val accounts by viewModel.accounts.collectAsState()
    val editingTransaction by viewModel.editingTransaction.collectAsState()

    var selectedType by remember { mutableIntStateOf(0) }
    var expression by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var selectedTime by remember { mutableStateOf(LocalTime.now()) }
    var note by remember { mutableStateOf("") }
    var account by remember { mutableStateOf("system_account_placeholder") }
    var accountInitialized by remember { mutableStateOf(false) }
    var showAccountDropdown by remember { mutableStateOf(false) }
    var showDateTimePicker by remember { mutableStateOf(false) }
    var showKeyboard by remember { mutableStateOf(false) }
    var showAddAccountDialog by remember { mutableStateOf(false) }
    var showManageAccountsDialog by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<String?>(null) }

    val isEditMode = editingTransaction != null
    val currentCategories = if (selectedType == 0) expenseCategories else incomeCategories
    val typeLabel = if (selectedType == 0) "EXPENSE" else "INCOME"
    val previewResult = remember(expression) { evaluateExpression(expression) }

    // Initialize account from accounts list
    LaunchedEffect(accounts) {
        if (!accountInitialized && accounts.isNotEmpty()) {
            account = accounts.first()
            accountInitialized = true
        }
    }

    // Edit mode pre-fill
    LaunchedEffect(editingTransaction) {
        editingTransaction?.let { t ->
            selectedType = if (t.type == "EXPENSE") 0 else 1
            expression = if (t.amount == t.amount.toLong().toDouble()) t.amount.toLong().toString() else t.amount.toString()
            selectedCategoryId = t.categoryId
            val accName = t.account ?: accounts.firstOrNull() ?: "cash"
            account = if (accName in accounts) accName else accounts.firstOrNull() ?: accName
            selectedDate = DateUtils.millisToLocalDate(t.date)
            selectedTime = DateUtils.millisToLocalTime(t.date)
            note = t.note ?: ""
        }
    }

    // Reset category on type change
    var prevType by remember { mutableIntStateOf(selectedType) }
    LaunchedEffect(selectedType) {
        if (selectedType != prevType) { selectedCategoryId = null; prevType = selectedType }
    }

    fun dismissKeyboard() { showKeyboard = false }

    fun vibrate() {
        try {
            val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION") v.vibrate(50)
            }
        } catch (_: Exception) {}
    }

    fun handleKey(key: String) {
        when (key) {
            in "0123456789" -> {
                val lastNum = expression.takeLastWhile { it in "0123456789." }
                if (lastNum == "0" && key == "0") return
                if (lastNum == "0" && key != "0" && !lastNum.contains(".")) expression = expression.dropLast(1) + key
                else expression += key
            }
            "." -> {
                val ln = expression.takeLastWhile { it in "0123456789." }
                if (ln.contains(".")) return
                if (ln.isEmpty()) expression += "0." else expression += "."
            }
            "+", "-", "\u00d7", "\u00f7" -> {
                if (expression.isEmpty()) { if (key == "-") expression = "-"; return }
                val l = expression.last()
                if (l in "+-\u00d7\u00f7") expression = expression.dropLast(1) + key else expression += key
            }
            "C" -> expression = ""
        }
    }

    fun doSave(action: String) {
        val amount = previewResult ?: return
        if (amount <= 0) return
        val catId = selectedCategoryId ?: return
        pendingAction = action
        viewModel.saveTransaction(
            id = editingTransaction?.id,
            amount = amount,
            type = typeLabel,
            categoryId = catId,
            account = if (account == accounts.firstOrNull()) null else account,
            note = note.ifBlank { null },
            date = selectedDate,
            time = selectedTime
        )
    }

    LaunchedEffect(saveSuccess) {
        if (saveSuccess) {
            vibrate()
            try {
                when (pendingAction) {
                    "new" -> { expression = ""; note = ""; selectedTime = LocalTime.now() }
                    "done" -> { viewModel.clearEditingTransaction(); onNavigateToList() }
                    "update" -> { viewModel.clearEditingTransaction(); onNavigateToList() }
                }
            } catch (_: Exception) {}
            pendingAction = null
            viewModel.resetSaveSuccess()
        }
    }

    if (showDateTimePicker) {
        DateTimePickerDialog(
            initialDate = selectedDate, initialTime = selectedTime,
            onDismiss = { showDateTimePicker = false },
            onConfirm = { d, t -> selectedDate = d; selectedTime = t; showDateTimePicker = false }
        )
    }

    // Add account dialog
    if (showAddAccountDialog) {
        var newName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddAccountDialog = false },
            title = { Text("\u6dfb\u52a0\u8d26\u6237") },
            text = {
                OutlinedTextField(
                    value = newName, onValueChange = { newName = it },
                    placeholder = { Text("\u8f93\u5165\u8d26\u6237\u540d\u79f0") },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newName.isNotBlank()) { viewModel.addAccount(newName.trim()); account = newName.trim() }
                    showAddAccountDialog = false
                }, enabled = newName.isNotBlank()) { Text("\u6dfb\u52a0") }
            },
            dismissButton = { TextButton(onClick = { showAddAccountDialog = false }) { Text("\u53d6\u6d88") } }
        )
    }

    // Manage accounts dialog
    if (showManageAccountsDialog) {
        AlertDialog(
            onDismissRequest = { showManageAccountsDialog = false },
            title = { Text("\u7ba1\u7406\u8d26\u6237") },
            text = {
                Column {
                    accounts.forEach { acc ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(acc, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                            IconButton(onClick = {
                                viewModel.removeAccount(acc)
                                if (account == acc) account = viewModel.accounts.value.firstOrNull() ?: ""
                                showManageAccountsDialog = false
                            }, Modifier.size(32.dp)) {
                                Icon(Icons.Default.Close, "\u5220\u9664", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showManageAccountsDialog = false }) { Text("\u5b8c\u6210") } }
        )
    }

    val canSave = previewResult != null && previewResult > 0 && selectedCategoryId != null

    Column(modifier = Modifier.fillMaxSize()) {
        // Scrollable content
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) { dismissKeyboard() }
                .padding(horizontal = 16.dp)
        ) {
            // Title + backspace
            Row(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (isEditMode) "\u7f16\u8f91" else "\u8bb0\u5f55",
                    style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { if (expression.isNotEmpty()) expression = expression.dropLast(1) }) {
                    Icon(Icons.Default.Backspace, "backspace", modifier = Modifier.size(24.dp))
                }
            }

            // Type toggle
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(selected = selectedType == 0, onClick = { selectedType = 0; dismissKeyboard() }, shape = SegmentedButtonDefaults.itemShape(0, 2), colors = SegmentedButtonDefaults.colors(activeContainerColor = ExpenseColor.copy(0.15f), activeContentColor = ExpenseColor)) { Text("\u652f\u51fa") }
                SegmentedButton(selected = selectedType == 1, onClick = { selectedType = 1; dismissKeyboard() }, shape = SegmentedButtonDefaults.itemShape(1, 2), colors = SegmentedButtonDefaults.colors(activeContainerColor = IncomeColor.copy(0.15f), activeContentColor = IncomeColor)) { Text("\u6536\u5165") }
            }
            Spacer(Modifier.height(8.dp))

            // Amount display
            Row(
                Modifier.fillMaxWidth()
                    .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) { showKeyboard = !showKeyboard }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (expression.isEmpty()) "\u00a5 0.00" else "\u00a5 $expression",
                        style = MaterialTheme.typography.headlineLarge.copy(fontSize = 32.sp),
                        fontWeight = FontWeight.Bold,
                        color = if (expression.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                    )
                    if (previewResult != null && expression.any { it in "+-\u00d7\u00f7" }) {
                        Text("= ${DateUtils.formatAmount(previewResult)}", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                    }
                }
                Icon(Icons.Default.KeyboardArrowDown, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(28.dp))
            }
            HorizontalDivider(Modifier.padding(vertical = 4.dp))

            // Categories
            Text("\u5206\u7c7b", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            CategoryPicker(categories = currentCategories, selectedCategoryId = selectedCategoryId, onCategorySelected = { selectedCategoryId = it.id; dismissKeyboard() }, modifier = Modifier.height(180.dp))

            // Account
            Text("\u8d26\u6237", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
            Spacer(Modifier.height(4.dp))
            Box {
                Card(Modifier.fillMaxWidth().clickable { showAccountDropdown = true; dismissKeyboard() }, RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(account.ifEmpty { accounts.firstOrNull() ?: "" }, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Text("\u25bc", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                DropdownMenu(expanded = showAccountDropdown, onDismissRequest = { showAccountDropdown = false }) {
                    accounts.forEach { acc ->
                        DropdownMenuItem(
                            text = { Text(acc) },
                            onClick = { account = acc; showAccountDropdown = false },
                            trailingIcon = if (account == acc) {
                                { Icon(Icons.Default.Check, null, Modifier.size(16.dp)) }
                            } else null
                        )
                    }
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text("+ \u6dfb\u52a0\u8d26\u6237", color = MaterialTheme.colorScheme.primary) },
                        onClick = { showAccountDropdown = false; showAddAccountDialog = true }
                    )
                    DropdownMenuItem(
                        text = { Text("\u7ba1\u7406\u8d26\u6237", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        onClick = { showAccountDropdown = false; showManageAccountsDialog = true }
                    )
                }
            }

            // Date
            Spacer(Modifier.height(8.dp))
            Card(Modifier.fillMaxWidth().clickable { showDateTimePicker = true; dismissKeyboard() }, RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarMonth, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Text("${DateUtils.formatDisplayDateWithWeekday(selectedDate)} ${DateUtils.formatTime(selectedTime.hour, selectedTime.minute)}", style = MaterialTheme.typography.bodyLarge)
                }
            }

            // Note
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = note, onValueChange = { note = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("\u70b9\u51fb\u586b\u5199\u5907\u6ce8\u4fe1\u606f") }, leadingIcon = { Icon(Icons.Default.Note, null) }, singleLine = true, shape = RoundedCornerShape(12.dp))

            // Buttons
            Spacer(Modifier.height(12.dp))
            if (isEditMode) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { viewModel.clearEditingTransaction(); onNavigateToList() }, Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(12.dp)) { Text("\u53d6\u6d88", fontWeight = FontWeight.Bold) }
                    Button(onClick = { doSave("update") }, Modifier.weight(1f).height(48.dp), enabled = canSave, shape = RoundedCornerShape(12.dp)) { Text("\u4fdd\u5b58", fontWeight = FontWeight.Bold) }
                }
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { doSave("new") }, Modifier.weight(1f).height(48.dp), enabled = canSave, shape = RoundedCornerShape(12.dp)) { Text("\u518d\u8bb0", fontWeight = FontWeight.Bold) }
                    Button(onClick = { doSave("done") }, Modifier.weight(1f).height(48.dp), enabled = canSave, shape = RoundedCornerShape(12.dp)) { Text("\u5b8c\u6210", fontWeight = FontWeight.Bold) }
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        // Fixed keyboard
        AnimatedVisibility(visible = showKeyboard, enter = slideInVertically(initialOffsetY = { it }), exit = slideOutVertically(targetOffsetY = { it })) {
            Column { HorizontalDivider(); NumberPad(onKeyPress = { handleKey(it) }, modifier = Modifier.padding(bottom = 4.dp)) }
        }
    }
}

private fun evaluateExpression(expr: String): Double? {
    if (expr.isBlank()) return null
    val nums = mutableListOf<Double>(); val ops = mutableListOf<Char>(); val cur = StringBuilder()
    for (ch in expr) { if (ch.isDigit() || ch == '.') cur.append(ch); else if (ch in "+-\u00d7\u00f7") { if (cur.isNotEmpty()) { nums.add(cur.toString().toDoubleOrNull() ?: return null); cur.clear() }; ops.add(ch) } }
    if (cur.isNotEmpty()) nums.add(cur.toString().toDoubleOrNull() ?: return null)
    if (nums.isEmpty() || nums.size != ops.size + 1) return null
    var r = nums[0]; for (i in ops.indices) { val n = nums[i + 1]; r = when (ops[i]) { '+' -> r + n; '-' -> r - n; '\u00d7' -> r * n; '\u00f7' -> if (n != 0.0) r / n else return null; else -> return null } }
    return if (r.isFinite()) r else null
}