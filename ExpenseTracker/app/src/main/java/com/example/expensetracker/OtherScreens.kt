package com.example.expensetracker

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
//import kotlinx.coroutines.launch
//import java.util.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.itemsIndexed
import java.util.Locale
import java.util.Date
import java.util.Calendar

import java.text.SimpleDateFormat
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedCard

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar

import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Notes

import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.Share
import java.io.File
import android.content.Context
import android.os.Build

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.background

import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope

import androidx.compose.material3.SnackbarHostState
import kotlinx.coroutines.launch



// ==================== ADD EXPENSE SCREEN ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(navController: NavHostController, viewModel: ExpenseViewModel) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Food") }
    var currency by remember { mutableStateOf(viewModel.defaultCurrency) }
    var notes by remember { mutableStateOf("") }
    var expandedCategory by remember { mutableStateOf(false) }
    var expandedCurrency by remember { mutableStateOf(false) }
    var titleError by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf(false) }

    val categories = listOf("Food", "Shopping", "Transport", "Entertainment", "Utilities", "Health", "Education", "Other")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Expense") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it
                    if (it.isNotBlank()) titleError = false},
                label = { Text("Expense Title *") },
                isError = titleError,
                supportingText = {
                    if (titleError) {
                        Text(
                            text = "Please, enter your Expense Title to add expense item in your Expense List",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                leadingIcon = { Icon(Icons.Default.Edit, null) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically) {
                // Currency Selector with Symbol
                ExposedDropdownMenuBox(
                    expanded = expandedCurrency,
                    onExpandedChange = { expandedCurrency = !expandedCurrency },
                    modifier = Modifier.weight(0.45f)
                ) {
                    OutlinedTextField(
                        value = currency,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("") }, // Empty label to match the height of the Amount box
                        supportingText = {
                            // Provides empty space so it doesn't jump when the other side shows an error
                            if (amountError) { Text("") }
                        },
                        leadingIcon = {
                            Text(
                                CurrencyHelper.getCurrencySymbol(currency),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCurrency) },
                        modifier = Modifier.menuAnchor().fillMaxHeight(),
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 15.sp)
                    )

                    ExposedDropdownMenu(
                        expanded = expandedCurrency,
                        onDismissRequest = { expandedCurrency = false }
                    ) {
                        CurrencyHelper.currencies.forEach { currencyInfo ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                currencyInfo.symbol,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.width(30.dp)
                                            )
                                            Text(currencyInfo.code, fontWeight = FontWeight.Medium)
                                        }
                                        Text(
                                            currencyInfo.country,
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                    }
                                },
                                onClick = {
                                    currency = currencyInfo.code
                                    expandedCurrency = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Amount field with currency symbol
                OutlinedTextField(
                    value = amount,
                    onValueChange = {
                        // Only allow numeric input (digits and one decimal point)
                        if (it.all { char -> char.isDigit() || char == '.' }) {
                            amount = it
                            if (it.isNotBlank()) amountError = false // Clear error when typing
                        }},
                    label = { Text("Amount *") },
                    isError = amountError,
                    supportingText = {
                        if (amountError) {
                            Text(
                                text = "Please, enter your expense Amount",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    },
                    leadingIcon = {
                        Text(
                            CurrencyHelper.getCurrencySymbol(currency),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    modifier = Modifier.weight(0.55f).fillMaxHeight(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number) // Better UX for numbers
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            ExposedDropdownMenuBox(
                expanded = expandedCategory,
                onExpandedChange = { expandedCategory = !expandedCategory }
            ) {
                OutlinedTextField(
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category") },
                    leadingIcon = { Icon(getCategoryIcon(category), null) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategory) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )

                ExposedDropdownMenu(
                    expanded = expandedCategory,
                    onDismissRequest = { expandedCategory = false }
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(getCategoryIcon(cat), null, tint = getCategoryColor(cat))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(cat)
                                }
                            },
                            onClick = {
                                category = cat
                                expandedCategory = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (Optional)") },
                leadingIcon = { Icon(Icons.Default.Notes, null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    // Reset errors initially
                    titleError = title.isBlank()
                    amountError = amount.isBlank()

                    if (!titleError && !amountError) {
                        // Only proceed if BOTH title and amount are filled
                        val amountValue = amount.toDoubleOrNull() ?: 0.0
                        viewModel.addExpense(
                            Expense(
                                title = title,
                                amount = amountValue,
                                category = category,
                                currency = currency,
                                notes = notes
                            )
                        )
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Check, "Add")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Expense", color = Color.White, fontSize = 16.sp)
            }
        }
    }
}

// ==================== BUDGET SCREEN ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(navController: NavHostController, viewModel: ExpenseViewModel) {

    val budgetsWithHistory by viewModel.budgetsWithHistory.collectAsState(initial = emptyList())
    var showAddDialog by remember { mutableStateOf(false) }



    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Budget Tracker") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back",tint = Color(0xFF2196F3))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = Color(0xFF2196F3)
            ) {
                Icon(Icons.Default.Add, "Add Budget", tint = Color.White)
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            item {
                Text(
                    "Set Spending Monthly Limits for Categories",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            items(budgetsWithHistory) { item ->
                var spending by remember { mutableDoubleStateOf(0.0) }

                LaunchedEffect(item.budget) {
                    val cal = Calendar.getInstance()
                    cal.set(Calendar.DAY_OF_MONTH, 1)
                    cal.set(Calendar.HOUR_OF_DAY, 0)
                    spending = viewModel.getCategorySpending(item.budget.category, currency = item.budget.currency, startDate = cal.timeInMillis)

                    // 1. Calculate the current spending
                    spending = viewModel.getCategorySpending(
                        item.budget.category,
                        currency = item.budget.currency,
                        startDate = cal.timeInMillis
                    )

                    // This ensures it only triggers after 'spending' has been updated from the DB
                    if (spending >= item.budget.limit && item.budget.limit > 0) {
                        viewModel.triggerBudgetAlert(
                            category = item.budget.category,
                            spent = spending,
                            limit = item.budget.limit,
                            currency = item.budget.currency
                        )
                    }
                }

                BudgetCard(budgetWithHistory = item, spending = spending,viewModel = viewModel, onDelete = {
                    // This calls the function in MainActivity.kt from OtherScreens.kt
                    viewModel.deleteBudget(item.budget.category,item.budget.currency)
                })
            }

            if (budgetsWithHistory.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.AccountBalance,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("No budgets set", fontSize = 18.sp, fontWeight = FontWeight.Medium)
                            Text("Tap + to add your first budget", fontSize = 14.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddBudgetDialog(
            defaultCurrency = viewModel.defaultCurrency,
            onDismiss = { showAddDialog = false },
            onAdd = { category, limit, selectedCurrency->
                viewModel.addOrUpdateBudget(category, limit,currency = selectedCurrency)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun BudgetCard(budgetWithHistory: BudgetWithHistory, spending: Double,viewModel: ExpenseViewModel, onDelete: () -> Unit) {

    var showHistoryDialog by remember { mutableStateOf(false) }
    val budget = budgetWithHistory.budget
    val history = budgetWithHistory.history

    val progress = (spending / budget.limit).coerceIn(0.0, 1.0).toFloat()
    val isOverBudget = spending > budget.limit
    val extraAmount = if (isOverBudget) spending - budget.limit else 0.0
    val isAtLimit = spending == budget.limit && budget.limit > 0

    // Getting the dynamic symbol (e.g., ₹ or $) based on the budget's currency
    val currencySymbol = CurrencyHelper.getCurrencySymbol(budget.currency)
    // For date Formatting
    val sdf = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault())
    val dateString = sdf.format(java.util.Date(budget.createdAt))
    val orangeColor = Color(0xFFFFA500) // Standard Orange


    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isOverBudget -> Color(0xFFFFEBEE) // Light Red
                isAtLimit -> Color(0xFFFFF3E0)    // Light Orange
                else -> Color.White
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // Displaying the date at the TOP-LEFT
            Text(
                text = dateString,
                fontSize = 10.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Normal,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        getCategoryIcon(budget.category),
                        contentDescription = null,
                        tint = getCategoryColor(budget.category)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(budget.category, fontWeight = FontWeight.Bold)
                }

                // Status Text
                Text(
                    text = when {
                        isOverBudget -> "Over Budget!"
                        isAtLimit -> "Limit Reached"
                        else -> "On Track"
                    },
                    color = when {
                        isOverBudget -> Color.Red
                        isAtLimit -> orangeColor
                        else -> Color(0xFF4CAF50)
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                // The Delete Button
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete Budget",
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                }

            }

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = when {
                    isOverBudget -> Color.Red
                    isAtLimit -> orangeColor
                    else -> Color(0xFF4CAF50)
                },
                trackColor = Color(0xFFE0E0E0),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "$currencySymbol${String.format(Locale.US, "%.2f", spending)} spent",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Text(
                    text = "of $currencySymbol${String.format(Locale.US, "%.2f", budget.limit)}",
                    modifier = Modifier.clickable { showHistoryDialog = true },
                    fontSize = 14.sp,
                    color = if (isOverBudget) Color.Red else Color(0xFFFFD700),
                    fontWeight = FontWeight.Bold
                )
            }

            if (isAtLimit) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    thickness = 0.5.dp,
                    color = orangeColor.copy(alpha = 0.3f)
                )
                Text(
                    text = "You Spent your Monthly Limit",
                    color = orangeColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            } else if (isOverBudget) {
                Divider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    thickness = 0.5.dp,
                    color = Color.Red.copy(alpha = 0.2f)
                )
                Text(
                    text = "You are over budget by $currencySymbol${
                        String.format(
                            Locale.US,
                            "%.2f",
                            extraAmount
                        )
                    }!",
                    color = Color.Red,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    // DIALOG MUST BE INSIDE THE COMPOSABLE
    if (showHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            title = { Text("Budget History: ${budget.category}") },
            text = {
                Box(modifier = Modifier.heightIn(max = 300.dp)) {
                    LazyColumn {
                        // Correct itemsIndexed usage
                        itemsIndexed(history) { index, entry ->
                            val historyDate =
                                java.text.SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                                    .format(Date(entry.dateMillis))
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (index == 0) "Initially, $currencySymbol${entry.amountAdded} Budget added on $historyDate"
                                    else "$currencySymbol${entry.amountAdded} added on $historyDate",
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { viewModel.deleteBudgetHistory(entry.id)  }) {
                                    Icon(
                                        Icons.Default.Close,
                                        "Remove",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showHistoryDialog = false
                }) { Text("Close") }
            }
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBudgetDialog(defaultCurrency: String, onDismiss: () -> Unit, onAdd: (String, Double,String) -> Unit) {
    var category by remember { mutableStateOf("Food") }
    var limit by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf(defaultCurrency) }
    var expandedCategory by remember { mutableStateOf(false) }
    var expandedCurrency by remember { mutableStateOf(false) }
    val categories = listOf("Food", "Shopping", "Transport", "Entertainment", "Utilities", "Health", "Education", "Other")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Budget") },
        text = {
            Column {
                ExposedDropdownMenuBox(
                    expanded = expandedCategory,
                    onExpandedChange = { expandedCategory = !expandedCategory }
                ) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        leadingIcon = { Icon(getCategoryIcon(category), null) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategory) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )

                    ExposedDropdownMenu(
                        expanded = expandedCategory,
                        onDismissRequest = { expandedCategory = false }
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    category = cat
                                    expandedCategory = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Currency Selection Dropdown (Single Outlined Box)
                ExposedDropdownMenuBox(
                    expanded = expandedCurrency,
                    onExpandedChange = { expandedCurrency = !expandedCurrency }
                ) {
                    OutlinedTextField(
                        value = currency,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Currency") },
                        leadingIcon = {
                            Text(
                                text = CurrencyHelper.getCurrencySymbol(currency),
                                fontWeight = FontWeight.Bold
                            )
                        },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCurrency) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )

                    ExposedDropdownMenu(
                        expanded = expandedCurrency,
                        onDismissRequest = { expandedCurrency = false }
                    ) {
                        CurrencyHelper.currencies.forEach { currencyInfo ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(currencyInfo.symbol, modifier = Modifier.width(30.dp), fontWeight = FontWeight.Bold)
                                        Column {
                                            Text(currencyInfo.code, fontWeight = FontWeight.Medium)
                                            Text(currencyInfo.country, fontSize = 11.sp, color = Color.Gray)
                                        }
                                    }
                                },
                                onClick = {
                                    currency = currencyInfo.code
                                    expandedCurrency = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Monthly Limit Field
                OutlinedTextField(
                    value = limit,
                    onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) limit = it },
                    label = { Text("Monthly Limit") },
                    leadingIcon = {Text(
                        text = CurrencyHelper.getCurrencySymbol(currency),
                        fontWeight = FontWeight.Bold
                    ) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (limit.isNotBlank()) {
                        onAdd(category, limit.toDoubleOrNull() ?: 0.0,currency)
                    }
                }
            ) {
                Text("Add Budget")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// ==================== FILTER SCREEN ====================

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FilterScreen(navController: NavHostController, viewModel: ExpenseViewModel) {
    // 1. Observe filter state
    val criteria by viewModel.filterCriteria

    // 2. Local states for text input
    // We use 'LaunchedEffect' below to keep these in sync with the reset
    var minAmountText by remember { mutableStateOf(criteria.minAmount?.toString() ?: "") }
    var maxAmountText by remember { mutableStateOf(criteria.maxAmount?.toString() ?: "") }

    // 3. Reset local text fields if the ViewModel criteria is cleared externally
    LaunchedEffect(criteria) {
        if (criteria.minAmount == null) minAmountText = ""
        if (criteria.maxAmount == null) maxAmountText = ""
    }

    // 4. Date Picker States
    var showDatePicker by remember { mutableStateOf(false) }
    //val dateRangePickerState = rememberDateRangePickerState()
    val dateFormatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    val hasDateSet = criteria.startDate != 0L

    val dateRangePickerState = rememberDateRangePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                // Only allow dates that are today or in the past
                return utcTimeMillis <= System.currentTimeMillis()
            }

            override fun isSelectableYear(year: Int): Boolean {
                // Optional: prevent selecting years in the future
                return year <= java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
            }
        }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Filter", style = MaterialTheme.typography.titleLarge)
                        Text("Fine-tune your expense view", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        // GOAL: Clear all filters before going back
                        viewModel.updateFilter(FilterCriteria())
                        navController.popBackStack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Home",
                            tint = Color(0xFF2196F3)
                        )
                    }
                },
                actions = {
                    // Manual Reset Button
                    TextButton(onClick = {
                        viewModel.updateFilter(FilterCriteria())
                    }) {
                        Text("Reset All", color = Color.Red)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // --- DATE RANGE SECTION ---
            Text("Date Range", fontWeight = FontWeight.Bold)
            OutlinedCard(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(start = 16.dp, end = 4.dp).fillMaxWidth().height(56.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (hasDateSet)
                            "${dateFormatter.format(Date(criteria.startDate))} - ${dateFormatter.format(Date(criteria.endDate))}"
                        else "Select Date Range",
                        modifier = Modifier.weight(1f).clickable { showDatePicker = true }
                    )
                    if (hasDateSet) {
                        IconButton(onClick = {
                            viewModel.updateFilter(criteria.copy(startDate = 0L, endDate = Long.MAX_VALUE))
                        }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear Date", tint = Color.Red)
                        }
                    } else {
                        Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.padding(end = 12.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- CURRENCY (Multi-select) ---
            Text("Currency", fontWeight = FontWeight.Bold)
            val availableCurrencies = listOf("$ USD", "€ EUR", "£ GBP", "₹ INR", "¥ JPY", "A$ AUD", "C$ CAD")
            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availableCurrencies.forEach { curr ->
                    val isSelected = criteria.currencies.contains(curr)
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            val newCurrencies = criteria.currencies.toMutableSet()
                            if (isSelected) newCurrencies.remove(curr) else newCurrencies.add(curr)
                            viewModel.updateFilter(criteria.copy(currencies = newCurrencies))
                        },
                        label = { Text(curr) },
                        trailingIcon = {
                            if (isSelected) Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- AMOUNT RANGE ---
            Text("Amount Range", fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = minAmountText,
                    onValueChange = { minAmountText = it },
                    label = { Text("Min") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = maxAmountText,
                    onValueChange = { maxAmountText = it },
                    label = { Text("Max") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- CATEGORIES (Multi-select) ---
            Text("Categories", fontWeight = FontWeight.Bold)
            val categories = listOf("Food", "Shopping", "Transport", "Entertainment", "Utilities", "Health", "Education", "Other")
            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val isSelected = criteria.categories.contains(cat)
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            val newCats = criteria.categories.toMutableSet()
                            if (isSelected) newCats.remove(cat) else newCats.add(cat)
                            viewModel.updateFilter(criteria.copy(categories = newCats))
                        },
                        label = { Text(cat) },
                        trailingIcon = {
                            if (isSelected) Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- APPLY BUTTON ---
            Button(
                onClick = {
                    val min = minAmountText.toDoubleOrNull()
                    val max = maxAmountText.toDoubleOrNull()
                    viewModel.updateFilter(criteria.copy(minAmount = min, maxAmount = max))
                    navController.navigate("filtered_results")
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Apply Filters")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // --- DATE PICKER DIALOG ---
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val start = dateRangePickerState.selectedStartDateMillis
                    val end = dateRangePickerState.selectedEndDateMillis
                    if (start != null) {
                        val finalEnd = end ?: (start + 86399999L)
                        viewModel.updateFilter(criteria.copy(startDate = start, endDate = finalEnd))
                    }
                    showDatePicker = false
                }) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DateRangePicker(state = dateRangePickerState, modifier = Modifier.weight(1f))
        }
    }
}




@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilteredResultsScreen(navController: NavHostController, viewModel: ExpenseViewModel) {
    // 1. Collect the state (This removes the "never used" warning in ViewModel)
    val results by viewModel.filteredExpenses.collectAsStateWithLifecycle(initialValue = emptyList())
    val context = LocalContext.current

    // State to control dialog visibility
    var showExportDialog by remember { mutableStateOf(false) }

    /*val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted -> if (!isGranted) Toast.makeText(context, "Permission Denied", Toast.LENGTH_SHORT).show() }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            launcher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }*/

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Filtered Results (${results.size})") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF2196F3)
                        )
                    }
                },
                actions = {
                    // --- EXPORT BUTTON ---
                    if (results.isNotEmpty()) {
                        IconButton(onClick = { showExportDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Export Options",
                                tint = Color(0xFF2196F3)
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        if (results.isEmpty()) {
            // Show this if no results match the filter
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("No expenses found for these filters.", color = Color.Gray)
            }
        } else {
            // 2. Display the list
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
            ) {
                // items(results) will no longer be red if you used the import in Step 2
                items(results) { expense ->
                    ExpenseItem(
                        expense = expense,
                        showDelete = false, // This hides the icon here
                        onDelete = {}
                    )
                }
            }
        }

        // --- SHOW THE DIALOG ---
        if (showExportDialog) {
            ExportDialog(
                context = context,
                expenses = results, // Only passes the filtered results
                onDismiss = { showExportDialog = false }
            )
        }
    }
}

@Composable
fun ExportDialog(context: Context, expenses: List<Expense>, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Export Filtered Report", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val sdf = SimpleDateFormat("dd_MMM_yyyy  hh_mm_a", Locale.getDefault())

                val csvName = "Filtered_Expenses_CSV_${sdf.format(Date())}.csv"
                val pdfName = "Filtered_Expenses_PDF_${sdf.format(Date())}.pdf"

                val actions = listOf(
                    "View CSV" to {
                        ExportUtils.createCSV(context, expenses) // Generates TempReport_Csv.csv
                        val file = File(context.cacheDir, "TempReport_Csv.csv")
                        ExportUtils.viewFile(context, file, csvName, "text/csv") },
                    "View PDF" to {
                        ExportUtils.createPDF(context, expenses) // Generates TempReport_Pdf.pdf
                        val file = File(context.cacheDir, "TempReport_Pdf.pdf")
                        ExportUtils.viewFile(context, file, pdfName, "application/pdf")
                    },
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
                        val uri = ExportUtils.createCSV(context, expenses)

                        // 2. Point to the EXACT name used in the function above
                        val cacheFile = File(context.cacheDir, "TempReport_Csv.csv")

                        if (uri != null && cacheFile.exists() && cacheFile.length() > 0) {
                            ExportUtils.downloadFile(context, cacheFile, csvName, "text/csv")
                        } else {
                            android.widget.Toast.makeText(context, "CSV Generation Failed", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    },
                    "Download PDF" to {
                        // 1. Generate the file
                        ExportUtils.createPDF(context, expenses)

                        // 2. Point to the EXACT file name created in createPDF
                        val tempFile = File(context.cacheDir, "TempReport_Pdf.pdf")

                        // 3. Download only if generation was successful
                        if (tempFile.exists()) {
                            ExportUtils.downloadFile(
                                context,
                                tempFile,
                                pdfName,
                                "application/pdf"
                            )
                        }
                    }
                )

                actions.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    ) {
                        row.forEach { (label, action) ->
                            TextButton(
                                onClick = { action(); onDismiss() },
                                modifier = Modifier.weight(1f).height(45.dp),
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))
                            ) {
                                Text(label, fontSize = 11.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {} // Leave empty as buttons are in the text block
    )
}


// ==================== ALERTS SCREEN ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsScreen(navController: NavHostController, viewModel: ExpenseViewModel) {
    val alerts by viewModel.allAlerts.collectAsState()

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Alert History") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF2196F3)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (alerts.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("No alerts yet!", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = innerPadding
            ) {
                items(
                    items = alerts,
                    key = { it.id } // Critical for swipe animations
                ) { alert ->
                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = { dismissValue ->
                            if (dismissValue == SwipeToDismissBoxValue.EndToStart) {
                                // 1. Delete the alert
                                viewModel.deleteAlertWithUndo(alert) { deletedAlert ->
                                    // 2. Show Snackbar with Undo action
                                    scope.launch {
                                        val result = snackbarHostState.showSnackbar(
                                            message = "Alert deleted",
                                            actionLabel = "Undo",
                                            duration = SnackbarDuration.Short
                                        )
                                        // 3. If "Undo" clicked, re-insert
                                        if (result == SnackbarResult.ActionPerformed) {
                                            viewModel.insertAlert(deletedAlert)
                                        }
                                    }
                                }
                                true
                            } else false
                        }
                    )

                    SwipeToDismissBox(
                        state = dismissState,
                        enableDismissFromStartToEnd = false, // Only swipe left to delete
                        backgroundContent = {
                            val color = when (dismissState.targetValue) {
                                SwipeToDismissBoxValue.EndToStart -> Color.Red.copy(alpha = 0.8f)
                                else -> Color.Transparent
                            }
                            Box(
                                Modifier.fillMaxSize().background(color).padding(horizontal = 20.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.White)
                            }
                        }
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
                        ) {

                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                // Use your category helper here!
                                Icon(
                                    imageVector = getCategoryIcon(alert.category),
                                    contentDescription = null,
                                    tint = getCategoryColor(alert.category),
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(Modifier.width(12.dp))

                                Column(Modifier.padding(16.dp)) {
                                    Text(
                                        alert.title,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Red
                                    )
                                    Text(alert.message)
                                    Text(
                                        text = SimpleDateFormat(
                                            "dd MMM, hh:mm a",
                                            Locale.getDefault()
                                        ).format(Date(alert.timestamp)),
                                        fontSize = 12.sp,
                                        color = Color.DarkGray
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== SETTINGS SCREEN ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavHostController, viewModel: ExpenseViewModel) {
    var showCurrencyDialog by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back",tint = Color(0xFF2196F3))
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            item {
                SettingItem(
                    icon = Icons.Default.Share,
                    title = "Export Data",
                    subtitle = "Export to CSV",
                    onClick = { viewModel.exportToCSV() }
                )
                SettingItem(
                    icon = Icons.Default.Notifications,
                    title = "Notifications",
                    subtitle = "Budget alerts and reminders",
                    onClick = { }
                )
                SettingItem(
                    icon = Icons.Default.Money,
                    title = "Default Currency",
                    subtitle = "${viewModel.defaultCurrency} (${CurrencyHelper.getCurrencySymbol(viewModel.defaultCurrency)})",
                    onClick = {showCurrencyDialog = true}
                )
                SettingItem(
                    icon = Icons.Default.Info,
                    title = "About",
                    subtitle = "Version 1.0.0",
                    onClick = { }
                )
            }
        }
    }

    if (showCurrencyDialog) {
        AlertDialog(
            onDismissRequest = { showCurrencyDialog = false },
            title = { Text("Select Default Currency") },
            text = {
                Box(modifier = Modifier.height(300.dp)) {
                    LazyColumn {
                        items(CurrencyHelper.currencies) { currencyInfo ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(currencyInfo.symbol, modifier = Modifier.width(30.dp), fontWeight = FontWeight.Bold)
                                        Column {
                                            Text(currencyInfo.code, fontWeight = FontWeight.Medium)
                                            Text(currencyInfo.country, fontSize = 11.sp, color = Color.Gray)
                                        }
                                    }
                                },
                                onClick = {
                                    viewModel.updateDefaultCurrency(currencyInfo.code)
                                    showCurrencyDialog = false
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCurrencyDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
fun SettingItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = Color(0xFF2196F3))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Medium)
                Text(subtitle, fontSize = 12.sp, color = Color.Gray)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
        }
    }
}