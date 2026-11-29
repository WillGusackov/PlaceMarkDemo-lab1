package com.example.assgn1_app.main

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.SearchView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.assgn1_app.R
import com.example.assgn1_app.eventsPack.EventAdapter
import com.example.assgn1_app.eventsPack.EventItem
import com.example.assgn1_app.eventsPack.OnEventListener
import com.example.assgn1_app.userPreferences.loadFavoritesFromFirebase
import com.example.assgn1_app.userPreferences.removeEventFromFavorites
import timber.log.Timber

class FavoritesActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: EventAdapter
    private var allFavorites: List<EventItem> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.user_favorites)

        Timber.d("MarkListActivity created")

        recyclerView = findViewById(R.id.marksRecyclerView)

        adapter = EventAdapter(
            events = emptyList(),
            listener = object : OnEventListener {
                override fun onEventClick(event: EventItem) {
                    Timber.d("Viewing favorite event detail id=${event.id}, title=${event.title}")
                    val intent = Intent(this@FavoritesActivity, FavoriteDetailActivity::class.java).apply {
                        putExtra("event", event)
                    }
                    startActivity(intent)
                }

                override fun onEventLongClick(event: EventItem): Boolean {
                    Timber.d("Long pressed event id=${event.id}, title=${event.title}")
                    showDeleteConfirmationDialog(event)
                    return true
                }
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Search by title
        val searchBar = findViewById<SearchView>(R.id.searchBar)
        searchBar.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                val query = newText.orEmpty().lowercase()
                val filtered = if (query.isEmpty()) {
                    allFavorites
                } else {
                    allFavorites.filter { event ->
                        event.title.lowercase().contains(query)
                    }
                }
                Timber.d("Search query: '$query', results: ${filtered.size}")
                adapter.updateEvents(filtered)
                return true
            }
        })

        val returnButton = findViewById<Button>(R.id.returnButton)
        returnButton.setOnClickListener {
            Timber.d("Returning to MainActivity")
            startActivity(Intent(this, MainActivity::class.java))
        }

        fetchFavorites()
    }

    override fun onResume() {
        super.onResume()
        Timber.d("MarkListActivity resumed - refreshing favorites from Firebase")
        fetchFavorites()
    }

    private fun fetchFavorites() {
        loadFavoritesFromFirebase { favorites ->
            allFavorites = favorites
            adapter.updateEvents(allFavorites)
        }
    }

    private fun showDeleteConfirmationDialog(mark: EventItem) {
        AlertDialog.Builder(this)
            .setTitle("Remove Favorite")
            .setMessage("Are you sure you want to remove '${mark.title}' from favorites?")
            .setPositiveButton("Remove") { _, _ ->
                Timber.d("Confirmed removal of favorite id=${mark.id}")
                deleteMark(mark)
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                Timber.d("Cancelled removal of favorite id=${mark.id}")
                dialog.dismiss()
            }
            .show()
    }

    private fun deleteMark(mark: EventItem) {
        removeEventFromFavorites(mark)
        fetchFavorites()
    }
}
