package com.moneytracker.app.ui.component

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.moneytracker.app.util.DateUtils
import java.time.LocalDate

/**
 * 日期范围选择器
 * 含快捷按钮和自定义日期选择
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DateRangeSelector(
    startDate: LocalDate,
    endDate: LocalDate,
    onDateRangeChanged: (LocalDate, LocalDate) -> Unit,
    onThisMonth: () -> Unit,
    onLastMonth: () -> Unit,
    onLast30Days: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // 快捷按钮
        AssistChip(
            onClick = onThisMonth,
            label = { Text("本月") },
            colors = AssistChipDefaults.assistChipColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        )
        AssistChip(
            onClick = onLastMonth,
            label = { Text("上月") },
            colors = AssistChipDefaults.assistChipColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        )
        AssistChip(
            onClick = onLast30Days,
            label = { Text("近30天") },
            colors = AssistChipDefaults.assistChipColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        )

        Spacer(modifier = Modifier.width(8.dp))

        // 自定义日期选择
        TextButton(onClick = {
            DatePickerDialog(
                context,
                { _, year, month, day ->
                    val newStart = LocalDate.of(year, month + 1, day)
                    if (newStart.isBefore(endDate)) {
                        onDateRangeChanged(newStart, endDate.minusDays(1))
                    }
                },
                startDate.year,
                startDate.monthValue - 1,
                startDate.dayOfMonth
            ).show()
        }) {
            Icon(Icons.Default.CalendarMonth, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text(DateUtils.formatDate(DateUtils.dayStartMillis(startDate)))
        }

        Text("至", modifier = Modifier.align(Alignment.CenterVertically))

        TextButton(onClick = {
            DatePickerDialog(
                context,
                { _, year, month, day ->
                    val newEnd = LocalDate.of(year, month + 1, day)
                    if (newEnd.isAfter(startDate)) {
                        onDateRangeChanged(startDate, newEnd)
                    }
                },
                endDate.minusDays(1).year,
                endDate.minusDays(1).monthValue - 1,
                endDate.minusDays(1).dayOfMonth
            ).show()
        }) {
            Icon(Icons.Default.CalendarMonth, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text(DateUtils.formatDate(DateUtils.dayStartMillis(endDate.minusDays(1))))
        }
    }
}
