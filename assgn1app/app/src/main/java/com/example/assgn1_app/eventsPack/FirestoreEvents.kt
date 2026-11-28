package com.example.assgn1_app.eventsPack

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

suspend fun saveEvents(events: List<DevEvent>) {
    val db = FirebaseFirestore.getInstance()
    val batch = db.batch()   //one batch holds up to 500 writes

    for (e in events) {
        val id = e.link.trimEnd('/').substringAfterLast('/')
        val data = hashMapOf(
            "title" to e.title,
            "link" to e.link,
            "description" to e.description,
            "categories" to e.categories,
            "date" to e.date,
            "place" to extractPlace(e.description)
        )
        batch.set(db.collection("events").document(id), data, SetOptions.merge())
    }
    batch.commit().await()
}

fun extractPlace(description: String): String {
    val m = Regex("""\d{4}(.*?)\. More information""").find(description)
    val raw = m?.groupValues?.get(1)?.trim() ?: return "Unknown"
    return raw.removePrefix(",").trim().removePrefix("in ").trim().ifEmpty { "Online" }
}
