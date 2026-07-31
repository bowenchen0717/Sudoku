package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ui.components.home.DailyChallengeCard
import com.example.ui.components.home.DynamicRecommendationCard
import com.example.ui.components.home.QuickDifficultySelector
import com.example.ui.components.home.ResumeMatchCard
import com.example.ui.components.home.SecondaryNavCards
import com.example.ui.components.home.SettingsSheet
import com.example.ui.components.home.ThemeSelectorSheet
import com.example.ui.viewmodel.SudokuViewModel
import com.example.utils.Localizer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: SudokuViewModel
) {
    val stats by viewModel.allStats.collectAsState()
    val dailyChallenges by viewModel.allDailyChallenges.collectAsState()
    val hasSavedGame = remember { mutableStateOf(false) }

    val appTheme by viewModel.appTheme.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val isSoundEnabled by viewModel.isSoundEnabled.collectAsState()

    var showThemeSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val settingsSheetState = rememberModalBottomSheetState()

    // Query saved game session asynchronously
    LaunchedEffect(Unit) {
        hasSavedGame.value = viewModel.hasSavedRegularGame()
    }

    val dynamicRec = viewModel.getDynamicDifficultyRecommendation(stats)
    val todayDateStr = viewModel.getTodayDateString()
    val isTodayCompleted = viewModel.isChallengeCompletedToday(dailyChallenges)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            LargeTopAppBar(
                title = {
                    Column {
                        Text(
                            text = Localizer.get("app_title", appLanguage),
                            fontWeight = FontWeight.Black,
                            letterSpacing = 4.sp,
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = Localizer.get("app_subtitle", appLanguage),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showThemeSheet = true },
                        modifier = Modifier.testTag("theme_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = Localizer.get("change_theme", appLanguage),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = { viewModel.toggleDarkMode() },
                        modifier = Modifier.testTag("dark_mode_button")
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = Localizer.get("toggle_dark_mode", appLanguage),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = { showSettingsSheet = true },
                        modifier = Modifier.testTag("settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = Localizer.get("settings_title", appLanguage),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            com.example.utils.admob.BannerAdView()
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Resume Match Card (if exists)
            if (hasSavedGame.value) {
                item {
                    ResumeMatchCard(
                        appLanguage = appLanguage,
                        onResume = {
                            viewModel.resumeGame()
                            navController.navigate("game")
                        }
                    )
                }
            }

            // 2. Daily Challenge Banner
            item {
                DailyChallengeCard(
                    appLanguage = appLanguage,
                    todayDateStr = todayDateStr,
                    isTodayCompleted = isTodayCompleted,
                    onStartDaily = {
                        viewModel.startDailyChallenge()
                        navController.navigate("game")
                    }
                )
            }

            // 3. Dynamic Smart Recommendation
            item {
                DynamicRecommendationCard(
                    recommendation = dynamicRec,
                    appLanguage = appLanguage,
                    onStartRecommended = { diff ->
                        viewModel.startNewGame(diff = diff)
                        navController.navigate("game")
                    }
                )
            }

            // 4. Quick Start Difficulty Selector
            item {
                QuickDifficultySelector(
                    appLanguage = appLanguage,
                    onSelectDifficulty = { level ->
                        viewModel.startNewGame(diff = level)
                        navController.navigate("game")
                    }
                )
            }

            // 5. Secondary Links (Tutorial & Stats)
            item {
                SecondaryNavCards(
                    appLanguage = appLanguage,
                    onNavigateTutorial = { navController.navigate("tutorial") },
                    onNavigateStats = { navController.navigate("stats") }
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // 6. Theme Customization Sheet
        if (showThemeSheet) {
            ThemeSelectorSheet(
                appTheme = appTheme,
                appLanguage = appLanguage,
                sheetState = sheetState,
                onThemeSelect = { theme -> viewModel.setTheme(theme) },
                onDismiss = { showThemeSheet = false }
            )
        }

        // 7. Settings Sheet
        if (showSettingsSheet) {
            SettingsSheet(
                appLanguage = appLanguage,
                isSoundEnabled = isSoundEnabled,
                sheetState = settingsSheetState,
                onLanguageSelect = { langCode -> viewModel.setLanguage(langCode) },
                onToggleSound = { enabled -> viewModel.setSoundEnabled(enabled) },
                onDismiss = { showSettingsSheet = false }
            )
        }
    }
}
