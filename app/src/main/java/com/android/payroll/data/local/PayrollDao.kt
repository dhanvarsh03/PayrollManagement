package com.android.payroll.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface PayrollDao {
    
    @Transaction
    @Query("SELECT * FROM payrolls")
    suspend fun getAllPayrolls(): List<PayrollWithEmployees>
    
    @Transaction
    @Query("SELECT * FROM payrolls WHERE id = :payrollId")
    suspend fun getPayrollById(payrollId: String): PayrollWithEmployees?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayroll(payroll: PayrollEntity)
    
    @Query("DELETE FROM payrolls WHERE id = :payrollId")
    suspend fun deletePayroll(payrollId: String)
}

