package com.fittrack.app.data

import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.fittrack.app.models.*
import kotlinx.coroutines.flow.Flow
// FIX #10: runBlocking removed; default profile seeded via direct execSQL in onCreate callback

// ─────────────────────────────────────────────────────────────────────────────
// DAO – Step Sessions
// ─────────────────────────────────────────────────────────────────────────────
@Dao
interface StepSessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: StepSession): Long

    @Update
    suspend fun updateSession(session: StepSession)

    @Delete
    suspend fun deleteSession(session: StepSession)

    @Query("SELECT * FROM step_sessions WHERE id = :id")
    suspend fun getSessionById(id: Long): StepSession?

    @Query("SELECT * FROM step_sessions ORDER BY startTime DESC")
    fun getAllSessions(): Flow<List<StepSession>>

    @Query("""
        SELECT * FROM step_sessions 
        WHERE startTime >= :fromMs AND startTime <= :toMs
        ORDER BY startTime DESC
    """)
    fun getSessionsInRange(fromMs: Long, toMs: Long): Flow<List<StepSession>>

    @Query("SELECT * FROM step_sessions WHERE isCompleted = 0 ORDER BY startTime DESC LIMIT 1")
    suspend fun getActiveSession(): StepSession?

    @Query("""
        SELECT SUM(steps) FROM step_sessions
        WHERE startTime >= :dayStartMs AND startTime <= :dayEndMs
    """)
    fun getTodaySteps(dayStartMs: Long, dayEndMs: Long): Flow<Int?>

    @Query("""
        SELECT SUM(steps) as steps,
               SUM(distanceMeters) as distance,
               SUM(caloriesBurned) as calories
        FROM step_sessions
        WHERE startTime >= :fromMs
    """)
    fun getAggregateFrom(fromMs: Long): Flow<SessionAggregate?>

    @Query("DELETE FROM step_sessions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM step_sessions")
    suspend fun getSessionCount(): Int
}

data class SessionAggregate(
    val steps:    Int   = 0,
    val distance: Float = 0f,
    val calories: Float = 0f
)

// ─────────────────────────────────────────────────────────────────────────────
// DAO – Daily Summaries
// ─────────────────────────────────────────────────────────────────────────────
@Dao
interface DailySummaryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrReplace(summary: DailySummary)

    @Query("SELECT * FROM daily_summaries WHERE year=:y AND month=:m AND day=:d")
    suspend fun getForDate(y: Int, m: Int, d: Int): DailySummary?

    @Query("""
        SELECT * FROM daily_summaries
        ORDER BY year DESC, month DESC, day DESC
        LIMIT :limit
    """)
    fun getRecent(limit: Int = 30): Flow<List<DailySummary>>

    @Query("""
        SELECT * FROM daily_summaries
        WHERE year=:year AND month=:month
        ORDER BY day ASC
    """)
    fun getForMonth(year: Int, month: Int): Flow<List<DailySummary>>

    @Query("SELECT AVG(totalSteps) FROM daily_summaries WHERE totalSteps > 0")
    fun getAverageSteps(): Flow<Float?>

    @Query("SELECT COUNT(*) FROM daily_summaries WHERE goalAchieved = 1")
    fun getGoalAchievedCount(): Flow<Int>

    @Query("SELECT MAX(totalSteps) FROM daily_summaries")
    fun getBestDaySteps(): Flow<Int?>

    @Query("DELETE FROM daily_summaries WHERE year=:y AND month=:m AND day=:d")
    suspend fun deleteForDate(y: Int, m: Int, d: Int)
}

// ─────────────────────────────────────────────────────────────────────────────
// DAO – Hourly Steps
// ─────────────────────────────────────────────────────────────────────────────
@Dao
interface HourlyStepsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrReplace(hourlySteps: HourlySteps)

    @Query("SELECT * FROM hourly_steps WHERE dateEpochDay = :epochDay ORDER BY hour ASC")
    fun getForDay(epochDay: Long): Flow<List<HourlySteps>>

    @Query("DELETE FROM hourly_steps WHERE dateEpochDay < :oldestEpochDay")
    suspend fun deleteOlderThan(oldestEpochDay: Long)
}

// ─────────────────────────────────────────────────────────────────────────────
// DAO – User Profile
// ─────────────────────────────────────────────────────────────────────────────
@Dao
interface UserProfileDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(profile: UserProfile)

    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfile?
}

// ─────────────────────────────────────────────────────────────────────────────
// DAO – Heart Rate Samples
// ─────────────────────────────────────────────────────────────────────────────
@Dao
interface HeartRateDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(sample: HeartRateSample)

    @Query("SELECT * FROM heart_rate_samples WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    fun getSamplesForSession(sessionId: Long): Flow<List<HeartRateSample>>

    @Query("SELECT AVG(bpm) FROM heart_rate_samples WHERE sessionId = :sessionId")
    suspend fun getAvgBpm(sessionId: Long): Float?

    @Query("SELECT MAX(bpm) FROM heart_rate_samples WHERE sessionId = :sessionId")
    suspend fun getPeakBpm(sessionId: Long): Int?

    @Query("DELETE FROM heart_rate_samples WHERE sessionId = :sessionId")
    suspend fun deleteForSession(sessionId: Long)
}

// ─────────────────────────────────────────────────────────────────────────────
// Room Database
// ─────────────────────────────────────────────────────────────────────────────
@Database(
    entities = [
        StepSession::class,
        DailySummary::class,
        HourlySteps::class,
        UserProfile::class,
        HeartRateSample::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class FitTrackDatabase : RoomDatabase() {

    abstract fun stepSessionDao(): StepSessionDao
    abstract fun dailySummaryDao(): DailySummaryDao
    abstract fun hourlyStepsDao(): HourlyStepsDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun heartRateDao(): HeartRateDao

    companion object {
        @Volatile
        private var INSTANCE: FitTrackDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS hourly_steps (
                        dateEpochDay INTEGER NOT NULL,
                        hour INTEGER NOT NULL,
                        steps INTEGER NOT NULL DEFAULT 0,
                        calories REAL NOT NULL DEFAULT 0,
                        distanceMeters REAL NOT NULL DEFAULT 0,
                        PRIMARY KEY(dateEpochDay, hour)
                    )
                """.trimIndent())
            }
        }

        fun getInstance(context: android.content.Context): FitTrackDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    FitTrackDatabase::class.java,
                    "fittrack.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // FIX #10: Use direct execSQL — no runBlocking/coroutines needed
                            db.execSQL("""
                                INSERT OR IGNORE INTO user_profile
                                (id,name,weightKg,heightCm,age,gender,
                                 stepGoalDaily,calorieGoalDaily,distanceGoalDailyKm,
                                 activeMinGoalDaily,strideLength,
                                 notificationsEnabled,goalReminderEnabled)
                                VALUES(1,'User',70.0,170.0,30,'UNSPECIFIED',
                                       10000,500,8.0,60,0.762,1,1)
                            """.trimIndent())
                        }
                    })
                    .fallbackToDestructiveMigrationOnDowngrade()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
