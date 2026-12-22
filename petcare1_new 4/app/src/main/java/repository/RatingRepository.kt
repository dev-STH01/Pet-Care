package com.example.petcare1.repository

import com.example.petcare1.model.Rating
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class RatingRepository {
    private val db = FirebaseFirestore.getInstance()
    private val ratingsCollection = db.collection("ratings")

    suspend fun addRating(rating: Rating): Result<String> {
        return try {
            val docRef = ratingsCollection.document()
            val ratingWithId = rating.copy(id = docRef.id)
            docRef.set(ratingWithId).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllRatings(): Result<List<Rating>> {
        return try {
            val snapshot = ratingsCollection
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .await()

            val ratings = snapshot.documents.mapNotNull { document ->
                document.toObject(Rating::class.java)
            }
            Result.success(ratings)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAverageRating(): Result<Double> {
        return try {
            val ratingsResult = getAllRatings()
            if (ratingsResult.isSuccess) {
                val ratings = ratingsResult.getOrDefault(emptyList())
                val average = if (ratings.isNotEmpty()) {
                    ratings.map { it.rating }.average()
                } else {
                    0.0
                }
                Result.success(average)
            } else {
                Result.failure(ratingsResult.exceptionOrNull() ?: Exception("Unknown error"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


}