package com.android.payroll.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PayrollEntity::class, EmployeeEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PayrollDatabase : RoomDatabase() {
    
    abstract fun payrollDao(): PayrollDao
    abstract fun employeeDao(): EmployeeDao
    
    companion object {
        @Volatile
        private var INSTANCE: PayrollDatabase? = null
        
        fun getDatabase(context: Context): PayrollDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PayrollDatabase::class.java,
                    "payroll_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

