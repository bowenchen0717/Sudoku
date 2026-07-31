package com.example.ui.components.game

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Redo
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.utils.Localizer

@Composable
fun GameControlBar(
    canUndo: Boolean,
    canRedo: Boolean,
    isNotesMode: Boolean,
    hintsUsed: Int,
    appLanguage: String,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onErase: () -> Unit,
    onToggleNotes: () -> Unit,
    onAutoNotes: () -> Unit,
    onHint: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Undo
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable(enabled = canUndo) { onUndo() }
                    .alpha(if (canUndo) 1f else 0.4f)
                    .testTag("undo_button")
            ) {
                Icon(Icons.Default.Undo, contentDescription = Localizer.get("undo", appLanguage))
                Text(Localizer.get("undo", appLanguage), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }

            // Redo
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable(enabled = canRedo) { onRedo() }
                    .alpha(if (canRedo) 1f else 0.4f)
                    .testTag("redo_button")
            ) {
                Icon(Icons.Default.Redo, contentDescription = Localizer.get("redo", appLanguage))
                Text(Localizer.get("redo", appLanguage), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }

            // Erase
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onErase() }
                    .testTag("erase_button")
            ) {
                Icon(Icons.Default.Backspace, contentDescription = Localizer.get("erase", appLanguage))
                Text(Localizer.get("erase", appLanguage), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }

            // Pencil Mode Toggle
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onToggleNotes() }
                    .testTag("pencil_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = Localizer.get("notes", appLanguage),
                    tint = if (isNotesMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (isNotesMode) Localizer.get("notes_on", appLanguage) else Localizer.get("notes_off", appLanguage),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isNotesMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Auto Fill Notes
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onAutoNotes() }
                    .testTag("auto_notes_button")
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = Localizer.get("auto_notes", appLanguage),
                    tint = MaterialTheme.colorScheme.tertiary
                )
                Text(
                    text = Localizer.get("auto_notes", appLanguage),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }

            // Hint
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onHint() }
                    .testTag("hint_button")
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = Localizer.get("hint", appLanguage),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    if (hintsUsed > 0) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.error),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = hintsUsed.toString(),
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Text(Localizer.get("hint", appLanguage), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
