package com.android.payroll.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "employees",
    foreignKeys = [
        ForeignKey(
            entity = PayrollEntity::class,
            parentColumns = ["id"],
            childColumns = ["payrollId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class EmployeeEntity(
    @PrimaryKey
    val id: String,
    val payrollId: String,
    val name: String,
    val wages: Double,
    val exempt: Boolean = false
)

