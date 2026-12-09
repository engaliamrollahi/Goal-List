package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.LocalGoalEntity
import com.example.data.local.LocalGoalsDatabase
import com.example.model.GoalCategory
import com.example.model.GoalPriority
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("لیست اهداف", appName)
    }

    @Test
    fun `local room database stores and maps guest goals`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, LocalGoalsDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.localGoalDao()
            val entity = LocalGoalEntity(
                id = "goal-1",
                title = "یادگیری کاتلین",
                description = "تمرین روزانه",
                category = GoalCategory.LEARNING.name,
                priority = GoalPriority.HIGH.name,
                completed = false,
                progress = 50L,
                targetDateLabel = "پایان ماه",
                milestonesJson = LocalGoalEntity.encodeStringList(listOf("فصل ۱", "فصل ۲")),
                completedMilestonesJson = LocalGoalEntity.encodeStringList(listOf("فصل ۱"))
            )
            dao.upsert(entity)
            val stored = dao.observeGoals().first()
            assertEquals(1, stored.size)
            val goal = stored.first().toGoal()
            assertEquals("یادگیری کاتلین", goal.title)
            assertEquals(listOf("فصل ۱", "فصل ۲"), goal.milestones)
            assertEquals(listOf("فصل ۱"), goal.completedMilestones)
            assertEquals(GoalCategory.LEARNING, goal.categoryEnum())
            assertEquals(GoalPriority.HIGH, goal.priorityEnum())

            dao.deleteById("goal-1")
            assertTrue(dao.getAllOnce().isEmpty())
        } finally {
            db.close()
        }
    }
}
