package com.um980.rtk.hasil

import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.um980.rtk.bluetooth.BtManager
import com.um980.rtk.data.SurveyRepository
import com.um980.rtk.data.SurveyResult
import com.um980.rtk.databinding.ActivityHasilSurveyBinding
import com.um980.rtk.gnss.Um980Commands

class HasilSurveyActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHasilSurveyBinding
    private lateinit var repository: SurveyRepository
    private lateinit var adapter: SurveyAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHasilSurveyBinding.inflate(layoutInflater)
        setContentView(binding.root)
        repository = SurveyRepository(this)

        adapter = SurveyAdapter(
            onKirim = { kirimHasil(it) },
            onRename = { renameHasil(it) },
            onHapus = { hapusHasil(it) }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
        refreshList()
    }

    override fun onResume() {
        super.onResume()
        refreshList()
    }

    private fun refreshList() {
        val data = repository.getAll()
        adapter.submitList(data)
        binding.txtEmpty.visibility = if (data.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun kirimHasil(result: SurveyResult) {
        if (!BtManager.isConnected) {
            Toast.makeText(this, "Belum terhubung ke HC-05", Toast.LENGTH_SHORT).show()
            return
        }
        val commands = Um980Commands.kirimCommands(result.lat, result.lon, result.height)
        Toast.makeText(this, "Mengirim koordinat \"${result.name}\" ke UM980...", Toast.LENGTH_SHORT).show()
        BtManager.sendLines(commands) {
            Toast.makeText(this, "Perintah selesai dikirim ke UM980", Toast.LENGTH_SHORT).show()
        }
    }

    private fun renameHasil(result: SurveyResult) {
        val input = EditText(this)
        input.inputType = InputType.TYPE_CLASS_TEXT
        input.setText(result.name)
        AlertDialog.Builder(this)
            .setTitle("Ganti Nama")
            .setView(input)
            .setPositiveButton("SIMPAN") { dialog, _ ->
                val newName = input.text.toString().trim()
                if (newName.isNotEmpty()) {
                    repository.rename(result.id, newName)
                    refreshList()
                }
                dialog.dismiss()
            }
            .setNegativeButton("BATAL") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun hapusHasil(result: SurveyResult) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Hasil Survey")
            .setMessage("Yakin ingin menghapus \"${result.name}\"?")
            .setPositiveButton("HAPUS") { dialog, _ ->
                repository.delete(result.id)
                refreshList()
                dialog.dismiss()
            }
            .setNegativeButton("BATAL") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}
