package com.ims.data.models

import java.util.Date

data class Report(
    val reportId: String,
    val type: String,
    val generatedAt: Date
) {
    var onExported: (() -> Unit)? = null

    fun export() {
        onExported?.invoke()
    }
}
