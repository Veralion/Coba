package com.um980.rtk.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Penyimpanan lokal untuk hasil survey menggunakan SharedPreferences
 * dalam bentuk JSON array. Data tetap tersimpan setelah aplikasi ditutup.
 */
class SurveyRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun getAll(): List<SurveyResult> {
        val raw = prefs.getString(KEY_RESULTS, null) ?: return emptyList()
        val arr = JSONArray(raw)
        val list = ArrayList<SurveyResult>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                SurveyResult(
                    id = o.getLong("id"),
                    name = o.getString("name"),
                    lat = o.getDouble("lat"),
                    lon = o.getDouble("lon"),
                    height = o.getDouble("height"),
                    timestampMillis = o.getLong("ts")
                )
            )
        }
        return list.sortedByDescending { it.timestampMillis }
    }

    fun add(name: String, lat: Double, lon: Double, height: Double): SurveyResult {
        val result = SurveyResult(
            id = System.currentTimeMillis(),
            name = name,
            lat = lat,
            lon = lon,
            height = height,
            timestampMillis = System.currentTimeMillis()
        )
        val all = getAll().toMutableList()
        all.add(0, result)
        saveAll(all)
        return result
    }

    fun rename(id: Long, newName: String) {
        val all = getAll().toMutableList()
        val idx = all.indexOfFirst { it.id == id }
        if (idx >= 0) {
            all[idx] = all[idx].copy(name = newName)
            saveAll(all)
        }
    }

    fun delete(id: Long) {
        val all = getAll().toMutableList()
        all.removeAll { it.id == id }
        saveAll(all)
    }

    private fun saveAll(list: List<SurveyResult>) {
        val arr = JSONArray()
        for (r in list) {
            val o = JSONObject()
            o.put("id", r.id)
            o.put("name", r.name)
            o.put("lat", r.lat)
            o.put("lon", r.lon)
            o.put("height", r.height)
            o.put("ts", r.timestampMillis)
            arr.put(o)
        }
        prefs.edit().putString(KEY_RESULTS, arr.toString()).apply()
    }

    companion object {
        private const val PREF_NAME = "survey_results_pref"
        private const val KEY_RESULTS = "results_json"
    }
}
