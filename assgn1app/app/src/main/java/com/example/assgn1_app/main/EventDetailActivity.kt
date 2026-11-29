package com.example.assgn1_app.main

import android.content.Intent
import android.os.Bundle
import android.provider.CalendarContract
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.core.net.toUri
import androidx.appcompat.app.AppCompatActivity
import com.example.assgn1_app.R
import com.example.assgn1_app.eventsPack.EventData
import com.example.assgn1_app.eventsPack.extractPlace
import com.example.assgn1_app.maps.MapsActivity
import com.example.assgn1_app.userPreferences.AppStorage
import com.example.assgn1_app.userPreferences.saveEventToFavorites
import com.example.assgn1_app.userPreferences.removeEventFromFavorites
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import timber.log.Timber

class EventDetailActivity : AppCompatActivity() {

    private var isFavorite = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.info_item)

        val eventId = intent.getLongExtra("id", -1L)
        Timber.d("EventDetailActivity started for event id=$eventId")

        val event = EventData.eventsStore.findOne(eventId)
        if (event == null) {
            Timber.e("Event with id $eventId not found")
            Toast.makeText(this, "Event not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val titleText = findViewById<TextView>(R.id.titleText)
        val categoryText = findViewById<TextView>(R.id.categoryText)
        val descriptionText = findViewById<TextView>(R.id.descriptionText)
        val pubDateText = findViewById<TextView>(R.id.pubDateText)
        val coordinatesText = findViewById<TextView>(R.id.coordinatesText)
        val linkText = findViewById<TextView>(R.id.linkText)

        titleText.text = event.title
        categoryText.text = if (event.category.isNotEmpty()) "Category: ${event.category}" else "Category: General"
        descriptionText.text = if (event.description.isNotEmpty()) event.description else "No description available."
        pubDateText.text = if (event.pubDate.isNotEmpty()) event.pubDate else "N/A"
        val place = if (event.location.isNotEmpty()) event.location else extractPlace(event.description)
        coordinatesText.text = place
        linkText.text = if (event.link.isNotEmpty()) event.link else "N/A"

        if (event.link.isNotEmpty()) {
            linkText.setOnClickListener {
                try {
                    val openUrlIntent = Intent(Intent.ACTION_VIEW, event.link.toUri())
                    startActivity(openUrlIntent)
                } catch (e: Exception) {
                    Timber.e(e, "Error opening link: ${event.link}")
                }
            }
        }

        val showOnMapButton = findViewById<Button>(R.id.showOnMapButton)
        val favoriteButton = findViewById<Button>(R.id.favoriteButton)
        val addToCalendarButton = findViewById<Button>(R.id.addToCalendarButton)
        val backButton = findViewById<Button>(R.id.backButton)

        showOnMapButton.setOnClickListener {
            Timber.d("Show on Map clicked for event id=${event.id}")
            val place = if (event.location.isNotEmpty()) event.location else extractPlace(event.description)
            if (place.equals("Online", ignoreCase = true) || place.isEmpty() || place == "Unknown") {
                Toast.makeText(this, "This event is Online and does not have a physical location on the map.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val geocoder = android.location.Geocoder(this, java.util.Locale.getDefault())
            try {
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocationName(place, 1)
                if (!addresses.isNullOrEmpty()) {
                    val address = addresses[0]
                    val intent = Intent(this, MapsActivity::class.java).apply {
                        putExtra("title", event.title)
                        putExtra("latitude", address.latitude)
                        putExtra("longitude", address.longitude)
                    }
                    startActivity(intent)
                } else {
                    Toast.makeText(this, "Could not find location '$place' on map.", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Timber.e(e, "Geocoding error for location: $place")
                Toast.makeText(this, "Error finding location on map.", Toast.LENGTH_SHORT).show()
            }
        }

        favoriteButton.setOnClickListener {
            isFavorite = !isFavorite
            if (isFavorite) {
                saveEventToFavorites(event)
                Toast.makeText(this, "Added '${event.title}' to Favorites", Toast.LENGTH_SHORT).show()

                lifecycleScope.launch {
                    val prefs = AppStorage(this@EventDetailActivity).appPreferencesFlow.first()
                    if (prefs.autoAddFavoritesToCalendar) {
                        val calendarIntent = Intent(Intent.ACTION_INSERT).apply {
                            data = CalendarContract.Events.CONTENT_URI
                            putExtra(CalendarContract.Events.TITLE, event.title)
                            putExtra(CalendarContract.Events.DESCRIPTION, event.description)
                        }
                        try {
                            startActivity(calendarIntent)
                        } catch (e: Exception) {
                            Timber.e(e, "Failed to auto-add event to calendar")
                        }
                    }
                }
            } else {
                removeEventFromFavorites(event)
                Toast.makeText(this, "Removed '${event.title}' from Favorites", Toast.LENGTH_SHORT).show()
            }
            Timber.d("Favorite toggled: isFavorite=$isFavorite")
        }

        addToCalendarButton.setOnClickListener {
            Timber.d("Add to Calendar clicked for event title='${event.title}'")
            val calendarIntent = Intent(Intent.ACTION_INSERT).apply {
                data = CalendarContract.Events.CONTENT_URI
                putExtra(CalendarContract.Events.TITLE, event.title)
                putExtra(CalendarContract.Events.DESCRIPTION, event.description)
            }
            try {
                startActivity(calendarIntent)
            } catch (e: Exception) {
                Timber.e(e, "Failed to launch calendar intent")
                Toast.makeText(this, "No calendar app found", Toast.LENGTH_SHORT).show()
            }
        }

        backButton.setOnClickListener {
            Timber.d("Back button clicked in EventDetailActivity")
            finish()
        }
    }
}
