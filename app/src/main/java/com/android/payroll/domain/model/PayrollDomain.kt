package com.android.payroll.domain.model

import java.util.Date

data class PayrollDomain(
    val id: String,
    val createdDate: Date,
    val employees: List<EmployeeDomain> = emptyList()
)

fun PayrollDomain.getTotalWages(): Double {
    return employees.sumOf { it.wages }
}

fun PayrollDomain.getTotalTaxes(): Double {
    return employees.sumOf { it.calculateTaxes() }
}

fun PayrollDomain.getTotalNetAmount(): Double {
    return employees.sumOf { it.calculateNetAmount() }
}

