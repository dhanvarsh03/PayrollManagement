package com.android.payroll.data.network

import com.android.payroll.data.model.Employee
import com.android.payroll.data.model.Payroll
import kotlinx.coroutines.delay

/**
 * Mock implementation of PayrollApiService for offline testing and development
 */
class MockPayrollApiService : PayrollApiService {
    
    private val payrollsStore = mutableListOf<Payroll>()
    
    override suspend fun getAllPayrolls(): List<Payroll> {
        // Simulate network delay
        delay(500)
        return payrollsStore.toList()
    }
    
    override suspend fun getPayrollById(id: String): Payroll? {
        delay(300)
        return payrollsStore.find { it.id == id }
    }
    
    override suspend fun createPayroll(payroll: Payroll): Payroll {
        delay(500)
        val newPayroll = payroll.copy(id = payroll.id)
        payrollsStore.add(newPayroll)
        return newPayroll
    }
    
    override suspend fun updatePayroll(payroll: Payroll): Payroll {
        delay(400)
        val index = payrollsStore.indexOfFirst { it.id == payroll.id }
        if (index != -1) {
            payrollsStore[index] = payroll
        }
        return payroll
    }
    
    override suspend fun deletePayroll(id: String): Boolean {
        delay(300)
        return payrollsStore.removeIf { it.id == id }
    }
}

