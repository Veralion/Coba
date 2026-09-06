package com.um980.rtk.gnss

import java.util.Locale

/**
 * Kumpulan command UM980 sesuai kebutuhan aplikasi.
 * Setiap command dikirim satu per satu oleh BtManager, diakhiri CR+LF.
 */
object Um980Commands {

    /**
     * Command untuk tombol MULAI SURVEY (menu SURVEY).
     * Menggunakan mode base dengan self-survey selama 60 detik.
     */
    fun surveyCommands(): List<String> = listOf(
        "unlogall com1",
        "unlogall com2",
        "config com1 115200",
        "config com2 115200",
        "mode base time 60 2.5 3.5",
        "RTCM1005 com2 10",
        "RTCM1006 com2 10",
        "RTCM1033 com2 10",
        "rtcm1075 com2 1",
        "rtcm1125 com2 1",
        "rtcm1085 com2 1",
        "rtcm1095 com2 1",
        "gngga com1 1",
        "saveconfig"
    )

    /**
     * Command untuk tombol KIRIM (menu HASIL SURVEY).
     * Menggunakan koordinat tetap (fixed base) hasil survey yang dipilih.
     */
    fun kirimCommands(lat: Double, lon: Double, height: Double): List<String> {
        val latStr = String.format(Locale.US, "%.8f", lat)
        val lonStr = String.format(Locale.US, "%.8f", lon)
        val hgtStr = String.format(Locale.US, "%.3f", height)
        return listOf(
            "unlogall com1",
            "unlogall com2",
            "config com1 115200",
            "config com2 115200",
            "mode base $latStr $lonStr $hgtStr",
            "RTCM1005 com2 10",
            "RTCM1006 com2 10",
            "RTCM1033 com2 10",
            "rtcm1075 com2 1",
            "rtcm1125 com2 1",
            "rtcm1085 com2 1",
            "rtcm1095 com2 1",
            "gngga com1 1",
            "saveconfig"
        )
    }
}
