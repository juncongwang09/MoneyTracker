package com.moneytracker.app.util

import android.content.Context
import android.net.Uri
import com.moneytracker.app.data.entity.Category
import com.moneytracker.app.data.entity.TransactionRecord
import java.io.BufferedWriter
import java.io.OutputStreamWriter

/**
 * CSV 导出工具
 * 将交易记录导出为 CSV 文件，通过 SAF 选择保存位置
 */
object CsvExporter {

    /**
     * 导出交易记录为 CSV
     * @param context 上下文
     * @param uri 通过 SAF 获取的目标 URI
     * @param transactions 交易记录列表
     * @param categories 分类列表（用于匹配分类名）
     * @return 是否成功
     */
    fun exportToCsv(
        context: Context,
        uri: Uri,
        transactions: List<TransactionRecord>,
        categories: List<Category>
    ): Boolean {
        return try {
            val categoryMap = categories.associateBy { it.id }
            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                BufferedWriter(OutputStreamWriter(outputStream, Charsets.UTF_8)).use { writer ->
                    // BOM for Excel UTF-8 compatibility
                    writer.write("\uFEFF")
                    // Header
                    writer.write("日期,类型,分类,金额,账户,备注")
                    writer.newLine()

                    for (t in transactions) {
                        val categoryName = categoryMap[t.categoryId]?.name ?: "未知"
                        val type = if (t.type == "INCOME") "收入" else "支出"
                        val date = DateUtils.formatDate(t.date)
                        val account = escapeCsv(t.account ?: "")
                        val note = escapeCsv(t.note ?: "")

                        writer.write("$date,$type,$categoryName,${DateUtils.formatAmount(t.amount)},$account,$note")
                        writer.newLine()
                    }
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /** 转义 CSV 字段（含逗号、引号、换行时加引号） */
    private fun escapeCsv(field: String): String {
        return if (field.contains(",") || field.contains("\"") || field.contains("\n")) {
            "\"${field.replace("\"", "\"\"")}\""
        } else {
            field
        }
    }
}
