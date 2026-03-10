package com.fittrack.app.data;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class FitTrackDatabase_Impl extends FitTrackDatabase {
  private volatile StepSessionDao _stepSessionDao;

  private volatile DailySummaryDao _dailySummaryDao;

  private volatile HourlyStepsDao _hourlyStepsDao;

  private volatile UserProfileDao _userProfileDao;

  private volatile HeartRateDao _heartRateDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(2) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `step_sessions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `startTime` INTEGER NOT NULL, `endTime` INTEGER, `steps` INTEGER NOT NULL, `distanceMeters` REAL NOT NULL, `caloriesBurned` REAL NOT NULL, `avgHeartRate` INTEGER NOT NULL, `peakHeartRate` INTEGER NOT NULL, `avgCadence` INTEGER NOT NULL, `peakCadence` INTEGER NOT NULL, `avgPaceSecPerKm` INTEGER NOT NULL, `activeMinutes` INTEGER NOT NULL, `elevationGainMeters` REAL NOT NULL, `activityType` TEXT NOT NULL, `isCompleted` INTEGER NOT NULL, `notes` TEXT NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `daily_summaries` (`year` INTEGER NOT NULL, `month` INTEGER NOT NULL, `day` INTEGER NOT NULL, `totalSteps` INTEGER NOT NULL, `totalDistanceMeters` REAL NOT NULL, `totalCaloriesBurned` REAL NOT NULL, `totalActiveMinutes` INTEGER NOT NULL, `peakHeartRate` INTEGER NOT NULL, `avgHeartRate` INTEGER NOT NULL, `sessionCount` INTEGER NOT NULL, `stepGoal` INTEGER NOT NULL, `goalAchieved` INTEGER NOT NULL, `lastUpdated` INTEGER NOT NULL, PRIMARY KEY(`year`, `month`, `day`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `hourly_steps` (`dateEpochDay` INTEGER NOT NULL, `hour` INTEGER NOT NULL, `steps` INTEGER NOT NULL, `calories` REAL NOT NULL, `distanceMeters` REAL NOT NULL, PRIMARY KEY(`dateEpochDay`, `hour`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `user_profile` (`id` INTEGER NOT NULL, `name` TEXT NOT NULL, `weightKg` REAL NOT NULL, `heightCm` REAL NOT NULL, `age` INTEGER NOT NULL, `gender` TEXT NOT NULL, `stepGoalDaily` INTEGER NOT NULL, `calorieGoalDaily` INTEGER NOT NULL, `distanceGoalDailyKm` REAL NOT NULL, `activeMinGoalDaily` INTEGER NOT NULL, `strideLength` REAL NOT NULL, `notificationsEnabled` INTEGER NOT NULL, `goalReminderEnabled` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `heart_rate_samples` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sessionId` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL, `bpm` INTEGER NOT NULL, `zone` TEXT NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'd7011fd3582d1ab1aa89eb71fcff7f0c')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `step_sessions`");
        db.execSQL("DROP TABLE IF EXISTS `daily_summaries`");
        db.execSQL("DROP TABLE IF EXISTS `hourly_steps`");
        db.execSQL("DROP TABLE IF EXISTS `user_profile`");
        db.execSQL("DROP TABLE IF EXISTS `heart_rate_samples`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsStepSessions = new HashMap<String, TableInfo.Column>(16);
        _columnsStepSessions.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStepSessions.put("startTime", new TableInfo.Column("startTime", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStepSessions.put("endTime", new TableInfo.Column("endTime", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStepSessions.put("steps", new TableInfo.Column("steps", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStepSessions.put("distanceMeters", new TableInfo.Column("distanceMeters", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStepSessions.put("caloriesBurned", new TableInfo.Column("caloriesBurned", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStepSessions.put("avgHeartRate", new TableInfo.Column("avgHeartRate", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStepSessions.put("peakHeartRate", new TableInfo.Column("peakHeartRate", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStepSessions.put("avgCadence", new TableInfo.Column("avgCadence", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStepSessions.put("peakCadence", new TableInfo.Column("peakCadence", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStepSessions.put("avgPaceSecPerKm", new TableInfo.Column("avgPaceSecPerKm", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStepSessions.put("activeMinutes", new TableInfo.Column("activeMinutes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStepSessions.put("elevationGainMeters", new TableInfo.Column("elevationGainMeters", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStepSessions.put("activityType", new TableInfo.Column("activityType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStepSessions.put("isCompleted", new TableInfo.Column("isCompleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStepSessions.put("notes", new TableInfo.Column("notes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysStepSessions = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesStepSessions = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoStepSessions = new TableInfo("step_sessions", _columnsStepSessions, _foreignKeysStepSessions, _indicesStepSessions);
        final TableInfo _existingStepSessions = TableInfo.read(db, "step_sessions");
        if (!_infoStepSessions.equals(_existingStepSessions)) {
          return new RoomOpenHelper.ValidationResult(false, "step_sessions(com.fittrack.app.models.StepSession).\n"
                  + " Expected:\n" + _infoStepSessions + "\n"
                  + " Found:\n" + _existingStepSessions);
        }
        final HashMap<String, TableInfo.Column> _columnsDailySummaries = new HashMap<String, TableInfo.Column>(13);
        _columnsDailySummaries.put("year", new TableInfo.Column("year", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailySummaries.put("month", new TableInfo.Column("month", "INTEGER", true, 2, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailySummaries.put("day", new TableInfo.Column("day", "INTEGER", true, 3, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailySummaries.put("totalSteps", new TableInfo.Column("totalSteps", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailySummaries.put("totalDistanceMeters", new TableInfo.Column("totalDistanceMeters", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailySummaries.put("totalCaloriesBurned", new TableInfo.Column("totalCaloriesBurned", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailySummaries.put("totalActiveMinutes", new TableInfo.Column("totalActiveMinutes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailySummaries.put("peakHeartRate", new TableInfo.Column("peakHeartRate", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailySummaries.put("avgHeartRate", new TableInfo.Column("avgHeartRate", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailySummaries.put("sessionCount", new TableInfo.Column("sessionCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailySummaries.put("stepGoal", new TableInfo.Column("stepGoal", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailySummaries.put("goalAchieved", new TableInfo.Column("goalAchieved", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailySummaries.put("lastUpdated", new TableInfo.Column("lastUpdated", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysDailySummaries = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesDailySummaries = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoDailySummaries = new TableInfo("daily_summaries", _columnsDailySummaries, _foreignKeysDailySummaries, _indicesDailySummaries);
        final TableInfo _existingDailySummaries = TableInfo.read(db, "daily_summaries");
        if (!_infoDailySummaries.equals(_existingDailySummaries)) {
          return new RoomOpenHelper.ValidationResult(false, "daily_summaries(com.fittrack.app.models.DailySummary).\n"
                  + " Expected:\n" + _infoDailySummaries + "\n"
                  + " Found:\n" + _existingDailySummaries);
        }
        final HashMap<String, TableInfo.Column> _columnsHourlySteps = new HashMap<String, TableInfo.Column>(5);
        _columnsHourlySteps.put("dateEpochDay", new TableInfo.Column("dateEpochDay", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHourlySteps.put("hour", new TableInfo.Column("hour", "INTEGER", true, 2, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHourlySteps.put("steps", new TableInfo.Column("steps", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHourlySteps.put("calories", new TableInfo.Column("calories", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHourlySteps.put("distanceMeters", new TableInfo.Column("distanceMeters", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysHourlySteps = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesHourlySteps = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoHourlySteps = new TableInfo("hourly_steps", _columnsHourlySteps, _foreignKeysHourlySteps, _indicesHourlySteps);
        final TableInfo _existingHourlySteps = TableInfo.read(db, "hourly_steps");
        if (!_infoHourlySteps.equals(_existingHourlySteps)) {
          return new RoomOpenHelper.ValidationResult(false, "hourly_steps(com.fittrack.app.models.HourlySteps).\n"
                  + " Expected:\n" + _infoHourlySteps + "\n"
                  + " Found:\n" + _existingHourlySteps);
        }
        final HashMap<String, TableInfo.Column> _columnsUserProfile = new HashMap<String, TableInfo.Column>(13);
        _columnsUserProfile.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("weightKg", new TableInfo.Column("weightKg", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("heightCm", new TableInfo.Column("heightCm", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("age", new TableInfo.Column("age", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("gender", new TableInfo.Column("gender", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("stepGoalDaily", new TableInfo.Column("stepGoalDaily", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("calorieGoalDaily", new TableInfo.Column("calorieGoalDaily", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("distanceGoalDailyKm", new TableInfo.Column("distanceGoalDailyKm", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("activeMinGoalDaily", new TableInfo.Column("activeMinGoalDaily", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("strideLength", new TableInfo.Column("strideLength", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("notificationsEnabled", new TableInfo.Column("notificationsEnabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("goalReminderEnabled", new TableInfo.Column("goalReminderEnabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysUserProfile = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesUserProfile = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoUserProfile = new TableInfo("user_profile", _columnsUserProfile, _foreignKeysUserProfile, _indicesUserProfile);
        final TableInfo _existingUserProfile = TableInfo.read(db, "user_profile");
        if (!_infoUserProfile.equals(_existingUserProfile)) {
          return new RoomOpenHelper.ValidationResult(false, "user_profile(com.fittrack.app.models.UserProfile).\n"
                  + " Expected:\n" + _infoUserProfile + "\n"
                  + " Found:\n" + _existingUserProfile);
        }
        final HashMap<String, TableInfo.Column> _columnsHeartRateSamples = new HashMap<String, TableInfo.Column>(5);
        _columnsHeartRateSamples.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHeartRateSamples.put("sessionId", new TableInfo.Column("sessionId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHeartRateSamples.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHeartRateSamples.put("bpm", new TableInfo.Column("bpm", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsHeartRateSamples.put("zone", new TableInfo.Column("zone", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysHeartRateSamples = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesHeartRateSamples = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoHeartRateSamples = new TableInfo("heart_rate_samples", _columnsHeartRateSamples, _foreignKeysHeartRateSamples, _indicesHeartRateSamples);
        final TableInfo _existingHeartRateSamples = TableInfo.read(db, "heart_rate_samples");
        if (!_infoHeartRateSamples.equals(_existingHeartRateSamples)) {
          return new RoomOpenHelper.ValidationResult(false, "heart_rate_samples(com.fittrack.app.models.HeartRateSample).\n"
                  + " Expected:\n" + _infoHeartRateSamples + "\n"
                  + " Found:\n" + _existingHeartRateSamples);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "d7011fd3582d1ab1aa89eb71fcff7f0c", "e1411c9d2eb49c55cd8f3f56b54ad5ff");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "step_sessions","daily_summaries","hourly_steps","user_profile","heart_rate_samples");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `step_sessions`");
      _db.execSQL("DELETE FROM `daily_summaries`");
      _db.execSQL("DELETE FROM `hourly_steps`");
      _db.execSQL("DELETE FROM `user_profile`");
      _db.execSQL("DELETE FROM `heart_rate_samples`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(StepSessionDao.class, StepSessionDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(DailySummaryDao.class, DailySummaryDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(HourlyStepsDao.class, HourlyStepsDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(UserProfileDao.class, UserProfileDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(HeartRateDao.class, HeartRateDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public StepSessionDao stepSessionDao() {
    if (_stepSessionDao != null) {
      return _stepSessionDao;
    } else {
      synchronized(this) {
        if(_stepSessionDao == null) {
          _stepSessionDao = new StepSessionDao_Impl(this);
        }
        return _stepSessionDao;
      }
    }
  }

  @Override
  public DailySummaryDao dailySummaryDao() {
    if (_dailySummaryDao != null) {
      return _dailySummaryDao;
    } else {
      synchronized(this) {
        if(_dailySummaryDao == null) {
          _dailySummaryDao = new DailySummaryDao_Impl(this);
        }
        return _dailySummaryDao;
      }
    }
  }

  @Override
  public HourlyStepsDao hourlyStepsDao() {
    if (_hourlyStepsDao != null) {
      return _hourlyStepsDao;
    } else {
      synchronized(this) {
        if(_hourlyStepsDao == null) {
          _hourlyStepsDao = new HourlyStepsDao_Impl(this);
        }
        return _hourlyStepsDao;
      }
    }
  }

  @Override
  public UserProfileDao userProfileDao() {
    if (_userProfileDao != null) {
      return _userProfileDao;
    } else {
      synchronized(this) {
        if(_userProfileDao == null) {
          _userProfileDao = new UserProfileDao_Impl(this);
        }
        return _userProfileDao;
      }
    }
  }

  @Override
  public HeartRateDao heartRateDao() {
    if (_heartRateDao != null) {
      return _heartRateDao;
    } else {
      synchronized(this) {
        if(_heartRateDao == null) {
          _heartRateDao = new HeartRateDao_Impl(this);
        }
        return _heartRateDao;
      }
    }
  }
}
