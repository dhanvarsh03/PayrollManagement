package com.android.payroll.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.android.payroll.domain.model.EmployeeDomain
import com.android.payroll.domain.model.PayrollDomain
import com.android.payroll.domain.model.calculateNetAmount
import com.android.payroll.domain.model.calculateTaxes
import com.android.payroll.domain.model.getTotalNetAmount
import com.android.payroll.domain.model.getTotalTaxes
import com.android.payroll.domain.model.getTotalWages
import com.android.payroll.ui.utils.formatCurrency
import com.android.payroll.ui.viewmodel.PayrollDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayrollDetailScreen(
    viewModel: PayrollDetailViewModel,
    onAddEmployeeClick: (payrollId: String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val uiState = viewModel.uiState.collectAsState()
    
    // Reload payroll every time this screen is shown to get fresh data
    LaunchedEffect(Unit) {
        viewModel.reloadPayrollDetail()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Payroll Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Provide an Add button in the TopAppBar to add employee to this payroll (no FAB)
                    IconButton(onClick = {
                        uiState.value.payroll?.let { onAddEmployeeClick(it.id) }
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Employee")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        // Floating action button removed per request
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.value.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                uiState.value.error != null -> {
                    Text(
                        text = "Error: ${uiState.value.error}",
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        color = MaterialTheme.colorScheme.error
                    )
                }
                uiState.value.payroll != null -> {
                    PayrollDetailContent(payroll = uiState.value.payroll!!, allPayrolls = uiState.value.allPayrolls)
                }
            }
        }
    }
}

@Composable
fun PayrollDetailContent(payroll: PayrollDomain, allPayrolls: List<PayrollDomain>) {
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        // Employees list with extra bottom padding so last item isn't obscured by the summary card
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 160.dp)
        ) {
            item {
                Text(
                    text = "Employees",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            itemsIndexed(payroll.employees) { index, employee ->
                PayrollEmployeeDetailCard(employee = employee, index = index + 1)
            }
        }

        // Fixed summary card anchored to the bottom of the screen
        AllPayrollsSummaryCard(
            payrolls = allPayrolls,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp)
        )
    }
}

@Composable
fun PayrollEmployeeDetailCard(employee: EmployeeDomain, index: Int) {
    val taxAmount = employee.calculateTaxes()
    val netAmount = employee.calculateNetAmount()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
            ) {
                Text(
                    text = employee.name,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                // Employee ID removed from detail view per request

                DetailRow(label = "Wages", value = formatCurrency(employee.wages))

                if (taxAmount > 0) {
                    DetailRow(
                        label = "Taxes (5%)",
                        value = formatCurrency(taxAmount),
                        valueColor = MaterialTheme.colorScheme.error
                    )
                } else if (!employee.exempt) {
                    DetailRow(label = "Taxes", value = formatCurrency(0.0))
                } else {
                    DetailRow(
                        label = "Taxes (Exempt)",
                        value = formatCurrency(0.0),
                        valueColor = MaterialTheme.colorScheme.tertiary
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                DetailRow(
                    label = "Net Amount",
                    value = formatCurrency(netAmount),
                    isTotal = true
                )
            }

            // Sequential EMP label removed from detail view per request
        }
    }
}

// Per-payroll summary removed as requested. Global summary now shown below employees.


@Composable
fun AllPayrollsSummaryCard(payrolls: List<PayrollDomain>, modifier: Modifier = Modifier) {
    val totalWages = payrolls.sumOf { it.getTotalWages() }
    val totalTaxes = payrolls.sumOf { it.getTotalTaxes() }
    val totalNet = payrolls.sumOf { it.getTotalNetAmount() }

    Card(
        modifier = modifier
            .then(Modifier.padding(bottom = 12.dp)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Payrolls Summary",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            DetailRow(
                label = "Total Wages",
                value = formatCurrency(totalWages),
                isTotal = true,
                totalTextColor = MaterialTheme.colorScheme.onPrimaryContainer
            )

            if (totalTaxes > 0) {
                DetailRow(
                    label = "Total Taxes",
                    value = formatCurrency(totalTaxes),
                    valueColor = MaterialTheme.colorScheme.error,
                    labelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            DetailRow(
                label = "Total Net Amount",
                value = formatCurrency(totalNet),
                isTotal = true,
                totalTextColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun DetailRow(
    label: String,
    value: String,
    isTotal: Boolean = false,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    labelColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurfaceVariant,
    totalTextColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth(),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (isTotal) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (isTotal) totalTextColor else labelColor,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = if (isTotal) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (isTotal) totalTextColor else valueColor
        )
    }
}

