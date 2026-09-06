package com.um980.rtk.gnss

/**
 * Parser sederhana untuk kalimat NMEA GNGGA / GPGGA yang dikirim UM980
 * melalui COM1.
 *
 * Format:
 * $GNGGA,hhmmss.ss,ddmm.mmmmmmm,N,dddmm.mmmmmmm,E,fix,numSat,hdop,alt,M,geoid,M,,*CS
 */
object GnggaParser {

    fun parse(rawLine: String): GnggaData? {
        val line = rawLine.trim()
        if (!line.contains("GGA")) return null

        val body = line.substringBefore("*").removePrefix("$")
        val parts = body.split(",")
        if (parts.isEmpty() || !parts[0].endsWith("GGA")) return null
        if (parts.size < 10) return null

        return try {
            val latRaw = parts[2]
            val ns = parts[3]
            val lonRaw = parts[4]
            val ew = parts[5]
            if (latRaw.isBlank() || lonRaw.isBlank()) return null

            val lat = toDecimalDegrees(latRaw, ns) ?: return null
            val lon = toDecimalDegrees(lonRaw, ew) ?: return null
            val fixQuality = parts[6].toIntOrNull() ?: 0
            val satellites = parts[7].toIntOrNull() ?: 0
            val hdop = parts[8].toDoubleOrNull() ?: 0.0
            val height = parts[9].toDoubleOrNull() ?: 0.0

            GnggaData(lat, lon, height, fixQuality, satellites, hdop, System.currentTimeMillis())
        } catch (e: Exception) {
            null
        }
    }

    private fun toDecimalDegrees(raw: String, hemisphere: String): Double? {
        val dotIndex = raw.indexOf('.')
        if (dotIndex < 2) return null
        val degLen = dotIndex - 2
        val deg = raw.substring(0, degLen).toDoubleOrNull() ?: return null
        val min = raw.substring(degLen).toDoubleOrNull() ?: return null
        var decimal = deg + (min / 60.0)
        if (hemisphere.equals("S", ignoreCase = true) || hemisphere.equals("W", ignoreCase = true)) {
            decimal = -decimal
        }
        return decimal
    }
}
