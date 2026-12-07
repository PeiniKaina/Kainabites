package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.MealSearchResult
import com.example.ui.AiUiState
import com.example.ui.KainaUiState
import com.example.ui.components.MealResultCard

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiAssistantScreen(
    uiState: KainaUiState,
    onAskAi: (String) -> Unit,
    onUpdateDietary: (
        prefersSeafood: Boolean,
        dislikesPork: Boolean,
        veganOnly: Boolean,
        glutenFreeOnly: Boolean,
        lovesSpicy: Boolean
    ) -> Unit,
    onOrderMeal: (MealSearchResult) -> Unit,
    modifier: Modifier = Modifier
) {
    var promptInput by remember { mutableStateOf("") }
    val prefs = uiState.preferences

    val quickPrompts = listOf(
        "I'm hungry but I don't know what to eat",
        "Something crunchy and spicy nearby",
        "Budget Belizean lunch under BZ$16",
        "Healthy seafood dinner tonight"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Explicit Firebase AI Logic Requirement Notice
        item {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = "AI configuration notice",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.ai_firebase_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // Header & Main "I Don't Know What to Eat" Trigger
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = "Tell me what to eat",
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Tell Me What to Eat",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Context: ${uiState.currentZone.name} • ${uiState.orderHistory.size} past orders",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        value = promptInput,
                        onValueChange = { promptInput = it },
                        placeholder = { Text("Describe your mood, texture, or budget…") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    val query = promptInput.ifBlank { "I'm hungry but I don't know what to eat" }
                                    onAskAi(query)
                                }
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send prompt")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_prompt_input")
                    )

                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val query = promptInput.ifBlank { "I'm hungry but I don't know what to eat" }
                            onAskAi(query)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_surprise_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("I Don't Know What to Eat — Suggest Now")
                    }
                }
            }
        }

        // Inline User Preference Profile Toggles (Room-Persisted)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Your Preference Profile", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Saved locally and automatically factored into AI & search rankings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = prefs.prefersSeafood,
                            onClick = {
                                onUpdateDietary(
                                    !prefs.prefersSeafood,
                                    prefs.dislikesPork,
                                    prefs.veganOnly,
                                    prefs.glutenFreeOnly,
                                    prefs.lovesSpicy
                                )
                            },
                            label = { Text("Prefers Seafood") }
                        )
                        FilterChip(
                            selected = prefs.dislikesPork,
                            onClick = {
                                onUpdateDietary(
                                    prefs.prefersSeafood,
                                    !prefs.dislikesPork,
                                    prefs.veganOnly,
                                    prefs.glutenFreeOnly,
                                    prefs.lovesSpicy
                                )
                            },
                            label = { Text("Dislikes Pork") }
                        )
                        FilterChip(
                            selected = prefs.lovesSpicy,
                            onClick = {
                                onUpdateDietary(
                                    prefs.prefersSeafood,
                                    prefs.dislikesPork,
                                    prefs.veganOnly,
                                    prefs.glutenFreeOnly,
                                    !prefs.lovesSpicy
                                )
                            },
                            label = { Text("Loves Spicy") }
                        )
                        FilterChip(
                            selected = prefs.veganOnly,
                            onClick = {
                                onUpdateDietary(
                                    prefs.prefersSeafood,
                                    prefs.dislikesPork,
                                    !prefs.veganOnly,
                                    prefs.glutenFreeOnly,
                                    prefs.lovesSpicy
                                )
                            },
                            label = { Text("Vegan Only") }
                        )
                        FilterChip(
                            selected = prefs.glutenFreeOnly,
                            onClick = {
                                onUpdateDietary(
                                    prefs.prefersSeafood,
                                    prefs.dislikesPork,
                                    prefs.veganOnly,
                                    !prefs.glutenFreeOnly,
                                    prefs.lovesSpicy
                                )
                            },
                            label = { Text("Gluten-Free") }
                        )
                    }
                }
            }
        }

        // Quick Mood Prompts
        item {
            Text("Quick Prompts", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickPrompts.forEach { sample ->
                    FilterChip(
                        selected = false,
                        onClick = {
                            promptInput = sample
                            onAskAi(sample)
                        },
                        label = { Text(sample) }
                    )
                }
            }
        }

        // AI Result Area
        when (val state = uiState.aiState) {
            AiUiState.Idle -> {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Ready to curate your next Belizean meal", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Tap \"Suggest Now\" above to combine time of day, your order history, and active nearby kitchen inventory.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            AiUiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
            is AiUiState.Error -> {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Button(
                                onClick = {
                                    val query = promptInput.ifBlank { "I'm hungry but I don't know what to eat" }
                                    onAskAi(query)
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Retry with Gemini")
                            }
                        }
                    }
                }
            }
            is AiUiState.Success -> {
                item {
                    Column {
                        Text(state.result.headline, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = state.result.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(state.result.picks, key = { it.mealResult.meal.id }) { pick ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Gemini Pick: ${pick.reasoning}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                        MealResultCard(
                            result = pick.mealResult,
                            fulfillmentMode = uiState.fulfillmentMode,
                            onOrderClick = onOrderMeal
                        )
                    }
                }
            }
        }
    }
}
