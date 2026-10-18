package com.example.bugsgame.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.bugsgame.R
import com.example.bugsgame.adapters.RecordsAdapter
import com.example.bugsgame.data.ScoreRepository
import kotlinx.coroutines.launch

class RecordsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_records, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rv = view.findViewById<RecyclerView>(R.id.rvRecords)
        val adapter = RecordsAdapter()
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        val repository = ScoreRepository(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {
            repository.getLeaderboard().collect { records ->
                adapter.submitList(records)
            }
        }
    }
}