package com.example.myapplication.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class OnboardingStep {
    Hook, Identity, Location, Interests
}

@Composable
fun OnboardingScreen(onFinished: (name: String, age: String, city: String, interests: List<String>) -> Unit) {
    var currentStep by remember { mutableStateOf(OnboardingStep.Hook) }
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    val selectedInterests = remember { mutableStateListOf<String>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AnimatedContent(targetState = currentStep, label = "onboarding_step") { step ->
            when (step) {
                OnboardingStep.Hook -> HookStep { currentStep = OnboardingStep.Identity }
                OnboardingStep.Identity -> IdentityStep(
                    name = name,
                    onNameChange = { name = it },
                    age = age,
                    onAgeChange = { age = it },
                    onNext = { currentStep = OnboardingStep.Location }
                )
                OnboardingStep.Location -> LocationStep(
                    city = city,
                    onCityChange = { city = it },
                    onNext = { currentStep = OnboardingStep.Interests }
                )
                OnboardingStep.Interests -> InterestsStep(
                    selectedInterests = selectedInterests,
                    onToggleInterest = { interest ->
                        if (selectedInterests.contains(interest)) {
                            selectedInterests.remove(interest)
                        } else {
                            selectedInterests.add(interest)
                        }
                    },
                    onFinish = { onFinished(name, age, city, selectedInterests.toList()) }
                )
            }
        }
    }
}

@Composable
fun HookStep(onNext: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Meet people who share your interests.\nComplete activity challenges together.\nNot social. Not dating.\nJust quests.",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            lineHeight = 36.sp
        )
        Spacer(modifier = Modifier.height(48.dp))
        Button(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Get your first Quest", fontSize = 18.sp)
        }
    }
}

@Composable
fun IdentityStep(
    name: String,
    onNameChange: (String) -> Unit,
    age: String,
    onAgeChange: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Who are you?", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("First name or nickname") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = age,
            onValueChange = onAgeChange,
            label = { Text("Age") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onNext,
            enabled = name.isNotBlank() && age.isNotBlank(),
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Continue")
        }
    }
}

@Composable
fun LocationStep(
    city: String,
    onCityChange: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Where are you?", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Enter your city so we can suggest nearby spots. Challenges work anywhere.",
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(
            value = city,
            onValueChange = onCityChange,
            label = { Text("Your city") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onNext,
            enabled = city.isNotBlank(),
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Continue")
        }
    }
}

data class InterestItem(val id: String, val name: String, val icon: ImageVector)

@Composable
fun InterestsStep(
    selectedInterests: List<String>,
    onToggleInterest: (String) -> Unit,
    onFinish: () -> Unit
) {
    val interests = listOf(
        InterestItem("running", "Running", Icons.Default.DirectionsRun),
        InterestItem("walking", "Walking", Icons.Default.DirectionsWalk),
        InterestItem("gym", "Gym", Icons.Default.FitnessCenter)
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("What do you like?", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Pick at least one. We match you with people who share these interests.",
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(interests) { interest ->
                InterestCard(
                    interest = interest,
                    isSelected = selectedInterests.contains(interest.id),
                    onClick = { onToggleInterest(interest.id) }
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
        Button(
            onClick = onFinish,
            enabled = selectedInterests.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Ready for Quests!")
        }
    }
}

@Composable
fun InterestCard(interest: InterestItem, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .size(140.dp, 180.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        border = if (isSelected) BorderStroke(3.dp, MaterialTheme.colorScheme.primary) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = interest.icon,
                    contentDescription = interest.name,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = interest.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}
