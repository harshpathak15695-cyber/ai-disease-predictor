package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.ui.components.EmergencyAlertCard
import com.example.ui.components.GlassCard
import com.example.ui.components.MedicalDisclaimerBanner
import com.example.ui.components.SeverityBadge
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.PredictionUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SymptomCheckerScreen(
    viewModel: MainViewModel,
    onNavigateToChatbot: () -> Unit
) {
    val selectedSymptoms by viewModel.selectedSymptoms.collectAsState()
    val age by viewModel.ageState.collectAsState()
    val gender by viewModel.genderState.collectAsState()
    val heightCm by viewModel.heightState.collectAsState()
    val weightKg by viewModel.weightState.collectAsState()
    val preExisting by viewModel.preExistingConditionsState.collectAsState()
    val durationDays by viewModel.durationDaysState.collectAsState()
    val painLevel by viewModel.painLevelState.collectAsState()
    val attachedReport by viewModel.attachedReportText.collectAsState()

    val availableSymptoms by viewModel.symptomList.collectAsState()
    val predictionUiState by viewModel.predictionUiState.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var showVoiceDialog by remember { mutableStateOf(false) }
    var voiceInputText by remember { mutableStateOf("") }

    val filteredSymptoms = availableSymptoms.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
                it.searchKeywords.contains(searchQuery, ignoreCase = true)
    }

    if (showVoiceDialog) {
        AlertDialog(
            onDismissRequest = { showVoiceDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Mic, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Voice Symptom Input (English / Hindi)")
                }
            },
            text = {
                Column {
                    Text(
                        text = "Speak or type your symptoms naturally e.g., 'I have severe headache and high fever since 3 days':",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = voiceInputText,
                        onValueChange = { voiceInputText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_input_textfield"),
                        placeholder = { Text("e.g., Mujhe 2 din se bukhar aur sirdard hai...") },
                        maxLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (voiceInputText.isNotBlank()) {
                            viewModel.processVoiceTranscription(voiceInputText)
                        }
                        showVoiceDialog = false
                        voiceInputText = ""
                    },
                    modifier = Modifier.testTag("confirm_voice_input_button")
                ) {
                    Text("Extract Symptoms")
                }
            },
            dismissButton = {
                TextButton(onClick = { showVoiceDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("symptom_checker_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "AI Symptom Checker",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Multi-feature ML prediction engine with confidence scores & rationale",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }

        item {
            MedicalDisclaimerBanner()
        }

        // Handle Prediction UI State: Success vs Idle / Loading
        when (val state = predictionUiState) {
            is PredictionUiState.Loading -> {
                item {
                    GlassCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Running XGBoost & Gemini Clinical Engine...",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Preprocessing symptoms, calculating probabilities & severity...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }

            is PredictionUiState.Success -> {
                val analysis = state.analysis

                item {
                    if (analysis.isEmergencyDetected) {
                        EmergencyAlertCard(emergencyText = analysis.emergencyActionText)
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    GlassCard {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "AI Prediction Report",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                SeverityBadge(severity = analysis.overallSeverity)
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Primary Specialist: ${analysis.primarySpecialist}",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = analysis.conciseSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                modifier = Modifier.padding(top = 4.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Predicted Top 5 Likely Diseases:",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                    }
                }

                items(analysis.topDiseases) { dis ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = dis.diseaseName,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Category: ${dis.category}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                }
                                Text(
                                    text = "${dis.probabilityPercentage}% Probability",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 14.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { dis.probabilityPercentage / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape)
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Rationale: ${dis.reasoning}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                            )

                            if (dis.influentialSymptoms.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Key Symptoms: ",
                                        fontWeight = FontWeight.SemiBold,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        text = dis.influentialSymptoms.joinToString(", "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }

                            if (dis.nextSteps.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Recommended Next Steps:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                dis.nextSteps.forEach { step ->
                                    Text(
                                        text = "• $step",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { viewModel.resetPredictionState() },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("check_new_symptoms_button")
                        ) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("New Check")
                        }

                        Button(
                            onClick = onNavigateToChatbot,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ask_ai_assistant_button")
                        ) {
                            Icon(imageVector = Icons.Default.MedicalServices, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ask AI Assistant")
                        }
                    }
                }
            }

            is PredictionUiState.Error -> {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "Prediction Error", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                            Text(text = state.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(onClick = { viewModel.resetPredictionState() }) {
                                Text("Retry")
                            }
                        }
                    }
                }
            }

            PredictionUiState.Idle -> {
                // Render Form
                item {
                    // Symptom Search & Voice Button
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "1. Select Symptoms",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Button(
                                    onClick = { showVoiceDialog = true },
                                    modifier = Modifier.testTag("voice_input_trigger_button")
                                ) {
                                    Icon(imageVector = Icons.Default.Mic, contentDescription = "Voice Input")
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Voice")
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("symptom_search_input"),
                                placeholder = { Text("Search symptoms (e.g. Fever, Chest Pain)...") },
                                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) }
                            )

                            // Available Symptoms Chips
                            Spacer(modifier = Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                filteredSymptoms.take(8).forEach { sym ->
                                    val isSelected = selectedSymptoms.contains(sym.name)
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            if (isSelected) viewModel.removeSymptom(sym.name)
                                            else viewModel.addSymptom(sym.name)
                                        },
                                        label = { Text(sym.name) },
                                        leadingIcon = if (isSelected) {
                                            { Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                        } else null
                                    )
                                }
                            }

                            // Selected Symptoms List
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Selected Symptoms (${selectedSymptoms.size}):",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                selectedSymptoms.forEach { sym ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer)
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = sym,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.sp
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Remove",
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clickable { viewModel.removeSymptom(sym) },
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Medical Parameters Section
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "2. Patient Vitals & History",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            // Age & Gender
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "Age: $age years", fontWeight = FontWeight.SemiBold)
                                    Slider(
                                        value = age.toFloat(),
                                        onValueChange = { viewModel.ageState.value = it.toInt() },
                                        valueRange = 1f..100f,
                                        modifier = Modifier.testTag("age_slider")
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "Gender", fontWeight = FontWeight.SemiBold)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(
                                            selected = gender == "Male",
                                            onClick = { viewModel.genderState.value = "Male" }
                                        )
                                        Text("Male", style = MaterialTheme.typography.bodySmall)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        RadioButton(
                                            selected = gender == "Female",
                                            onClick = { viewModel.genderState.value = "Female" }
                                        )
                                        Text("Female", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }

                            // Height & Weight
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                OutlinedTextField(
                                    value = heightCm.toString(),
                                    onValueChange = { viewModel.heightState.value = it.toFloatOrNull() ?: 170f },
                                    label = { Text("Height (cm)") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("height_input")
                                )
                                OutlinedTextField(
                                    value = weightKg.toString(),
                                    onValueChange = { viewModel.weightState.value = it.toFloatOrNull() ?: 70f },
                                    label = { Text("Weight (kg)") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("weight_input")
                                )
                            }

                            // Pre-existing conditions
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = preExisting,
                                onValueChange = { viewModel.preExistingConditionsState.value = it },
                                label = { Text("Pre-existing Medical Conditions") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pre_existing_conditions_input"),
                                placeholder = { Text("e.g. Hypertension, Diabetes, Asthma...") }
                            )

                            // Duration & Pain level
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(text = "Duration of Symptoms: $durationDays days", fontWeight = FontWeight.SemiBold)
                            Slider(
                                value = durationDays.toFloat(),
                                onValueChange = { viewModel.durationDaysState.value = it.toInt() },
                                valueRange = 1f..30f,
                                modifier = Modifier.testTag("duration_slider")
                            )

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Pain Level: $painLevel / 10", fontWeight = FontWeight.SemiBold)
                            Slider(
                                value = painLevel.toFloat(),
                                onValueChange = { viewModel.painLevelState.value = it.toInt() },
                                valueRange = 1f..10f,
                                modifier = Modifier.testTag("pain_level_slider")
                            )
                        }
                    }
                }

                // Submit Button
                item {
                    Button(
                        onClick = { viewModel.submitPrediction() },
                        enabled = selectedSymptoms.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("submit_prediction_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(imageVector = Icons.Default.MedicalServices, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Predict Top 5 Diseases & Analysis",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}
