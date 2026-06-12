package com.example.myapplication.viewmodel

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.myapplication.domain.ProgressCalculator
import com.example.myapplication.domain.QuestGenerator
import com.example.myapplication.health.HealthConnectManager
import com.example.myapplication.model.CardItem
import com.example.myapplication.model.Hobby
import com.example.myapplication.model.Location
import com.example.myapplication.model.QuestStatus
import com.example.myapplication.model.User
import com.example.myapplication.repository.FirebaseRepository
import com.example.myapplication.repository.Quest
import com.example.myapplication.worker.QuestProgressWorker
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID
import java.util.concurrent.TimeUnit

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FirebaseRepository()
    private val auth = FirebaseAuth.getInstance()
    private val healthConnectManager = HealthConnectManager(application)

    val items = mutableStateListOf<CardItem>()
    val accepted = mutableStateListOf<CardItem>()

    var currentUser by mutableStateOf<User?>(null)
        private set

    var activeChallenge by mutableStateOf<CardItem?>(null)
        private set

    var hobbies by mutableStateOf<List<Hobby>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var healthConnectAvailable by mutableStateOf(false)
        private set

    var healthPermissionsGranted by mutableStateOf(false)
        private set

    var currentSteps by mutableStateOf(0L)
        private set

    var currentActiveMinutes by mutableStateOf(0)
        private set

    private var allUsers: List<User> = emptyList()

    init {
        healthConnectAvailable = healthConnectManager.isAvailable()
        checkUserLoggedIn()
    }

    fun refreshHealthPermissionState() {
        healthConnectAvailable = healthConnectManager.isAvailable()
        viewModelScope.launch {
            healthPermissionsGranted = healthConnectManager.hasAllPermissions()
            refreshActiveChallengeProgress()
        }
    }

    val healthPermissions: Set<String> get() = healthConnectManager.permissions

    fun getHealthConnectInstallIntent() = healthConnectManager.createInstallIntent()

    private fun checkUserLoggedIn() {
        val firebaseUser = auth.currentUser
        if (firebaseUser != null) {
            viewModelScope.launch {
                try {
                    isLoading = true
                    errorMessage = null
                    repository.populateDataIfEmpty()
                    healthPermissionsGranted = healthConnectManager.hasAllPermissions()

                    val user = repository.getUser(firebaseUser.uid)
                    if (user != null) {
                        currentUser = user
                        loadQuests(user)
                    } else {
                        Log.w("MainViewModel", "No Firestore data for logged in user ${firebaseUser.uid}")
                    }
                } catch (e: Exception) {
                    errorMessage = "Failed to load user: ${e.message}"
                    Log.e("MainViewModel", "Auto-login error", e)
                } finally {
                    isLoading = false
                }
            }
        }
    }

    fun setUserAndLoadQuests(name: String, age: String, city: String, interests: List<String>) {
        viewModelScope.launch {
            try {
                isLoading = true
                errorMessage = null
                repository.populateDataIfEmpty()

                var firebaseUser = auth.currentUser
                if (firebaseUser == null) {
                    val result = auth.signInAnonymously().await()
                    firebaseUser = result.user
                }

                val userId = firebaseUser?.uid ?: UUID.randomUUID().toString()
                val parsedAge = age.toIntOrNull() ?: 0

                val user = User(
                    id = userId,
                    name = name,
                    age = parsedAge,
                    city = city,
                    hobbyIds = interests
                )
                repository.saveUser(user)
                currentUser = user
                loadQuests(user)
            } catch (e: Exception) {
                errorMessage = "Failed to save profile: ${e.message}"
                Log.e("MainViewModel", "Save user error", e)
            } finally {
                isLoading = false
            }
        }
    }

    fun refresh() {
        currentUser?.let { user ->
            viewModelScope.launch {
                isLoading = true
                errorMessage = null
                loadQuests(user)
                isLoading = false
            }
        }
    }

    private suspend fun loadQuests(user: User) {
        try {
            val allHobbies = repository.getHobbies()
            hobbies = allHobbies
            val locations = repository.getLocations()
            allUsers = repository.getUsers()

            val otherUsers = allUsers
                .filter { it.id != user.id }
                .filter { it.hobbyIds.intersect(user.hobbyIds.toSet()).isNotEmpty() }

            val acceptedPartnerIds = repository.getAcceptedPartnerIds(user.id)
            val excludedIds = user.rejectedUserIds.toSet() + acceptedPartnerIds

            val activeQuests = repository.getActiveQuestsForUser(user.id)
            val activeCards = activeQuests.mapNotNull { quest ->
                toCardItem(quest, user, allHobbies, locations)
            }

            accepted.clear()
            accepted.addAll(activeCards)

            val generator = QuestGenerator(
                currentUser = user,
                otherUsers = otherUsers,
                hobbies = allHobbies,
                locations = locations,
                excludedPartnerIds = excludedIds
            )

            val generatedQuests = generator.generate()
            val discoveryCards = generatedQuests.mapNotNull { quest ->
                toCardItem(quest, user, allHobbies, locations)
            }

            items.clear()
            items.addAll(discoveryCards)

            if (activeChallenge == null && activeCards.isNotEmpty()) {
                activeChallenge = activeCards.first()
            } else {
                activeChallenge?.quest?.id?.let { activeId ->
                    activeCards.find { it.quest?.id == activeId }?.let { activeChallenge = it }
                }
            }

            scheduleProgressSync(user.id)
            refreshActiveChallengeProgress()

            if (items.isEmpty() && accepted.isEmpty()) {
                Log.w("MainViewModel", "No quests available for user")
            }
        } catch (e: Exception) {
            errorMessage = "Failed to load quests: ${e.message}"
            Log.e("MainViewModel", "Load quests error", e)
        }
    }

    private fun toCardItem(
        quest: Quest,
        user: User,
        hobbies: List<Hobby>,
        locations: List<Location>
    ): CardItem? {
        val partnerId = if (quest.userAId == user.id) quest.userBId else quest.userAId
        val partner = allUsers.find { it.id == partnerId }
        val hobby = hobbies.find { it.id == quest.hobbyId }
        val locationText = ProgressCalculator.formatLocationText(quest)

        return CardItem(
            name = partner?.name ?: "Partner",
            message = "Wanna do some ${hobby?.name ?: "activity"}?",
            location = locationText,
            targetText = ProgressCalculator.formatTargetText(quest, hobby),
            time = "${quest.durationDays} days",
            quest = quest,
            userA = user,
            userB = partner,
            hobby = hobby,
            progressA = quest.progressA,
            progressB = quest.progressB
        )
    }

    fun accept(item: CardItem) {
        val quest = item.quest ?: return
        val user = currentUser ?: return

        viewModelScope.launch {
            try {
                val startMillis = System.currentTimeMillis()
                var stepsBaseline: Long? = null

                if (healthConnectManager.isAvailable() && healthConnectManager.hasAllPermissions()) {
                    stepsBaseline = healthConnectManager.getTotalSteps(
                        startMillis - TimeUnit.DAYS.toMillis(1),
                        startMillis
                    )
                }

                val activeQuest = quest.copy(
                    startDateMillis = startMillis,
                    stepsBaseline = stepsBaseline,
                    status = QuestStatus.ACTIVE
                )

                repository.saveQuest(activeQuest)

                val updatedItem = item.copy(
                    quest = activeQuest,
                    progressA = 0.0
                )

                items.remove(item)
                if (!accepted.any { it.quest?.id == activeQuest.id }) {
                    accepted.add(updatedItem)
                }
                activeChallenge = updatedItem

                scheduleProgressSync(user.id)
                refreshActiveChallengeProgress()
            } catch (e: Exception) {
                errorMessage = "Failed to accept quest: ${e.message}"
                Log.e("MainViewModel", "Accept error", e)
            }
        }
    }

    fun reject(item: CardItem) {
        val user = currentUser ?: return
        val partnerId = item.quest?.userBId ?: return

        items.remove(item)
        viewModelScope.launch {
            repository.addRejectedUser(user.id, partnerId)
            currentUser = repository.getUser(user.id)
        }
    }

    fun selectChallenge(item: CardItem) {
        activeChallenge = item
        viewModelScope.launch {
            refreshActiveChallengeProgress()
        }
    }

    fun refreshActiveChallengeProgress() {
        val challenge = activeChallenge ?: return
        val quest = challenge.quest ?: return
        val hobby = challenge.hobby ?: hobbies.find { it.id == quest.hobbyId }
        val startMillis = quest.startDateMillis ?: return

        viewModelScope.launch {
            if (!healthConnectManager.isAvailable() || !healthConnectManager.hasAllPermissions()) {
                healthPermissionsGranted = false
                return@launch
            }

            healthPermissionsGranted = true
            val stepsBaseline = quest.stepsBaseline ?: 0L
            val totalSteps = healthConnectManager.getTotalSteps(startMillis)
            val stepsSinceBaseline = (totalSteps - stepsBaseline).coerceAtLeast(0)
            val activeMinutes = healthConnectManager.getActiveMinutes(startMillis)

            currentSteps = stepsSinceBaseline
            currentActiveMinutes = activeMinutes

            val progress = ProgressCalculator.calculateProgress(
                quest, hobby, stepsSinceBaseline, activeMinutes
            )

            val status = if (ProgressCalculator.isCompleted(progress)) {
                QuestStatus.COMPLETED
            } else {
                quest.status
            }

            val updatedQuest = quest.copy(progressA = progress, status = status)
            if (updatedQuest != quest) {
                repository.updateQuest(updatedQuest)
            }

            val updatedItem = challenge.copy(
                quest = updatedQuest,
                progressA = progress
            )
            activeChallenge = updatedItem

            val index = accepted.indexOfFirst { it.quest?.id == quest.id }
            if (index != -1) {
                accepted[index] = updatedItem
            }
        }
    }

    private fun scheduleProgressSync(userId: String) {
        val workRequest = PeriodicWorkRequestBuilder<QuestProgressWorker>(
            15, TimeUnit.MINUTES
        )
            .setInputData(
                Data.Builder()
                    .putString(QuestProgressWorker.KEY_USER_ID, userId)
                    .build()
            )
            .build()

        WorkManager.getInstance(getApplication()).enqueueUniquePeriodicWork(
            QuestProgressWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}
