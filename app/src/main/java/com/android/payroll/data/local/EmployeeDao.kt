package com.android.payroll.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface EmployeeDao {
    
    @Insert
    suspend fun insertEmployee(employee: EmployeeEntity)
    
    @Insert
    suspend fun insertEmployees(employees: List<EmployeeEntity>)
    
    @Query("SELECT * FROM employees WHERE payrollId = :payrollId")
    suspend fun getEmployeesByPayrollId(payrollId: String): List<EmployeeEntity>
    
    @Query("DELETE FROM employees WHERE payrollId = :payrollId")
    suspend fun deleteEmployeesByPayrollId(payrollId: String)
}

