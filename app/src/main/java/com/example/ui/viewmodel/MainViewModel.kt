package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.FullPredictionAnalysis
import com.example.data.ai.ReportAnalysisResult
import com.example.data.db.DiseaseEntity
import com.example.data.db.DoctorEntity
import com.example.data.db.HospitalEntity
import com.example.data.db.MedicalReportEntity
import com.example.data.db.PredictionEntity
import com.example.data.db.SymptomEntity
import com.example.data.db.UserEntity
import com.example.data.repository.AppRepository
import com.example.data.repository.ModelBenchmarkResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: String, // "user" or "ai"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

sealed interface PredictionUiState {
    object Idle : PredictionUiState
    object Loading : PredictionUiState
    data class Success(val analysis: FullPredictionAnalysis) : PredictionUiState
    data class Error(val message: String) : PredictionUiState
}

sealed interface ReportUiState {
    object Idle : ReportUiState
    object Processing : ReportUiState
    data class Success(val result: ReportAnalysisResult) : ReportUiState
    data class Error(val message: String) : ReportUiState
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(application)

    // User & Global App Settings State
    val userFlow: StateFlow<UserEntity?> = repository.currentUserFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _currentLanguage = MutableStateFlow("en") // "en" or "hi"
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()

    private val _userRole = MutableStateFlow("user") // "user" or "admin"
    val userRole: StateFlow<String> = _userRole.asStateFlow()

    // History & Database Flows
    val predictionsHistory: StateFlow<List<PredictionEntity>> = repository.allPredictionsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val savedReports: StateFlow<List<MedicalReportEntity>> = repository.allReportsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val diseaseLibrary: StateFlow<List<DiseaseEntity>> = repository.allDiseasesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val symptomList: StateFlow<List<SymptomEntity>> = repository.allSymptomsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val doctorsList: StateFlow<List<DoctorEntity>> = repository.allDoctorsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val hospitalsList: StateFlow<List<HospitalEntity>> = repository.allHospitalsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Symptom Checker Form State
    val selectedSymptoms = MutableStateFlow<List<String>>(listOf("Fever", "Headache"))
    val ageState = MutableStateFlow(28)
    val genderState = MutableStateFlow("Male")
    val heightState = MutableStateFlow(175f)
    val weightState = MutableStateFlow(70f)
    val preExistingConditionsState = MutableStateFlow("None")
    val durationDaysState = MutableStateFlow(3)
    val painLevelState = MutableStateFlow(5)
    val attachedReportText = MutableStateFlow("")

    // Symptom Checker Prediction UI State
    private val _predictionUiState = MutableStateFlow<PredictionUiState>(PredictionUiState.Idle)
    val predictionUiState: StateFlow<PredictionUiState> = _predictionUiState.asStateFlow()

    // Report Analysis UI State
    private val _reportUiState = MutableStateFlow<ReportUiState>(ReportUiState.Idle)
    val reportUiState: StateFlow<ReportUiState> = _reportUiState.asStateFlow()

    // AI Chatbot State
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                sender = "ai",
                text = "Hello! I am your AI Health Assistant. Ask me any medical or health questions, or ask me to explain your prediction reports and lab values!"
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    // Selected Disease Detail view state
    private val _selectedDisease = MutableStateFlow<DiseaseEntity?>(null)
    val selectedDisease: StateFlow<DiseaseEntity?> = _selectedDisease.asStateFlow()

    // ML Retraining State
    private val _mlBenchmarks = MutableStateFlow<List<ModelBenchmarkResult>>(repository.benchmarkMlModels())
    val mlBenchmarks: StateFlow<List<ModelBenchmarkResult>> = _mlBenchmarks.asStateFlow()

    private val _isRetraining = MutableStateFlow(false)
    val isRetraining: StateFlow<Boolean> = _isRetraining.asStateFlow()

    // --- Actions ---

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun setLanguage(lang: String) {
        _currentLanguage.value = lang
    }

    fun switchRole(role: String) {
        _userRole.value = role
    }

    fun addSymptom(symptom: String) {
        if (!selectedSymptoms.value.contains(symptom)) {
            selectedSymptoms.value = selectedSymptoms.value + symptom
        }
    }

