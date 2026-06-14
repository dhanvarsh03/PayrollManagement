package com.android.payroll.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.payroll.domain.model.PayrollDomain
import com.android.payroll.domain.usecase.GetAllPayrollsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PayrollListUiState(
    val payrolls: List<PayrollDomain> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class PayrollListViewModel @Inject constructor(
    private val getAllPayrollsUseCase: GetAllPayrollsUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(PayrollListUiState())
    val uiState: StateFlow<PayrollListUiState> = _uiState.asStateFlow()
    
    init {
        loadPayrolls()
    }
    
    fun loadPayrolls() {
        viewModelScope.launch {

            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = getAllPayrollsUseCase()

            result.onSuccess { payrolls ->
                _uiState.value = _uiState.value.copy(
                    payrolls = payrolls,
                    isLoading = false
                )
            }.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = exception.message ?: "Unknown error"
                )
            }
        }
    }
}

