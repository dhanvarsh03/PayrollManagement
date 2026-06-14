package com.android.payroll.domain.usecase

import com.android.payroll.domain.model.PayrollDomain
import com.android.payroll.domain.repository.IPayrollRepository
import javax.inject.Inject

class CreatePayrollUseCase @Inject constructor(
    private val repository: IPayrollRepository
) {
    suspend operator fun invoke(payroll: PayrollDomain): Result<PayrollDomain> {
        return try {
            // Business logic: validate payroll
            if (payroll.employees.isEmpty()) {
                return Result.failure(Exception("Payroll must have at least one employee"))
            }
            
            val createdPayroll = repository.createPayroll(payroll)
            if (createdPayroll != null) {
                Result.success(createdPayroll)
            } else {
                Result.failure(Exception("Failed to create payroll"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

