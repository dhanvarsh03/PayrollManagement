package com.android.payroll.domain.model

data class EmployeeDomain(
    val id: String,
    val name: String,
    val wages: Double,
    val exempt: Boolean = false
)

fun EmployeeDomain.calculateTaxes(): Double {
    return if (wages > 1000 && !exempt) {
        wages * 0.05
    } else {
        0.0
    }
}

fun EmployeeDomain.calculateNetAmount(): Double {
    return wages - calculateTaxes()
}

