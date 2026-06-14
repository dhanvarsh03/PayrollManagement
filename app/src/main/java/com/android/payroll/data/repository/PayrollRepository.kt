package com.android.payroll.data.repository

import com.android.payroll.data.local.EmployeeEntity
import com.android.payroll.data.local.PayrollDatabase
import com.android.payroll.data.local.PayrollEntity
import com.android.payroll.domain.model.EmployeeDomain
import com.android.payroll.domain.model.PayrollDomain
import com.android.payroll.domain.repository.IPayrollRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.room.withTransaction
import java.util.Date
import javax.inject.Inject

/**
 * Room-backed implementation of IPayrollRepository
 * Persists payrolls and employees into the local Room database so data survives app restarts.
 */
class PayrollRepository @Inject constructor(
    private val db: PayrollDatabase
) : IPayrollRepository {

    private val payrollDao = db.payrollDao()
    private val employeeDao = db.employeeDao()

    override suspend fun getAllPayrolls(): List<PayrollDomain> = withContext(Dispatchers.IO) {
        try {
            val list = payrollDao.getAllPayrolls()

            list.map { pw ->
                PayrollDomain(
                    id = pw.payroll.id,
                    createdDate = Date(pw.payroll.createdDate),
                    employees = pw.employees.map { e ->
                        EmployeeDomain(e.id, e.name, e.wages, e.exempt)
                    }
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getPayrollById(id: String): PayrollDomain? = withContext(Dispatchers.IO) {
        try {
            val pw = payrollDao.getPayrollById(id)
            pw?.let {
                PayrollDomain(
                    id = it.payroll.id,
                    createdDate = Date(it.payroll.createdDate),
                    employees = it.employees.map { e -> EmployeeDomain(e.id, e.name, e.wages, e.exempt) }
                )
            }
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun createPayroll(payroll: PayrollDomain): PayrollDomain? = withContext(Dispatchers.IO) {
        try {
            // insert payroll and its employees in a transaction
            db.withTransaction {
                payrollDao.insertPayroll(
                    PayrollEntity(
                        id = payroll.id,
                        createdDate = payroll.createdDate.time
                    )
                )
                if (payroll.employees.isNotEmpty()) {
                    val employeeEntities = payroll.employees.map { emp ->
                        EmployeeEntity(emp.id, payroll.id, emp.name, emp.wages, emp.exempt)
                    }
                    employeeDao.insertEmployees(employeeEntities)
                }
            }
            payroll
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun updatePayroll(payroll: PayrollDomain): PayrollDomain? = withContext(Dispatchers.IO) {
        try {
            db.withTransaction {
                // delete existing employees and re-insert, then upsert payroll
                employeeDao.deleteEmployeesByPayrollId(payroll.id)
                payrollDao.insertPayroll(
                    PayrollEntity(payroll.id, payroll.createdDate.time)
                )
                if (payroll.employees.isNotEmpty()) {
                    val employeeEntities = payroll.employees.map { emp ->
                        EmployeeEntity(emp.id, payroll.id, emp.name, emp.wages, emp.exempt)
                    }
                    employeeDao.insertEmployees(employeeEntities)
                }
            }
            payroll
        } catch (e: Exception) {
            null
        }
    }


}

