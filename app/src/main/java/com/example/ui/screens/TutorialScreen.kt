package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.with
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.collectAsState
import androidx.navigation.NavController
import com.example.ui.viewmodel.SudokuViewModel
import com.example.utils.Localizer

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun TutorialScreen(
    navController: NavController,
    viewModel: SudokuViewModel
) {
    var stepIndex by remember { mutableIntStateOf(0) }
    val appLanguage by viewModel.appLanguage.collectAsState()

    val tutorialSteps = listOf(
        TutorialStep(
            title = Localizer.get("tut_welcome", appLanguage),
            description = Localizer.get("tut_welcome_desc", appLanguage),
            highlightType = "none",
            sampleGrid = listOf(
                "5", "3", "",
                "6", "", "",
                "", "9", "8"
            )
        ),
        TutorialStep(
            title = Localizer.get("tut_row", appLanguage),
            description = Localizer.get("tut_row_desc", appLanguage),
            highlightType = "row",
            sampleGrid = listOf(
                "5", "3", "4",
                "6", "7", "2",
                "1", "9", "8"
            )
        ),
        TutorialStep(
            title = Localizer.get("tut_col", appLanguage),
            description = Localizer.get("tut_col_desc", appLanguage),
            highlightType = "column",
            sampleGrid = listOf(
                "5", "3", "8",
                "6", "1", "9",
                "2", "4", "7"
            )
        ),
        TutorialStep(
            title = Localizer.get("tut_block", appLanguage),
            description = Localizer.get("tut_block_desc", appLanguage),
            highlightType = "block",
            sampleGrid = listOf(
                "5", "3", "4",
                "6", "7", "2",
                "1", "9", "8"
            )
        ),
        TutorialStep(
            title = Localizer.get("tut_pencil", appLanguage),
            description = Localizer.get("tut_pencil_desc", appLanguage),
            highlightType = "notes",
            sampleGrid = listOf(
                "5", "3", "notes",
                "6", "7", "2",
                "1", "9", "8"
            )
        )
    )

    val currentStep = tutorialSteps[stepIndex]

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        Localizer.get("tutorial_title", appLanguage),
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        letterSpacing = 2.sp
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.testTag("tutorial_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = Localizer.get("back", appLanguage)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Academy Badge Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.School,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = Localizer.get("tutorial_step", appLanguage, stepIndex + 1, tutorialSteps.size),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Step Content container with transition
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    fadeIn() with fadeOut()
                },
                modifier = Modifier.weight(1f)
            ) { step ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = step.title,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = step.description,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Miniature Visual Board
                    Box(
                        modifier = Modifier
                            .size(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                                RoundedCornerShape(12.dp)
                            )
                            .background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            for (r in 0..2) {
                                Row(modifier = Modifier.weight(1f)) {
                                    for (c in 0..2) {
                                        val idx = r * 3 + c
                                        val value = step.sampleGrid[idx]

                                        val isHighlighted = when (step.highlightType) {
                                            "row" -> r == 0
                                            "column" -> c == 0
                                            "block" -> true
                                            "notes" -> value == "notes"
                                            else -> false
                                        }

                                        val cellColor = if (isHighlighted) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            Color.Transparent
                                        }

                                        val textCol = if (isHighlighted) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .border(
                                                    BorderStroke(
                                                        0.5.dp,
                                                        MaterialTheme.colorScheme.outlineVariant
                                                    )
                                                )
                                                .background(cellColor),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (value == "notes") {
                                                // Draw tiny notes sample
                                                Column(
                                                    modifier = Modifier.fillMaxSize(),
                                                    verticalArrangement = Arrangement.SpaceAround
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceAround
                                                    ) {
                                                        Text("2", fontSize = 7.sp, color = MaterialTheme.colorScheme.primary)
                                                        Text("", fontSize = 7.sp)
                                                        Text("4", fontSize = 7.sp, color = MaterialTheme.colorScheme.primary)
                                                    }
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceAround
                                                    ) {
                                                        Text("", fontSize = 7.sp)
                                                        Text("9", fontSize = 7.sp, color = MaterialTheme.colorScheme.primary)
                                                        Text("", fontSize = 7.sp)
                                                    }
                                                }
                                            } else {
                                                Text(
                                                    text = value,
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = textCol
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Navigation Controls Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back Button
                IconButton(
                    onClick = {
                        if (stepIndex > 0) stepIndex--
                    },
                    enabled = stepIndex > 0,
                    modifier = Modifier.testTag("tutorial_prev_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = Localizer.get("previous", appLanguage)
                    )
                }

                // Page indicator dots
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    tutorialSteps.forEachIndexed { i, _ ->
                        Box(
                            modifier = Modifier
                                .size(if (stepIndex == i) 10.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (stepIndex == i)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                                  )
                        )
                    }
                }

                // Next Button
                if (stepIndex < tutorialSteps.size - 1) {
                    IconButton(
                        onClick = {
                            stepIndex++
                        },
                        modifier = Modifier.testTag("tutorial_next_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = Localizer.get("next", appLanguage)
                        )
                    }
                } else {
                    Button(
                        onClick = {
                            navController.popBackStack()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("tutorial_finish_button")
                    ) {
                        Text(Localizer.get("finish", appLanguage), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

data class TutorialStep(
    val title: String,
    val description: String,
    val highlightType: String,
    val sampleGrid: List<String>
)
