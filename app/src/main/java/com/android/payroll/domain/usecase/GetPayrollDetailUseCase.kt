package com.android.payroll.domain.usecase

import com.android.payroll.domain.model.PayrollDomain
import com.android.payroll.domain.repository.IPayrollRepository
import javax.inject.Inject

class GetPayrollDetailUseCase @Inject constructor(
    private val repository: IPayrollRepository
) {
    suspend operator fun invoke(payrollId: String): Result<PayrollDomain?> {
        return try {
            val payroll = repository.getPayrollById(payrollId)
            Result.success(payroll)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

