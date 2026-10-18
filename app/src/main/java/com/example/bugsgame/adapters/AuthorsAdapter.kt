package com.example.bugsgame.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import com.example.bugsgame.R
import com.example.bugsgame.data.entity.PlayerEntity

class AuthorsAdapter(
    private val context: Context,
    private var players: List<PlayerEntity> = emptyList()
) : BaseAdapter() {

    fun updateData(newPlayers: List<PlayerEntity>) {
        players = newPlayers
        notifyDataSetChanged()
    }

    override fun getCount(): Int = players.size
    override fun getItem(position: Int): Any = players[position]
    override fun getItemId(position: Int): Long = players[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_author, parent, false)

        val player = players[position]

        val tvName = view.findViewById<TextView>(R.id.tvAuthorName)
        val tvRole = view.findViewById<TextView>(R.id.tvAuthorRole)

        tvName.text = player.fullName

        tvRole.text = "${player.course} • ${player.gender}"

        return view
    }
}