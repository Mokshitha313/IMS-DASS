package com.ims.data.models

data class AdmissionApplication(
    val applicationId: String,
    val applicantName: String,
    val dob: String,
    val address: String,
    val contactPhone: String,
    val applicantEmail: String,
    val academicBackground: String,
    val submittedAtMillis: Long,
    val documentUris: List<String>,
    val status: AdmissionStatus = AdmissionStatus.SUBMITTED,
    val reviewNote: String = "",
    val generatedUsername: String = "",
    val generatedPassword: String = ""
)

