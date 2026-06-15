package com.moneytracker.app.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 交易记录实体
 * 记录每一笔收入或支出
 */
@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["date"]),
        Index(value = ["categoryId"])
    ]
)
data class TransactionRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    /** "INCOME" 或 "EXPENSE" */
    val type: String,
    val categoryId: Long,
    /** 账户，如"现金"、"银行卡"、"微信"、"支付宝" */
    val account: String? = null,
    /** 备注 */
    val note: String? = null,
    /** 日期时间戳（epoch millis） */
    val date: Long,
    /** 创建时间戳 */
    val createdAt: Long = System.currentTimeMillis()
)
