package com.um980.rtk

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.um980.rtk.bluetooth.BtManager
import com.um980.rtk.databinding.ActivityMainBinding
import com.um980.rtk.hasil.HasilSurveyActivity
import com.um980.rtk.survey.SurveyActivity
import com.um980.rtk.terminal.TerminalActivity

class MainActivity : AppCompatActivity(), BtManager.Listener {

    private lateinit var binding: ActivityMainBinding
    private var pairedDevices: List<BluetoothDevice> = emptyList()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            loadPairedDevices()
        } else {
            Toast.makeText(this, "Izin Bluetooth diperlukan untuk melihat daftar device", Toast.LENGTH_LONG).show()
        }
    }

    private val enableBtLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { loadPairedDevices() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnConnect.setOnClickListener { onConnectClicked() }
        binding.btnSurvey.setOnClickListener {
            startActivity(Intent(this, SurveyActivity::class.java))
        }
        binding.btnHasilSurvey.setOnClickListener {
            startActivity(Intent(this, HasilSurveyActivity::class.java))
        }
        binding.btnTerminal.setOnClickListener {
            startActivity(Intent(this, TerminalActivity::class.java))
        }

        ensurePermissionThenLoad()
        updateStatus()
    }

    override fun onStart() {
        super.onStart()
        BtManager.addListener(this)
        updateStatus()
    }

    override fun onStop() {
        super.onStop()
        BtManager.removeListener(this)
    }

    private fun ensurePermissionThenLoad() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                return
            }
        }
        loadPairedDevices()
    }

    @SuppressLint("MissingPermission")
    private fun loadPairedDevices() {
        val adapter = BluetoothAdapter.getDefaultAdapter()
        if (adapter == null) {
            Toast.makeText(this, "Perangkat ini tidak mendukung Bluetooth", Toast.LENGTH_LONG).show()
            return
        }
        if (!adapter.isEnabled) {
            enableBtLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
            return
        }
        pairedDevices = adapter.bondedDevices.toList()
        val names = if (pairedDevices.isEmpty()) {
            listOf("Tidak ada device yang di-pairing")
        } else {
            pairedDevices.map { "${it.name} (${it.address})" }
        }
        binding.spinnerDevices.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, names)

        // Pilih otomatis device bernama HC-05 jika ada
        val hc05Index = pairedDevices.indexOfFirst { it.name?.contains("HC-05", true) == true }
        if (hc05Index >= 0) {
            binding.spinnerDevices.setSelection(hc05Index)
        }
    }

    @SuppressLint("MissingPermission")
    private fun onConnectClicked() {
        if (BtManager.isConnected) {
            BtManager.disconnect()
            return
        }
        val position = binding.spinnerDevices.selectedItemPosition
        if (position < 0 || position >= pairedDevices.size) {
            Toast.makeText(this, "Pilih device HC-05 terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }
        val device = pairedDevices[position]
        binding.txtStatus.text = "Status: Menghubungkan..."
        BtManager.connect(device) { success, error ->
            if (!success) {
                Toast.makeText(this, "Gagal konek: $error", Toast.LENGTH_LONG).show()
            }
            updateStatus()
        }
    }

    private fun updateStatus() {
        if (BtManager.isConnected) {
            binding.txtStatus.text = "Status: Connected (${BtManager.connectedDeviceName})"
            binding.btnConnect.text = "DISCONNECT"
        } else {
            binding.txtStatus.text = "Status: Disconnected"
            binding.btnConnect.text = "CONNECT"
        }
    }

    override fun onConnectionStateChanged(connected: Boolean, deviceName: String?) {
        updateStatus()
    }

    override fun onError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
