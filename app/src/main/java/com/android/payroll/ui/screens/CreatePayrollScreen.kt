package com.android.payroll.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
// ...existing imports...
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.android.payroll.domain.model.EmployeeDomain
import com.android.payroll.ui.utils.formatCurrency
import com.android.payroll.ui.viewmodel.CreatePayrollViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePayrollScreen(
    viewModel: CreatePayrollViewModel,
    onNavigateBack: () -> Unit,
    onPayrollCreated: () -> Unit
) {
    val uiState = viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // Handle success navigation - triggers after employee is added
    if (uiState.value.success) {
        onPayrollCreated()
        viewModel.resetSuccess()
    }
    
    // Show error snackbar using LaunchedEffect
    LaunchedEffect(uiState.value.error) {
        if (uiState.value.error != null) {
            snackbarHostState.showSnackbar(uiState.value.error!!)
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Payroll") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (uiState.value.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    item {
                        Text(
                            text = "Add Employee",
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }
                    
                    item {
                        EmployeeInputForm(
                            name = uiState.value.newEmployeeName,
                            wages = uiState.value.newEmployeeWages,
                            exempt = uiState.value.newEmployeeExempt,
                            onNameChange = { viewModel.updateEmployeeName(it) },
                            onWagesChange = { viewModel.updateEmployeeWages(it) },
                            onExemptChange = { viewModel.updateEmployeeExempt(it) },
                            onAddEmployee = { viewModel.addEmployee() }
                        )
                    }

                    // No local accumulation UI: Add Employee will persist immediately and navigate back to payroll list/detail
                }
            }
        }
    }
}

@Composable
fun EmployeeInputForm(
    name: String,
    wages: String,
    exempt: Boolean,
    onNameChange: (String) -> Unit,
    onWagesChange: (String) -> Unit,
    onExemptChange: (Boolean) -> Unit,
    onAddEmployee: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("Employee Name") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                singleLine = true
            )
            
            OutlinedTextField(
                value = wages,
                onValueChange = onWagesChange,
                label = { Text("Wages") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                singleLine = true
            )
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = exempt,
                    onCheckedChange = onExemptChange,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text("Tax Exempt")
            }
            
            Button(
                onClick = onAddEmployee,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add Employee")
            }
        }
    }
}

// EmployeeCard removed: additions now persist immediately and navigation returns to payroll screen

