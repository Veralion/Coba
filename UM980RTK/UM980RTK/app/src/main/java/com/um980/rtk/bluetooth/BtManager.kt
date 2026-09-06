package com.um980.rtk.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.os.Handler
import android.os.Looper
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Singleton pengelola koneksi Bluetooth Classic (SPP) ke modul HC-05
 * yang terhubung ke UM980. Berlaku untuk seluruh aplikasi sehingga
 * status koneksi tetap terjaga saat berpindah antar menu (SURVEY,
 * HASIL SURVEY, TERMINAL).
 */
object BtManager {

    // UUID standar Serial Port Profile (SPP)
    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    interface Listener {
        fun onConnectionStateChanged(connected: Boolean, deviceName: String?) {}
        fun onLineReceived(line: String) {}
        fun onError(message: String) {}
    }

    private val listeners = CopyOnWriteArrayList<Listener>()
    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    var isConnected: Boolean = false
        private set

    var connectedDeviceName: String? = null
        private set

    private var socket: BluetoothSocket? = null
    private var inputStream: InputStream? = null
    private var outputStream: OutputStream? = null
    private var readThread: Thread? = null

    @Volatile
    private var keepReading = false

    fun addListener(l: Listener) {
        listeners.add(l)
    }

    fun removeListener(l: Listener) {
        listeners.remove(l)
    }

    /**
     * Menghubungkan ke perangkat Bluetooth (HC-05) yang sudah paired.
     * Proses koneksi berjalan di background thread, hasil dikembalikan
     * lewat callback [onResult] di main thread.
     */
    @SuppressLint("MissingPermission")
    fun connect(device: BluetoothDevice, onResult: (success: Boolean, error: String?) -> Unit) {
        if (isConnected) {
            onResult(true, null)
            return
        }
        Thread {
            var tmpSocket: BluetoothSocket? = null
            try {
                BluetoothAdapter.getDefaultAdapter()?.cancelDiscovery()
                tmpSocket = device.createRfcommSocketToServiceRecord(SPP_UUID)
                tmpSocket.connect()

                socket = tmpSocket
                inputStream = tmpSocket.inputStream
                outputStream = tmpSocket.outputStream
                isConnected = true
                connectedDeviceName = device.name

                startReading()

                mainHandler.post {
                    onResult(true, null)
                    listeners.forEach { it.onConnectionStateChanged(true, device.name) }
                }
            } catch (e: IOException) {
                try {
                    tmpSocket?.close()
                } catch (ignored: IOException) {
                }
                isConnected = false
                mainHandler.post {
                    onResult(false, e.message ?: "Gagal terhubung ke perangkat")
                    listeners.forEach { it.onError(e.message ?: "Gagal terhubung ke perangkat") }
                }
            }
        }.start()
    }

    fun disconnect() {
        keepReading = false
        try {
            socket?.close()
        } catch (ignored: IOException) {
        }
        socket = null
        inputStream = null
        outputStream = null
        isConnected = false
        val previousName = connectedDeviceName
        connectedDeviceName = null
        mainHandler.post {
            listeners.forEach { it.onConnectionStateChanged(false, previousName) }
        }
    }

    private fun startReading() {
        keepReading = true
        readThread = Thread {
            val buffer = StringBuilder()
            val bytes = ByteArray(1024)
            while (keepReading) {
                try {
                    val count = inputStream?.read(bytes) ?: -1
                    if (count > 0) {
                        val chunk = String(bytes, 0, count, Charsets.ISO_8859_1)
                        for (c in chunk) {
                            if (c == '\n') {
                                val line = buffer.toString().trim('\r', '\n', ' ')
                                buffer.setLength(0)
                                if (line.isNotEmpty()) {
                                    mainHandler.post {
                                        listeners.forEach { it.onLineReceived(line) }
                                    }
                                }
                            } else {
                                buffer.append(c)
                            }
                        }
                    } else if (count < 0) {
                        throw IOException("Stream input terputus")
                    }
                } catch (e: IOException) {
                    if (keepReading) {
                        keepReading = false
                        isConnected = false
                        val previousName = connectedDeviceName
                        connectedDeviceName = null
                        mainHandler.post {
                            listeners.forEach {
                                it.onError(e.message ?: "Koneksi Bluetooth terputus")
                                it.onConnectionStateChanged(false, previousName)
                            }
                        }
                    }
                }
            }
        }
        readThread?.start()
    }

    /**
     * Mengirim satu baris command ke UM980, otomatis ditutup dengan CR+LF.
     */
    fun sendLine(command: String): Boolean {
        return try {
            outputStream?.write((command + "\r\n").toByteArray(Charsets.ISO_8859_1))
            outputStream?.flush()
            true
        } catch (e: IOException) {
            mainHandler.post { listeners.forEach { it.onError(e.message ?: "Gagal mengirim data") } }
            false
        }
    }

    /**
     * Mengirim daftar command satu per satu dengan jeda [delayMs] milidetik
     * antar command, dijalankan di background thread agar UI tidak macet.
     */
    fun sendLines(commands: List<String>, delayMs: Long = 150L, onDone: (() -> Unit)? = null) {
        Thread {
            for (cmd in commands) {
                val ok = sendLine(cmd)
                if (!ok) break
                try {
                    Thread.sleep(delayMs)
                } catch (ignored: InterruptedException) {
                }
            }
            onDone?.let { done -> mainHandler.post { done() } }
        }.start()
    }
}
