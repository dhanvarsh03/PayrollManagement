package com.android.payroll.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.SavedStateHandle
import com.android.payroll.domain.model.EmployeeDomain
import com.android.payroll.domain.model.PayrollDomain
import com.android.payroll.domain.usecase.CreatePayrollUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date
import java.util.UUID
import javax.inject.Inject

data class CreatePayrollUiState(
    val employees: List<EmployeeDomain> = emptyList(),
    val currentPayrollId: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false,
    val newEmployeeName: String = "",
    val newEmployeeWages: String = "",
    val newEmployeeExempt: Boolean = false
)

@HiltViewModel
class CreatePayrollViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val createPayrollUseCase: CreatePayrollUseCase,
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(CreatePayrollUiState())
    val uiState: StateFlow<CreatePayrollUiState> = _uiState.asStateFlow()
    
    init {
        // If payrollId is provided (for adding to existing payroll), initialize it
        val payrollId = savedStateHandle.get<String>("payrollId")
        if (payrollId != null) {
            _uiState.value = _uiState.value.copy(currentPayrollId = payrollId)
        }
    }
    
    fun updateEmployeeName(name: String) {
        _uiState.value = _uiState.value.copy(newEmployeeName = name)
    }
    
    fun updateEmployeeWages(wages: String) {
        _uiState.value = _uiState.value.copy(newEmployeeWages = wages)
    }
    
    fun updateEmployeeExempt(exempt: Boolean) {
        _uiState.value = _uiState.value.copy(newEmployeeExempt = exempt)
    }
    
    fun addEmployee() {
        val state = _uiState.value
        val wages = state.newEmployeeWages.toDoubleOrNull()
        
        // Validation business logic
        if (state.newEmployeeName.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Employee name is required")
            return
        }
        
        if (wages == null || wages <= 0) {
            _uiState.value = _uiState.value.copy(error = "Valid wages amount is required")
            return
        }
        
        // Create a new EmployeeDomain with a generated UUID
        val newEmployee = EmployeeDomain(
            id = UUID.randomUUID().toString(),
            name = state.newEmployeeName,
            wages = wages,
            exempt = state.newEmployeeExempt
        )

        // Else: create a new payroll immediately with this employee and navigate
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val payrollId = UUID.randomUUID().toString()
            val payroll = PayrollDomain(id = payrollId, createdDate = Date(), employees = listOf(newEmployee))
            val result = try {
                createPayrollUseCase(payroll)
            } catch (e: Exception) {
                Result.failure<PayrollDomain>(e)
            }

            result.onSuccess { created ->
                _uiState.value = _uiState.value.copy(
                    employees = created.employees,
                    currentPayrollId = created.id,
                    newEmployeeExempt = false,
                    isLoading = false,
                    error = null,
                    success = true
                )
            }.onFailure { ex ->
                _uiState.value = _uiState.value.copy(isLoading = false, error = ex.message ?: "Failed to create payroll")
            }
        }
    }

    fun resetSuccess() {
        _uiState.value = _uiState.value.copy(success = false)
    }
}

