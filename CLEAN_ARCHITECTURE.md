# MVVM with Clean Architecture - Complete Implementation

## Architecture Overview

This project implements **MVVM (Model-View-ViewModel)** combined with **Clean Architecture** principles, organized into distinct layers:

```
┌─────────────────────────────────────────────────────────────────┐
│                      PRESENTATION LAYER                         │
│  (UI - Compose Screens, Navigation, ViewModels)                │
│  ├─ PayrollListScreen (View)                                   │
│  ├─ CreatePayrollScreen (View)                                 │
│  ├─ PayrollDetailScreen (View)                                 │
│  ├─ PayrollListViewModel                                        │
│  ├─ CreatePayrollViewModel                                      │
│  └─ PayrollDetailViewModel                                      │
└────────────────────────┬────────────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────────────┐
│                      DOMAIN LAYER                               │
│  (Business Logic - Independent of Framework)                   │
│  ├─ Use Cases                                                   │
│  │  ├─ GetAllPayrollsUseCase                                   │
│  │  ├─ GetPayrollDetailUseCase                                 │
│  │  └─ CreatePayrollUseCase                                    │
│  ├─ Domain Models                                               │
│  │  ├─ PayrollDomain                                            │
│  │  └─ EmployeeDomain                                           │
│  └─ Domain Repository Interface                                │
│     └─ IPayrollRepository (Abstract definition)                │
└────────────────────────┬────────────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────────────┐
│                      DATA LAYER                                 │
│  (Data Access - Repositories, API, Database)                   │
│  ├─ Repository Implementation                                   │
│  │  └─ PayrollRepository (implements IPayrollRepository)       │
│  ├─ Data Models                                                 │
│  │  ├─ Payroll                                                  │
│  │  └─ Employee                                                 │
│  ├─ Network Layer                                               │
│  │  ├─ PayrollApiService (Interface)                           │
│  │  └─ MockPayrollApiService (Implementation)                  │
│  └─ Mappers                                                     │
│     ├─ Payroll → PayrollDomain                                 │
│     └─ Employee → EmployeeDomain                               │
└────────────────────────┬────────────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────────────┐
│                  DEPENDENCY INJECTION                           │
│  (Hilt Module)                                                  │
│  ├─ providePayrollApiService()                                 │
│  └─ providePayrollRepository()                                 │
└─────────────────────────────────────────────────────────────────┘
```

## Layer Details

### 1. PRESENTATION LAYER

**Purpose**: Display data to user and handle user interactions. Does NOT contain business logic.

**Components**:
- **Screens**: Compose UI components (PayrollListScreen, CreatePayrollScreen, PayrollDetailScreen)
- **ViewModels**: Manage UI state and orchestrate use cases
- **Navigation**: Routes between screens

**Characteristics**:
- ❌ NO business logic
- ✅ Reactive to state changes (StateFlow/collectAsState)
- ✅ Calls use cases from Domain layer
- ✅ Encapsulates UI-specific state (loading, error)

**Example Flow**:
```
User clicks "Create Payroll"
    ↓
CreatePayrollScreen calls viewModel.createPayroll()
    ↓
ViewModel calls CreatePayrollUseCase
    ↓
UseCase executes business logic
    ↓
ViewModel updates UI state
    ↓
Screen re-composes with new state
```

### 2. DOMAIN LAYER (Business Logic - Core of Clean Architecture)

**Purpose**: Define business rules and use cases. **Framework independent** (pure Kotlin).

**Components**:

#### Use Cases
Each use case represents a single business action:

```kotlin
// GetAllPayrollsUseCase
- Input: None
- Business Logic: Fetch all payrolls, handle errors
- Output: Result<List<PayrollDomain>>

// GetPayrollDetailUseCase
- Input: payroll ID
- Business Logic: Fetch specific payroll, handle not found
- Output: Result<PayrollDomain?>

// CreatePayrollUseCase
- Input: PayrollDomain
- Business Logic: Validate (≥1 employee), persist, handle errors
- Output: Result<PayrollDomain>
```

#### Domain Models
Represent data in domain/business terms (separated from database/API models):

```kotlin
data class EmployeeDomain(
    val id: String,
    val name: String,
    val wages: Double,
    val exempt: Boolean
)

data class PayrollDomain(
    val id: String,
    val createdDate: Date,
    val employees: List<EmployeeDomain>
)
```

#### Domain Repository Interface
**Abstract contract** for data access (interface, not implementation):

```kotlin
interface IPayrollRepository {
    suspend fun getAllPayrolls(): List<PayrollDomain>
    suspend fun getPayrollById(id: String): PayrollDomain?
    suspend fun createPayroll(payroll: PayrollDomain): PayrollDomain?
    suspend fun updatePayroll(payroll: PayrollDomain): PayrollDomain?
    suspend fun deletePayroll(id: String): Boolean
}
```

