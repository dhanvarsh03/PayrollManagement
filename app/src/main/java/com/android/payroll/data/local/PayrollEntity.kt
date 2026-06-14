package com.android.payroll.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payrolls")
data class PayrollEntity(
    @PrimaryKey
    val id: String,
    val createdDate: Long
)

