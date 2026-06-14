package com.android.payroll.domain.usecase

import com.android.payroll.domain.model.PayrollDomain
import com.android.payroll.domain.repository.IPayrollRepository
import javax.inject.Inject

class GetAllPayrollsUseCase @Inject constructor(
    private val repository: IPayrollRepository
) {
    suspend operator fun invoke(): Result<List<PayrollDomain>> {
        return try {

            val payrolls = repository.getAllPayrolls()
            payrolls.forEach { p -> println("payroll ${p.id} has ${p.employees.size} employees") }
            Result.success(payrolls)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

