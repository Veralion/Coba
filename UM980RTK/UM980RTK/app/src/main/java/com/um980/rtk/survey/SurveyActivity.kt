package com.um980.rtk.survey

import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.um980.rtk.bluetooth.BtManager
import com.um980.rtk.data.SurveyRepository
import com.um980.rtk.databinding.ActivitySurveyBinding
import com.um980.rtk.gnss.GnggaData
import com.um980.rtk.gnss.GnggaParser
import com.um980.rtk.gnss.Um980Commands
import java.text.SimpleDateFormat
import java.util.Locale

class SurveyActivity : AppCompatActivity(), BtManager.Listener {

    private lateinit var binding: ActivitySurveyBinding
    private lateinit var repository: SurveyRepository
    private var lastData: GnggaData? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySurveyBinding.inflate(layoutInflater)
        setContentView(binding.root)
        repository = SurveyRepository(this)

        binding.btnMulaiSurvey.setOnClickListener { mulaiSurvey() }
        binding.btnSimpanHasil.setOnClickListener { simpanHasil() }
        binding.btnSimpanHasil.isEnabled = false

        updateConnectionState()
    }

    override fun onStart() {
        super.onStart()
        BtManager.addListener(this)
        updateConnectionState()
    }

    override fun onStop() {
        super.onStop()
        BtManager.removeListener(this)
    }

    private fun updateConnectionState() {
        val connected = BtManager.isConnected
        binding.btnMulaiSurvey.isEnabled = connected
        if (!connected) {
            binding.txtSurveyStatus.text = "Hubungkan ke HC-05 terlebih dahulu (menu utama)"
        }
    }

    private fun mulaiSurvey() {
        if (!BtManager.isConnected) {
            Toast.makeText(this, "Belum terhubung ke HC-05", Toast.LENGTH_SHORT).show()
            return
        }
        binding.btnMulaiSurvey.isEnabled = false
        binding.txtSurveyStatus.text = "Mengirim perintah survey ke UM980..."
        BtManager.sendLines(Um980Commands.surveyCommands()) {
            binding.txtSurveyStatus.text = "Survey berjalan, menunggu data GNGGA..."
            binding.btnMulaiSurvey.isEnabled = true
        }
    }

    private fun simpanHasil() {
        val data = lastData
        if (data == null) {
            Toast.makeText(this, "Belum ada data GNGGA yang valid", Toast.LENGTH_SHORT).show()
            return
        }
        val input = EditText(this)
        input.inputType = InputType.TYPE_CLASS_TEXT
        input.hint = "Nama hasil survey"
        AlertDialog.Builder(this)
            .setTitle("Simpan Hasil Survey")
            .setView(input)
            .setPositiveButton("SIMPAN") { dialog, _ ->
                val name = input.text.toString().trim()
                if (name.isEmpty()) {
                    Toast.makeText(this, "Nama tidak boleh kosong", Toast.LENGTH_SHORT).show()
                } else {
                    repository.add(name, data.latitude, data.longitude, data.height)
                    Toast.makeText(this, "Hasil survey \"$name\" disimpan", Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            .setNegativeButton("BATAL") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    override fun onLineReceived(line: String) {
        val data = GnggaParser.parse(line) ?: return
        lastData = data
        binding.txtLat.text = "Latitude: ${"%.8f".format(data.latitude)}"
        binding.txtLon.text = "Longitude: ${"%.8f".format(data.longitude)}"
        binding.txtHeight.text = "Height: ${"%.3f".format(data.height)} m"
        binding.txtFix.text = "Fix: ${data.fixLabel}"
        binding.txtSatellites.text = "Jumlah Satelit: ${data.satellites}"
        binding.txtHdop.text = "HDOP: ${"%.2f".format(data.hdop)}"
        val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(data.timestampMillis)
        binding.txtSurveyStatus.text = "Data terakhir diterima pukul $time"
        binding.btnSimpanHasil.isEnabled = true
    }

    override fun onConnectionStateChanged(connected: Boolean, deviceName: String?) {
        updateConnectionState()
        if (!connected) {
            Toast.makeText(this, "Koneksi Bluetooth terputus", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
