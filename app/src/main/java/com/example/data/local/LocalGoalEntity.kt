package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.Goal
import com.example.model.GoalCategory
import com.example.model.GoalPriority
import com.google.firebase.Timestamp
import org.json.JSONArray
import java.util.Date
import java.util.UUID

@Entity(tableName = "local_goals")
data class LocalGoalEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val category: String = GoalCategory.PERSONAL.name,
    val priority: String = GoalPriority.MEDIUM.name,
    val completed: Boolean = false,
    val progress: Long = 0L,
    val targetDateLabel: String = "",
    val milestonesJson: String = "[]",
    val completedMilestonesJson: String = "[]",
    val customTagsJson: String = "[]",
    val colorHex: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    fun toGoal(): Goal = Goal(
        id = id,
        userId = "",
        title = title,
        description = description,
        category = category,
        priority = priority,
        completed = completed,
        progress = progress,
        targetDateLabel = targetDateLabel,
        milestones = decodeStringList(milestonesJson),
        completedMilestones = decodeStringList(completedMilestonesJson),
        customTags = decodeStringList(customTagsJson),
        colorHex = colorHex,
        createdAt = Timestamp(Date(createdAtMillis)),
        updatedAt = Timestamp(Date(updatedAtMillis))
    )

    companion object {
        fun encodeStringList(items: List<String>): String {
            val array = JSONArray()
            items.forEach { array.put(it) }
            return array.toString()
        }

        fun decodeStringList(json: String): List<String> = try {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val value = array.optString(i, "").trim()
                    if (value.isNotEmpty()) add(value)
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
