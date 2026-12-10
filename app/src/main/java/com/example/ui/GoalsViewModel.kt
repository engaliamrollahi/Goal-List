package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffectsEngine
import com.example.audio.SoundEvent
import com.example.data.AiGoalRepository
import com.example.data.CoachTurn
import com.example.data.GoalsRepository
import com.example.data.SettingsRepository
import com.example.data.SuggestedGoalPlan
import com.example.model.EconomyState
import com.example.model.FullUserPreferences
import com.example.model.Goal
import com.example.model.GoalCategory
import com.example.model.GoalPriority
import com.example.model.GoalSortOrder
import com.example.ui.screens.GoalTemplateItem
import com.example.util.LocalizationHelper
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiPlanState {
    data object Idle : AiPlanState
    data object Loading : AiPlanState
    data class Success(val plan: SuggestedGoalPlan) : AiPlanState
    data class Error(val message: String) : AiPlanState
}

sealed interface CoachStreamState {
    data object Idle : CoachStreamState
    data object Loading : CoachStreamState
    data class Streaming(val text: String) : CoachStreamState
    data class Error(val message: String) : CoachStreamState
}

enum class GoalStatusFilter(val persianLabel: String, val englishLabel: String) {
    ALL("همه", "All"),
    ACTIVE("در حال انجام", "Active"),
    COMPLETED("تکمیل‌شده", "Done")
}

data class GoalsFilterState(
    val searchQuery: String = "",
    val selectedCategory: GoalCategory? = null,
    val selectedTag: String? = null,
    val statusFilter: GoalStatusFilter = GoalStatusFilter.ALL
)

