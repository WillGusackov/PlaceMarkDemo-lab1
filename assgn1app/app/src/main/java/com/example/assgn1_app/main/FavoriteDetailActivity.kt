package com.example.assgn1_app.main

import android.content.Intent
import android.os.Bundle
import android.provider.CalendarContract
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import com.example.assgn1_app.R
import com.example.assgn1_app.eventsPack.EventItem
import com.example.assgn1_app.eventsPack.extractPlace
import com.example.assgn1_app.maps.MapsActivity
import com.example.assgn1_app.userPreferences.removeEventFromFavorites
import timber.log.Timber

class FavoriteDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.favorite_info)

        val event = @Suppress("DEPRECATION") intent.getSerializableExtra("event") as? EventItem
        if (event == null) {
            Timber.e("Event object not found in intent extras")
            Toast.makeText(this, "Event not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        Timber.d("FavoriteDetailActivity started for event id=${event.id}, title=${event.title}")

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
        val unfavoriteButton = findViewById<Button>(R.id.unfavoriteButton)
        val shareListButton = findViewById<Button>(R.id.shareListButton)
        val addToCalendarButton = findViewById<Button>(R.id.addToCalendarButton)
        val backButton = findViewById<Button>(R.id.backButton)

        showOnMapButton.setOnClickListener {
            Timber.d("Show on Map clicked for event id=${event.id}")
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

        unfavoriteButton.setOnClickListener {
            Timber.d("Unfavourite clicked for event id=${event.id}, title=${event.title}")
            removeEventFromFavorites(event)
            Toast.makeText(this, "Removed '${event.title}' from Favorites", Toast.LENGTH_SHORT).show()
            finish()
        }

        shareListButton.setOnClickListener {
            Timber.d("Share list to a friend clicked for event id=${event.id}")
            val shareText = "Hey! Check out this favorite event:\n\nTitle: ${event.title}\nCategory: ${event.category}\nDate: ${event.pubDate}\nDescription: ${event.description}\nLink: ${event.link}"
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Favorite Event: ${event.title}")
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            startActivity(Intent.createChooser(shareIntent, "Share list with a friend"))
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
            Timber.d("Back button clicked in FavoriteDetailActivity")
            finish()
        }
    }
}
