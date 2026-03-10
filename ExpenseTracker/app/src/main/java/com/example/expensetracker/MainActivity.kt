package com.example.expensetracker

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.room.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.layout.PaddingValues
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import androidx.navigation.compose.currentBackStackEntryAsState
//import kotlinx.coroutines.flow.StateFlow
//import kotlinx.coroutines.flow.combine
import androidx.compose.runtime.snapshotFlow // Required to turn State into Flow
import androidx.compose.foundation.layout.padding

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

import androidx.compose.ui.text.style.TextAlign
import java.io.File

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.widget.Toast
import androidx.compose.runtime.LaunchedEffect
import android.os.Build
import android.util.Log

// ==================== DATA CLASSES ====================
@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val amount: Double,
    val category: String,
    val date: Long = System.currentTimeMillis(),
    val currency: String = "USD",
    val notes: String = ""
)

@Entity(tableName = "budgets",
    indices = [Index(value = ["category", "currency"], unique = true)])
data class Budget(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String,
    val limit: Double,
    val period: String = "monthly",
    val currency: String = "USD",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "budget_history")
data class BudgetHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val budgetId: Int,
    val amountAdded: Double,
    val currency: String,
    val dateMillis: Long = System.currentTimeMillis()
)

data class BudgetWithHistory(
    @Embedded val budget: Budget,
    @Relation(parentColumn = "id", entityColumn = "budgetId")
    val history: List<BudgetHistory>
)

data class FilterCriteria(
    val startDate: Long = 0L,
    val endDate: Long = Long.MAX_VALUE,
    val categories: Set<String> = emptySet(),
    val minAmount: Double? = null,
    val maxAmount: Double? = null,
    val currencies: Set<String> = emptySet()
)

@Entity(tableName = "alerts_table")
data class Alert(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val category: String,
    val currency: String
)


// ==================== ROOM DATABASE ====================
@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun getAllExpenses(): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getExpensesByDateRange(startDate: Long, endDate: Long): Flow<List<Expense>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense)

    @Delete
    suspend fun deleteExpense(expense: Expense)

    @Query("DELETE FROM expenses")
    suspend fun deleteAllExpenses()

    @Query("SELECT * FROM budgets")
    fun getAllBudgets(): Flow<List<Budget>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: Budget): Long

    @Query("SELECT SUM(amount) FROM expenses WHERE category = :category AND currency = :currency AND date >= :startDate")
    suspend fun getCategorySpending(category: String,currency: String, startDate: Long): Double?

    @Query("DELETE FROM budgets WHERE category = :category AND currency = :currency")
    suspend fun deleteBudgetByCategoryAndCurrency(category: String,currency: String)

    @Query("SELECT `limit` FROM budgets WHERE category = :category AND currency = :currency")
    suspend fun getBudgetAmount(category: String, currency: String): Double?

    @Query("SELECT * FROM budgets WHERE category = :category AND currency = :currency LIMIT 1")
    suspend fun getBudgetByCategoryAndCurrency(category: String, currency: String): Budget?

    @Update
    suspend fun updateBudget(budget: Budget)

    @Insert
    suspend fun insertBudgetHistory(history: BudgetHistory)

    @Transaction
    @Query("SELECT * FROM budgets")
    fun getBudgetsWithHistory(): Flow<List<BudgetWithHistory>>

    @Query("DELETE FROM budget_history WHERE id = :historyId")
    suspend fun deleteBudgetHistory(historyId: Int)

    // Fetch the history entry to know how much to subtract
    @Query("SELECT * FROM budget_history WHERE id = :historyId")
    suspend fun getHistoryEntryById(historyId: Int): BudgetHistory?

    // Update the main budget limit after subtraction
    @Query("UPDATE budgets SET `limit` = `limit` - :amount WHERE id = :budgetId")
    suspend fun subtractFromBudgetLimit(budgetId: Int, amount: Double)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: Alert)

    @Query("SELECT * FROM alerts_table ORDER BY timestamp DESC")
    fun getAllAlerts(): Flow<List<Alert>>

    @Query("DELETE FROM alerts_table")
    suspend fun deleteAllAlerts()

    @Delete
    suspend fun deleteAlert(alert: Alert)


}


