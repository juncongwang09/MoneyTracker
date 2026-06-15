package com.moneytracker.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 分类实体
 * 支持收入/支出两种类型，每个分类有图标名和颜色标识
 */
@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    /** "INCOME" 或 "EXPENSE" */
    val type: String,
    /** Material Icons 名称，如 "fastfood", "directions_car" */
    val iconName: String,
    /** 分类颜色 ARGB */
    val color: Int,
    /** 排序顺序 */
    val sortOrder: Int = 0,
    /** 是否为预置分类（预置分类不可删除） */
    val isDefault: Boolean = false
)
