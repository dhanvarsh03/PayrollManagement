package com.android.payroll.domain.repository

import com.android.payroll.domain.model.PayrollDomain

interface IPayrollRepository {
    suspend fun getAllPayrolls(): List<PayrollDomain>
    suspend fun getPayrollById(id: String): PayrollDomain?
    suspend fun createPayroll(payroll: PayrollDomain): PayrollDomain?
    suspend fun updatePayroll(payroll: PayrollDomain): PayrollDomain?
}

