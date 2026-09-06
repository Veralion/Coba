package com.um980.rtk.terminal

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.um980.rtk.bluetooth.BtManager
import com.um980.rtk.databinding.ActivityTerminalBinding

class TerminalActivity : AppCompatActivity(), BtManager.Listener {

    private lateinit var binding: ActivityTerminalBinding
    private val log = StringBuilder()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTerminalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSend.setOnClickListener { sendCommand() }
    }

    override fun onStart() {
        super.onStart()
        BtManager.addListener(this)
    }

    override fun onStop() {
        super.onStop()
        BtManager.removeListener(this)
    }

    private fun sendCommand() {
        val cmd = binding.editCommand.text.toString()
        if (cmd.isBlank()) return
        if (!BtManager.isConnected) {
            Toast.makeText(this, "Belum terhubung ke HC-05", Toast.LENGTH_SHORT).show()
            return
        }
        appendLog("TX> $cmd")
        BtManager.sendLine(cmd)
        binding.editCommand.text.clear()
    }

    private fun appendLog(line: String) {
        log.append(line).append("\n")
        binding.txtLog.text = log.toString()
        binding.scrollView.post { binding.scrollView.fullScroll(View.FOCUS_DOWN) }
    }

    override fun onLineReceived(line: String) {
        appendLog("RX> $line")
    }

    override fun onConnectionStateChanged(connected: Boolean, deviceName: String?) {
        appendLog(if (connected) "-- Terhubung ke $deviceName --" else "-- Terputus --")
    }

    override fun onError(message: String) {
        appendLog("!! $message")
    }
}
