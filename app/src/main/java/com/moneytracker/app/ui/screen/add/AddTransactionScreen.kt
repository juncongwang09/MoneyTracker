package com.moneytracker.app.ui.screen.add

import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Note
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moneytracker.app.ui.component.CategoryPicker
import com.moneytracker.app.ui.component.CuteLizard
import com.moneytracker.app.ui.component.DateTimePickerDialog
import com.moneytracker.app.ui.component.NumberPad
import com.moneytracker.app.ui.theme.CactusGreen
import com.moneytracker.app.ui.theme.DesertSand
import com.moneytracker.app.ui.theme.ExpenseColor
import com.moneytracker.app.ui.theme.IncomeColor
import com.moneytracker.app.ui.viewmodel.MainViewModel
import com.moneytracker.app.util.DateUtils
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(viewModel: MainViewModel, onNavigateToList: () -> Unit = {}) {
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
    val typeLabel = if (selectedType == 0) "EXPENSE" else "INCOME"
    val currentCategories = if (selectedType == 0) expenseCategories else incomeCategories
    val previewResult = remember(expression) { evaluateExpression(expression) }

    LaunchedEffect(accounts, accountInitialized) {
        if (!accountInitialized && accounts.isNotEmpty()) { account = accounts.first(); accountInitialized = true }
    }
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
    var prevType by remember { mutableIntStateOf(selectedType) }
    LaunchedEffect(selectedType) { if (selectedType != prevType) { selectedCategoryId = null; prevType = selectedType } }
    LaunchedEffect(selectedType, expenseCategories, incomeCategories) {
        if (editingTransaction == null) {
            val cats = if (selectedType == 0) expenseCategories else incomeCategories
            if (cats.isNotEmpty() && (selectedCategoryId == null || cats.none { it.id == selectedCategoryId })) {
                selectedCategoryId = cats.first().id
            }
        }
    }
    LaunchedEffect(saveSuccess) {
        if (saveSuccess) {
            when (pendingAction) { "new" -> { expression = ""; note = ""; selectedTime = LocalTime.now() }; "done" -> { viewModel.clearEditingTransaction(); onNavigateToList() }; "update" -> { viewModel.clearEditingTransaction(); onNavigateToList() } }
            pendingAction = null; viewModel.resetSaveSuccess()
        }
    }
    val canSave = previewResult != null && previewResult > 0 && selectedCategoryId != null
    fun dismissKeyboard() { showKeyboard = false }
    fun vibrate() { val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator; if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) v?.vibrate(VibrationEffect.createOneShot(20, VibrationEffect.DEFAULT_AMPLITUDE)) }
    fun handleKey(key: String) {
        vibrate()
        when (key) { "C" -> expression = ""; "\u232b" -> if (expression.isNotEmpty()) expression = expression.dropLast(1); "+", "-", "\u00d7", "\u00f7" -> { if (expression.isNotEmpty() && expression.last() !in "+-\u00d7\u00f7") expression += key }; "." -> { val parts = expression.split("+", "-", "\u00d7", "\u00f7"); if (parts.lastOrNull()?.contains(".") != true) expression += key }; else -> expression += key }
    }
    fun doSave(action: String) {
        val amount = previewResult ?: return; if (amount <= 0) return; val catId = selectedCategoryId ?: return; pendingAction = action
        viewModel.saveTransaction(id = editingTransaction?.id, amount = amount, type = typeLabel, categoryId = catId, account = if (account == accounts.firstOrNull()) null else account, note = note.ifBlank { null }, date = selectedDate, time = selectedTime)
    }

    val gradientBrush = Brush.verticalGradient(colors = listOf(DesertSand.copy(alpha = 0.2f), Color(0xFFFFF3CD).copy(alpha = 0.15f), Color.Transparent))

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).pointerInput(Unit) { detectTapGestures(onTap = { showKeyboard = false }) }) {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).background(gradientBrush).padding(horizontal = 16.dp).padding(bottom = if (showKeyboard) 280.dp else 0.dp)) {
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (isEditMode) "\u7f16\u8f91\u8bb0\u5f55" else "\u8bb0\u4e00\u7b14", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                CuteLizard(size = 36.dp)
            }
            Spacer(Modifier.height(12.dp))
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))) {
                Row(Modifier.padding(4.dp)) {
                    listOf("\u652f\u51fa" to 0, "\u6536\u5165" to 1).forEach { (label, type) ->
                        val sel = selectedType == type
                        Box(modifier = Modifier.weight(1f).height(40.dp).clip(RoundedCornerShape(20.dp)).background(if (sel) MaterialTheme.colorScheme.primary else Color.Transparent).clickable { if (selectedType != type) { selectedType = type; selectedCategoryId = null } }, contentAlignment = Alignment.Center) {
                            Text(label, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal, color = if (sel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Card(modifier = Modifier.fillMaxWidth().clickable { showKeyboard = !showKeyboard }, shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))) {
                Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (selectedType == 0) "\u652f\u51fa\u91d1\u989d" else "\u6536\u5165\u91d1\u989d", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Text(text = if (expression.isEmpty()) "\u00a5 0.00" else "\u00a5 ${DateUtils.formatAmount(previewResult ?: 0.0)}", fontSize = 36.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif, color = if (selectedType == 0) ExpenseColor else IncomeColor, textAlign = TextAlign.Center)
                    if (previewResult != null && expression.any { it in "+-\u00d7\u00f7" }) { Spacer(Modifier.height(4.dp)); Text("= ${DateUtils.formatAmount(previewResult)}", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary) }
                }
            }
            Spacer(Modifier.height(4.dp))
            Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(Brush.horizontalGradient(listOf(Color.Transparent, DesertSand.copy(alpha = 0.5f), Color.Transparent))))
            Spacer(Modifier.height(8.dp))
            Text("\u9009\u62e9\u5206\u7c7b", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            CategoryPicker(categories = currentCategories, selectedCategoryId = selectedCategoryId, onCategorySelected = { selectedCategoryId = it.id }, modifier = Modifier.height(200.dp))
            Spacer(Modifier.height(8.dp))
            Text("\u8d26\u6237", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Box {
                Card(Modifier.fillMaxWidth().clickable { showAccountDropdown = true; dismissKeyboard() }, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(account.ifEmpty { accounts.firstOrNull() ?: "" }, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Text("\u25bc", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                DropdownMenu(expanded = showAccountDropdown, onDismissRequest = { showAccountDropdown = false }) {
                    accounts.forEach { acc -> DropdownMenuItem(text = { Text(acc) }, onClick = { account = acc; showAccountDropdown = false }, trailingIcon = if (account == acc) { { Icon(Icons.Default.Check, null, Modifier.size(16.dp)) } } else null) }
                    HorizontalDivider()
                    DropdownMenuItem(text = { Text("+ \u6dfb\u52a0\u8d26\u6237", color = MaterialTheme.colorScheme.primary) }, onClick = { showAccountDropdown = false; showAddAccountDialog = true })
                    DropdownMenuItem(text = { Text("\u7ba1\u7406\u8d26\u6237", color = MaterialTheme.colorScheme.onSurfaceVariant) }, onClick = { showAccountDropdown = false; showManageAccountsDialog = true })
                }
            }
            Spacer(Modifier.height(8.dp))
            Card(Modifier.fillMaxWidth().clickable { showDateTimePicker = true; dismissKeyboard() }, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarMonth, null, tint = MaterialTheme.colorScheme.primary); Spacer(Modifier.width(12.dp))
                    Text("${DateUtils.formatDisplayDateWithWeekday(selectedDate)} ${DateUtils.formatTime(selectedTime.hour, selectedTime.minute)}", style = MaterialTheme.typography.bodyLarge)
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = note, onValueChange = { note = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("\u70b9\u51fb\u586b\u5199\u5907\u6ce8\u4fe1\u606f") }, leadingIcon = { Icon(Icons.Default.Note, null) }, singleLine = true, shape = RoundedCornerShape(16.dp))
            Spacer(Modifier.height(16.dp))
            if (isEditMode) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { viewModel.clearEditingTransaction(); onNavigateToList() }, Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(24.dp)) { Text("\u53d6\u6d88", fontWeight = FontWeight.Bold) }
                    Button(onClick = { doSave("update") }, Modifier.weight(1f).height(52.dp), enabled = canSave, shape = RoundedCornerShape(24.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) { Text("\u4fdd\u5b58", fontWeight = FontWeight.Bold) }
                }
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { doSave("new") }, Modifier.weight(1f).height(52.dp), enabled = canSave, shape = RoundedCornerShape(24.dp)) { Text("\u518d\u8bb0", fontWeight = FontWeight.Bold) }
                    Button(onClick = { doSave("done") }, Modifier.weight(1f).height(52.dp), enabled = canSave, shape = RoundedCornerShape(24.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) { Text("\u5b8c\u6210", fontWeight = FontWeight.Bold) }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        AnimatedVisibility(visible = showKeyboard, enter = slideInVertically(initialOffsetY = { it }), exit = slideOutVertically(targetOffsetY = { it }), modifier = Modifier.align(Alignment.BottomCenter)) {
            Column { HorizontalDivider(); NumberPad(onKeyPress = { handleKey(it) }, modifier = Modifier.padding(bottom = 4.dp), onCollapse = { showKeyboard = false }, onDone = { showKeyboard = false; if (canSave) doSave("done") }) }
        }
    }
    if (showDateTimePicker) { DateTimePickerDialog(initialDate = selectedDate, initialTime = selectedTime, onDismiss = { showDateTimePicker = false }, onConfirm = { d, t -> selectedDate = d; selectedTime = t; showDateTimePicker = false }) }
    if (showAddAccountDialog) { var newName by remember { mutableStateOf("") }; AlertDialog(onDismissRequest = { showAddAccountDialog = false }, title = { Text("\u6dfb\u52a0\u8d26\u6237") }, text = { OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("\u8d26\u6237\u540d\u79f0") }, singleLine = true, shape = RoundedCornerShape(16.dp)) }, confirmButton = { TextButton(onClick = { if (newName.isNotBlank()) { viewModel.addAccount(newName.trim()); account = newName.trim(); showAddAccountDialog = false } }) { Text("\u6dfb\u52a0") } }, dismissButton = { TextButton(onClick = { showAddAccountDialog = false }) { Text("\u53d6\u6d88") } }) }
    if (showManageAccountsDialog) { AlertDialog(onDismissRequest = { showManageAccountsDialog = false }, title = { Text("\u7ba1\u7406\u8d26\u6237") }, text = { Column { accounts.forEach { acc -> Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) { Text(acc, modifier = Modifier.weight(1f)); IconButton(onClick = { viewModel.removeAccount(acc); if (account == acc) account = accounts.firstOrNull() ?: "" }) { Icon(Icons.Default.Close, "\u5220\u9664", modifier = Modifier.size(16.dp)) } } } } }, confirmButton = { TextButton(onClick = { showManageAccountsDialog = false }) { Text("\u5173\u95ed") } }) }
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