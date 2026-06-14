package com.android.payroll.data.model

import java.util.Date
import java.util.UUID

data class Payroll(
    val id: String = UUID.randomUUID().toString(),
    val createdDate: Date = Date(),
    val employees: List<Employee> = emptyList()
)

fun Payroll.getTotalWages(): Double {
    return employees.sumOf { it.wages }
}

fun Payroll.getTotalTaxes(): Double {
    return employees.sumOf { it.calculateTaxes() }
}

fun Payroll.getTotalNetAmount(): Double {
    return employees.sumOf { it.calculateNetAmount() }
}

