package com.um980.rtk.hasil

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.um980.rtk.data.SurveyResult
import com.um980.rtk.databinding.ItemSurveyResultBinding
import java.text.SimpleDateFormat
import java.util.Locale

class SurveyAdapter(
    private val onKirim: (SurveyResult) -> Unit,
    private val onRename: (SurveyResult) -> Unit,
    private val onHapus: (SurveyResult) -> Unit
) : RecyclerView.Adapter<SurveyAdapter.ViewHolder>() {

    private var items: List<SurveyResult> = emptyList()

    fun submitList(list: List<SurveyResult>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSurveyResultBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ViewHolder(private val binding: ItemSurveyResultBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: SurveyResult) {
            binding.txtName.text = item.name
            binding.txtCoord.text = "Lat: ${"%.8f".format(item.lat)}\n" +
                "Lon: ${"%.8f".format(item.lon)}\n" +
                "Hgt: ${"%.3f".format(item.height)}"
            binding.txtDate.text =
                SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(item.timestampMillis)

            binding.btnKirim.setOnClickListener { onKirim(item) }
            binding.btnRename.setOnClickListener { onRename(item) }
            binding.btnHapus.setOnClickListener { onHapus(item) }
        }
    }
}
