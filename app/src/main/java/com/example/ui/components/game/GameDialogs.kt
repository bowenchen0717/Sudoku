package com.example.ui.components.game

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.utils.Localizer

@Composable
fun PauseDialog(
    formattedTime: String,
    appLanguage: String,
    onResume: () -> Unit,
    onExit: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { onResume() },
        title = { Text(Localizer.get("pause_dialog_title", appLanguage)) },
        text = { Text(Localizer.get("pause_dialog_desc", appLanguage, formattedTime)) },
        confirmButton = {
            Button(onClick = { onResume() }) {
                Text(Localizer.get("resume", appLanguage))
            }
        },
        dismissButton = {
            TextButton(onClick = { onExit() }) {
                Text(Localizer.get("exit_game", appLanguage))
            }
        }
    )
}

@Composable
fun VictoryDialog(
    difficulty: String,
    formattedTime: String,
    hintsUsed: Int,
    isDailyChallenge: Boolean,
    currentDateString: String,
    elapsedTimeSeconds: Long,
    appLanguage: String,
    onBackHome: () -> Unit
) {
    val context = LocalContext.current
    val medal = when {
        elapsedTimeSeconds < 300 -> "Gold"
        elapsedTimeSeconds < 600 -> "Silver"
        else -> "Bronze"
    }

    AlertDialog(
        onDismissRequest = { /* Force explicit user choice */ },
        icon = {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = "Success",
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(48.dp)
            )
        },
        title = {
            Text(
                text = Localizer.get("congrats", appLanguage),
                fontWeight = FontWeight.Black,
                fontSize = 24.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = Localizer.get("completed_difficulty_simple", appLanguage),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(Localizer.get("difficulty_label", appLanguage), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(Localizer.get(difficulty.lowercase(), appLanguage), fontSize = 13.sp)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(Localizer.get("time_spent_label", appLanguage), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(formattedTime, fontSize = 13.sp)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(Localizer.get("hints_used_label", appLanguage), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(hintsUsed.toString(), fontSize = 13.sp)
                        }

                        if (isDailyChallenge) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.secondaryContainer)
                                    .padding(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = Localizer.get("awarded_daily_medal", appLanguage, Localizer.get(medal.lowercase(), appLanguage)),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val shareText = if (isDailyChallenge) {
                        Localizer.get("share_template_daily", appLanguage, currentDateString, formattedTime, Localizer.get(medal.lowercase(), appLanguage))
                    } else {
                        Localizer.get("share_template_classic", appLanguage, Localizer.get(difficulty.lowercase(), appLanguage), formattedTime, hintsUsed)
                    }

                    val sendIntent: Intent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, shareText)
                        type = "text/plain"
                    }
                    val shareIntent = Intent.createChooser(sendIntent, Localizer.get("share_victory", appLanguage))
                    context.startActivity(shareIntent)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.testTag("share_victory_button")
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(Localizer.get("share_victory", appLanguage))
            }
        },
        dismissButton = {
            TextButton(
                onClick = { onBackHome() },
                modifier = Modifier.testTag("victory_home_button")
            ) {
                Text(Localizer.get("back_home", appLanguage))
            }
        }
    )
}