@Database(entities = [Expense::class, Budget::class, BudgetHistory::class, Alert::class], version = 7, exportSchema = false)
abstract class ExpenseDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao

    companion object {
        @Volatile
        private var INSTANCE: ExpenseDatabase? = null

        fun getDatabase(context: android.content.Context): ExpenseDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ExpenseDatabase::class.java,
                    "expense_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// ==================== VIEW MODEL ====================
class ExpenseViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = ExpenseDatabase.getDatabase(application).expenseDao()

    val budgetsWithHistory = dao.getBudgetsWithHistory()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val expenses = dao.getAllExpenses()
    //val budgets = dao.getAllBudgets()
    private val prefs = application.getSharedPreferences("settings", android.content.Context.MODE_PRIVATE)

    // Expose alerts to the UI
    val allAlerts = dao.getAllAlerts().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    var defaultCurrency by mutableStateOf(prefs.getString("default_currency", "USD") ?: "USD")
        private set

    private val _filterCriteria = mutableStateOf(FilterCriteria())
    val filterCriteria: State<FilterCriteria> = _filterCriteria

    @OptIn(ExperimentalCoroutinesApi::class)
    val filteredExpenses = snapshotFlow { _filterCriteria.value }
        .flatMapLatest { criteria ->
            dao.getAllExpenses().map { list ->
                // Inside your ViewModel filter block
                list.filter { expense ->
                    // 1. DATE: Match if no date set OR within range
                    val matchesDate = criteria.startDate == 0L ||
                            (expense.date in criteria.startDate..criteria.endDate)

                    // 2. CURRENCY: Extract only letters to ignore symbols like $ or ₹
                    val matchesCurrency = criteria.currencies.isEmpty() ||
                            criteria.currencies.any { it.trim().contains(expense.currency.trim(), ignoreCase = true) }
                    // 3. CATEGORY: Match if none selected OR if category is in set (Ignore Case)
                    val matchesCategory = criteria.categories.isEmpty() ||
                            criteria.categories.any { it.trim().equals(expense.category.trim(), ignoreCase = true) }

                    // 4. AMOUNT: Match if null OR within bounds
                    val matchesAmount = (criteria.minAmount == null || expense.amount >= criteria.minAmount) &&
                            (criteria.maxAmount == null || expense.amount <= criteria.maxAmount)

                    // FINAL AIM: Show only results that pass ALL active filters
                    matchesDate && matchesCurrency && matchesCategory && matchesAmount
                }
            }
        }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun updateFilter(criteria: FilterCriteria) {
        _filterCriteria.value = criteria
    }

    fun updateDefaultCurrency(code: String) {
        defaultCurrency = code
        prefs.edit().putString("default_currency", code).apply()
    }


    fun addExpense(expense: Expense) {
        viewModelScope.launch {
            dao.insertExpense(expense)
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            dao.deleteExpense(expense)
        }
    }

    suspend fun getCategorySpending(category: String, currency: String,startDate: Long): Double {
        return dao.getCategorySpending(category, currency, startDate) ?: 0.0
    }

    fun exportToCSV(): String {
        val csv = StringBuilder()
        csv.append("Title,Amount,Category,Date,Currency,Notes\n")
        return csv.toString()
    }

    fun deleteBudget(category: String,currency: String) {
        viewModelScope.launch {
            dao.deleteBudgetByCategoryAndCurrency(category,currency)
        }
    }


    fun getBudgetAmount(category: String, currency: String, onResult: (Double) -> Unit) {
        viewModelScope.launch {
            val amount = dao.getBudgetAmount(category, currency) ?: 0.0
            onResult(amount)
        }
    }



    fun addOrUpdateBudget(category: String, addedAmount: Double, currency: String) {
        viewModelScope.launch {
            // Check if this category+currency combo already exists
            val existingBudget = dao.getBudgetByCategoryAndCurrency(category, currency)

            if (existingBudget == null) {
                val newBudget = Budget(category = category, limit = addedAmount, currency = currency)
                val newId = dao.insertBudget(newBudget).toInt()

               dao.insertBudgetHistory(
                    BudgetHistory(
                        budgetId = newId,
                        amountAdded = addedAmount,
                        currency = currency,
                        dateMillis = System.currentTimeMillis()
                    )
                )

            } else {
                // CASE 2: Exists - Sum up the limit and add a new history record
                val updatedLimit = existingBudget.limit + addedAmount
                val updatedBudget = existingBudget.copy(limit = updatedLimit)
                dao.insertBudget(updatedBudget)

                dao.insertBudgetHistory(
                    BudgetHistory(
                        budgetId = existingBudget.id,
                        amountAdded = addedAmount, // Record just the increment
                        currency = currency,
                        dateMillis = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun deleteBudgetHistory(historyId: Int) {
        viewModelScope.launch {
            // Finding the entry to get the amountAdded
            val entry = dao.getHistoryEntryById(historyId)

            if (entry != null) {
                // Subtracting the amount from the main budget
                dao.subtractFromBudgetLimit(entry.budgetId, entry.amountAdded)

                // Deleting the history record
                dao.deleteBudgetHistory(historyId)
            }
        }
    }

    /*init {
        viewModelScope.launch {
            expenses.collect { list ->
                // Automatically check specific categories from your UI
                checkGroupedBudget(list, 10000.0, "Food", "₹")
                checkGroupedBudget(list, 15000.0, "Shopping", "₹")
            }
        }
    }
    private var hasNotified = false*/

    /*private fun checkGroupedBudget(expenses: List<Expense>, limit: Double, targetCategory: String, targetCurrency: String) {
        val total = expenses.filter {
            it.category.equals(targetCategory, ignoreCase = true) &&
                    it.currency.trim() == targetCurrency.trim()
        }.sumOf { it.amount }

        if (total >= limit) {
            val title = if (total > limit) "⚠️ Over Budget: $targetCategory" else "🎯 Budget Reached: $targetCategory"
            val message = "Spent $targetCurrency$total of limit $targetCurrency$limit"

            // Trigger System Notification (Fixes "never used" warning)
            showBudgetNotification(getApplication(), title, message)

            // Save to Database (Alerts History)
            viewModelScope.launch {
                try {
                    dao.insertAlert(
                        Alert(
                            title = title,
                            message = message,
                            category = targetCategory,
                            currency = targetCurrency
                        )
                    )
                }catch (e: Exception) {
                    // This will tell you if the database is rejecting the insert
                    Log.e("DB_ERROR", "Failed to insert alert: ${e.message}")
                }
            }
        }
    }*/
    // In ExpenseViewModel.kt

    fun triggerBudgetAlert(category: String, spent: Double, limit: Double, currency: String) {
        val symbol = CurrencyHelper.getCurrencySymbol(currency)

        val isOver = spent > limit
        val title = if (isOver) "⚠️ Over Budget: $category" else "🎯 Budget Reached: $category"

        // Formatting the message with category name and currency
        val formattedSpent = String.format(Locale.US, "%.2f", spent)
        val formattedLimit = String.format(Locale.US, "%.2f", limit)

        val message = if (isOver) "You've spent $symbol$formattedSpent of your $symbol$formattedLimit monthly limit for $category." else "You've reached $symbol$formattedSpent of your $symbol$formattedLimit monthly limit for $category."

        // 1. Show System Notification (with the specific category info)
        showBudgetNotification(getApplication(), title, message, category)

        // 2. Save to Alerts History Database (so it shows up in AlertsScreen)
        viewModelScope.launch {
            try {
                dao.insertAlert(
                    Alert(
                        title = title,
                        message = message,
                        category = category,
                        currency = currency,
                        timestamp = System.currentTimeMillis()
                    )
                )
            }catch (e: Exception) {
                // This will tell you if the database is rejecting the insert
                Log.e("DB_ERROR", "Failed to insert alert: ${e.message}")
            }
        }
    }

    fun deleteAlert(alert: Alert) {
        viewModelScope.launch {
            dao.deleteAlert(alert) // Ensure this exists in your ExpenseDao
        }
    }

    fun deleteAlertWithUndo(alert: Alert, onUndo: (Alert) -> Unit) {
        viewModelScope.launch {
            dao.deleteAlert(alert)
            // We pass the alert back to the UI logic for the Snackbar to use
            onUndo(alert)
        }
    }

    fun insertAlert(alert: Alert) {
        viewModelScope.launch {
            dao.insertAlert(alert)
        }
    }
}


// ==================== VIEW MODEL FACTORY ====================
class ExpenseViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExpenseViewModel::class.java)) {
            return ExpenseViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

// ==================== MAIN ACTIVITY ====================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ExpenseTrackerTheme {
                ExpenseTrackerApp()
            }
        }
    }
}

