package com.example.data.ai

data class DiseasePredictionResult(
    val diseaseName: String,
    val category: String,
    val probabilityPercentage: Int,
    val description: String,
    val reasoning: String,
    val influentialSymptoms: List<String>,
    val severity: String, // "Low", "Medium", "High"
    val recommendedSpecialist: String,
    val nextSteps: List<String>,
    val isEmergency: Boolean = false,
    val emergencyWarning: String = ""
)

data class FullPredictionAnalysis(
    val topDiseases: List<DiseasePredictionResult>,
    val overallSeverity: String, // "Low", "Medium", "High"
    val primarySpecialist: String,
    val keyInfluentialSymptoms: List<String>,
    val conciseSummary: String,
    val isEmergencyDetected: Boolean = false,
    val emergencyActionText: String = ""
)

data class LabReportValue(
    val parameterName: String,
    val value: String,
    val referenceRange: String,
    val status: String, // "Normal", "High", "Low", "Abnormal"
    val explanation: String
)

data class ReportAnalysisResult(
    val reportTitle: String,
    val reportType: String,
    val extractedValues: List<LabReportValue>,
    val aiSummary: String,
    val keyFindings: List<String>,
    val recommendedSpecialist: String
)

data class VoiceSymptomExtraction(
    val extractedSymptoms: List<String>,
    val durationDays: Int,
    val painLevel: Int,
    val additionalNotes: String
)

// Gemini API REST Requests & Responses
data class GeminiPart(
    val text: String? = null
)

data class GeminiContent(
    val role: String? = "user",
    val parts: List<GeminiPart>
)

data class GeminiGenerationConfig(
    val temperature: Float? = 0.2f,
    val topP: Float? = 0.95f,
    val topK: Int? = 40
)

data class GeminiRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig? = GeminiGenerationConfig()
)

data class GeminiCandidate(
    val content: GeminiContent?
)

data class GeminiResponse(
    val candidates: List<GeminiCandidate>?
)
