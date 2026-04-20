package com.ims.data.models

data class AdmissionForm(
    val formId: String,
    val customFields: List<FormField>,
    val isActive: Boolean
)