@Composable
fun ExpenseTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF2196F3),
            secondary = Color(0xFF03A9F4),
            background = Color(0xFFF5F5F5)
        ),
        content = content
    )
}

@Composable
fun ExpenseTrackerApp() {
    val navController = rememberNavController()
    val context = LocalContext.current

    val viewModel: ExpenseViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = ExpenseViewModelFactory(context.applicationContext as Application)
    )

    // Get the symbol dynamically using your CurrencyHelper
    val currentSymbol = CurrencyHelper.getCurrencySymbol(viewModel.defaultCurrency)

    // Observe current destination to highlight the correct icon
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                val items = listOf(
                    Triple("home", Icons.Default.Home, "Home"),
                    Triple("summary", Icons.Default.DateRange, "Summary"),
                    Triple("budget", Icons.Default.AccountBalance, "Budget"),
                    Triple("settings", Icons.Default.Settings, "Settings")
                )

                //val navBackStackEntry by navController.currentBackStackEntryAsState()
                //val currentDestination = navBackStackEntry?.destination?.route

                items.forEach { (route, icon, label) ->
                    val isSelected = currentDestination == route
                NavigationBarItem(
                    selected = isSelected,
                    label = {
                        Text(
                            text = label,
                            color = if (isSelected) Color(0xFF2196F3) else Color.Gray,
                            fontSize = 12.sp
                        )  },
                    icon = { Icon(icon, contentDescription = label, tint = if (isSelected) Color(0xFF2196F3) else Color.Gray) },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color(0xFF2196F3).copy(alpha = 0.1f), // Soft blue background for active icon
                        selectedIconColor = Color(0xFF2196F3),
                        unselectedIconColor = Color.Gray
                    ),
                    onClick = {
                        if (route == "home") {
                            viewModel.updateFilter(FilterCriteria()) // Clear filters

                            // FORCE POP: Go back to Home and clear everything above it
                            navController.navigate("home") {
                                popUpTo(navController.graph.startDestinationId) {
                                    inclusive = false
                                    saveState = false // Set to false to ensure a fresh Home screen
                                }
                                launchSingleTop = true
                            }
                        } else if (currentDestination != route) {
                            navController.navigate(route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
                }
            }
        }
    ) { innerPadding ->
        // The NavHost lives inside the Scaffold's content area
        NavHost(
            navController = navController,
            startDestination = "home",
            // prevents content from being hidden behind the bottom bar
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(navController, viewModel, currentSymbol)
            }
            composable("add") {
                AddExpenseScreen(navController, viewModel)
            }
            composable("summary") {
                SummaryScreen(navController, viewModel)
            }
            composable("budget") {
                BudgetScreen(navController, viewModel)
            }
            composable("settings") {
                SettingsScreen(navController, viewModel)
            }
            composable("filter") {
                FilterScreen(navController, viewModel)
            }
            composable("filtered_results") {
                FilteredResultsScreen(navController, viewModel)
            }
            composable("add") {
                AddExpenseScreen(navController, viewModel)
            }
            composable("alerts_history") {
                AlertsScreen(navController, viewModel)
            }
        }

    }
}