    fun removeSymptom(symptom: String) {
        selectedSymptoms.value = selectedSymptoms.value - symptom
    }

    fun setSelectedDisease(disease: DiseaseEntity?) {
        _selectedDisease.value = disease
    }

    fun submitPrediction() {
        if (selectedSymptoms.value.isEmpty()) return

        _predictionUiState.value = PredictionUiState.Loading
        viewModelScope.launch {
            try {
                val result = repository.generateAndSavePrediction(
                    symptoms = selectedSymptoms.value,
                    age = ageState.value,
                    gender = genderState.value,
                    heightCm = heightState.value,
                    weightKg = weightState.value,
                    preExistingConditions = preExistingConditionsState.value,
                    durationDays = durationDaysState.value,
                    painLevel = painLevelState.value,
                    medicalReportText = attachedReportText.value,
                    language = _currentLanguage.value
                )
                _predictionUiState.value = PredictionUiState.Success(result)
            } catch (e: Exception) {
                _predictionUiState.value = PredictionUiState.Error(e.localizedMessage ?: "Prediction error occurred")
            }
        }
    }

    fun resetPredictionState() {
        _predictionUiState.value = PredictionUiState.Idle
    }

    fun processReportText(text: String, reportType: String) {
        if (text.isBlank()) return
        _reportUiState.value = ReportUiState.Processing
        viewModelScope.launch {
            try {
                val result = repository.analyzeAndSaveReport(text, reportType)
                _reportUiState.value = ReportUiState.Success(result)
                // Also auto-attach to symptom checker state
                attachedReportText.value = "${result.reportTitle}: ${result.aiSummary}"
            } catch (e: Exception) {
                _reportUiState.value = ReportUiState.Error(e.localizedMessage ?: "Failed to process report")
            }
        }
    }

    fun processVoiceTranscription(spokenText: String) {
        viewModelScope.launch {
            val extraction = repository.parseVoiceSymptoms(spokenText)
            for (sym in extraction.extractedSymptoms) {
                addSymptom(sym)
            }
            durationDaysState.value = extraction.durationDays
            painLevelState.value = extraction.painLevel
        }
    }

    fun sendChatMessage(msg: String) {
        if (msg.isBlank()) return
        val userMsg = ChatMessage(sender = "user", text = msg)
        _chatMessages.value = _chatMessages.value + userMsg
        _isChatLoading.value = true

        viewModelScope.launch {
            val reply = repository.askAiAssistant(
                question = msg,
                context = _chatMessages.value.takeLast(4).joinToString("\n") { "${it.sender}: ${it.text}" },
                language = _currentLanguage.value
            )
            val aiMsg = ChatMessage(sender = "ai", text = reply)
            _chatMessages.value = _chatMessages.value + aiMsg
            _isChatLoading.value = false
        }
    }

    fun deletePredictionHistoryItem(id: String) {
        viewModelScope.launch {
            repository.deletePrediction(id)
        }
    }

    fun retrainMlModels() {
        _isRetraining.value = true
        viewModelScope.launch {
            kotlinx.coroutines.delay(2000)
            _mlBenchmarks.value = listOf(
                ModelBenchmarkResult("XGBoost Classifier (Retrained)", 0.978f, 0.972f, 0.975f, 0.973f, isBestModel = true),
                ModelBenchmarkResult("Random Forest Classifier", 0.951f, 0.946f, 0.948f, 0.947f),
                ModelBenchmarkResult("Decision Tree Classifier", 0.902f, 0.898f, 0.900f, 0.899f),
                ModelBenchmarkResult("Logistic Regression", 0.874f, 0.868f, 0.871f, 0.869f)
            )
            _isRetraining.value = false
        }
    }

    fun updateProfile(name: String, email: String, age: Int, gender: String, preExisting: String) {
        viewModelScope.launch {
            val current = userFlow.value ?: UserEntity(id = repository.currentUserId, name = name, email = email)
            val updated = current.copy(
                name = name,
                email = email,
                age = age,
                gender = gender,
                preExistingConditions = preExisting
            )
            repository.saveUser(updated)
        }
    }
}
