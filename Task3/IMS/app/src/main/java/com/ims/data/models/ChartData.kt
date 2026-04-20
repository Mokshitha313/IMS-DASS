package com.ims.data.models

data class ChartData(
    val labels: List<String>,
    val values: List<Float>,
    val chartType: String
)