**Why interface in Domain?**
- ✅ Domain doesn't depend on Data layer
- ✅ Data layer implements Domain interfaces
- ✅ Easy to swap implementations (mock, real API, database)
- ✅ True dependency inversion

**Characteristics**:
- ✅ NO Android framework dependencies
- ✅ NO Compose dependencies
- ✅ NO Hilt references
- ✅ Pure Kotlin/business logic
- ✅ Highly testable (no mocks needed for Unit tests)

### 3. DATA LAYER

**Purpose**: Implement data access. Concrete implementations of Domain interfaces.

**Components**:

#### Data Models
Represent data from backend/database (mapped to/from domain models):

```kotlin
data class Employee(
    val id: String,
    val name: String,
    val wages: Double,
    val exempt: Boolean = false
)

data class Payroll(
    val id: String,
    val createdDate: Date,
    val employees: List<Employee> = emptyList()
)
```

#### API Service Interface
Contract for network operations:

```kotlin
interface PayrollApiService {
    suspend fun getAllPayrolls(): List<Payroll>
    suspend fun getPayrollById(id: String): Payroll?
    suspend fun createPayroll(payroll: Payroll): Payroll
    // ... other operations
}
```

#### API Service Implementation
Currently mock, easily replaced with Retrofit:

```kotlin
class MockPayrollApiService : PayrollApiService {
    // Simulates network with delays
    override suspend fun getAllPayrolls(): List<Payroll> {
        delay(500) // Network delay
        return payrollsStore.toList()
    }
}
```

#### Repository Implementation
**Implements Domain interface**, handles mapping and error handling:

```kotlin
class PayrollRepository(
    private val apiService: PayrollApiService
) : IPayrollRepository {
    
    // Data Model → Domain Model mapping
    override suspend fun getAllPayrolls(): List<PayrollDomain> {
        return apiService.getAllPayrolls().map { it.toDomain() }
    }
    
    private fun Payroll.toDomain(): PayrollDomain {
        return PayrollDomain(...)
    }
}
```

**Characteristics**:
- ✅ Implements Domain repository interface
- ✅ Handles data model → domain model mapping
- ✅ Abstracts data source (API, DB, cache)
- ✅ Handles errors gracefully

## Data Flow in Clean Architecture

### Scenario: User wants to see all payrolls

```
1. PRESENTATION
   │
   ├─ User opens app
   ├─ PayrollListScreen created
   └─ PayrollListViewModel initialized

2. PRESENTATION → DOMAIN
   │
   ├─ ViewModel calls: getAllPayrollsUseCase()
   └─ UseCase notified

3. DOMAIN → DATA
   │
   ├─ UseCase encapsulates business logic
   ├─ Calls repository method: getAll()
   └─ Repository calls API service

4. DATA
   │
   ├─ API service fetches data
   └─ Models returned as data models

5. DATA → DOMAIN (Mapping)
   │
   ├─ Repository maps: Payroll → PayrollDomain
   └─ Returns List<PayrollDomain>

6. DOMAIN → PRESENTATION
   │
   ├─ UseCase returns to ViewModel
   └─ ViewModel wraps in Result<List<PayrollDomain>>

7. PRESENTATION
   │
   ├─ ViewModel updates StateFlow
   ├─ Screen observes state change
   ├─ Screen re-composes
   └─ User sees list
```

## Why This Architecture?

✅ **Separation of Concerns**: Each layer has one responsibility
✅ **Testability**: Domain layer tests don't need Android/mocks
✅ **Reusability**: Domain/Data can be used in other UI frameworks
✅ **Flexibility**: Easy to swap implementations (e.g., API, Database)
✅ **Maintainability**: Changes isolated to specific layers
✅ **Scalability**: New features added following same pattern

## Hilt Dependency Injection

### Module Structure
```kotlin
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    // Provide lowest level dependency (API)
    @Provides
    @Singleton
    fun providePayrollApiService(): PayrollApiService {
        return MockPayrollApiService()
    }
    
    // Provide repository (depends on API)
    @Provides
    @Singleton
    fun providePayrollRepository(
        apiService: PayrollApiService
    ): IPayrollRepository {
        return PayrollRepository(apiService)
    }
}
```

### Dependency Injection Flow
```
UseCase needs Repository
    ↓
Hilt provides IPayrollRepository (interface)
    ↓
Hilt finds implementation: PayrollRepository
    ↓
Repository needs PayrollApiService
    ↓
Hilt provides: MockPayrollApiService
    ↓
All dependencies satisfied ✓
```