class GoalsViewModel(
    private val repository: GoalsRepository,
    val settingsRepository: SettingsRepository,
    private val aiRepository: AiGoalRepository,
    private val currentUserId: String
) : ViewModel() {

    val isCloudSignedIn: Boolean = currentUserId.isNotBlank()

    private val _filterState = MutableStateFlow(GoalsFilterState())
    val filterState: StateFlow<GoalsFilterState> = _filterState.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 6)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _celebrationEvent = MutableStateFlow(false)
    val celebrationEvent: StateFlow<Boolean> = _celebrationEvent.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _aiPlanState = MutableStateFlow<AiPlanState>(AiPlanState.Idle)
    val aiPlanState: StateFlow<AiPlanState> = _aiPlanState.asStateFlow()

    private val _coachMessages = MutableStateFlow<List<CoachTurn>>(emptyList())
    val coachMessages: StateFlow<List<CoachTurn>> = _coachMessages.asStateFlow()

    private val _coachStreamState = MutableStateFlow<CoachStreamState>(CoachStreamState.Idle)
    val coachStreamState: StateFlow<CoachStreamState> = _coachStreamState.asStateFlow()

    val preferences: StateFlow<FullUserPreferences> = settingsRepository.fullPreferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = FullUserPreferences()
        )

    val economyState: StateFlow<EconomyState> = settingsRepository.economyFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = EconomyState()
        )

    init {
        viewModelScope.launch {
            settingsRepository.syncCoffeeRecovery(System.currentTimeMillis())
            settingsRepository.recordDailyActivity(
                todayKey = LocalizationHelper.todayKey(),
                yesterdayKey = LocalizationHelper.yesterdayKey(),
                increment = 0
            )
        }
        if (currentUserId.isNotBlank()) {
            viewModelScope.launch {
                repository.syncLocalGoalsToCloud(currentUserId)
                    .onSuccess { syncedCount ->
                        if (syncedCount > 0) {
                            _snackbarEvents.tryEmit("$syncedCount هدف محلی به حساب ابری شما منتقل شد")
                        }
                    }
                    .onFailure { error ->
                        Log.w(TAG, "Failed to migrate local goals to cloud", error)
                    }
            }
        }
    }

    private val rawGoalsState: StateFlow<UiState<List<Goal>>> = repository.observeGoals(currentUserId)
        .map<List<Goal>, UiState<List<Goal>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing goals", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "خطا در دریافت لیست اهداف"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val allGoalsState: StateFlow<UiState<List<Goal>>> = rawGoalsState

    val filteredGoalsState: StateFlow<UiState<List<Goal>>> = combine(
        rawGoalsState,
        _filterState,
        preferences
    ) { state, filter, prefs ->
        when (state) {
            is UiState.Loading -> UiState.Loading
            is UiState.Error -> state
            is UiState.Success -> {
                val filtered = state.data
                    .filter { goal ->
                        if (!prefs.showCompletedGoals && goal.completed) return@filter false
                        val matchesStatus = when (filter.statusFilter) {
                            GoalStatusFilter.ALL -> true
                            GoalStatusFilter.ACTIVE -> !goal.completed
                            GoalStatusFilter.COMPLETED -> goal.completed
                        }
                        val matchesCategory = filter.selectedCategory == null ||
                            goal.categoryEnum() == filter.selectedCategory
                        val matchesTag = filter.selectedTag == null ||
                            filter.selectedTag in goal.customTags
                        val query = filter.searchQuery.trim()
                        val matchesQuery = query.isEmpty() ||
                            goal.title.contains(query, ignoreCase = true) ||
                            goal.description.contains(query, ignoreCase = true) ||
                            goal.milestones.any { it.contains(query, ignoreCase = true) } ||
                            goal.customTags.any { it.contains(query, ignoreCase = true) }
                        matchesStatus && matchesCategory && matchesTag && matchesQuery
                    }
                    .let { list ->
                        when (prefs.sortOrder) {
                            GoalSortOrder.PRIORITY -> list.sortedWith(
                                compareBy<Goal> { it.completed }
                                    .thenBy { it.priorityEnum().sortWeight }
                                    .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                            )
                            GoalSortOrder.NEWEST -> list.sortedWith(
                                compareBy<Goal> { it.completed }
                                    .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                            )
                            GoalSortOrder.PROGRESS -> list.sortedWith(
                                compareBy<Goal> { it.completed }
                                    .thenByDescending { it.progress }
                                    .thenBy { it.priorityEnum().sortWeight }
                            )
                        }
                    }
                UiState.Success(filtered)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading
    )

    fun playSfx(event: SoundEvent) {
        val prefs = preferences.value
        SoundEffectsEngine.playEvent(event, prefs.soundEnabled, prefs.sfxVolume, prefs.sfxPack)
    }

    private fun triggerCelebration() {
        viewModelScope.launch {
            _celebrationEvent.value = true
            delay(2300L)
            _celebrationEvent.value = false
        }
    }

    private suspend fun recordActivityTick(increment: Int = 1) {
        settingsRepository.recordDailyActivity(
            todayKey = LocalizationHelper.todayKey(),
            yesterdayKey = LocalizationHelper.yesterdayKey(),
            increment = increment
        )
    }

    fun updateSearchQuery(query: String) {
        _filterState.value = _filterState.value.copy(searchQuery = query)
    }

    fun selectCategory(category: GoalCategory?) {
        playSfx(SoundEvent.CLICK)
        _filterState.value = _filterState.value.copy(
            selectedCategory = if (_filterState.value.selectedCategory == category) null else category
        )
    }

    fun selectTag(tag: String?) {
        playSfx(SoundEvent.CLICK)
        _filterState.value = _filterState.value.copy(
            selectedTag = if (_filterState.value.selectedTag == tag) null else tag
        )
    }

    fun selectStatusFilter(status: GoalStatusFilter) {
        playSfx(SoundEvent.CLICK)
        _filterState.value = _filterState.value.copy(statusFilter = status)
    }

    fun generateMilestonePlan(
        title: String,
        description: String,
        category: GoalCategory
    ) {
        if (title.isBlank()) {
            _aiPlanState.value = AiPlanState.Error("ابتدا عنوان هدف را بنویسید تا هوش مصنوعی زیرمراحل را پیشنهاد دهد.")
            return
        }
        playSfx(SoundEvent.START)
        viewModelScope.launch {
            _aiPlanState.value = AiPlanState.Loading
            try {
                val plan = aiRepository.generateGoalPlan(
                    title = title,
                    description = description,
                    category = category,
                    prefs = preferences.value
                )
                _aiPlanState.value = AiPlanState.Success(plan)
                settingsRepository.addRewards(xpDelta = 15, unlockAchievement = "ach_ai_planner")
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI goal plan generation timed out", e)
                _aiPlanState.value = AiPlanState.Error("زمان پاسخگویی هوش مصنوعی به پایان رسید. لطفاً دوباره تلاش کنید.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI goal plan generation failed", e)
                _aiPlanState.value = AiPlanState.Error(e.localizedMessage ?: "خطا در دریافت پیشنهاد از هوش مصنوعی.")
            }
        }
    }

    fun resetAiPlanState() {
        _aiPlanState.value = AiPlanState.Idle
    }

    fun analyzeAllGoals() {
        val goals = (allGoalsState.value as? UiState.Success)?.data.orEmpty()
        val prompt = if (goals.isEmpty()) {
            "من هنوز هدفی در لیست اهداف ثبت نکرده‌ام. ۳ پیشنهاد الهام‌بخش برای شروع اهداف مهم زندگی به من بده."
        } else {
            "لطفاً اهداف فعلی من را تحلیل کن، مهم‌ترین اولویت این هفته را مشخص کن و یک قدم عملی کوتاه برای هر هدف فوری پیشنهاد بده."
        }
        sendCoachMessage(prompt)
    }

    fun sendCoachMessage(userMessage: String) {
        val clean = userMessage.trim()
        if (clean.isEmpty()) return
        if (_coachStreamState.value is CoachStreamState.Loading ||
            _coachStreamState.value is CoachStreamState.Streaming
        ) return

        val previousHistory = _coachMessages.value
        val goals = (allGoalsState.value as? UiState.Success)?.data.orEmpty()
        _coachMessages.value = previousHistory + CoachTurn(isUser = true, text = clean)
        _coachStreamState.value = CoachStreamState.Loading

        viewModelScope.launch {
            try {
                val fullReply = aiRepository.streamCoachReply(
                    history = previousHistory,
                    userPrompt = clean,
                    goalsContext = goals,
                    prefs = preferences.value,
                    onStreamingText = { partial -> _coachStreamState.value = CoachStreamState.Streaming(partial) }
                )
                _coachMessages.value = _coachMessages.value + CoachTurn(isUser = false, text = fullReply)
                _coachStreamState.value = CoachStreamState.Idle
                settingsRepository.addRewards(xpDelta = 10, unlockAchievement = "ach_coach_chat")
            } catch (e: TimeoutCancellationException) {
                _coachStreamState.value = CoachStreamState.Error("زمان پاسخگویی مربی هوشمند به پایان رسید. لطفاً دوباره تلاش کنید.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _coachStreamState.value = CoachStreamState.Error(e.localizedMessage ?: "ارتباط با مربی هوشمند برقرار نشد.")
            }
        }
    }

    fun clearCoachChat() {
        _coachMessages.value = emptyList()
        _coachStreamState.value = CoachStreamState.Idle
    }

    fun addGoalFromTemplate(template: GoalTemplateItem, onAdded: () -> Unit = {}) {
        viewModelScope.launch {
            repository.addGoal(
                title = template.titleFa,
                description = template.description,
                category = template.category,
                priority = template.priority,
                progress = 0,
                targetDateLabel = template.targetDateLabel,
                milestones = template.milestones,
                customTags = listOf("الگو"),
                colorHex = ""
            ).onSuccess {
                playSfx(SoundEvent.START)
                recordActivityTick(1)
                settingsRepository.addRewards(xpDelta = 15, coinsDelta = 5, unlockAchievement = "ach_first_goal")
                _snackbarEvents.tryEmit("الگوی «${template.titleFa}» به اهداف شما اضافه شد (+۱۵ XP)")
                onAdded()
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "خطا در افزودن الگو")
            }
        }
    }

    fun saveGoal(
        editingGoal: Goal?,
        title: String,
        description: String,
        category: GoalCategory,
        priority: GoalPriority,
        progress: Int,
        targetDateLabel: String,
        milestones: List<String>,
        customTags: List<String>,
        colorHex: String,
        onSuccess: () -> Unit
    ) {
        if (_isSaving.value) return
        viewModelScope.launch {
            _isSaving.value = true
            val result = if (editingGoal == null) {
                repository.addGoal(
                    title = title,
                    description = description,
                    category = category,
                    priority = priority,
                    progress = progress,
                    targetDateLabel = targetDateLabel,
                    milestones = milestones,
                    customTags = customTags,
                    colorHex = colorHex
                )
            } else {
                repository.updateGoalDetails(
                    goalId = editingGoal.id,
                    title = title,
                    description = description,
                    category = category,
                    priority = priority,
                    progress = progress,
                    targetDateLabel = targetDateLabel,
                    milestones = milestones,
                    existingCompletedMilestones = editingGoal.completedMilestones,
                    customTags = customTags,
                    colorHex = colorHex
                )
            }
            _isSaving.value = false
            result.onSuccess {
                playSfx(SoundEvent.START)
                if (editingGoal == null) {
                    recordActivityTick(1)
                    settingsRepository.addRewards(xpDelta = 20, coinsDelta = 10, unlockAchievement = "ach_first_goal")
                }
                _snackbarEvents.tryEmit(
                    if (editingGoal == null) "هدف جدید ثبت شد (+۲۰ XP و +۱۰ سکه)"
                    else "تغییرات هدف ذخیره شد"
                )
                onSuccess()
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "خطا در ذخیره هدف")
            }
        }
    }

    fun toggleGoalCompletion(goal: Goal) {
        viewModelScope.launch {
            repository.toggleGoalCompletion(goal)
                .onSuccess {
                    if (!goal.completed) {
                        playSfx(SoundEvent.GOAL_COMPLETE)
                        recordActivityTick(2)
                        val leveledUp = settingsRepository.addRewards(
                            coinsDelta = 25,
                            xpDelta = 60,
                            unlockAchievement = "ach_first_complete"
                        )
                        triggerCelebration()
                        if (leveledUp) {
                            playSfx(SoundEvent.LEVEL_UP)
                            _snackbarEvents.tryEmit("تبریک لول‌آپ! سطح بالاتر رفتید و قهوه به ۱۰ پر شد!")
                        } else {
                            _snackbarEvents.tryEmit("آفرین! هدف «${goal.title}» تکمیل شد (+۲۵ سکه، +۶۰ XP)")
                        }
                    } else {
                        playSfx(SoundEvent.CLICK)
                    }
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "خطا در به‌روزرسانی وضعیت هدف")
                }
        }
    }

    fun toggleMilestone(goal: Goal, milestoneTitle: String) {
        viewModelScope.launch {
            val wasCompleted = milestoneTitle in goal.completedMilestones
            repository.toggleMilestone(goal, milestoneTitle)
                .onSuccess {
                    if (!wasCompleted) {
                        playSfx(SoundEvent.MILESTONE_DONE)
                        recordActivityTick(1)
                        settingsRepository.addRewards(coinsDelta = 5, xpDelta = 15)
                    } else {
                        playSfx(SoundEvent.CLICK)
                    }
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "خطا در به‌روزرسانی زیرمرحله")
                }
        }
    }

    fun addMilestoneToGoal(goal: Goal, milestoneTitle: String) {
        viewModelScope.launch {
            repository.addMilestoneToGoal(goal, milestoneTitle)
                .onSuccess {
                    playSfx(SoundEvent.CLICK)
                    _snackbarEvents.tryEmit("زیرمرحله جدید اضافه شد")
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "خطا در افزودن زیرمرحله")
                }
        }
    }

    fun removeMilestoneFromGoal(goal: Goal, milestoneTitle: String) {
        viewModelScope.launch {
            repository.removeMilestoneFromGoal(goal, milestoneTitle)
                .onSuccess {
                    playSfx(SoundEvent.CLICK)
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "خطا در حذف زیرمرحله")
                }
        }
    }

    fun deleteGoal(goal: Goal) {
        viewModelScope.launch {
            repository.deleteGoal(goal.id)
                .onSuccess {
                    playSfx(SoundEvent.CLICK)
                    _snackbarEvents.tryEmit("هدف «${goal.title}» حذف شد")
                }
                .onFailure { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "خطا در حذف هدف")
                }
        }
    }

    // Economy Actions
    fun claimDailyPack(packId: String, rewardCoins: Int) {
        viewModelScope.launch {
            val claimed = settingsRepository.claimDailyPack(LocalizationHelper.todayKey(), packId, rewardCoins)
            if (claimed) {
                playSfx(SoundEvent.COIN)
                _snackbarEvents.tryEmit("+$rewardCoins سکه طلا دریافت شد!")
            }
        }
    }

    fun watchFocusBoostVideo() {
        viewModelScope.launch {
            playSfx(SoundEvent.COIN)
            settingsRepository.addRewards(coinsDelta = 30, xpDelta = 10)
            _snackbarEvents.tryEmit("جایزه انگیزشی دریافت شد: +۳۰ سکه و +۱۰ XP")
        }
    }

    fun buyHearts(amount: Int, cost: Int) {
        viewModelScope.launch {
            if (economyState.value.coins >= cost) {
                playSfx(SoundEvent.COIN)
                settingsRepository.addRewards(coinsDelta = -cost, heartsDelta = amount)
                _snackbarEvents.tryEmit("+$amount قلب قرمز اضافه شد")
            }
        }
    }

    fun buyCoffee(amount: Int, cost: Int) {
        viewModelScope.launch {
            if (economyState.value.coins >= cost) {
                playSfx(SoundEvent.COIN)
                settingsRepository.addRewards(coinsDelta = -cost, coffeeDelta = amount)
                _snackbarEvents.tryEmit("+$amount انرژی قهوه اضافه شد")
            }
        }
    }

    fun completeTurboFocusRound() {
        viewModelScope.launch {
            val econ = economyState.value
            if (econ.coffee <= 0) {
                _snackbarEvents.tryEmit("انرژی قهوه کافی نیست! از نوار بالا قهوه شارژ کنید.")
                return@launch
            }
            playSfx(SoundEvent.GOAL_COMPLETE)
            recordActivityTick(1)
            val leveledUp = settingsRepository.addRewards(
                coinsDelta = 20,
                coffeeDelta = -1,
                xpDelta = 40,
                focusMinutesDelta = 1,
                focusSessionIncrement = 1,
                unlockAchievement = "ach_turbo_focus"
            )
            triggerCelebration()
            if (leveledUp) {
                playSfx(SoundEvent.LEVEL_UP)
            }
            _snackbarEvents.tryEmit("دور تمرکز ۶۰ ثانیه‌ای تکمیل شد! +۲۰ سکه و +۴۰ XP")
        }
    }

    suspend fun askAiSinglePrompt(prompt: String): String =
        aiRepository.askSinglePrompt(prompt, preferences.value)

    private companion object {
        const val TAG = "GoalsViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
