package com.example.bugsgame.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.RecyclerView
import com.example.bugsgame.R
import com.example.bugsgame.model.TournamentParticipant

class TournamentStandingsAdapter(
    private val standings: List<TournamentParticipant>
) : RecyclerView.Adapter<TournamentStandingsAdapter.StandingViewHolder>() {

    class StandingViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvPlace: TextView = view.findViewById(R.id.tvPlace)
        val tvPlayerName: TextView = view.findViewById(R.id.tvPlayerName)
        val tvPlayerStats: TextView = view.findViewById(R.id.tvPlayerStats)
        val tvScore: TextView = view.findViewById(R.id.tvScore)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StandingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tournament_standing, parent, false)
        return StandingViewHolder(view)
    }

    override fun onBindViewHolder(holder: StandingViewHolder, position: Int) {
        val context = holder.itemView.context
        val participant = standings[position]
        val place = position + 1

        holder.tvPlace.text = place.toString()
        holder.tvPlayerName.text = participant.player.fullName
        holder.tvScore.text = context.getString(R.string.tournament_score_format, participant.score)
        holder.tvPlayerStats.text = context.getString(
            R.string.tournament_stats_format,
            participant.hits,
            participant.misses,
            participant.accuracyPercent
        )

        val badgeColor = when (place) {
            1 -> "#FFD700".toColorInt()
            2 -> "#C0C0C0".toColorInt()
            3 -> "#CD7F32".toColorInt()
            else -> Color.TRANSPARENT
        }
        holder.tvPlace.setBackgroundColor(badgeColor)
    }

    override fun getItemCount(): Int = standings.size
}