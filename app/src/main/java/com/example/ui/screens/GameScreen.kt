package com.example.ui.screens

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ui.components.game.GameControlBar
import com.example.ui.components.game.GameNumpad
import com.example.ui.components.game.PauseDialog
import com.example.ui.components.game.SudokuBoard
import com.example.ui.components.game.VictoryDialog
import com.example.ui.viewmodel.SudokuViewModel
import com.example.utils.Localizer
import com.example.utils.SudokuGenerator
import com.example.utils.admob.AdMobManager
import com.example.utils.admob.BannerAdView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    navController: NavController,
    viewModel: SudokuViewModel
) {
    val context = LocalContext.current
    val activity = context as? Activity

    val appLanguage by viewModel.appLanguage.collectAsState()

    val currentBoard by viewModel.currentBoard.collectAsState()
    val initialBoard by viewModel.initialBoard.collectAsState()
    val solutionBoard by viewModel.solutionBoard.collectAsState()
    val notes by viewModel.notes.collectAsState()
    val selectedCell by viewModel.selectedCell.collectAsState()
    val elapsedTimeSeconds by viewModel.elapsedTimeSeconds.collectAsState()
    val isGameCompleted by viewModel.isGameCompleted.collectAsState()
    val difficulty by viewModel.difficulty.collectAsState()
    val hintsUsed by viewModel.hintsUsed.collectAsState()
    val isDailyChallenge by viewModel.isDailyChallenge.collectAsState()
    val currentDateString by viewModel.currentDateString.collectAsState()

    val autoCheckErrors by viewModel.autoCheckErrors.collectAsState()
    val isNotesMode by viewModel.isNotesMode.collectAsState()
    val inputMode by viewModel.inputMode.collectAsState()
    val selectedNumber by viewModel.selectedNumber.collectAsState()

    var showPauseDialog by remember { mutableStateOf(false) }

    // Trigger Interstitial Ad on level completion
    LaunchedEffect(isGameCompleted) {
        if (isGameCompleted && activity != null) {
            AdMobManager.showInterstitialAd(activity)
        }
    }

    // Start timer on entry, pause on exit
    DisposableEffect(Unit) {
        viewModel.startTimer()
        onDispose {
            viewModel.stopTimer()
        }
    }

    // Format timer display
    val minutes = elapsedTimeSeconds / 60
    val seconds = elapsedTimeSeconds % 60
    val formattedTime = String.format("%02d:%02d", minutes, seconds)

    // Check errors
    val errorIndices = if (autoCheckErrors) {
        SudokuGenerator.getErrorIndices(currentBoard, solutionBoard)
    } else {
        emptyList()
    }

    // Highlighted value matching selected cell
    val highlightedValue = remember(selectedCell, currentBoard) {
        val cell = selectedCell
        if (cell != null && currentBoard.getOrElse(cell) { '0' } != '0') {
            currentBoard[cell]
        } else {
            null
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isDailyChallenge) Localizer.get("game_daily_challenge", appLanguage) else Localizer.get("game_classic_match", appLanguage),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.sp
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (difficulty) {
                                            "Easy" -> Color(0xFF4CAF50)
                                            "Medium" -> Color(0xFFFF9800)
                                            "Hard" -> Color(0xFFF44336)
                                            else -> Color(0xFF9C27B0)
                                        }
                                    )
                            )
                            Text(
                                text = "${Localizer.get(difficulty.lowercase(), appLanguage)} • $formattedTime",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.testTag("back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = Localizer.get("back", appLanguage)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.stopTimer()
                            showPauseDialog = true
                        },
                        modifier = Modifier.testTag("pause_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Pause,
                            contentDescription = Localizer.get("pause_game", appLanguage)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            BannerAdView()
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // 1. Sudoku Grid Component
            SudokuBoard(
                currentBoard = currentBoard,
                initialBoard = initialBoard,
                notes = notes,
                selectedCell = selectedCell,
                errorIndices = errorIndices,
                highlightedValue = highlightedValue,
                inputMode = inputMode,
                selectedNumber = selectedNumber,
                onCellSelect = { cellIndex -> viewModel.selectCell(cellIndex) }
            )

            // 2. Control Toolbar Component
            GameControlBar(
                canUndo = viewModel.canUndo(),
                canRedo = viewModel.canRedo(),
                isNotesMode = isNotesMode,
                hintsUsed = hintsUsed,
                appLanguage = appLanguage,
                onUndo = { viewModel.undo() },
                onRedo = { viewModel.redo() },
                onErase = { viewModel.clearSelectedCell() },
                onToggleNotes = { viewModel.toggleNotesMode() },
                onAutoNotes = { viewModel.autoFillNotes() },
                onHint = {
                    if (hintsUsed < 3) {
                        viewModel.useHint()
                    } else if (activity != null) {
                        Toast.makeText(
                            context,
                            Localizer.get("admob_watch_ad_hint", appLanguage),
                            Toast.LENGTH_SHORT
                        ).show()
                        AdMobManager.showRewardedAd(
                            activity = activity,
                            onRewardGranted = {
                                viewModel.useHint()
                                Toast.makeText(
                                    context,
                                    Localizer.get("admob_reward_granted", appLanguage),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    } else {
                        viewModel.useHint()
                    }
                }
            )

            // 3. Numpad Keyboard Component
            GameNumpad(
                inputMode = inputMode,
                selectedNumber = selectedNumber,
                autoCheckErrors = autoCheckErrors,
                appLanguage = appLanguage,
                onNumberSelect = { num -> viewModel.selectNumber(num) },
                onToggleAutoCheck = { viewModel.toggleAutoCheckErrors() },
                onToggleInputMode = {
                    val nextMode = if (inputMode == "CellFirst") "NumberFirst" else "CellFirst"
                    viewModel.setInputMode(nextMode)
                }
            )
        }

        // --- PAUSE DIALOG ---
        if (showPauseDialog) {
            PauseDialog(
                formattedTime = formattedTime,
                appLanguage = appLanguage,
                onResume = {
                    showPauseDialog = false
                    viewModel.startTimer()
                },
                onExit = {
                    showPauseDialog = false
                    if (activity != null) {
                        AdMobManager.showInterstitialAd(activity) {
                            navController.popBackStack()
                        }
                    } else {
                        navController.popBackStack()
                    }
                }
            )
        }

        // --- WIN DIALOG ---
        if (isGameCompleted) {
            VictoryDialog(
                difficulty = difficulty,
                formattedTime = formattedTime,
                hintsUsed = hintsUsed,
                isDailyChallenge = isDailyChallenge,
                currentDateString = currentDateString,
                elapsedTimeSeconds = elapsedTimeSeconds,
                appLanguage = appLanguage,
                onBackHome = {
                    if (activity != null) {
                        AdMobManager.showInterstitialAd(activity) {
                            navController.popBackStack()
                        }
                    } else {
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}
