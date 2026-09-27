package com.example.bugsgame.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ListView
import androidx.fragment.app.Fragment
import com.example.bugsgame.R
import com.example.bugsgame.adapters.AuthorsAdapter
import com.example.bugsgame.model.Author

class AuthorsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_authors, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val authors = listOf(
            Author("Иванов Иван Иванович", R.drawable.avatar),
            Author("Петров Пётр Петрович", R.drawable.avatar)
        )

        val listView = view.findViewById<ListView>(R.id.listViewAuthors)
        listView.adapter = AuthorsAdapter(requireContext(), authors)
    }
}