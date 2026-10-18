package com.example.bugsgame.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ListView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.bugsgame.R
import com.example.bugsgame.adapters.AuthorsAdapter
import com.example.bugsgame.data.ScoreRepository
import kotlinx.coroutines.launch

class AuthorsFragment : Fragment() {

    private lateinit var adapter: AuthorsAdapter
    private lateinit var repository: ScoreRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_authors, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = ScoreRepository(requireContext())
        val listView = view.findViewById<ListView>(R.id.listViewAuthors)

        // Инициализируем адаптер пустым списком
        adapter = AuthorsAdapter(requireContext())
        listView.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            repository.getAllPlayers().collect { players ->
                adapter.updateData(players)
            }
        }
    }
}