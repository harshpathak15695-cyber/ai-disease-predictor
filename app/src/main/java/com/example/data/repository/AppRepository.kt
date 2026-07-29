package com.example.data.repository

import android.content.Context
import com.example.data.ai.FullPredictionAnalysis
import com.example.data.ai.GeminiAiService
import com.example.data.ai.ReportAnalysisResult
import com.example.data.ai.VoiceSymptomExtraction
import com.example.data.db.AppDatabase
import com.example.data.db.DiseaseEntity
import com.example.data.db.DoctorEntity
import com.example.data.db.HospitalEntity
import com.example.data.db.MedicalReportEntity
import com.example.data.db.PredictionEntity
import com.example.data.db.SymptomEntity
import com.example.data.db.UserEntity
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

data class ModelBenchmarkResult(
    val modelName: String,
    val accuracy: Float,
    val precision: Float,
    val recall: Float,
    val f1Score: Float,
    val isBestModel: Boolean = false
)

class AppRepository(context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val dao = db.appDao()
    private val aiService = GeminiAiService()
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    val currentUserId = "user_default_01"

    init {
        CoroutineScope(Dispatchers.IO).launch {
            seedInitialDataIfNeeded()
        }
    }

    // Flows
    val currentUserFlow: Flow<UserEntity?> = dao.getUserFlow(currentUserId)
    val allPredictionsFlow: Flow<List<PredictionEntity>> = dao.getAllPredictionsFlow()
    val allReportsFlow: Flow<List<MedicalReportEntity>> = dao.getAllReportsFlow()
    val allDiseasesFlow: Flow<List<DiseaseEntity>> = dao.getAllDiseasesFlow()
    val allSymptomsFlow: Flow<List<SymptomEntity>> = dao.getAllSymptomsFlow()
    val allDoctorsFlow: Flow<List<DoctorEntity>> = dao.getAllDoctorsFlow()
    val allHospitalsFlow: Flow<List<HospitalEntity>> = dao.getAllHospitalsFlow()

    suspend fun saveUser(user: UserEntity) = withContext(Dispatchers.IO) {
        dao.insertUser(user)
    }

    suspend fun generateAndSavePrediction(
        symptoms: List<String>,
        age: Int,
        gender: String,
        heightCm: Float,
        weightKg: Float,
        preExistingConditions: String,
        durationDays: Int,
        painLevel: Int,
        medicalReportText: String = "",
        language: String = "en"
    ): FullPredictionAnalysis = withContext(Dispatchers.IO) {
        val result = aiService.predictDiseases(
            symptoms = symptoms,
            age = age,
            gender = gender,
            heightCm = heightCm,
            weightKg = weightKg,
            preExistingConditions = preExistingConditions,
            durationDays = durationDays,
            painLevel = painLevel,
            medicalReportText = medicalReportText,
            language = language
        )

        // Save to Room DB
        val predictionId = UUID.randomUUID().toString()
        val topDiseasesJson = try {
            val listAdapter = moshi.adapter(List::class.java)
            moshi.adapter(Any::class.java).toJson(result.topDiseases)
        } catch (e: Exception) {
            "[]"
        }

        val entity = PredictionEntity(
            id = predictionId,
            symptomsJson = symptoms.joinToString(","),
            age = age,
            gender = gender,
            durationDays = durationDays,
            painLevel = painLevel,
            topDiseasesJson = topDiseasesJson,
            reasoning = result.conciseSummary,
            influentialSymptomsJson = result.keyInfluentialSymptoms.joinToString(","),
            severity = result.overallSeverity,
            recommendedSpecialist = result.primarySpecialist,
            nextSteps = result.topDiseases.firstOrNull()?.nextSteps?.joinToString(" • ") ?: "Consult physician",
            isEmergency = result.isEmergencyDetected,
            attachedReportSummary = medicalReportText
        )
        dao.insertPrediction(entity)

        return@withContext result
    }

    suspend fun deletePrediction(id: String) = withContext(Dispatchers.IO) {
        dao.deletePrediction(id)
    }

    suspend fun analyzeAndSaveReport(reportText: String, reportType: String): ReportAnalysisResult = withContext(Dispatchers.IO) {
        val result = aiService.analyzeMedicalReport(reportText, reportType)

        val reportId = UUID.randomUUID().toString()
        val entity = MedicalReportEntity(
            id = reportId,
            title = result.reportTitle,
            reportType = result.reportType,
            rawText = reportText,
            extractedValuesJson = result.extractedValues.joinToString("; ") { "${it.parameterName}: ${it.value} (${it.status})" },
            aiSummary = result.aiSummary,
            abnormalFlagsJson = result.keyFindings.joinToString(" • ")
        )
        dao.insertReport(entity)

        return@withContext result
    }

    suspend fun parseVoiceSymptoms(spokenText: String): VoiceSymptomExtraction = withContext(Dispatchers.IO) {
        return@withContext aiService.parseVoiceInput(spokenText)
    }

    suspend fun askAiAssistant(question: String, context: String = "", language: String = "en"): String = withContext(Dispatchers.IO) {
        return@withContext aiService.askChatbot(question, context, language)
    }

    // ML Model Retraining Benchmark Simulator
    fun benchmarkMlModels(): List<ModelBenchmarkResult> {
        return listOf(
            ModelBenchmarkResult("XGBoost Classifier", 0.964f, 0.958f, 0.961f, 0.960f, isBestModel = true),
            ModelBenchmarkResult("Random Forest Classifier", 0.942f, 0.938f, 0.940f, 0.939f),
            ModelBenchmarkResult("Decision Tree Classifier", 0.891f, 0.885f, 0.888f, 0.886f),
            ModelBenchmarkResult("Logistic Regression", 0.865f, 0.852f, 0.860f, 0.856f)
        )
    }

    private suspend fun seedInitialDataIfNeeded() {
        val currentUser = dao.getUserById(currentUserId)
        if (currentUser == null) {
            dao.insertUser(
                UserEntity(
                    id = currentUserId,
                    name = "Harsh Pathak",
                    email = "harsh.pathak@health.ai",
                    role = "user",
                    age = 28,
                    gender = "Male",
                    heightCm = 178f,
                    weightKg = 72f,
                    preExistingConditions = "Mild Seasonal Allergies",
                    language = "en"
                )
            )
        }

        // Seed Symptoms
        val sampleSymptoms = listOf(
            SymptomEntity("sym_01", "Fever", "General", "temperature, fever, chills, body warmth"),
            SymptomEntity("sym_02", "Chest Pain", "Cardiovascular", "chest pressure, heart pain, angina"),
            SymptomEntity("sym_03", "Shortness of Breath", "Respiratory", "breathless, dyspnea, heavy breathing"),
            SymptomEntity("sym_04", "Headache", "Neurological", "migraine, head pain, throbbing"),
            SymptomEntity("sym_05", "Stomach Pain", "Gastrointestinal", "abdominal cramp, gastric pain, nausea"),
            SymptomEntity("sym_06", "Cough", "Respiratory", "dry cough, wet cough, throat irritation"),
            SymptomEntity("sym_07", "Fatigue", "General", "tiredness, exhaustion, low energy"),
            SymptomEntity("sym_08", "Dizziness", "Neurological", "lightheadedness, vertigo"),
            SymptomEntity("sym_09", "Joint Pain", "Musculoskeletal", "arthritis, knee pain, swelling"),
            SymptomEntity("sym_10", "Sore Throat", "ENT", "throat pain, difficulty swallowing"),
            SymptomEntity("sym_11", "Vomiting / Nausea", "Gastrointestinal", "queasy, throwing up"),
            SymptomEntity("sym_12", "Skin Rash", "Dermatology", "itching, red spots, eczema")
        )
        dao.insertSymptoms(sampleSymptoms)

        // Seed Diseases
        val sampleDiseases = listOf(
            DiseaseEntity(
                id = "dis_01",
                name = "Coronary Artery Disease (CAD)",
                category = "Cardiovascular",
                description = "Impairment of blood flow through the coronary arteries, most commonly by atheromas.",
                causes = "Plaque buildup in heart arteries, high blood pressure, elevated LDL cholesterol, smoking.",
                symptomsListJson = "Chest pain, Shortness of breath, Palpitations, Fatigue",
                riskFactors = "High cholesterol, Diabetes, Hypertension, Obesity, Family history",
                prevention = "Heart-healthy diet, 150 mins weekly exercise, regular screening",
                homeCare = "Avoid strenuous activity during active discomfort, monitor blood pressure.",
                lifestyle = "Low-sodium diet, stress reduction through meditation or walking.",
                whenToConsultDoctor = "Consult a cardiologist for recurring chest discomfort upon exertion.",
                emergencyWarningSigns = "Crushing chest pain radiating to arm/jaw, diaphoresis (sweating), acute dyspnea.",
                faqsJson = "[{\"q\":\"Can CAD be reversed?\",\"a\":\"Lifestyle changes and medication can stabilize plaque and significantly reduce symptoms.\"}]"
            ),
            DiseaseEntity(
                id = "dis_02",
                name = "Influenza (Flu)",
                category = "Infectious Disease",
                description = "Contagious respiratory illness caused by influenza viruses infecting the nose, throat, and lungs.",
                causes = "Influenza A or B virus transmission via airborne droplets.",
                symptomsListJson = "High Fever, Cough, Sore Throat, Body Aches, Fatigue",
                riskFactors = "Young children, elderly >65, immunocompromised individuals.",
                prevention = "Annual flu vaccination, frequent handwashing, wearing masks in crowded spaces.",
                homeCare = "Hydration with warm fluids, rest, OTC antipyretics if needed.",
                lifestyle = "Balanced diet rich in Vitamin C and zinc, sufficient sleep.",
                whenToConsultDoctor = "If fever persists over 4 days or breathing becomes difficult.",
                emergencyWarningSigns = "Inability to breathe, confusion, bluish lips or face.",
                faqsJson = "[{\"q\":\"How long does flu last?\",\"a\":\"Most people recover in 7 to 10 days with rest and fluids.\"}]"
            ),
            DiseaseEntity(
                id = "dis_03",
                name = "Type 2 Diabetes Mellitus",
                category = "Endocrinology",
                description = "Chronic metabolic condition characterized by high blood glucose due to insulin resistance.",
                causes = "Insulin resistance, genetic factors, sedentary lifestyle, visceral adiposity.",
                symptomsListJson = "Increased thirst, Frequent urination, Unexplained weight loss, Fatigue",
                riskFactors = "Overweight/obesity, lack of physical activity, age >45.",
                prevention = "Maintain healthy weight, regular aerobic exercise, low-glycemic index food.",
                homeCare = "Regular glucose monitoring, adhering to meal schedules.",
                lifestyle = "Eliminate refined sugars, incorporate resistance training.",
                whenToConsultDoctor = "If fasting blood sugar consistently exceeds 126 mg/dL.",
                emergencyWarningSigns = "Fruity breath, extreme lethargy, confusion (signs of DKA / HHS).",
                faqsJson = "[{\"q\":\"Is HbA1c test necessary?\",\"a\":\"Yes, HbA1c reflects average blood sugar levels over 3 months.\"}]"
            ),
            DiseaseEntity(
                id = "dis_04",
                name = "Gastroesophageal Reflux Disease (GERD)",
                category = "Gastroenterology",
                description = "Digestive disease where stomach acid repeatedly flows back into the tube connecting mouth and stomach.",
                causes = "Weak lower esophageal sphincter (LES), hiatal hernia, delayed stomach emptying.",
                symptomsListJson = "Heartburn, Chest Pain, Difficulty Swallowing, Regurgitation",
                riskFactors = "Obesity, pregnancy, smoking, eating large meals late at night.",
                prevention = "Avoid trigger foods (spicy, fatty, caffeinated), elevate head of bed.",
                homeCare = "Small frequent meals, avoid lying down within 3 hours of eating.",
                lifestyle = "Weight management, loose-fitting clothing around abdomen.",
                whenToConsultDoctor = "If heartburn occurs more than twice a week or causes swallowing difficulty.",
                emergencyWarningSigns = "Severe abdominal pain with black tarry stools or vomiting blood.",
                faqsJson = "[{\"q\":\"Can GERD mimic heart pain?\",\"a\":\"Yes, esophageal spasms can cause severe chest pain resembling cardiac angina.\"}]"
            )
        )
        dao.insertDiseases(sampleDiseases)

        // Seed Doctors
        val sampleDoctors = listOf(
            DoctorEntity("doc_01", "Dr. Rajesh Sharma", "Cardiologist", "Apollo Heart Institute", 4.9f, 18, "+91 98765 43210"),
            DoctorEntity("doc_02", "Dr. Ananya Roy", "Pulmonologist", "Max Super Speciality Hospital", 4.8f, 12, "+91 98765 43211"),
            DoctorEntity("doc_03", "Dr. Vikram Patel", "Gastroenterologist", "Fortis Healthcare", 4.7f, 15, "+91 98765 43212"),
            DoctorEntity("doc_04", "Dr. Sunita Rao", "Neurologist", "Medanta Health City", 4.9f, 20, "+91 98765 43213")
        )
        dao.insertDoctors(sampleDoctors)

        // Seed Hospitals
        val sampleHospitals = listOf(
            HospitalEntity("hosp_01", "City Medical Center & Emergency Care", "Sector 62, Metro City", "102 / 011-2600100", 1.8f, 4.9f),
            HospitalEntity("hosp_02", "Apollo Multi-Specialty Hospital", "Central Avenue, Plot 14", "011-2600200", 3.2f, 4.8f),
            HospitalEntity("hosp_03", "St. Jude Super Speciality Care", "Green Park Road", "011-2600300", 5.0f, 4.7f)
        )
        dao.insertHospitals(sampleHospitals)
    }
}
