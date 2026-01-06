package com.example.wellbeingplus.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wellbeingplus.data.WellnessRepository
import com.example.wellbeingplus.data.local.WellnessEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.max
import kotlin.random.Random
import com.example.wellbeingplus.data.remote.QuoteApiService


class WellnessViewModel(
    private val repository: WellnessRepository
) : ViewModel() {
    

    // --- Core data ---
    private val _entries = MutableStateFlow<List<WellnessEntry>>(emptyList())
    val entries: StateFlow<List<WellnessEntry>> = _entries.asStateFlow()

    private val _dailyQuote = MutableStateFlow<String?>(null)
    val dailyQuote: StateFlow<String?> = _dailyQuote.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _selectedEntry = MutableStateFlow<WellnessEntry?>(null)
    val selectedEntry: StateFlow<WellnessEntry?> = _selectedEntry.asStateFlow()

    // --- Daily challenge ---
    private val _dailyChallenge = MutableStateFlow("Take 3 deep breaths.")
    val dailyChallenge: StateFlow<String> = _dailyChallenge.asStateFlow()

    enum class ChallengeDifficulty(val label: String, val xp: Int) {
        EASY("Easy", 10),
        MEDIUM("Medium", 20),
        HARD("Hard", 30)
    }

    private val _dailyDifficulty = MutableStateFlow(ChallengeDifficulty.EASY)
    val dailyDifficulty: StateFlow<ChallengeDifficulty> = _dailyDifficulty.asStateFlow()

    // --- Streak ---
    private val _streakDays = MutableStateFlow(0)
    val streakDays: StateFlow<Int> = _streakDays.asStateFlow()

    // --- Gamification ---
    private val _xp = MutableStateFlow(0)
    val xp: StateFlow<Int> = _xp.asStateFlow()

    private val _level = MutableStateFlow(1)
    val level: StateFlow<Int> = _level.asStateFlow()

    private val _unlockedBadges = MutableStateFlow<List<String>>(emptyList())
    val unlockedBadges: StateFlow<List<String>> = _unlockedBadges.asStateFlow()

    private val _newBadge = MutableStateFlow<String?>(null)
    val newBadge: StateFlow<String?> = _newBadge.asStateFlow()

    // Challenge list
    private val challenges = listOf(
        "Take 3 deep breaths.",
        "Write one thing you're grateful for.",
        "Go for a 5-minute walk.",
        "Drink a glass of water.",
        "Send a kind message to someone.",
        "Stand up and stretch for 30 seconds.",
        "Step away from your screen for 2 minutes."
    )

    // Local quotes (no API needed)
    private val localQuotes = listOf(
        "Small steps every day add up to big change.",
        "You don’t have to be perfect to make progress.",
        "Breathe. You’re doing better than you think.",
        "Consistency beats intensity.",
        "One good habit at a time."
    )

    init {
        observeEntries()
        updateDailyChallenge()
        loadDailyQuote()
    }

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    fun selectEntry(entry: WellnessEntry?) {
        _selectedEntry.value = entry
    }

    fun consumeNewBadge() {
        _newBadge.value = null
    }

    fun addEntry(mood: Int, sleepHours: Float, notes: String) {
        val entry = WellnessEntry(
            date = System.currentTimeMillis(),
            mood = mood,
            sleepHours = sleepHours,
            notes = notes,
            challengeDone = false
        )

        viewModelScope.launch {
            repository.addEntry(entry)
        }
    }

    fun deleteAllEntries() {
        viewModelScope.launch {
            repository.deleteAll()
        }
    }

    // ✅ Used by HomeScreen
    val isTodayChallengeDone: StateFlow<Boolean> =
        entries
            .map { list ->
                val todayKey = dayKey(System.currentTimeMillis())
                val todayEntry = list.firstOrNull { dayKey(it.date) == todayKey }
                todayEntry?.challengeDone == true
            }
            .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun markTodayChallengeDone() {
        val todayKey = dayKey(System.currentTimeMillis())
        val todayEntry = _entries.value.firstOrNull { dayKey(it.date) == todayKey } ?: return
        if (todayEntry.challengeDone) return

        viewModelScope.launch {
            repository.setChallengeDone(entryId = todayEntry.id, done = true)
        }
    }

    private fun observeEntries() {
        viewModelScope.launch {
            repository.getEntriesStream().collect { list ->
                _entries.value = list

                // Streak
                val streak = computeStreakDays(list)
                _streakDays.value = streak

                // XP from completed challenges (difficulty-based)
                val challengeXp = list
                    .filter { it.challengeDone }
                    .sumOf { difficultyForDate(it.date).xp }

                // Optional streak bonus
                val streakBonus = streak * 5
                val xpNow = challengeXp + streakBonus
                _xp.value = xpNow

                val levelNow = (xpNow / 50) + 1
                _level.value = max(1, levelNow)

                // Badges
                val badgesNow = computeBadges(
                    totalEntries = list.size,
                    streak = streak,
                    challengesDone = list.count { it.challengeDone }
                )

                val previous = _unlockedBadges.value.toSet()
                val current = badgesNow.toSet()
                val newlyUnlocked = (current - previous).firstOrNull()

                _unlockedBadges.value = badgesNow
                if (newlyUnlocked != null) _newBadge.value = newlyUnlocked
            }
        }
    }

    private fun computeBadges(
        totalEntries: Int,
        streak: Int,
        challengesDone: Int
    ): List<String> {
        val badges = mutableListOf<String>()

        // Entries
        if (totalEntries >= 1) badges.add("First Check-In")
        if (totalEntries >= 7) badges.add("One Week Logged")
        if (totalEntries >= 30) badges.add("30-Day Tracker")

        // Streak
        if (streak >= 3) badges.add("3-Day Streak")
        if (streak >= 7) badges.add("7-Day Streak")
        if (streak >= 14) badges.add("2-Week Streak")

        // Challenges
        if (challengesDone >= 1) badges.add("Challenge Starter")
        if (challengesDone >= 5) badges.add("Challenge Champ")
        if (challengesDone >= 10) badges.add("Challenge Master")

        // Difficulty-specific badge example
        val hardCount = _entries.value.count {
            it.challengeDone && difficultyForDate(it.date) == ChallengeDifficulty.HARD
        }
        if (hardCount >= 3) badges.add("Hard Mode Hero")

        return badges
    }

    private fun updateDailyChallenge() {
        val cal = Calendar.getInstance()
        val index = cal.get(Calendar.DAY_OF_YEAR) % challenges.size
        _dailyChallenge.value = challenges[index]
        _dailyDifficulty.value = difficultyForToday()
    }

    private fun difficultyForToday(): ChallengeDifficulty {
        val cal = Calendar.getInstance()
        val day = cal.get(Calendar.DAY_OF_YEAR)
        return when (day % 3) {
            0 -> ChallengeDifficulty.EASY
            1 -> ChallengeDifficulty.MEDIUM
            else -> ChallengeDifficulty.HARD
        }
    }

    private fun difficultyForDate(timestamp: Long): ChallengeDifficulty {
        val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
        val day = cal.get(Calendar.DAY_OF_YEAR)
        return when (day % 3) {
            0 -> ChallengeDifficulty.EASY
            1 -> ChallengeDifficulty.MEDIUM
            else -> ChallengeDifficulty.HARD
        }
    }

    private fun computeStreakDays(entries: List<WellnessEntry>): Int {
        if (entries.isEmpty()) return 0

        val dayKeys = entries.map { dayKey(it.date) }.toSet()
        var streak = 0
        var cursor = dayKey(System.currentTimeMillis())

        while (dayKeys.contains(cursor)) {
            streak++
            cursor = previousDayKey(cursor)
        }
        return streak
    }

    private fun dayKey(timestamp: Long): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
        val y = cal.get(Calendar.YEAR)
        val d = cal.get(Calendar.DAY_OF_YEAR)
        return y * 1000 + d
    }

    private fun previousDayKey(key: Int): Int {
        val year = key / 1000
        val day = key % 1000

        return if (day > 1) {
            year * 1000 + (day - 1)
        } else {
            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR, year - 1)
                set(Calendar.MONTH, Calendar.DECEMBER)
                set(Calendar.DAY_OF_MONTH, 31)
            }
            cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
        }
    }

    // ✅ No API: just pick a local quote (still looks great in demo)
    fun loadDailyQuote() {
        val q = localQuotes[Random.nextInt(localQuotes.size)]
        _dailyQuote.value = q
    }
}
