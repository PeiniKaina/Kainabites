package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
    var showPreferences by remember { mutableStateOf(false) }
    val prefs = uiState.preferences
    val activePrefCount = listOf(
        prefs.prefersSeafood,
        prefs.dislikesPork,
        prefs.lovesSpicy,
        prefs.veganOnly,
        prefs.glutenFreeOnly
    ).count { it }

    val quickPrompts = listOf(
        "Surprise me for today",
        "Something crunchy and spicy",
        "Budget lunch under BZ$16",
        "Seafood dinner nearby"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Clean Elevated White Editorial Card (60/30/10 balanced)
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shadowElevation = 2.dp,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = "Ask KainaBites",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Tell Me What to Eat",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${uiState.currentZone.townOrCity} • ${uiState.orderHistory.size} past orders",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextField(
                            value = promptInput,
                            onValueChange = { promptInput = it },
                            placeholder = { Text("Craving, mood, or budget…") },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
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
                    }

                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val query = promptInput.ifBlank { "I'm hungry but I don't know what to eat" }
                            onAskAi(query)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("ai_surprise_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Suggest Meals")
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.ai_firebase_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 2. Collapsible Dietary Preferences
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shadowElevation = 1.dp,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clickable { showPreferences = !showPreferences }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Tune,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (activePrefCount == 0) {
                                    "Dietary Preferences"
                                } else {
                                    "Dietary Preferences ($activePrefCount active)"
                                },
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        Icon(
                            imageVector = if (showPreferences) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "Toggle preferences"
                        )
                    }

                    AnimatedVisibility(visible = showPreferences) {
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 14.dp)
                                .padding(bottom = 14.dp)
                        ) {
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
                                    shape = RoundedCornerShape(999.dp),
                                    label = { Text("Seafood") }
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
                                    shape = RoundedCornerShape(999.dp),
                                    label = { Text("No Pork") }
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
                                    shape = RoundedCornerShape(999.dp),
                                    label = { Text("Spicy") }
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
                                    shape = RoundedCornerShape(999.dp),
                                    label = { Text("Vegan") }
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
                                    shape = RoundedCornerShape(999.dp),
                                    label = { Text("Gluten-Free") }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Quick Mood Prompts
        item {
            Column {
                Text("Quick Ideas", style = MaterialTheme.typography.titleSmall)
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
                            shape = RoundedCornerShape(999.dp),
                            label = { Text(sample) }
                        )
                    }
                }
            }
        }

        // 4. AI Result Area
        when (val state = uiState.aiState) {
            AiUiState.Idle -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Ready when you are", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Tap Suggest Meals or choose a quick idea above.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            AiUiState.Loading -> {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "Finding fresh matches nearby…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Try Again")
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
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = pick.reasoning,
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