// ==================== HOME SCREEN ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController, viewModel: ExpenseViewModel, currencySymbol: String) {
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(context, "Notification permission denied. You won't see download progress.", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            launcher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }



    val allExpenses by viewModel.expenses.collectAsState(initial = emptyList())
    var showExportDialog by remember { mutableStateOf(false) }


    // var selectedTab by remember { mutableIntStateOf(0) }
    val expenses by viewModel.expenses.collectAsState(initial = emptyList())
    var showDeleteDialog by remember { mutableStateOf<Expense?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    //val expenses by viewModel.filteredExpenses.collectAsStateWithLifecycle()


    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Expense Tracker", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .width(160.dp) // Limits width so it doesn't overlap the title
                            .height(40.dp)
                            .background(
                                color = Color(0xFFF1F3F4), // Light grey background
                                shape = RoundedCornerShape(20.dp)
                            )
                            .padding(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color.Gray,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))

                        // Using BasicTextField for a clean look without the default underline
                        androidx.compose.foundation.text.BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp),
                            decorationBox = { innerTextField ->
                                if (searchQuery.isEmpty()) {
                                    Text("Search...", color = Color.Gray, fontSize = 14.sp)
                                }
                                innerTextField()
                            }
                        )

                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" }, // Clears the search text
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("add") },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, "Add Expense", tint = Color.White)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White)
        ) {
            // Group expenses by currency: { "USD" -> [exp1, exp2], "INR" -> [exp3] }
            val totalsByCurrency = expenses.groupBy { it.currency }

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // If there are no expenses, show a default card
                if (totalsByCurrency.isEmpty()) {
                    item {
                        ExpenseCard(currency = "Total", amount = 0.0, symbol = currencySymbol , count = 0)
                    }
                } else {
                    totalsByCurrency.forEach { (currency, currencyExpenses) ->
                        item {
                            val totalAmount = currencyExpenses.sumOf { it.amount }
                            val symbol = CurrencyHelper.getCurrencySymbol(currency)
                            ExpenseCard(
                                currency = currency,
                                amount = totalAmount,
                                symbol = symbol,
                                count = currencyExpenses.size
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                QuickActionButton(Icons.Default.DateRange, "Filter") { navController.navigate("filter") }
                QuickActionButton(Icons.Default.Share, "Export") { showExportDialog = true }
                QuickActionButton(Icons.Default.Notifications, "Alerts") {navController.navigate("alerts_history") }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "Recent Transactions",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            val filteredExpenses = expenses.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                        it.category.contains(searchQuery, ignoreCase = true)
            }

            if (filteredExpenses.isEmpty() && searchQuery.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 64.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Search, null, modifier = Modifier.size(80.dp), tint = Color.LightGray)
                    Text("No expenses match \"$searchQuery\"", color = Color.Gray)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                    items(filteredExpenses) { expense ->
                        ExpenseItem(expense = expense, showDelete = true, onDelete = { showDeleteDialog = expense })
                    }
                }
            }
        }
    }

    if (showDeleteDialog != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Delete Expense") },
            text = { Text("Are you sure you want to delete '${showDeleteDialog?.title}'?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog?.let { viewModel.deleteExpense(it) }
                        showDeleteDialog = null
                    }
                ) {
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Export & View Report", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
            text = { Text("Choose an action for your transactions.", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
            confirmButton = {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    val sdf = SimpleDateFormat("dd_MMM_yyyy  hh_mm_a", Locale.getDefault())
                    val csvName = "Expenses_Report_CSV_${sdf.format(Date())}.csv"
                    val pdfName = "Expenses_Report_PDF_${sdf.format(Date())}.pdf"
                    // Button pairs in rows
                    val actions = listOf(
                        "View CSV" to {
                            ExportUtils.createCSV(context, expenses) // Generates TempReport_Csv.csv
                            val file = File(context.cacheDir, "TempReport_Csv.csv")
                            ExportUtils.viewFile(context, file, csvName, "text/csv")
                        },
                        "View PDF" to {ExportUtils.createPDF(context, expenses) // Generates TempReport_Pdf.pdf
                            val file = File(context.cacheDir, "TempReport_Pdf.pdf")
                            ExportUtils.viewFile(context, file, pdfName, "application/pdf")},
                        "Share CSV" to {
                            ExportUtils.createCSV(context, expenses)
                            val file = File(context.cacheDir, "TempReport_Csv.csv")
                            ExportUtils.shareFile(context, file, csvName, "text/csv")
                        },
                        "Share PDF" to {
                            ExportUtils.createPDF(context, expenses)
                            val file = File(context.cacheDir, "TempReport_Pdf.pdf")
                            ExportUtils.shareFile(context, file, pdfName, "application/pdf")
                        },
                        "Download CSV" to {
                            // 1. Generate the file in cache
                            val uri = ExportUtils.createCSV(context, allExpenses)

                            // 2. Point to the EXACT name used in the function above
                            val cacheFile = File(context.cacheDir, "TempReport_Csv.csv")

                            if (uri != null && cacheFile.exists() && cacheFile.length() > 0) {
                                // This is the pretty name the user sees in their Downloads folder
                                //val publicName = "Expenses_Report_CSV_${System.currentTimeMillis()}.csv"
                                ExportUtils.downloadFile(context, cacheFile, csvName, "text/csv")
                            } else {
                                android.widget.Toast.makeText(context, "CSV Generation Failed", android.widget.Toast.LENGTH_SHORT).show()
                            }},
                        "Download PDF" to {
                            // 1. Generate the file
                            ExportUtils.createPDF(context, allExpenses)

                            // 2. Point to the EXACT file name created in createPDF
                            val tempFile = File(context.cacheDir, "TempReport_Pdf.pdf")

                            // 3. Download only if generation was successful
                            if (tempFile.exists()) {
                                //val finalName = "Expenses_Report_PDF_${System.currentTimeMillis()}.pdf"
                                ExportUtils.downloadFile(
                                    context,
                                    tempFile,
                                    pdfName,
                                    "application/pdf"
                                )
                            }
                        }
                    )

                    actions.chunked(2).forEach { rowActions ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                        ) {
                            rowActions.forEach { (label, action) ->
                                TextButton(
                                    onClick = { action(); showExportDialog = false },
                                    modifier = Modifier.width(120.dp), // Reduced Width
                                    shape = RoundedCornerShape(50),    // Fully Rounded/Circle Corners
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3)) // Standard Blue
                                ) {
                                    Text(label, fontSize = 12.sp, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun QuickActionButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(8.dp)
        ) {
            // Wrap the icon in a Surface or Box to constrain the click area
            Surface(
                onClick = onClick,
                shape = RoundedCornerShape(12.dp), // Matches your current square-round look
                color = Color(0xFFF0F0F0), // Your current light gray background
                modifier = Modifier.size(56.dp) // Fixed size for the click area
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = Color(0xFF2196F3) // Your current blue tint
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Text is OUTSIDE the clickable area
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = Color.DarkGray
            )
        }
}

@Composable
fun ExpenseItem(expense: Expense, showDelete: Boolean = true, onDelete: () -> Unit) {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F8F8))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = getCategoryColor(expense.category).copy(alpha = 0.2f)
                ) {
                    Icon(
                        getCategoryIcon(expense.category),
                        contentDescription = null,
                        modifier = Modifier.padding(8.dp),
                        tint = getCategoryColor(expense.category)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = expense.title, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Text(
                        text = "${expense.category} • ${dateFormat.format(Date(expense.date))}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    if (expense.notes.isNotEmpty()) {
                        Text(
                            text = expense.notes,
                            fontSize = 12.sp,
                            color = Color.Gray,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${CurrencyHelper.getCurrencySymbol(expense.currency)} ${String.format(Locale.US, "%.2f", expense.amount)}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                // ONLY SHOW DELETE IF showDelete IS TRUE
                if (showDelete) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                    }
                }
            }
        }
    }
}

fun getCategoryIcon(category: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when (category) {
        "Food" -> Icons.Default.Restaurant
        "Shopping" -> Icons.Default.ShoppingCart
        "Transport" -> Icons.Default.DirectionsCar
        "Entertainment" -> Icons.Default.Videocam
        "Utilities" -> Icons.Default.ElectricBolt
        "Health" -> Icons.Default.LocalHospital
        "Education" -> Icons.Default.School
        else -> Icons.Default.Category
    }
}

fun getCategoryColor(category: String): Color {
    return when (category) {
        "Food" -> Color(0xFFFF6B6B)
        "Shopping" -> Color(0xFF4ECDC4)
        "Transport" -> Color(0xFF45B7D1)
        "Entertainment" -> Color(0xFFFFA07A)
        "Utilities" -> Color(0xFF98D8C8)
        "Health" -> Color(0xFFE74C3C)
        "Education" -> Color(0xFF9B59B6)
        else -> Color(0xFFF7DC6F)
    }
}

@Composable
fun ExpenseCard(currency: String, amount: Double, symbol: String, count: Int) {
    Card(
        modifier = Modifier.width(280.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2196F3))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("$currency Expense", color = Color.White, fontSize = 14.sp)
            Text(
                "$symbol${String.format(Locale.US, "%.2f", amount)}",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "$count transactions",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 12.sp
            )
        }
    }
}