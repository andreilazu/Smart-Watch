package com.example.myapplication.domain

import com.example.myapplication.model.Hobby
import com.example.myapplication.model.Location
import com.example.myapplication.model.QuestStatus
import com.example.myapplication.model.User
import com.example.myapplication.model.VerificationType
import com.example.myapplication.repository.Quest
import java.util.UUID

class QuestGenerator(
    private val currentUser: User,
    private val otherUsers: List<User>,
    private val hobbies: List<Hobby>,
    private val locations: List<Location>,
    private val excludedPartnerIds: Set<String> = emptySet()
) {
    fun generate(): List<Quest> {
        val v1HobbyIds = hobbies
            .filter { it.verificationType != VerificationType.CHECK_IN }
            .map { it.id }
            .toSet()

        val candidates = otherUsers
            .filter { it.id != currentUser.id }
            .filter { it.id !in excludedPartnerIds }
            .map { user ->
                val sharedHobbies = currentUser.hobbyIds
                    .intersect(user.hobbyIds.toSet())
                    .intersect(v1HobbyIds)
                user to sharedHobbies
            }
            .filter { (_, shared) -> shared.isNotEmpty() }
            .sortedWith(
                compareByDescending<Pair<User, Set<String>>> { (_, shared) -> shared.size }
                    .thenByDescending { (user, _) ->
                        user.city.equals(currentUser.city, ignoreCase = true)
                    }
            )

        val quests = mutableListOf<Quest>()

        for ((otherUser, sharedHobbyIds) in candidates) {
            val hobbyIdToUse = sharedHobbyIds.random()
            val hobby = hobbies.find { it.id == hobbyIdToUse } ?: continue

            val suggestedLocation = findSuggestedLocation(hobby, currentUser.city)

            quests.add(
                Quest(
                    id = UUID.randomUUID().toString(),
                    userAId = currentUser.id,
                    userBId = otherUser.id,
                    hobbyId = hobbyIdToUse,
                    locationId = suggestedLocation?.id,
                    suggestedLocationName = suggestedLocation?.name,
                    city = currentUser.city.ifBlank { suggestedLocation?.city ?: "" },
                    targetDistanceKm = 10.0,
                    targetSteps = hobby.defaultTargetSteps,
                    targetActiveMinutes = hobby.defaultTargetMinutes,
                    durationDays = 7,
                    progressA = 0.0,
                    progressB = 0.0,
                    status = QuestStatus.PENDING
                )
            )
        }

        return quests.take(10)
    }

    private fun findSuggestedLocation(hobby: Hobby, userCity: String): Location? {
        if (userCity.isBlank()) {
            return locations.firstOrNull { it.id in hobby.eligibleLocationIds }
        }

        val cityMatches = locations.filter {
            it.city.equals(userCity, ignoreCase = true) && it.id in hobby.eligibleLocationIds
        }
        if (cityMatches.isNotEmpty()) return cityMatches.random()

        return locations.firstOrNull { it.id in hobby.eligibleLocationIds }
    }
}
