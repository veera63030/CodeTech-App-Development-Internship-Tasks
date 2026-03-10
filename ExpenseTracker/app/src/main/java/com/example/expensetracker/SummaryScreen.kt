package com.example.expensetracker

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import java.util.Locale
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryScreen(navController: NavHostController, viewModel: ExpenseViewModel) {
    val expenses by viewModel.expenses.collectAsState(initial = emptyList())
    // Grouping by currency is the most important part to avoid mixed-math errors
    val groupedExpenses = expenses.groupBy { it.currency }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Expense Summary") },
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
                .background(Color(0xFFF5F5F5))
        ) {
            if (groupedExpenses.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No expenses to display", color = Color.Gray)
                    }
                }
            } else {
                // This creates a dedicated summary section for every currency used
                groupedExpenses.forEach { (currency, currencyExpenses) ->
                    item {
                        CurrencySummarySection(
                            currency = currency,
                            expenses = currencyExpenses,
                            viewModel = viewModel
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun CategoryStatRowWithBudget(
    category: String,
    spent: Double,
    budget: Double,
    remaining: Double,
    percentage: Double,
    currencySymbol: String
) {
    val isOver = remaining < 0

    Column(modifier = Modifier.padding(vertical = 4.dp)) {

        //Text("Debug: Budget for $category is $budget", fontSize = 10.sp, color = Color.Blue)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(getCategoryIcon(category), null, tint = getCategoryColor(category), modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                // Displays: Category (00.0%)
                Text("$category (${String.format(Locale.US, "%.1f", percentage)}%)", fontSize = 14.sp)
            }
            Text("$currencySymbol${String.format(Locale.US, "%.2f", spent)}", fontWeight = FontWeight.Bold)
        }

        // Budget comparison text
        if (budget > 0) {
            Text(
                text = if (isOver) "Over by $currencySymbol${String.format(Locale.US, "%.2f", -remaining)}"
                else "$currencySymbol${String.format(Locale.US, "%.2f", remaining)} remaining",
                fontSize = 12.sp,
                color = if (isOver) Color.Red else Color(0xFF4CAF50)
            )
        }


        LinearProgressIndicator(
            progress = { if (budget > 0) (spent / budget).coerceAtMost(1.0).toFloat() else 0f },
            modifier = Modifier.fillMaxWidth().height(6.dp).padding(vertical = 4.dp),
            color = if (budget > 0 && isOver) Color.Red else getCategoryColor(category),
            trackColor = Color(0xFFE0E0E0)
        )
    }
}


@Composable
fun PieChart(categoryExpenses: Map<String, Double>) {
    val total = categoryExpenses.values.sum()

    Canvas(modifier = Modifier.size(200.dp)) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val radius = size.minDimension / 2.2f

        var startAngle = -90f

        categoryExpenses.forEach { (category, amount) ->
            val sweepAngle = (amount / total * 360).toFloat()

            drawArc(
                color = getCategoryColor(category),
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = true,
                topLeft = Offset(centerX - radius, centerY - radius),
                size = Size(radius * 2, radius * 2)
            )

            startAngle += sweepAngle
        }

        drawCircle(
            color = Color.White,
            radius = radius * 0.5f,
            center = Offset(centerX, centerY)
        )

        drawCircle(
            color = Color.White,
            radius = radius,
            center = Offset(centerX, centerY),
            style = Stroke(width = 3f)
        )
    }
}

@Composable
fun CurrencySummarySection(
    currency: String,
    expenses: List<Expense>,
    viewModel: ExpenseViewModel
) {
    val totalSpending = expenses.sumOf { it.amount }
    val symbol = CurrencyHelper.getCurrencySymbol(currency)
    val categoryExpenses = expenses.groupBy { it.category }
        .mapValues { (_, list) -> list.sumOf { it.amount } }

    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("$currency Expense", fontSize = 14.sp, color = Color.Gray)
            Text(
                "$symbol${String.format(Locale.US, "%.2f", totalSpending)}",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(24.dp))


            Box(
                modifier = Modifier.fillMaxWidth().height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                PieChart(categoryExpenses = categoryExpenses)
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Category Breakdown", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(12.dp))


            categoryExpenses.forEach { (category, spentAmount) ->
                var budgetLimit by remember { mutableDoubleStateOf(0.0) }

                LaunchedEffect(category, currency) {
                    viewModel.getBudgetAmount(category, currency) { limit ->
                        // LOG 1: Check what comes back from the DB
                        //android.util.Log.d("BudgetDebug", "Category: $category, Currency: $currency, DB Result: $limit")
                        budgetLimit = limit
                    }
                }

                val currentRemaining = budgetLimit - spentAmount
                val percentage = if (totalSpending > 0) (spentAmount / totalSpending * 100) else 0.0
                // LOG 2: Check if 'budgetLimit' actually updated before passing to UI
                //android.util.Log.d("BudgetDebug", "Final for UI -> Category: $category, Budget: $budgetLimit")


                CategoryStatRowWithBudget(
                    category = category,
                    spent = spentAmount,
                    budget = budgetLimit,
                    remaining = currentRemaining,
                    percentage = percentage,
                    currencySymbol = symbol
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}