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
import com.example.assgn1_app.eventsPack.EventData
import com.example.assgn1_app.eventsPack.EventItem
import com.example.assgn1_app.eventsPack.EventParser
import com.example.assgn1_app.eventsPack.OnEventListener
import timber.log.Timber

class EventListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: EventAdapter
    private var allEvents: List<EventItem> = emptyList()

    private var currentQuery: String = ""
    private var currentCategory: String = "All"
    private var sortAscending: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.event_list_activity)

        Timber.d("EventListActivity created")

        // Load events from XML into memory store if empty
        if (EventData.eventsStore.findAll().isEmpty()) {
            EventParser.loadEventsFromXml(this, EventData.eventsStore)
            Timber.d("Loaded events from XML in EventListActivity")
        }

        allEvents = EventData.eventsStore.findAll()
        recyclerView = findViewById(R.id.eventRecyclerView)

        adapter = EventAdapter(
            events = allEvents,
            listener = object : OnEventListener {
                override fun onEventClick(event: EventItem) {
                    Timber.d("Opening event details for id=${event.id}, title=${event.title}")
                    val intent = Intent(this@EventListActivity, EventDetailActivity::class.java)
                    intent.putExtra("id", event.id)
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

        // Search bar
        val searchBar = findViewById<SearchView>(R.id.searchBar)
        searchBar.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                currentQuery = newText.orEmpty().lowercase()
                filterAndSortEvents()
                return true
            }
        })

        // Category Filter Button
        val categoryFilterButton = findViewById<Button>(R.id.categoryFilterButton)
        categoryFilterButton.setOnClickListener {
            showCategoryFilterDialog()
        }

        // Sort by Date Button
        val sortDateButton = findViewById<Button>(R.id.sortDateButton)
        sortDateButton.setOnClickListener {
            sortAscending = !sortAscending
            sortDateButton.text = if (sortAscending) "Sort: Oldest ↗" else "Sort: Newest ↘"
            filterAndSortEvents()
        }

        findViewById<Button>(R.id.returnButton).setOnClickListener {
            Timber.d("EventListActivity finished by return button")
            finish()
        }

        filterAndSortEvents()
    }

    override fun onResume() {
        super.onResume()
        allEvents = EventData.eventsStore.findAll()
        filterAndSortEvents()
    }

    private fun filterAndSortEvents() {
        var filtered = allEvents.filter { event ->
            val matchesQuery = event.title.lowercase().contains(currentQuery) ||
                    event.description.lowercase().contains(currentQuery)
            val matchesCategory = currentCategory == "All" ||
                    event.category.contains(currentCategory, ignoreCase = true)
            matchesQuery && matchesCategory
        }

        filtered = if (sortAscending) {
            filtered.sortedBy { it.pubDate }
        } else {
            filtered.sortedByDescending { it.pubDate }
        }

        adapter.updateEvents(filtered)
    }

    private fun showCategoryFilterDialog() {
        val categories = listOf("All") + allEvents
            .flatMap { it.category.split(",") }
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()

        val categoryArray = categories.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Filter by Category")
            .setItems(categoryArray) { _, which ->
                currentCategory = categoryArray[which]
                findViewById<Button>(R.id.categoryFilterButton).text = if (currentCategory == "All") "Filter Category" else currentCategory
                filterAndSortEvents()
            }
            .show()
    }

    private fun showDeleteConfirmationDialog(event: EventItem) {
        AlertDialog.Builder(this)
            .setTitle("Delete Event")
            .setMessage("Are you sure you want to delete '${event.title}'?")
            .setPositiveButton("Delete") { _, _ ->
                Timber.d("Confirmed deletion of event id=${event.id}")
                EventData.eventsStore.delete(event.id)
                allEvents = EventData.eventsStore.findAll()
                filterAndSortEvents()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                Timber.d("Cancelled deletion of event id=${event.id}")
                dialog.dismiss()
            }
            .show()
    }
}
