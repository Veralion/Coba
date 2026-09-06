package com.um980.rtk.gnss

/**
 * Data hasil parsing satu kalimat NMEA GNGGA/GPGGA dari UM980.
 */
data class GnggaData(
    val latitude: Double,
    val longitude: Double,
    val height: Double,
    val fixQuality: Int,
    val satellites: Int,
    val hdop: Double,
    val timestampMillis: Long
) {
    val fixLabel: String
        get() = when (fixQuality) {
            0 -> "Tidak Valid"
            1 -> "GPS (Single)"
            2 -> "DGPS"
            4 -> "RTK Fixed"
            5 -> "RTK Float"
            6 -> "Estimasi (Dead Reckoning)"
            else -> "Kode $fixQuality"
        }
}
