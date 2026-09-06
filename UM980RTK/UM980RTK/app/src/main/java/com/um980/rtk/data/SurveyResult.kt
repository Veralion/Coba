package com.um980.rtk.data

/**
 * Satu hasil survey yang tersimpan secara lokal (persisten).
 */
data class SurveyResult(
    val id: Long,
    val name: String,
    val lat: Double,
    val lon: Double,
    val height: Double,
    val timestampMillis: Long
)
