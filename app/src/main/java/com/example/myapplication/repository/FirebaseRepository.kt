package com.example.myapplication.repository

import com.example.myapplication.model.Hobby
import com.example.myapplication.model.Location
import com.example.myapplication.model.QuestStatus
import com.example.myapplication.model.SampleData
import com.example.myapplication.model.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseRepository {
    private val db = FirebaseFirestore.getInstance()
    private val usersCollection = db.collection("users")
    private val hobbiesCollection = db.collection("hobbies")
    private val locationsCollection = db.collection("locations")
    private val questsCollection = db.collection("quests")

    suspend fun saveUser(user: User) {
        usersCollection.document(user.id).set(user).await()
    }

    suspend fun getUser(userId: String): User? {
        return try {
            val doc = usersCollection.document(userId).get().await()
            doc.toObject(User::class.java)?.copy(id = doc.id)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getUsers(): List<User> {
        val snapshot = usersCollection.get().await()
        return snapshot.documents.mapNotNull { doc ->
            doc.toObject(User::class.java)?.copy(id = doc.id)
        }
    }

    suspend fun getUsersWithSharedHobbies(hobbyIds: List<String>): List<User> {
        if (hobbyIds.isEmpty()) return emptyList()
        val snapshot = usersCollection
            .whereArrayContainsAny("hobbyIds", hobbyIds.take(10))
            .get()
            .await()
        return snapshot.documents.mapNotNull { doc ->
            doc.toObject(User::class.java)?.copy(id = doc.id)
        }
    }

    suspend fun addRejectedUser(userId: String, rejectedPartnerId: String) {
        val user = getUser(userId) ?: return
        if (rejectedPartnerId in user.rejectedUserIds) return
        val updated = user.copy(rejectedUserIds = user.rejectedUserIds + rejectedPartnerId)
        saveUser(updated)
    }

    suspend fun getHobbies(): List<Hobby> {
        val snapshot = hobbiesCollection.get().await()
        return snapshot.documents.mapNotNull { doc ->
            doc.toObject(Hobby::class.java)?.copy(id = doc.id)
        }
    }

    suspend fun getLocations(): List<Location> {
        val snapshot = locationsCollection.get().await()
        return snapshot.documents.mapNotNull { doc ->
            doc.toObject(Location::class.java)?.copy(id = doc.id)
        }
    }

    suspend fun saveQuest(quest: Quest) {
        questsCollection.document(quest.id).set(quest).await()
    }

    suspend fun updateQuest(quest: Quest) {
        questsCollection.document(quest.id).set(quest).await()
    }

    suspend fun getActiveQuestsForUser(userId: String): List<Quest> {
        val snapshotA = questsCollection
            .whereEqualTo("userAId", userId)
            .whereEqualTo("status", QuestStatus.ACTIVE.name)
            .get()
            .await()
        val snapshotB = questsCollection
            .whereEqualTo("userBId", userId)
            .whereEqualTo("status", QuestStatus.ACTIVE.name)
            .get()
            .await()

        val quests = mutableMapOf<String, Quest>()
        (snapshotA.documents + snapshotB.documents).forEach { doc ->
            doc.toObject(Quest::class.java)?.copy(id = doc.id)?.let { quests[it.id] = it }
        }
        return quests.values.toList()
    }

    suspend fun getAcceptedPartnerIds(userId: String): Set<String> {
        val active = getActiveQuestsForUser(userId)
        return active.map { quest ->
            if (quest.userAId == userId) quest.userBId else quest.userAId
        }.toSet()
    }

    suspend fun populateDataIfEmpty() {
        SampleData.hobbies.forEach { hobbiesCollection.document(it.id).set(it).await() }
        SampleData.locations.forEach { locationsCollection.document(it.id).set(it).await() }
    }
}
