package com.android.payroll.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.payroll.domain.model.PayrollDomain
import com.android.payroll.domain.usecase.GetPayrollDetailUseCase
import com.android.payroll.domain.usecase.GetAllPayrollsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PayrollDetailUiState(
    val payroll: PayrollDomain? = null,
    val allPayrolls: List<PayrollDomain> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class PayrollDetailViewModel @Inject constructor(
    private val getPayrollDetailUseCase: GetPayrollDetailUseCase,
    private val getAllPayrollsUseCase: GetAllPayrollsUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    private val payrollId: String = savedStateHandle["payrollId"] ?: ""
    
    private val _uiState = MutableStateFlow(PayrollDetailUiState())
    val uiState: StateFlow<PayrollDetailUiState> = _uiState.asStateFlow()
    
    init {
        loadPayrollDetail()
    }
    
    fun reloadPayrollDetail() {
        loadPayrollDetail()
    }
    
    private fun loadPayrollDetail() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            val result = getPayrollDetailUseCase(payrollId)
            
            result.onSuccess { payroll ->
                if (payroll != null) {
                    // also load all payrolls for global summary
                    val allResult = getAllPayrollsUseCase()
                    val allPayrolls = allResult.getOrNull() ?: emptyList()

                    _uiState.value = _uiState.value.copy(
                        payroll = payroll,
                        allPayrolls = allPayrolls,
                        isLoading = false
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Payroll not found"
                    )
                }
            }.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = exception.message ?: "Unknown error"
                )
            }
        }
    }
}

