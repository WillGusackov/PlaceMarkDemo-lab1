package com.example.assgn1_app.eventsPack

import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

data class DevEvent(
    val title: String,
    val link: String,
    val description: String,
    val categories: List<String>
) {
    // The feed has no date field, so pull it out of the description text
    val date: String?
        get() = Regex("happening on ([A-Za-z]+ \\d{1,2}, \\d{4})")
            .find(description)?.groupValues?.get(1)
}

object EventsFeed {
    private const val FEED_URL =
        "https://dev.events/rss.xml?category=masterclass&category=hackathon&category=conference"

    // Must run off the main thread, so we switch to Dispatchers.IO
    suspend fun load(): List<DevEvent> = withContext(Dispatchers.IO) {
        val conn = (URL(FEED_URL).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 10_000
        }
        try {
            conn.inputStream.use { parse(it) }
        } finally {
            conn.disconnect()
        }
    }

    private fun parse(input: InputStream): List<DevEvent> {
        val parser = Xml.newPullParser()
        parser.setInput(input, null)

        val events = mutableListOf<DevEvent>()
        var inItem = false
        var title = ""
        var link = ""
        var desc = ""
        var cats = mutableListOf<String>()

        var type = parser.eventType
        while (type != XmlPullParser.END_DOCUMENT) {
            when (type) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "item" -> {
                        inItem = true
                        title = ""; link = ""; desc = ""; cats = mutableListOf()
                    }
                    "title" -> if (inItem) title = parser.nextText().trim()
                    "link" -> if (inItem) link = parser.nextText().trim()
                    "description" -> if (inItem) desc = parser.nextText().trim()
                    "category" -> if (inItem) cats.add(parser.nextText().trim())
                }
                XmlPullParser.END_TAG -> if (parser.name == "item") {
                    events.add(DevEvent(title, link, desc, cats))
                    inItem = false
                }
            }
            type = parser.next()
        }
        return events
    }
}

fun extractPlace(description: String): String {
    val m = Regex("is happening on [A-Za-z]+ \\d{1,2}, \\d{4}(.*?)\\. More information").find(description)
    val raw = m?.groupValues?.get(1)?.trim() ?: return "Online"
    return raw.removePrefix(",").trim().removePrefix("in ").trim().ifEmpty { "Online" }
}
