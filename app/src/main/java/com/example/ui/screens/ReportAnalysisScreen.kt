package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.components.MedicalDisclaimerBanner
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.ReportUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportAnalysisScreen(
    viewModel: MainViewModel,
    onNavigateToSymptomChecker: () -> Unit
) {
    val reportUiState by viewModel.reportUiState.collectAsState()
    var selectedReportType by remember { mutableStateOf("Complete Blood Count (CBC)") }
    var reportInputText by remember { mutableStateOf("") }
    var isExpanded by remember { mutableStateOf(false) }

    val reportTypes = listOf(
        "Complete Blood Count (CBC)",
        "Blood Sugar (Fasting / PP / HbA1c)",
        "Liver Function Test (LFT)",
        "Kidney Function Test (KFT)",
        "Lipid Profile",
        "Thyroid Profile (TSH / T3 / T4)",
        "Urine Analysis",
        "ECG / Diagnostic Note"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("report_analysis_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Medical Report Analysis & Lab OCR",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "AI-powered extraction & interpretation of lab test parameters",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }

        item {
            MedicalDisclaimerBanner()
        }

        // Input / Preset Sample Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "1. Select Report Type & Input Data",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ExposedDropdownMenuBox(
                        expanded = isExpanded,
                        onExpandedChange = { isExpanded = !isExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedReportType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Report Type") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                                .testTag("report_type_dropdown")
                        )

                        ExposedDropdownMenu(
                            expanded = isExpanded,
                            onDismissRequest = { isExpanded = false }
                        ) {
                            reportTypes.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type) },
                                    onClick = {
                                        selectedReportType = type
                                        isExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = reportInputText,
                        onValueChange = { reportInputText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .testTag("report_text_input"),
                        placeholder = { Text("Paste medical report text or OCR output here (e.g., Hemoglobin 11.2, WBC 12500, Fasting Glucose 118 mg/dL)...") },
                        maxLines = 5
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Preset Loaders
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                reportInputText = "PATIENT CBC REPORT:\nHemoglobin: 10.8 g/dL (Low)\nWBC Total: 12,800 /uL (High)\nPlatelets: 240,000 /uL (Normal)\nRBC: 3.8 mill/uL\nMCV: 76 fL (Low)"
                                selectedReportType = "Complete Blood Count (CBC)"
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Sample CBC", fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                reportInputText = "LIVER & METABOLIC REPORT:\nFasting Blood Sugar: 126 mg/dL (High)\nHbA1c: 6.4% (Prediabetes)\nALT (SGPT): 65 U/L (High)\nAST (SGOT): 48 U/L\nSerum Bilirubin: 0.9 mg/dL"
                                selectedReportType = "Blood Sugar (Fasting / PP / HbA1c)"
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Sample Glucose", fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            viewModel.processReportText(reportInputText, selectedReportType)
                        },
                        enabled = reportInputText.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("analyze_report_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Analytics, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Analyze & Interpret Lab Report", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Analysis Results State
        when (val state = reportUiState) {
            is ReportUiState.Processing -> {
                item {
                    GlassCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Extracting Lab Parameters & Flagging Abnormalities...", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            is ReportUiState.Success -> {
                val res = state.result

                item {
                    GlassCard {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = res.reportTitle,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Recommended Specialist: ${res.recommendedSpecialist}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "AI Concise Summary:",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = res.aiSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }

                // Extracted Lab Parameter Cards
                item {
                    Text(
                        text = "Extracted Biomarkers (${res.extractedValues.size}):",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(res.extractedValues) { item ->
                    val (statusBg, statusText) = when (item.status.lowercase()) {
                        "high" -> Color(0xFFEF4444) to Color.White
                        "low" -> Color(0xFFF59E0B) to Color.Black
                        "abnormal" -> Color(0xFFDC2626) to Color.White
                        else -> Color(0xFF10B981) to Color.White
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.parameterName,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = "Observed: ${item.value} | Ref: ${item.referenceRange}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = item.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(statusBg)
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = item.status,
                                    color = statusText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = onNavigateToSymptomChecker,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("attach_report_to_symptom_checker_button")
                    ) {
                        Text("Include Report Findings in Symptom Checker")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null)
                    }
                }
            }

            is ReportUiState.Error -> {
                item {
                    Text(text = "Error: ${state.message}", color = MaterialTheme.colorScheme.error)
                }
            }

            ReportUiState.Idle -> { /* Idle */ }
        }
    }
}
