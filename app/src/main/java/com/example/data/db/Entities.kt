package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val role: String = "user", // "user" or "admin"
    val age: Int = 30,
    val gender: String = "Male",
    val heightCm: Float = 175f,
    val weightKg: Float = 70f,
    val preExistingConditions: String = "None",
    val language: String = "en", // "en" or "hi"
    val avatarUrl: String = ""
)

@Entity(tableName = "predictions")
data class PredictionEntity(
    @PrimaryKey val id: String,
    val timestamp: Long = System.currentTimeMillis(),
    val symptomsJson: String, // List<String> encoded as JSON
    val age: Int,
    val gender: String,
    val durationDays: Int,
    val painLevel: Int,
    val topDiseasesJson: String, // List<DiseasePredictionResult> as JSON
    val reasoning: String,
    val influentialSymptomsJson: String,
    val severity: String, // "Low", "Medium", "High"
    val recommendedSpecialist: String,
    val nextSteps: String,
    val isEmergency: Boolean = false,
    val attachedReportSummary: String = ""
)

@Entity(tableName = "reports")
data class MedicalReportEntity(
    @PrimaryKey val id: String,
    val timestamp: Long = System.currentTimeMillis(),
    val title: String,
    val reportType: String, // CBC, LFT, KFT, Lipid, Thyroid, BloodSugar, ECG, Other
    val rawText: String,
    val extractedValuesJson: String,
    val aiSummary: String,
    val abnormalFlagsJson: String
)

@Entity(tableName = "diseases")
data class DiseaseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val description: String,
    val causes: String,
    val symptomsListJson: String,
    val riskFactors: String,
    val prevention: String,
    val homeCare: String,
    val lifestyle: String,
    val whenToConsultDoctor: String,
    val emergencyWarningSigns: String,
    val faqsJson: String
)

@Entity(tableName = "symptoms")
data class SymptomEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val searchKeywords: String
)

@Entity(tableName = "doctors")
data class DoctorEntity(
    @PrimaryKey val id: String,
    val name: String,
    val specialty: String,
    val hospital: String,
    val rating: Float,
    val experienceYears: Int,
    val contactInfo: String
)

@Entity(tableName = "hospitals")
data class HospitalEntity(
    @PrimaryKey val id: String,
    val name: String,
    val location: String,
    val emergencyContact: String,
    val distanceKm: Float,
    val rating: Float
)
