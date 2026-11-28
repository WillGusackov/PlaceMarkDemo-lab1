package com.example.assgn1_app.userPreferences

import com.example.assgn1_app.eventsPack.EventItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import timber.log.Timber

fun saveEventToFavorites(event: EventItem) {
    val userId = FirebaseAuth.getInstance().currentUser?.uid
    if (userId == null) {
        Timber.w("User not logged in, cannot save favorite.")
        return
    }

    val db = FirebaseFirestore.getInstance()
    db.collection("users")
        .document(userId)
        .collection("favorites")
        .document(event.id.toString()) // Use event ID as document ID
        .set(event)
        .addOnSuccessListener {
            Timber.d("Event '${event.title}' successfully saved to Firebase favorites.")
        }
        .addOnFailureListener { e ->
            Timber.e(e, "Failed to save event to Firebase favorites.")
        }
}

fun removeEventFromFavorites(event: EventItem) {
    val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

    val db = FirebaseFirestore.getInstance()
    db.collection("users")
        .document(userId)
        .collection("favorites")
        .document(event.id.toString())
        .delete()
        .addOnSuccessListener {
            Timber.d("Event '${event.title}' removed from Firebase favorites.")
        }
        .addOnFailureListener { e ->
            Timber.e(e, "Failed to remove event from favorites.")
        }
}

fun loadFavoritesFromFirebase(onFavoritesLoaded: (List<EventItem>) -> Unit) {
    val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val db = FirebaseFirestore.getInstance()

    db.collection("users")
        .document(userId)
        .collection("favorites")
        .get()
        .addOnSuccessListener { result ->
            val list = result.toObjects(EventItem::class.java)
            Timber.d("Loaded ${list.size} favorites from Firebase.")
            onFavoritesLoaded(list)
        }
        .addOnFailureListener { e ->
            Timber.e(e, "Failed to load favorites from Firebase.")
        }
}
