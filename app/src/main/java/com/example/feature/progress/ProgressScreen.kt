package com.example.feature.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.domain.AssessmentComparison
import com.example.core.domain.DomainRuleRegistry
import com.example.core.domain.DomainRuleSet
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalAppStrings
import com.example.core.i18n.LocalExtendedStrings
import com.example.core.model.AssessmentCategory
import com.example.core.model.AssessmentProtocol
import com.example.core.model.AssessmentStatus
import com.example.core.model.ProgressMetric
import com.example.core.model.UserProfile
import com.example.core.model.UserRole
import com.example.feature.assessments.RecordAssessmentDialog
import com.example.feature.assessments.assessmentsSectionItems

@Composable
fun ProgressScreen(
    profile: UserProfile,
    students: List<UserProfile>,
    metrics: List<ProgressMetric>,
    selectedStudentId: String?,
    onSelectStudent: (String?) -> Unit,
    onLogMetric: (
        targetStudentUid: String?,
        weightKg: Double,
        bodyFat: Double?,
        waistCm: Double?,
        chestCm: Double?,
        armCm: Double?,
        bench1Rm: Double?,
        squat1Rm: Double?,
        deadlift1Rm: Double?,
        note: String
    ) -> Unit,
    onExportJson: () -> String,
    onImportJson: (String) -> Unit,
    assessmentComparisons: List<AssessmentComparison> = emptyList(),
    ruleSet: DomainRuleSet = DomainRuleRegistry.productionDefault(),
    selectedLanguage: AppLanguage = AppLanguage.ENGLISH,
    onRecordAssessment: (
        protocol: AssessmentProtocol,
        status: AssessmentStatus,
        primaryValue: Double?,
        secondaryValue: Double?,
        skipOrStopReason: String,
        notes: String,
        targetStudentUid: String?
    ) -> Unit = { _, _, _, _, _, _, _ -> }
) {
    val s = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    val clipboard = LocalClipboardManager.current
    val isCoach = profile.userRole == UserRole.COACH

    var selectedSubTab by remember { mutableIntStateOf(0) }
    var assessCategoryFilter by remember { mutableStateOf<AssessmentCategory?>(null) }
    var activeAssessmentProtocol by remember { mutableStateOf<AssessmentProtocol?>(null) }

    var showMetricDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf<String?>(null) }
    var showImportDialog by remember { mutableStateOf(false) }

    val filteredMetrics = remember(metrics, selectedStudentId, isCoach) {
        if (isCoach && selectedStudentId != null) {
            metrics.filter { it.userId == selectedStudentId }
        } else {
            metrics
        }
    }
    val latest = filteredMetrics.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                text = { Text(ext.tabBodyMetrics) },
                modifier = Modifier.testTag("tab_body_metrics")
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                text = { Text(ext.tabAssessments) },
                modifier = Modifier.testTag("tab_assessments")
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (selectedSubTab == 1) {
                assessmentsSectionItems(
                    comparisons = assessmentComparisons,
                    selectedCategory = assessCategoryFilter,
                    onSelectCategory = { assessCategoryFilter = it },
                    selectedLanguage = selectedLanguage,
                    ruleSet = ruleSet,
                    onOpenRecordDialog = { activeAssessmentProtocol = it }
                )
            } else {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s.progressTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { showMetricDialog = true },
                            modifier = Modifier.testTag("log_metric_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(s.logMetricButton)
                        }
                    }
                }

                if (isCoach && students.isNotEmpty()) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedStudentId == null,
                                    onClick = { onSelectStudent(null) },
                                    label = { Text(s.allAthletes) }
                                )
                            }
                            items(students, key = { it.userId }) { st ->
                                FilterChip(
                                    selected = selectedStudentId == st.userId,
                                    onClick = { onSelectStudent(st.userId) },
                                    label = { Text(st.displayName) }
                                )
                            }
                        }
                    }
                }

        // Smooth Weight Trend Chart
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = s.weightTrendTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (latest != null) {
                            Text(
                                text = "${latest.weightKg} ${s.weightKgLabel}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    WeightTrendChart(
                        points = filteredMetrics.take(12).reversed().map { it.weightKg.toFloat() },
                        lineColor = MaterialTheme.colorScheme.primary,
                        gridColor = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }

        // Strength 1RM Benchmarks
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = s.strength1RmTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricTile(
                            label = s.benchLabel,
                            value = latest?.bench1RmKg?.let { "${it.toInt()} ${s.weightKgLabel}" } ?: "--",
                            accent = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = s.squatLabel,
                            value = latest?.squat1RmKg?.let { "${it.toInt()} ${s.weightKgLabel}" } ?: "--",
                            accent = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = s.deadliftLabel,
                            value = latest?.deadlift1RmKg?.let { "${it.toInt()} ${s.weightKgLabel}" } ?: "--",
                            accent = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = s.bodyMeasurementsTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricTile(
                            label = s.bodyFatLabel,
                            value = latest?.bodyFatPercent?.let { "$it%" } ?: "--",
                            accent = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = s.waistLabel,
                            value = latest?.waistCm?.let { "$it" } ?: "--",
                            accent = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = s.chestLabel,
                            value = latest?.chestCm?.let { "$it" } ?: "--",
                            accent = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = s.armLabel,
                            value = latest?.armCm?.let { "$it" } ?: "--",
                            accent = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // OpenGym JSON Portability
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = s.dataPortabilityTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = s.dataPortabilityDesc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showExportDialog = onExportJson() },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("export_json_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(s.exportJsonButton)
                        }
                        Button(
                            onClick = { showImportDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("import_json_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            )
                        ) {
                            Icon(Icons.Filled.Upload, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(s.importJsonButton)
                        }
                    }
                }
            }
        }
            }
        }
    }

    val protocolToRecord = activeAssessmentProtocol
    if (protocolToRecord != null) {
        RecordAssessmentDialog(
            protocol = protocolToRecord,
            selectedLanguage = selectedLanguage,
            onDismiss = { activeAssessmentProtocol = null },
            onSave = { st, pv, sv, reason, notes ->
                onRecordAssessment(protocolToRecord, st, pv, sv, reason, notes, selectedStudentId)
                activeAssessmentProtocol = null
            }
        )
    }

    if (showMetricDialog) {
        LogMetricDialog(
            isCoach = isCoach,
            students = students,
            initialStudentId = selectedStudentId,
            onDismiss = { showMetricDialog = false },
            onSave = { stId, w, bf, waist, chest, arm, bench, squat, dead, note ->
                onLogMetric(stId, w, bf, waist, chest, arm, bench, squat, dead, note)
                showMetricDialog = false
            }
        )
    }

    if (showExportDialog != null) {
        AlertDialog(
            onDismissRequest = { showExportDialog = null },
            title = { Text(s.exportJsonButton) },
            text = {
                OutlinedTextField(
                    value = showExportDialog!!,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                )
            },
            confirmButton = {
                Button(onClick = {
                    clipboard.setText(AnnotatedString(showExportDialog!!))
                    showExportDialog = null
                }) {
                    Text(s.close)
                }
            }
        )
    }

    if (showImportDialog) {
        var jsonInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text(s.importJsonButton) },
            text = {
                OutlinedTextField(
                    value = jsonInput,
                    onValueChange = { jsonInput = it },
                    placeholder = { Text("{\"routines\":[...]}") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .testTag("import_json_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onImportJson(jsonInput)
                        showImportDialog = false
                    },
                    enabled = jsonInput.isNotBlank()
                ) {
                    Text(s.importJsonButton)
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text(s.cancel) }
            }
        )
    }
}

