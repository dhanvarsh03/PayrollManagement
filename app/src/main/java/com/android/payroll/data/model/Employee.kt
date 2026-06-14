package com.android.payroll.data.model

import java.util.UUID

data class Employee(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val wages: Double,
    val exempt: Boolean = false
)

fun Employee.calculateTaxes(): Double {
    return if (wages > 1000 && !exempt) {
        wages * 0.05
    } else {
        0.0
    }
}

fun Employee.calculateNetAmount(): Double {
    return wages - calculateTaxes()
}

