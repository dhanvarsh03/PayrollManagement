package com.android.payroll.data.network

import com.android.payroll.data.model.Payroll

/**
 * Network abstraction layer for payroll operations
 */
interface PayrollApiService {
    suspend fun getAllPayrolls(): List<Payroll>
    suspend fun getPayrollById(id: String): Payroll?
    suspend fun createPayroll(payroll: Payroll): Payroll
    suspend fun updatePayroll(payroll: Payroll): Payroll
    suspend fun deletePayroll(id: String): Boolean
}

