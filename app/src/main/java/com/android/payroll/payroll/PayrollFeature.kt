package com.android.payroll.payroll

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar

import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

// Models
data class Employee(
    val name: String,
    val wages: Double,
    val exempt: Boolean
) {
    val taxes: Double
        get() = if (!exempt && wages > 1000.0) wages * 0.05 else 0.0

    val net: Double
        get() = wages - taxes
}

data class Payroll(
    val id: String,
    val createdAt: Long,
    val employees: List<Employee>
) {
    val total: Double
        get() = employees.sumOf { it.wages }

    val totalTaxes: Double
        get() = employees.sumOf { it.taxes }

    val totalNet: Double
        get() = employees.sumOf { it.net }
}

// Network abstraction
interface PayrollApi {
    suspend fun getPayrolls(): List<Payroll>
    suspend fun createPayroll(payroll: Payroll)
}

// Mock implementation: persists to a JSON file in app files directory to support offline
class MockPayrollApi(private val context: Context) : PayrollApi {
    private val fileName = "mock_payrolls.json"
    private val lock = Any()

    private fun file(): File = File(context.filesDir, fileName)

    private fun readArray(): JSONArray {
        synchronized(lock) {
            val f = file()
            if (!f.exists()) return JSONArray()
            val text = f.readText(Charsets.UTF_8)
            return try {
                JSONArray(text)
            } catch (e: Exception) {
                JSONArray()
            }
        }
    }

    private fun writeArray(arr: JSONArray) {
        synchronized(lock) {
            val f = file()
            f.writeText(arr.toString(), Charsets.UTF_8)
        }
    }

    override suspend fun getPayrolls(): List<Payroll> = withContext(Dispatchers.IO) {
        val arr = readArray()
        val out = mutableListOf<Payroll>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            out.add(fromJson(obj))
        }
        out.sortedByDescending { it.createdAt }
    }

    override suspend fun createPayroll(payroll: Payroll) = withContext(Dispatchers.IO) {
        val arr = readArray()
        arr.put(toJson(payroll))
        writeArray(arr)
    }

    private fun fromJson(obj: JSONObject): Payroll {
        val id = obj.optString("id", UUID.randomUUID().toString())
        val createdAt = obj.optLong("createdAt", System.currentTimeMillis())
        val emArr = obj.optJSONArray("employees") ?: JSONArray()
        val employees = mutableListOf<Employee>()
        for (i in 0 until emArr.length()) {
            val e = emArr.optJSONObject(i) ?: continue
            employees.add(
                Employee(
                    name = e.optString("name", ""),
                    wages = e.optDouble("wages", 0.0),
                    exempt = e.optBoolean("exempt", false)
                )
            )
        }
        return Payroll(id = id, createdAt = createdAt, employees = employees)
    }

    private fun toJson(p: Payroll): JSONObject {
        val obj = JSONObject()
        obj.put("id", p.id)
        obj.put("createdAt", p.createdAt)
        val emArr = JSONArray()
        p.employees.forEach {
            val e = JSONObject()
            e.put("name", it.name)
            e.put("wages", it.wages)
            e.put("exempt", it.exempt)
            emArr.put(e)
        }
        obj.put("employees", emArr)
        return obj
    }
}

// Simple repository backed by the PayrollApi
object PayrollRepository {
    private var api: PayrollApi? = null

    fun init(context: Context) {
        if (api == null) api = MockPayrollApi(context.applicationContext)
    }

    suspend fun getPayrolls(): List<Payroll> = api?.getPayrolls() ?: emptyList()

    suspend fun createPayroll(payroll: Payroll) = api?.createPayroll(payroll)
}

// UI
sealed class Screen {
    object List : Screen()
    object Create : Screen()
    data class Detail(val payroll: Payroll) : Screen()
}

@Composable
fun PayrollAppRoot() {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        PayrollRepository.init(context)
    }

    var screen by remember { mutableStateOf<Screen>(Screen.List) }

    when (val s = screen) {
        is Screen.List -> PayrollListScreen(onCreate = { screen = Screen.Create }, onOpen = { screen = Screen.Detail(it) })
        is Screen.Create -> CreatePayrollScreen(onCreated = { screen = Screen.List }, onCancel = { screen = Screen.List })
        is Screen.Detail -> PayrollDetailScreen(payroll = s.payroll, onBack = { screen = Screen.List })
    }
}

