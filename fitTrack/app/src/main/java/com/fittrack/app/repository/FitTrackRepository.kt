package com.fittrack.app.repository

// FIX #17/#18: Removed unused imports: ZoneId, flow.first
// All other imports verified as used

import com.fittrack.app.data.*
import com.fittrack.app.models.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.util.Calendar

class FitTrackRepository(private val db: FitTrackDatabase) {

    private val sessionDao = db.stepSessionDao()
    private val dailyDao   = db.dailySummaryDao()
    private val hourlyDao  = db.hourlyStepsDao()
    private val profileDao = db.userProfileDao()
    private val hrDao      = db.heartRateDao()

    // ── Sessions ─────────────────────────────────────────────────────────────

    suspend fun startSession(activityType: ActivityType = ActivityType.WALKING): Long {
        val session = StepSession(
            startTime    = java.util.Date(),
            activityType = activityType
        )
        return sessionDao.insertSession(session)
    }

    suspend fun updateSession(session: StepSession) = sessionDao.updateSession(session)

    suspend fun completeSession(session: StepSession) {
        sessionDao.updateSession(session.copy(endTime = java.util.Date(), isCompleted = true))
        updateDailySummary(session)
        updateHourlyData(session)
    }

    suspend fun getActiveSession(): StepSession? = sessionDao.getActiveSession()

    fun getAllSessions(): Flow<List<StepSession>> = sessionDao.getAllSessions()

    fun getRecentSessions(days: Int = 7): Flow<List<StepSession>> {
        val from = System.currentTimeMillis() - days.toLong() * 86_400_000L
        return sessionDao.getSessionsInRange(from, System.currentTimeMillis())
    }

    suspend fun deleteSession(id: Long) = sessionDao.deleteById(id)

    // ── Daily Summary ────────────────────────────────────────────────────────

    fun getRecentDailySummaries(limit: Int = 30) = dailyDao.getRecent(limit)

    fun getMonthSummaries(year: Int, month: Int) = dailyDao.getForMonth(year, month)

    fun getAverageSteps()      = dailyDao.getAverageSteps()

    fun getGoalAchievedCount() = dailyDao.getGoalAchievedCount()

    fun getBestDay()           = dailyDao.getBestDaySteps()

    suspend fun getTodaySummary(): DailySummary? {
        val now = LocalDate.now()
        return dailyDao.getForDate(now.year, now.monthValue, now.dayOfMonth)
    }

    private suspend fun updateDailySummary(session: StepSession) {
        val now      = LocalDate.now()
        val existing = dailyDao.getForDate(now.year, now.monthValue, now.dayOfMonth)
        val profile  = profileDao.getProfileOnce() ?: UserProfile()

        val updated = if (existing != null) {
            existing.copy(
                totalSteps          = existing.totalSteps + session.steps,
                totalDistanceMeters = existing.totalDistanceMeters + session.distanceMeters,
                totalCaloriesBurned = existing.totalCaloriesBurned + session.caloriesBurned,
                totalActiveMinutes  = existing.totalActiveMinutes + session.activeMinutes,
                peakHeartRate       = maxOf(existing.peakHeartRate, session.peakHeartRate),
                sessionCount        = existing.sessionCount + 1,
                goalAchieved        = (existing.totalSteps + session.steps) >= profile.stepGoalDaily,
                lastUpdated         = System.currentTimeMillis()
            )
        } else {
            DailySummary(
                year                = now.year,
                month               = now.monthValue,
                day                 = now.dayOfMonth,
                totalSteps          = session.steps,
                totalDistanceMeters = session.distanceMeters,
                totalCaloriesBurned = session.caloriesBurned,
                totalActiveMinutes  = session.activeMinutes,
                peakHeartRate       = session.peakHeartRate,
                avgHeartRate        = session.avgHeartRate,
                sessionCount        = 1,
                stepGoal            = profile.stepGoalDaily,
                goalAchieved        = session.steps >= profile.stepGoalDaily
            )
        }
        dailyDao.insertOrReplace(updated)
    }

    // ── Hourly Data ──────────────────────────────────────────────────────────

    fun getHourlySteps(epochDay: Long) = hourlyDao.getForDay(epochDay)

    private suspend fun updateHourlyData(session: StepSession) {
        val epochDay = LocalDate.now().toEpochDay()
        val hour     = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        hourlyDao.insertOrReplace(
            HourlySteps(
                dateEpochDay   = epochDay,
                hour           = hour,
                steps          = session.steps,
                calories       = session.caloriesBurned,
                distanceMeters = session.distanceMeters
            )
        )
    }

    suspend fun cleanOldHourlyData(keepDays: Int = 7) {
        val cutoff = LocalDate.now().minusDays(keepDays.toLong()).toEpochDay()
        hourlyDao.deleteOlderThan(cutoff)
    }

    // ── Heart Rate ───────────────────────────────────────────────────────────

    suspend fun insertHeartRateSample(sessionId: Long, bpm: Int) {
        hrDao.insert(HeartRateSample(sessionId = sessionId, bpm = bpm))
    }

    fun getHeartRateSamples(sessionId: Long) = hrDao.getSamplesForSession(sessionId)

    suspend fun getSessionHrStats(sessionId: Long): Pair<Float?, Int?> =
        Pair(hrDao.getAvgBpm(sessionId), hrDao.getPeakBpm(sessionId))

    // ── User Profile ─────────────────────────────────────────────────────────

    fun getUserProfile(): Flow<UserProfile?> = profileDao.getProfile()

    suspend fun getUserProfileOnce(): UserProfile = profileDao.getProfileOnce() ?: UserProfile()

    suspend fun saveUserProfile(profile: UserProfile) = profileDao.insertOrUpdate(profile)

    // ── Today Steps (live) ───────────────────────────────────────────────────

    fun getTodayStepsFlow(): Flow<Int> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE,      0)
            set(Calendar.SECOND,      0)
            set(Calendar.MILLISECOND, 0)
        }
        val startMs = cal.timeInMillis
        val endMs   = startMs + 86_400_000L
        return sessionDao.getTodaySteps(startMs, endMs).map { it ?: 0 }
    }

    // ── Weekly Stats ─────────────────────────────────────────────────────────

    fun getWeeklyAggregate() = sessionDao.getAggregateFrom(
        System.currentTimeMillis() - 7L * 86_400_000L
    )
}