@Composable
private fun WeightTrendChart(
    points: List<Float>,
    lineColor: Color,
    gridColor: Color
) {
    val plotPoints = if (points.isEmpty()) listOf(75f, 74.8f, 74.5f) else if (points.size == 1) listOf(points[0], points[0]) else points
    val minV = (plotPoints.minOrNull() ?: 70f) - 1.5f
    val maxV = (plotPoints.maxOrNull() ?: 80f) + 1.5f
    val span = (maxV - minV).coerceAtLeast(1f)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
    ) {
        val h = size.height
        val w = size.width
        for (i in 1..3) {
            val y = h * (i / 4f)
            drawLine(
                color = gridColor.copy(alpha = 0.35f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.5f
            )
        }
        val path = Path()
        val fillPath = Path()
        plotPoints.forEachIndexed { idx, value ->
            val x = if (plotPoints.size <= 1) w / 2f else (idx.toFloat() / (plotPoints.size - 1)) * w
            val y = h - ((value - minV) / span) * (h * 0.85f) - (h * 0.08f)
            if (idx == 0) {
                path.moveTo(x, y)
                fillPath.moveTo(x, h)
                fillPath.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
            drawCircle(color = lineColor, radius = 6f, center = Offset(x, y))
        }
        fillPath.lineTo(w, h)
        fillPath.close()
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(listOf(lineColor.copy(alpha = 0.28f), Color.Transparent))
        )
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 5f, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = accent,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun LogMetricDialog(
    isCoach: Boolean,
    students: List<UserProfile>,
    initialStudentId: String?,
    onDismiss: () -> Unit,
    onSave: (
        targetStudentUid: String?,
        weightKg: Double,
        bodyFat: Double?,
        waistCm: Double?,
        chestCm: Double?,
        armCm: Double?,
        bench1Rm: Double?,
        squat1Rm: Double?,
        deadlift1Rm: Double?,
        note: String
    ) -> Unit
) {
    val s = LocalAppStrings.current
    var targetStudentId by remember { mutableStateOf(initialStudentId ?: students.firstOrNull()?.userId) }
    var weight by remember { mutableStateOf("75.0") }
    var bodyFat by remember { mutableStateOf("") }
    var waist by remember { mutableStateOf("") }
    var chest by remember { mutableStateOf("") }
    var arm by remember { mutableStateOf("") }
    var bench by remember { mutableStateOf("") }
    var squat by remember { mutableStateOf("") }
    var deadlift by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.logMetricButton) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isCoach && students.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(students, key = { it.userId }) { st ->
                            FilterChip(
                                selected = targetStudentId == st.userId,
                                onClick = { targetStudentId = st.userId },
                                label = { Text(st.displayName) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it.take(6) },
                    label = { Text("${s.weightKgLabel} *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth().testTag("metric_weight_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bodyFat,
                        onValueChange = { bodyFat = it.take(5) },
                        label = { Text(s.bodyFatLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = waist,
                        onValueChange = { waist = it.take(5) },
                        label = { Text(s.waistLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = chest,
                        onValueChange = { chest = it.take(5) },
                        label = { Text(s.chestLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = arm,
                        onValueChange = { arm = it.take(5) },
                        label = { Text(s.armLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bench,
                        onValueChange = { bench = it.take(5) },
                        label = { Text(s.benchLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = squat,
                        onValueChange = { squat = it.take(5) },
                        label = { Text(s.squatLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = deadlift,
                        onValueChange = { deadlift = it.take(5) },
                        label = { Text(s.deadliftLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(200) },
                    label = { Text(s.notesLabel) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = weight.toDoubleOrNull()?.coerceIn(20.0, 350.0) ?: 75.0
                    onSave(
                        targetStudentId,
                        w,
                        bodyFat.toDoubleOrNull(),
                        waist.toDoubleOrNull(),
                        chest.toDoubleOrNull(),
                        arm.toDoubleOrNull(),
                        bench.toDoubleOrNull(),
                        squat.toDoubleOrNull(),
                        deadlift.toDoubleOrNull(),
                        note
                    )
                },
                enabled = weight.toDoubleOrNull() != null,
                modifier = Modifier.testTag("save_metric_dialog_btn")
            ) {
                Text(s.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}