@Composable
fun formatDate(ts: Long): String {
    val fmt = SimpleDateFormat.getDateTimeInstance()
    return fmt.format(Date(ts))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayrollListScreen(onCreate: () -> Unit, onOpen: (Payroll) -> Unit) {
    var payrolls by remember { mutableStateOf<List<Payroll>>(emptyList()) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        payrolls = PayrollRepository.getPayrolls()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Payrolls") }) },
        floatingActionButton = {
            IconButton(onClick = onCreate) {
                Icon(Icons.Default.Add, contentDescription = "Create")
            }
        }
    ) { inner ->
        Box(modifier = Modifier.padding(inner)) {
            if (payrolls.isEmpty()) {
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No payrolls yet")
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onCreate) { Text("Create payroll") }
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                    items(payrolls) { p ->
                        val date = formatDate(p.createdAt)
                        val employeeCount = p.employees.size
                        val total = String.format("%.2f", p.total)
                        Box(modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .background(Color(0xFFEFEFEF))) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(text = date, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text(text = "Employees: $employeeCount")
                                Text(text = "Total: $total")
                                Spacer(Modifier.height(6.dp))
                                Button(onClick = { onOpen(p) }) { Text("View") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePayrollScreen(onCreated: () -> Unit, onCancel: () -> Unit) {
    var employees by remember { mutableStateOf<List<Employee>>(emptyList()) }

    var name by remember { mutableStateOf("") }
    var wagesText by remember { mutableStateOf("") }
    var exempt by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Scaffold(topBar = { TopAppBar(title = { Text("Create Payroll") }) }) { inner ->
        Column(modifier = Modifier.padding(inner).padding(12.dp)) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = wagesText, onValueChange = { wagesText = it }, label = { Text("Wages") })
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = exempt, onCheckedChange = { exempt = it })
                Spacer(Modifier.width(8.dp))
                Text("Exempt (no taxes)")
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = {
                val wages = wagesText.toDoubleOrNull() ?: 0.0
                if (name.isNotBlank()) {
                    employees = employees + Employee(name = name.trim(), wages = wages, exempt = exempt)
                    name = ""
                    wagesText = ""
                    exempt = false
                }
            }) { Text("Add employee") }

            Spacer(Modifier.height(12.dp))
            Text("Employees:")
            Spacer(Modifier.height(6.dp))
            LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                items(employees) { e ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(e.name, fontWeight = FontWeight.Bold)
                            Text("Wages: ${String.format("%.2f", e.wages)}")
                            Text("Exempt: ${e.exempt}")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            Row {
                Button(onClick = onCancel) { Text("Cancel") }
                Spacer(Modifier.width(12.dp))
                Button(onClick = {
                    if (employees.isNotEmpty()) {
                        val payroll = Payroll(id = UUID.randomUUID().toString(), createdAt = System.currentTimeMillis(), employees = employees)
                        // create and persist
                        scope.launch {
                            PayrollRepository.createPayroll(payroll)
                            onCreated()
                        }
                    }
                }) { Text("Create Payroll") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayrollDetailScreen(payroll: Payroll, onBack: () -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text("Payroll Detail") }) }) { inner ->
        Column(modifier = Modifier.padding(inner).padding(12.dp)) {
            Text("Created: ${formatDate(payroll.createdAt)}", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Employees:")
            Spacer(Modifier.height(6.dp))
            payroll.employees.forEach { e ->
                Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                    Text(e.name, fontWeight = FontWeight.SemiBold)
                    Text("Wages: ${String.format("%.2f", e.wages)}")
                    if (e.taxes > 0.0) Text("Taxes: ${String.format("%.2f", e.taxes)}")
                    Text("Net: ${String.format("%.2f", e.net)}")
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Summary:")
            Spacer(Modifier.height(6.dp))
            Text("Total: ${String.format("%.2f", payroll.total)}")
            if (payroll.totalTaxes > 0.0) Text("Total Taxes: ${String.format("%.2f", payroll.totalTaxes)}")
            Text("Total Net: ${String.format("%.2f", payroll.totalNet)}")
            Spacer(Modifier.height(12.dp))
            Button(onClick = onBack) { Text("Back") }
        }
    }
}

