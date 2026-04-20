package com.ims.data.models

data class FormField(
    val fieldId: String,
    val label: String,
    val type: String,
    val value: String,
    val isRequired: Boolean
)
