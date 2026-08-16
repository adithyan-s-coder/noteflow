package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.ActionItemCheckbox
import com.example.ui.components.DeadlinePill
import com.example.ui.components.TagsChipGroup
import com.example.ui.theme.DeadlineOrange
import com.example.ui.theme.DeepIndigoBg
import com.example.ui.theme.DeepIndigoBgDarker
import com.example.ui.theme.DeepIndigoCard
import com.example.ui.theme.DeepIndigoSurface
import com.example.ui.theme.DeepIndigoSurfaceVariant
import com.example.ui.theme.GlassCardBorder
import com.example.ui.theme.PrimaryGradient
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TealAccentBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextWhite
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.NoteViewModel

@Composable
fun ResultsScreen(
    viewModel: NoteViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val result by viewModel.analysisResult.collectAsStateWithLifecycle()
    val originalTranscript by viewModel.originalProcessedTranscript.collectAsStateWithLifecycle()
    val completedIndices by viewModel.currentCompletedIndices.collectAsStateWithLifecycle()
    val isSaved by viewModel.isCurrentSaved.collectAsStateWithLifecycle()

    var isTranscriptExpanded by remember { mutableStateOf(false) }

    if (result == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(DeepIndigoBg),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No analysis result available.",
                style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary)
            )
        }
        return
    }

    val note = result!!

    fun generateShareText(): String {
        val sb = StringBuilder()
        sb.appendLine("📝 ${note.title}")
        sb.appendLine()
        sb.appendLine("📌 SUMMARY:")
        sb.appendLine(note.summary)
        sb.appendLine()

        if (note.action_items.isNotEmpty()) {
            sb.appendLine("✅ ACTION ITEMS:")
            note.action_items.forEachIndexed { index, item ->
                val status = if (completedIndices.contains(index)) "[✓]" else "[ ]"
                sb.appendLine("$status $item")
            }
            sb.appendLine()
        }

        if (note.deadlines.isNotEmpty()) {
            sb.appendLine("⏰ DEADLINES:")
            note.deadlines.forEach { sb.appendLine("• $it") }
            sb.appendLine()
        }

        if (note.tags.isNotEmpty()) {
            sb.appendLine("🏷️ TAGS: " + note.tags.joinToString(" ") { "#$it" })
            sb.appendLine()
        }

        if (originalTranscript.isNotBlank()) {
            sb.appendLine("🎙️ ORIGINAL TRANSCRIPT:")
            sb.appendLine("\"$originalTranscript\"")
        }

        sb.appendLine()
        sb.appendLine("Generated with NoteFlow AI")
        return sb.toString().trim()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeepIndigoBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Navigation & Action Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.navigateTo(AppScreen.Home) },
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DeepIndigoSurfaceVariant)
                    .border(1.dp, GlassCardBorder, RoundedCornerShape(12.dp))
                    .testTag("back_to_home_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextWhite
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isSaved) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(SuccessGreen.copy(alpha = 0.15f))
                            .border(1.dp, SuccessGreen.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = SuccessGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Saved",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreen
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }

                // Copy Button
                IconButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("NoteFlow AI Note", generateShareText()))
                        Toast.makeText(context, "Note copied to clipboard!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DeepIndigoSurfaceVariant)
                        .border(1.dp, GlassCardBorder, RoundedCornerShape(12.dp))
                        .testTag("copy_note_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy Note",
                        tint = TealAccent
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Share Button
                IconButton(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, note.title)
                            putExtra(Intent.EXTRA_TEXT, generateShareText())
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Structured Note"))
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DeepIndigoSurfaceVariant)
                        .border(1.dp, GlassCardBorder, RoundedCornerShape(12.dp))
                        .testTag("share_note_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share Note",
                        tint = TealAccent
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Title and Tags
        Text(
            text = note.title,
            style = MaterialTheme.typography.displayMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                color = TextWhite
            )
        )

        if (note.tags.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            TagsChipGroup(tags = note.tags)
        }

        Spacer(modifier = Modifier.height(22.dp))

        // 1. Executive Summary Card (Top)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(DeepIndigoCard)
                .border(1.dp, GlassCardBorder, RoundedCornerShape(18.dp))
                .padding(18.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(TealAccentBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Summarize,
                            contentDescription = null,
                            tint = TealAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Executive Summary",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = note.summary,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = TextWhite,
                        lineHeight = 26.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 2. Action Items Checklist
        if (note.action_items.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(DeepIndigoCard)
                    .border(1.dp, GlassCardBorder, RoundedCornerShape(18.dp))
                    .padding(18.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SuccessGreen.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FormatListBulleted,
                                    contentDescription = null,
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Action Items",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite
                                )
                            )
                        }

                        Text(
                            text = "${completedIndices.size}/${note.action_items.size} completed",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = if (completedIndices.size == note.action_items.size && note.action_items.isNotEmpty()) SuccessGreen else TextMuted
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        note.action_items.forEachIndexed { index, item ->
                            ActionItemCheckbox(
                                text = item,
                                isCompleted = completedIndices.contains(index),
                                onToggle = { viewModel.toggleCurrentActionItem(index) }
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }

        // 3. Deadlines & Milestones (Highlighted separately)
        if (note.deadlines.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(DeepIndigoCard)
                    .border(1.dp, DeadlineOrange.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                    .padding(18.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(DeadlineOrange.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Event,
                                contentDescription = null,
                                tint = DeadlineOrange,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Deadlines & Milestones",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DeadlineOrange
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        note.deadlines.forEach { deadline ->
                            DeadlinePill(deadlineText = deadline)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }

        // 4. Collapsible Original Transcript Section
        if (originalTranscript.isNotBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(DeepIndigoSurface)
                    .border(1.dp, GlassCardBorder, RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isTranscriptExpanded = !isTranscriptExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Original Voice Transcript",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextSecondary
                                )
                            )
                        }
                        Icon(
                            imageVector = if (isTranscriptExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (isTranscriptExpanded) "Collapse" else "Expand",
                            tint = TextMuted
                        )
                    }

                    AnimatedVisibility(visible = isTranscriptExpanded) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(DeepIndigoSurfaceVariant.copy(alpha = 0.5f))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = originalTranscript,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = TextSecondary,
                                        lineHeight = 22.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // Primary Bottom Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Record Another Button
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(DeepIndigoSurfaceVariant)
                    .border(1.dp, GlassCardBorder, RoundedCornerShape(14.dp))
                    .clickable { viewModel.navigateTo(AppScreen.Home) }
                    .padding(vertical = 14.dp)
                    .testTag("record_another_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = null,
                        tint = TealAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "New Record",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                    )
                }
            }

            // View History Button
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(PrimaryGradient)
                    .clickable { viewModel.navigateTo(AppScreen.History) }
                    .padding(vertical = 14.dp)
                    .testTag("view_history_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = DeepIndigoBgDarker,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "View History",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = DeepIndigoBgDarker
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(36.dp))
    }
}
