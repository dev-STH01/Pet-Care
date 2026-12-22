package com.example.petcare1.ui.screens

import android.net.Uri
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.petcare1.model.ServiceItem
import com.example.petcare1.model.UserSession
import com.google.firebase.firestore.FirebaseFirestore

class AddServiceViewModel : ViewModel() {

    val services = mutableStateListOf<ServiceItem>()

    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("services")

    init {
        loadServices()
    }

    fun loadServices() {
        val uid = UserSession.uid ?: return

        collection.whereEqualTo("providerId", uid)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    services.clear()
                    for (doc in snapshot.documents) {
                        val data = doc.data ?: continue
                        services.add(
                            ServiceItem(
                                id = doc.id,
                                providerId = data["providerId"] as? String ?: "",
                                name = data["name"] as? String ?: "",
                                description = data["description"] as? String ?: "",
                                price = data["price"] as? String ?: "",
                                location = data["locationName"] as? String ?: "",
                                latitude = data["latitude"] as? Double,
                                longitude = data["longitude"] as? Double,
                                imageUri = (data["imageUri"] as? String)?.let { Uri.parse(it) }
                            )
                        )
                    }
                }
            }
    }

    fun addService(service: ServiceItem, onDone: () -> Unit = {}) {
        val uid = UserSession.uid ?: return

        val data = hashMapOf(
            "providerId" to uid,
            "name" to service.name,
            "description" to service.description,
            "price" to service.price,
            "locationName" to service.location,
            "latitude" to (service.latitude ?: 0.0),
            "longitude" to (service.longitude ?: 0.0),
            "imageUri" to (service.imageUri?.toString() ?: "")
        )

        collection.add(data).addOnSuccessListener {
            onDone()
        }
    }

    fun updateService(service: ServiceItem, onDone: () -> Unit = {}) {
        if (service.id.isBlank()) return

        val finalProviderId = if (service.providerId.isBlank()) {
            UserSession.uid ?: ""
        } else {
            service.providerId
        }

        val data = hashMapOf(
            "providerId" to finalProviderId,
            "name" to service.name,
            "description" to service.description,
            "price" to service.price,
            "locationName" to service.location,
            "latitude" to (service.latitude ?: 0.0),
            "longitude" to (service.longitude ?: 0.0),
            "imageUri" to (service.imageUri?.toString() ?: "")
        )

        collection.document(service.id).set(data).addOnSuccessListener {
            onDone()
        }
    }

    fun deleteService(service: ServiceItem, onDone: () -> Unit = {}) {
        if (service.id.isBlank()) return

        collection.document(service.id).delete().addOnSuccessListener {
            onDone()
        }
    }
}