package com.android.payroll.di

import android.content.Context
import com.android.payroll.data.local.PayrollDatabase
import com.android.payroll.data.repository.PayrollRepository
import com.android.payroll.domain.repository.IPayrollRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun providePayrollDatabase(@ApplicationContext context: Context): PayrollDatabase {
        return PayrollDatabase.getDatabase(context)
    }

    @Provides
    @Singleton
    fun providePayrollRepository(db: PayrollDatabase): IPayrollRepository {
        return PayrollRepository(db)
    }
}