## MVVM Part: State Management

### StateFlow Pattern
```kotlin
@HiltViewModel
class PayrollListViewModel @Inject constructor(
    private val getAllPayrollsUseCase: GetAllPayrollsUseCase
) : ViewModel() {
    
    // Private mutable state
    private val _uiState = MutableStateFlow(PayrollListUiState())
    
    // Public immutable state
    val uiState: StateFlow<PayrollListUiState> = _uiState.asStateFlow()
    
    // Update state based on business logic
    fun loadPayrolls() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            val result = getAllPayrollsUseCase()
            result.onSuccess { payrolls →
                _uiState.value = _uiState.value.copy(
                    payrolls = payrolls,
                    isLoading = false
                )
            }
        }
    }
}
```

### UI Observes State
```kotlin
@Composable
fun PayrollListScreen(viewModel: PayrollListViewModel) {
    val uiState = viewModel.uiState.collectAsState()
    
    // Recomposes when uiState changes
    LazyColumn {
        items(uiState.value.payrolls) { payroll →
            PayrollListItem(payroll)
        }
    }
}
```

## File Organization

```
app/src/main/java/com/example/projectmanagement/

├── domain/                          # DOMAIN LAYER
│   ├── model/
│   │   ├── EmployeeDomain.kt        # Domain model
│   │   └── PayrollDomain.kt         # Domain model
│   ├── repository/
│   │   └── IPayrollRepository.kt    # Domain interface
│   └── usecase/
│       ├── GetAllPayrollsUseCase.kt
│       ├── GetPayrollDetailUseCase.kt
│       └── CreatePayrollUseCase.kt
│
├── data/                            # DATA LAYER
│   ├── model/
│   │   ├── Employee.kt              # Data model
│   │   └── Payroll.kt               # Data model
│   ├── network/
│   │   ├── PayrollApiService.kt     # API interface
│   │   └── MockPayrollApiService.kt # API implementation
│   └── repository/
│       └── PayrollRepository.kt     # Implements IPayrollRepository
│
├── ui/                              # PRESENTATION LAYER
│   ├── viewmodel/
│   │   ├── PayrollListViewModel.kt
│   │   ├── CreatePayrollViewModel.kt
│   │   └── PayrollDetailViewModel.kt
│   ├── screens/
│   │   ├── PayrollListScreen.kt
│   │   ├── CreatePayrollScreen.kt
│   │   └── PayrollDetailScreen.kt
│   ├── navigation/
│   │   └── Navigation.kt
│   └── utils/
│       └── FormatUtils.kt
│
├── di/                              # DEPENDENCY INJECTION
│   └── NetworkModule.kt
│
├── MainActivity.kt
└── PayrollApplication.kt
```

## Testing Benefits

### Domain Layer (Pure Unit Tests)
```kotlin
// NO Android dependencies needed
// NO mocks needed for basic tests
@Test
fun `CreatePayrollUseCase validates employees`() {
    val result = useCase(emptyPayroll)
    assertTrue(result.isFailure)
}
```

### Data Layer
```kotlin
// Mock API service easily
val mockApi = mockk<PayrollApiService>()
coEvery { mockApi.getAll() } returns listOf(...)
val repo = PayrollRepository(mockApi)
```

### UI Layer
```kotlin
// Mock repository or usecase
val mockUseCase = mockk<GetAllPayrollsUseCase>()
val viewModel = PayrollListViewModel(mockUseCase)
```

## Extending the Architecture

### Adding a Real API (Retrofit)
```kotlin
// Create new implementation
class RetrofitPayrollApiService(
    private val retrofit: Retrofit
) : PayrollApiService { ... }

// Update module
@Provides
fun providePayrollApiService(): PayrollApiService {
    // return RetrofitPayrollApiService(retrofit)
    return MockPayrollApiService() // for now
}
```

### Adding Database (Room)
```kotlin
// Create data source
interface PayrollDataSource {
    suspend fun getAll(): List<Payroll>
}

// Repository uses multiple sources
class PayrollRepository(
    private val apiService: PayrollApiService,
    private val database: PayrollDataSource
) : IPayrollRepository {
    override suspend fun getAll() {
        // Try network first, fallback to DB
    }
}
```

## Summary

✅ **MVVM**: Views (Screens) → ViewModels → StateFlow
✅ **Clean Architecture**: Presentation → Domain → Data
✅ **Separation**: Each layer independent and testable
✅ **Dependency Injection**: Hilt manages all dependencies
✅ **Result Handling**: Use cases return Result<T> for error handling
✅ **Model Mapping**: Data models ↔ Domain models in repository

This is production-level architecture used in modern Android apps!

