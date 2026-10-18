package com.example.bugsgame.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.bugsgame.R
import com.example.bugsgame.data.model.LeaderboardItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RecordsAdapter : RecyclerView.Adapter<RecordsAdapter.RecordViewHolder>() {

    private var records: List<LeaderboardItem> = emptyList()
    private val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

    fun submitList(newRecords: List<LeaderboardItem>) {
        records = newRecords
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecordViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_record, parent, false)
        return RecordViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecordViewHolder, position: Int) {
        val item = records[position]

        holder.tvPlace.text = (position + 1).toString()

        holder.tvName.text = item.fullName
        holder.tvScore.text = item.score.toString()
        holder.tvDifficulty.text = "Ур. ${item.difficulty}"

        holder.tvDate.text = dateFormat.format(Date(item.date))
    }

    override fun getItemCount() = records.size

    class RecordViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvPlace: TextView = view.findViewById(R.id.tvPlace)
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val tvScore: TextView = view.findViewById(R.id.tvScore)
        val tvDifficulty: TextView = view.findViewById(R.id.tvDifficulty)
    }
}