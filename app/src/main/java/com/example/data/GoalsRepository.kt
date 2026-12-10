package com.example.data

import android.content.Context
import com.example.R
import com.example.data.local.LocalGoalDao
import com.example.data.local.LocalGoalEntity
import com.example.data.local.LocalGoalsDatabase
import com.example.model.Goal
import com.example.model.GoalCategory
import com.example.model.GoalPriority
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class GoalsRepository(
    private val db: FirebaseFirestore,
    private val localDao: LocalGoalDao,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        localDao = LocalGoalsDatabase.getInstance(context).localGoalDao()
    )

    private fun currentSignedInUid(): String? =
        auth.currentUser?.uid?.takeIf { it.isNotBlank() }

    private fun sanitizeTags(tags: List<String>): List<String> = tags
        .map { it.trim().removePrefix("#").take(24) }
        .filter { it.isNotEmpty() }
        .distinct()
        .take(8)

    private fun sanitizeColorHex(colorHex: String): String {
        val clean = colorHex.trim().take(16)
        return if (clean.matches(Regex("^#[0-9A-Fa-f]{6}([0-9A-Fa-f]{2})?$"))) clean else ""
    }

    fun observeGoals(userId: String): Flow<List<Goal>> = flow {
        if (userId.isBlank()) {
            emitAll(
                localDao.observeGoals().map { entities ->
                    entities.map { it.toGoal() }
                }
            )
            return@flow
        }

        if (auth.currentUser?.uid != userId) {
            emit(emptyList())
            return@flow
        }

        val path = "users/$userId/goals"
        emitAll(
            db.collection("users")
                .document(userId)
                .collection("goals")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Goal::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun syncLocalGoalsToCloud(userId: String): Result<Int> {
        if (userId.isBlank() || auth.currentUser?.uid != userId) {
            return Result.success(0)
        }
        val path = "users/$userId/goals"
        return try {
            val localGoals = localDao.getAllOnce()
            if (localGoals.isEmpty()) {
                return Result.success(0)
            }
            var syncedCount = 0
            for (entity in localGoals) {
                val docRef = db.collection("users").document(userId).collection("goals").document()
                val milestones = LocalGoalEntity.decodeStringList(entity.milestonesJson)
                    .map { it.trim().take(80) }
                    .filter { it.isNotEmpty() }
                    .distinct()
                    .take(12)
                val completedMilestones = LocalGoalEntity.decodeStringList(entity.completedMilestonesJson)
                    .filter { it in milestones }
                    .distinct()
                    .take(12)
                val customTags = sanitizeTags(LocalGoalEntity.decodeStringList(entity.customTagsJson))
                val colorHex = sanitizeColorHex(entity.colorHex)
                val clampedProgress = entity.progress.coerceIn(0L, 100L)
                val payload = mapOf(
                    "userId" to userId,
                    "title" to entity.title.trim().take(100).ifEmpty { "هدف بدون عنوان" },
                    "description" to entity.description.trim().take(500),
                    "category" to entity.category,
                    "priority" to entity.priority,
                    "completed" to entity.completed,
                    "progress" to clampedProgress,
                    "targetDateLabel" to entity.targetDateLabel.trim().take(40),
                    "milestones" to milestones,
                    "completedMilestones" to completedMilestones,
                    "customTags" to customTags,
                    "colorHex" to colorHex,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                localDao.deleteById(entity.id)
                syncedCount++
            }
            Result.success(syncedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addGoal(
        title: String,
        description: String,
        category: GoalCategory,
        priority: GoalPriority,
        progress: Int,
        targetDateLabel: String,
        milestones: List<String>,
        customTags: List<String> = emptyList(),
        colorHex: String = ""
    ): Result<Unit> {
        val uid = currentSignedInUid()
        var docPath = "users/${uid ?: "local"}/goals"
        return try {
            val cleanTitle = title.trim().take(100)
            require(cleanTitle.isNotEmpty()) { "عنوان هدف نمی‌تواند خالی باشد." }
            val cleanDescription = description.trim().take(500)
            val cleanTargetDate = targetDateLabel.trim().take(40)
            val cleanMilestones = milestones
                .map { it.trim().take(80) }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(12)
            val cleanTags = sanitizeTags(customTags)
            val cleanColor = sanitizeColorHex(colorHex)
            val clampedProgress = progress.coerceIn(0, 100)
            val isDone = clampedProgress == 100
            val initialCompletedMilestones = if (isDone) cleanMilestones else emptyList()

            if (uid == null) {
                val now = System.currentTimeMillis()
                localDao.upsert(
                    LocalGoalEntity(
                        title = cleanTitle,
                        description = cleanDescription,
                        category = category.name,
                        priority = priority.name,
                        completed = isDone,
                        progress = clampedProgress.toLong(),
                        targetDateLabel = cleanTargetDate,
                        milestonesJson = LocalGoalEntity.encodeStringList(cleanMilestones),
                        completedMilestonesJson = LocalGoalEntity.encodeStringList(initialCompletedMilestones),
                        customTagsJson = LocalGoalEntity.encodeStringList(cleanTags),
                        colorHex = cleanColor,
                        createdAtMillis = now,
                        updatedAtMillis = now
                    )
                )
                return Result.success(Unit)
            }

            val docRef = db.collection("users").document(uid).collection("goals").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "title" to cleanTitle,
                "description" to cleanDescription,
                "category" to category.name,
                "priority" to priority.name,
                "completed" to isDone,
                "progress" to clampedProgress.toLong(),
                "targetDateLabel" to cleanTargetDate,
                "milestones" to cleanMilestones,
                "completedMilestones" to initialCompletedMilestones,
                "customTags" to cleanTags,
                "colorHex" to cleanColor,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (uid != null) {
                handleFirestoreError(e, OperationType.CREATE, docPath)
            }
            Result.failure(e)
        }
    }

    suspend fun updateGoalDetails(
        goalId: String,
        title: String,
        description: String,
        category: GoalCategory,
        priority: GoalPriority,
        progress: Int,
        targetDateLabel: String,
        milestones: List<String>,
        existingCompletedMilestones: List<String>,
        customTags: List<String> = emptyList(),
        colorHex: String = ""
    ): Result<Unit> {
        val uid = currentSignedInUid()
        var docPath = "users/${uid ?: "local"}/goals/$goalId"
        return try {
            require(goalId.isNotBlank()) { "شناسه هدف نامعتبر است." }
            val cleanTitle = title.trim().take(100)
            require(cleanTitle.isNotEmpty()) { "عنوان هدف نمی‌تواند خالی باشد." }
            val cleanDescription = description.trim().take(500)
            val cleanTargetDate = targetDateLabel.trim().take(40)
            val cleanMilestones = milestones
                .map { it.trim().take(80) }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(12)
            val cleanTags = sanitizeTags(customTags)
            val cleanColor = sanitizeColorHex(colorHex)

            val preservedCompleted = existingCompletedMilestones
                .filter { it in cleanMilestones }
                .distinct()
                .take(12)

            val computedProgress = if (cleanMilestones.isNotEmpty()) {
                ((preservedCompleted.size.toFloat() / cleanMilestones.size) * 100f).toInt().coerceIn(0, 100)
            } else {
                progress.coerceIn(0, 100)
            }
            val isDone = computedProgress == 100

            if (uid == null) {
                val existing = localDao.getById(goalId)
                val now = System.currentTimeMillis()
                localDao.upsert(
                    LocalGoalEntity(
                        id = goalId,
                        title = cleanTitle,
                        description = cleanDescription,
                        category = category.name,
                        priority = priority.name,
                        completed = isDone,
                        progress = computedProgress.toLong(),
                        targetDateLabel = cleanTargetDate,
                        milestonesJson = LocalGoalEntity.encodeStringList(cleanMilestones),
                        completedMilestonesJson = LocalGoalEntity.encodeStringList(preservedCompleted),
                        customTagsJson = LocalGoalEntity.encodeStringList(cleanTags),
                        colorHex = cleanColor,
                        createdAtMillis = existing?.createdAtMillis ?: now,
                        updatedAtMillis = now
                    )
                )
                return Result.success(Unit)
            }

            val docRef = db.collection("users").document(uid).collection("goals").document(goalId)
            docPath = docRef.path

            docRef.update(
                mapOf(
                    "title" to cleanTitle,
                    "description" to cleanDescription,
                    "category" to category.name,
                    "priority" to priority.name,
                    "completed" to isDone,
                    "progress" to computedProgress.toLong(),
                    "targetDateLabel" to cleanTargetDate,
                    "milestones" to cleanMilestones,
                    "completedMilestones" to preservedCompleted,
                    "customTags" to cleanTags,
                    "colorHex" to cleanColor,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (uid != null) {
                handleFirestoreError(e, OperationType.UPDATE, docPath)
            }
            Result.failure(e)
        }
    }

    suspend fun toggleGoalCompletion(goal: Goal): Result<Unit> {
        val uid = currentSignedInUid()
        var docPath = "users/${uid ?: "local"}/goals/${goal.id}"
        return try {
            require(goal.id.isNotBlank()) { "شناسه هدف نامعتبر است." }
            val newCompleted = !goal.completed
            val newProgress = if (newCompleted) 100L else 0L
            val newCompletedMilestones = if (newCompleted) goal.milestones.take(12) else emptyList()

            if (uid == null) {
                val existing = localDao.getById(goal.id)
                if (existing != null) {
                    localDao.upsert(
                        existing.copy(
                            completed = newCompleted,
                            progress = newProgress,
                            completedMilestonesJson = LocalGoalEntity.encodeStringList(newCompletedMilestones),
                            updatedAtMillis = System.currentTimeMillis()
                        )
                    )
                }
                return Result.success(Unit)
            }

            val docRef = db.collection("users").document(uid).collection("goals").document(goal.id)
            docPath = docRef.path

            docRef.update(
                mapOf(
                    "completed" to newCompleted,
                    "progress" to newProgress,
                    "completedMilestones" to newCompletedMilestones,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (uid != null) {
                handleFirestoreError(e, OperationType.UPDATE, docPath)
            }
            Result.failure(e)
        }
    }

    suspend fun toggleMilestone(goal: Goal, milestoneTitle: String): Result<Unit> {
        val uid = currentSignedInUid()
        var docPath = "users/${uid ?: "local"}/goals/${goal.id}"
        return try {
            require(goal.id.isNotBlank()) { "شناسه هدف نامعتبر است." }
            val currentCompleted = goal.completedMilestones.toMutableList()
            if (milestoneTitle in currentCompleted) {
                currentCompleted.removeAll { it == milestoneTitle }
            } else {
                currentCompleted.add(milestoneTitle)
            }
            val cleanCompleted = currentCompleted.filter { it in goal.milestones }.distinct().take(12)
            val newProgress = if (goal.milestones.isNotEmpty()) {
                ((cleanCompleted.size.toFloat() / goal.milestones.size) * 100f).toLong().coerceIn(0L, 100L)
            } else {
                goal.progress.coerceIn(0L, 100L)
            }
            val newCompleted = newProgress == 100L

            if (uid == null) {
                val existing = localDao.getById(goal.id)
                if (existing != null) {
                    localDao.upsert(
                        existing.copy(
                            completed = newCompleted,
                            progress = newProgress,
                            completedMilestonesJson = LocalGoalEntity.encodeStringList(cleanCompleted),
                            updatedAtMillis = System.currentTimeMillis()
                        )
                    )
                }
                return Result.success(Unit)
            }

            val docRef = db.collection("users").document(uid).collection("goals").document(goal.id)
            docPath = docRef.path

            docRef.update(
                mapOf(
                    "completed" to newCompleted,
                    "progress" to newProgress,
                    "completedMilestones" to cleanCompleted,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (uid != null) {
                handleFirestoreError(e, OperationType.UPDATE, docPath)
            }
            Result.failure(e)
        }
    }

    suspend fun addMilestoneToGoal(goal: Goal, milestoneTitle: String): Result<Unit> {
        val cleanStep = milestoneTitle.trim().take(80)
        if (cleanStep.isEmpty() || cleanStep in goal.milestones || goal.milestones.size >= 12) {
            return Result.success(Unit)
        }
        val updatedMilestones = (goal.milestones + cleanStep).take(12)
        val cleanCompleted = goal.completedMilestones.filter { it in updatedMilestones }.distinct().take(12)
        val newProgress = ((cleanCompleted.size.toFloat() / updatedMilestones.size) * 100f).toLong().coerceIn(0L, 100L)
        val newCompleted = newProgress == 100L
        return persistMilestoneListChange(goal.id, updatedMilestones, cleanCompleted, newProgress, newCompleted)
    }

    suspend fun removeMilestoneFromGoal(goal: Goal, milestoneTitle: String): Result<Unit> {
        val updatedMilestones = goal.milestones.filterNot { it == milestoneTitle }.take(12)
        val cleanCompleted = goal.completedMilestones.filter { it in updatedMilestones }.distinct().take(12)
        val newProgress = if (updatedMilestones.isNotEmpty()) {
            ((cleanCompleted.size.toFloat() / updatedMilestones.size) * 100f).toLong().coerceIn(0L, 100L)
        } else {
            0L
        }
        val newCompleted = updatedMilestones.isNotEmpty() && newProgress == 100L
        return persistMilestoneListChange(goal.id, updatedMilestones, cleanCompleted, newProgress, newCompleted)
    }

    private suspend fun persistMilestoneListChange(
        goalId: String,
        milestones: List<String>,
        completedMilestones: List<String>,
        progress: Long,
        completed: Boolean
    ): Result<Unit> {
        val uid = currentSignedInUid()
        var docPath = "users/${uid ?: "local"}/goals/$goalId"
        return try {
            require(goalId.isNotBlank()) { "شناسه هدف نامعتبر است." }
            if (uid == null) {
                val existing = localDao.getById(goalId)
                if (existing != null) {
                    localDao.upsert(
                        existing.copy(
                            completed = completed,
                            progress = progress,
                            milestonesJson = LocalGoalEntity.encodeStringList(milestones),
                            completedMilestonesJson = LocalGoalEntity.encodeStringList(completedMilestones),
                            updatedAtMillis = System.currentTimeMillis()
                        )
                    )
                }
                return Result.success(Unit)
            }
            val docRef = db.collection("users").document(uid).collection("goals").document(goalId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "milestones" to milestones,
                    "completedMilestones" to completedMilestones,
                    "progress" to progress,
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (uid != null) {
                handleFirestoreError(e, OperationType.UPDATE, docPath)
            }
            Result.failure(e)
        }
    }

    suspend fun deleteGoal(goalId: String): Result<Unit> {
        val uid = currentSignedInUid()
        var docPath = "users/${uid ?: "local"}/goals/$goalId"
        return try {
            require(goalId.isNotBlank()) { "شناسه هدف نامعتبر است." }
            if (uid == null) {
                localDao.deleteById(goalId)
                return Result.success(Unit)
            }
            val docRef = db.collection("users").document(uid).collection("goals").document(goalId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (uid != null) {
                handleFirestoreError(e, OperationType.DELETE, docPath)
            }
            Result.failure(e)
        }
    }
}
