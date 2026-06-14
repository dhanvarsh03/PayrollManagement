package com.android.payroll.domain.usecase

import com.android.payroll.domain.model.EmployeeDomain
import com.android.payroll.domain.model.PayrollDomain
import com.android.payroll.domain.repository.IPayrollRepository
import java.util.Date
import java.util.UUID
import javax.inject.Inject

class AddEmployeeToPayrollUseCase @Inject constructor(
    private val repository: IPayrollRepository
) {
    suspend operator fun invoke(
        payrollId: String,
        employee: EmployeeDomain,
        existingPayroll: PayrollDomain?
    ): Result<PayrollDomain> {
        return try {
            // If payroll doesn't exist, create a new one with the first employee

            val payroll =  PayrollDomain(
                    id = payrollId,
                    createdDate = Date(),
                    employees = listOf(employee)
                )
            // Save or update the payroll
              repository.createPayroll(payroll)
                Result.success(payroll)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

