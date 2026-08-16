package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val summary: String,
    val actionItems: List<String> = emptyList(),
    val completedActionIndices: List<Int> = emptyList(),
    val deadlines: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val originalTranscript: String,
    val audioDurationSeconds: Int = 0,
    val createdAtTimestamp: Long = System.currentTimeMillis()
) {
    val formattedDate: String
        get() {
            val formatter = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
            return formatter.format(Date(createdAtTimestamp))
        }

    val relativeDate: String
        get() {
            val now = System.currentTimeMillis()
            val diff = now - createdAtTimestamp
            val seconds = diff / 1000
            val minutes = seconds / 60
            val hours = minutes / 60
            val days = hours / 24

            return when {
                minutes < 1 -> "Just now"
                minutes < 60 -> "${minutes}m ago"
                hours < 24 -> "${hours}h ago"
                days < 7 -> "${days}d ago"
                else -> {
                    val formatter = SimpleDateFormat("MMM dd", Locale.getDefault())
                    formatter.format(Date(createdAtTimestamp))
                }
            }
        }

    fun toShareableText(): String {
        val sb = StringBuilder()
        sb.appendLine("📝 $title")
        sb.appendLine("📅 $formattedDate")
        sb.appendLine()
        sb.appendLine("📌 SUMMARY:")
        sb.appendLine(summary)
        sb.appendLine()

        if (actionItems.isNotEmpty()) {
            sb.appendLine("✅ ACTION ITEMS:")
            actionItems.forEachIndexed { index, item ->
                val status = if (completedActionIndices.contains(index)) "[✓]" else "[ ]"
                sb.appendLine("$status $item")
            }
            sb.appendLine()
        }

        if (deadlines.isNotEmpty()) {
            sb.appendLine("⏰ DEADLINES & DATES:")
            deadlines.forEach { deadline ->
                sb.appendLine("• $deadline")
            }
            sb.appendLine()
        }

        if (tags.isNotEmpty()) {
            sb.appendLine("🏷️ TAGS: " + tags.joinToString(" ") { "#$it" })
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
}

@JsonClass(generateAdapter = true)
data class NoteAnalysisResult(
    val title: String = "Untitled Note",
    val summary: String = "",
    val action_items: List<String> = emptyList(),
    val deadlines: List<String> = emptyList(),
    val tags: List<String> = emptyList()
)
