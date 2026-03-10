package com.fittrack.app.ui.screens

// FIX #8: Divider → HorizontalDivider (Divider is deprecated in Material3)
// FIX #9: Removed unused import com.github.mikephil.charting.utils.ColorTemplate
// FIX #10: Removed unused import androidx.compose.ui.platform.LocalContext

import android.graphics.Color
import android.view.ViewGroup
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.fittrack.app.viewmodel.MainViewModel
import com.fittrack.app.viewmodel.WeeklyChartEntry
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import androidx.compose.material3.HorizontalDivider


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(viewModel: MainViewModel) {
    val weeklyData  by viewModel.weeklyChartData.collectAsState()
    val hourlySteps by viewModel.hourlySteps.collectAsState()
    val avgSteps    by viewModel.averageSteps.collectAsState()
    val bestDay     by viewModel.bestDaySteps.collectAsState()
    val goalDays    by viewModel.goalAchievedCount.collectAsState()
    val weekly      by viewModel.weeklyAggregate.collectAsState()

    var selectedMetric by remember { mutableStateOf("steps") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Statistics",
            style      = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold
        )

        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatSummaryCard(Modifier.weight(1f), "Avg Steps/Day", "${avgSteps?.toInt() ?: 0}", "📊")
            StatSummaryCard(Modifier.weight(1f), "Best Day", "${bestDay ?: 0}", "🏆")
        }
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatSummaryCard(Modifier.weight(1f), "Goal Days", "$goalDays days", "🎯")
            StatSummaryCard(Modifier.weight(1f), "Weekly Total", "${weekly?.steps ?: 0}", "👟")
        }

        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    "7-Day Chart",
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("steps", "calories", "distance", "active").forEach { m ->
                        FilterChip(
                            selected = selectedMetric == m,
                            onClick  = { selectedMetric = m },
                            label    = {
                                Text(
                                    m.replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))

                if (weeklyData.isNotEmpty()) {
                    WeeklyBarChart(
                        data     = weeklyData,
                        metric   = selectedMetric,
                        modifier = Modifier.fillMaxWidth().height(200.dp)
                    )
                } else {
                    Box(
                        Modifier.fillMaxWidth().height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No data yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    "Today by Hour",
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                HourlyLineChart(
                    hourlySteps = hourlySteps.map { it.steps },
                    modifier    = Modifier.fillMaxWidth().height(180.dp)
                )
            }
        }

        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    "Weekly Breakdown",
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(12.dp))
                weeklyData.forEachIndexed { index, entry ->
                    WeekRow(entry = entry, goal = 10_000)
                    // FIX #8: HorizontalDivider replaces deprecated Divider
                    if (index < weeklyData.lastIndex) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun WeeklyBarChart(
    data:     List<WeeklyChartEntry>,
    metric:   String,
    modifier: Modifier = Modifier
) {
    AndroidView(
        factory = { ctx ->
            BarChart(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                description.isEnabled = false
                legend.isEnabled      = false
                setDrawGridBackground(false)
                setTouchEnabled(true)
                isDragEnabled  = false
                setScaleEnabled(false)
                setPinchZoom(false)
                axisRight.isEnabled = false
                axisLeft.apply {
                    textColor     = Color.GRAY
                    gridColor     = Color.parseColor("#22FFFFFF")
                    axisLineColor = Color.GRAY
                    textSize      = 10f
                }
                xAxis.apply {
                    position    = XAxis.XAxisPosition.BOTTOM
                    textColor   = Color.GRAY
                    gridColor   = Color.TRANSPARENT
                    textSize    = 10f
                    granularity = 1f
                }
                animateY(800)
            }
        },
        update = { chart ->
            val values = data.mapIndexed { i, e ->
                val y = when (metric) {
                    "calories" -> e.calories
                    "distance" -> e.distanceKm
                    "active"   -> e.activeMin.toFloat()
                    else       -> e.steps.toFloat()
                }
                BarEntry(i.toFloat(), y)
            }
            val colors = data.map { e ->
                if (e.goalAchieved && metric == "steps")
                    Color.parseColor("#6366F1")
                else
                    Color.parseColor("#818CF8")
            }
            val dataSet = BarDataSet(values, metric).apply {
                setColors(colors)
                valueTextColor = Color.GRAY
                valueTextSize  = 8f
            }
            chart.xAxis.valueFormatter = IndexAxisValueFormatter(data.map { it.dayLabel })
            chart.data = BarData(dataSet).apply { barWidth = 0.7f }
            chart.invalidate()
        },
        modifier = modifier
    )
}

@Composable
fun HourlyLineChart(
    hourlySteps: List<Int>,
    modifier:    Modifier = Modifier
) {
    val padded = (0..23).map { h -> hourlySteps.getOrElse(h) { 0 } }

    AndroidView(
        factory = { ctx ->
            LineChart(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                description.isEnabled = false
                legend.isEnabled      = false
                setDrawGridBackground(false)
                setTouchEnabled(true)
                isDragEnabled  = false
                setScaleEnabled(false)
                axisRight.isEnabled = false
                axisLeft.apply {
                    textColor = Color.GRAY
                    gridColor = Color.parseColor("#22FFFFFF")
                    textSize  = 10f
                }
                xAxis.apply {
                    position    = XAxis.XAxisPosition.BOTTOM
                    textColor   = Color.GRAY
                    gridColor   = Color.TRANSPARENT
                    textSize    = 9f
                    granularity = 4f
                }
                animateX(600)
            }
        },
        update = { chart ->
            val entries = padded.mapIndexed { i, v -> Entry(i.toFloat(), v.toFloat()) }
            val ds = LineDataSet(entries, "steps").apply {
                color        = Color.parseColor("#6366F1")
                lineWidth    = 2f
                setDrawCircles(false)
                setDrawValues(false)
                setDrawFilled(true)
                fillColor    = Color.parseColor("#6366F1")
                fillAlpha    = 50
                mode         = LineDataSet.Mode.CUBIC_BEZIER
            }
            chart.xAxis.valueFormatter = IndexAxisValueFormatter(
                (0..23).map { if (it % 4 == 0) "${it}h" else "" }
            )
            chart.data = LineData(ds)
            chart.invalidate()
        },
        modifier = modifier
    )
}

@Composable
fun StatSummaryCard(modifier: Modifier, label: String, value: String, icon: String) {
    Card(modifier = modifier, shape = RoundedCornerShape(16.dp)) {
        Column(
            Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(icon, style = MaterialTheme.typography.titleLarge)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun WeekRow(entry: WeeklyChartEntry, goal: Int) {
    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (entry.goalAchieved) Text("🏆")
            else Text("·", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(entry.dayLabel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text       = "${entry.steps} steps",
                style      = MaterialTheme.typography.bodyMedium,
                color      = if (entry.goalAchieved) MaterialTheme.colorScheme.primary
                             else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text  = "${entry.calories.toInt()} kcal · ${String.format("%.1f", entry.distanceKm)} km",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
