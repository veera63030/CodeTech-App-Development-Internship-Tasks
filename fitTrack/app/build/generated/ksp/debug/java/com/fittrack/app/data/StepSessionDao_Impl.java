package com.fittrack.app.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.fittrack.app.models.ActivityType;
import com.fittrack.app.models.Converters;
import com.fittrack.app.models.StepSession;
import java.lang.Class;
import java.lang.Exception;
import java.lang.IllegalArgumentException;
import java.lang.IllegalStateException;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class StepSessionDao_Impl implements StepSessionDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<StepSession> __insertionAdapterOfStepSession;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<StepSession> __deletionAdapterOfStepSession;

  private final EntityDeletionOrUpdateAdapter<StepSession> __updateAdapterOfStepSession;

  private final SharedSQLiteStatement __preparedStmtOfDeleteById;

  public StepSessionDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfStepSession = new EntityInsertionAdapter<StepSession>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `step_sessions` (`id`,`startTime`,`endTime`,`steps`,`distanceMeters`,`caloriesBurned`,`avgHeartRate`,`peakHeartRate`,`avgCadence`,`peakCadence`,`avgPaceSecPerKm`,`activeMinutes`,`elevationGainMeters`,`activityType`,`isCompleted`,`notes`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final StepSession entity) {
        statement.bindLong(1, entity.getId());
        final Long _tmp = __converters.dateToTimestamp(entity.getStartTime());
        if (_tmp == null) {
          statement.bindNull(2);
        } else {
          statement.bindLong(2, _tmp);
        }
        final Long _tmp_1 = __converters.dateToTimestamp(entity.getEndTime());
        if (_tmp_1 == null) {
          statement.bindNull(3);
        } else {
          statement.bindLong(3, _tmp_1);
        }
        statement.bindLong(4, entity.getSteps());
        statement.bindDouble(5, entity.getDistanceMeters());
        statement.bindDouble(6, entity.getCaloriesBurned());
        statement.bindLong(7, entity.getAvgHeartRate());
        statement.bindLong(8, entity.getPeakHeartRate());
        statement.bindLong(9, entity.getAvgCadence());
        statement.bindLong(10, entity.getPeakCadence());
        statement.bindLong(11, entity.getAvgPaceSecPerKm());
        statement.bindLong(12, entity.getActiveMinutes());
        statement.bindDouble(13, entity.getElevationGainMeters());
        statement.bindString(14, __ActivityType_enumToString(entity.getActivityType()));
        final int _tmp_2 = entity.isCompleted() ? 1 : 0;
        statement.bindLong(15, _tmp_2);
        statement.bindString(16, entity.getNotes());
      }
    };
    this.__deletionAdapterOfStepSession = new EntityDeletionOrUpdateAdapter<StepSession>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `step_sessions` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final StepSession entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfStepSession = new EntityDeletionOrUpdateAdapter<StepSession>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `step_sessions` SET `id` = ?,`startTime` = ?,`endTime` = ?,`steps` = ?,`distanceMeters` = ?,`caloriesBurned` = ?,`avgHeartRate` = ?,`peakHeartRate` = ?,`avgCadence` = ?,`peakCadence` = ?,`avgPaceSecPerKm` = ?,`activeMinutes` = ?,`elevationGainMeters` = ?,`activityType` = ?,`isCompleted` = ?,`notes` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final StepSession entity) {
        statement.bindLong(1, entity.getId());
        final Long _tmp = __converters.dateToTimestamp(entity.getStartTime());
        if (_tmp == null) {
          statement.bindNull(2);
        } else {
          statement.bindLong(2, _tmp);
        }
        final Long _tmp_1 = __converters.dateToTimestamp(entity.getEndTime());
        if (_tmp_1 == null) {
          statement.bindNull(3);
        } else {
          statement.bindLong(3, _tmp_1);
        }
        statement.bindLong(4, entity.getSteps());
        statement.bindDouble(5, entity.getDistanceMeters());
        statement.bindDouble(6, entity.getCaloriesBurned());
        statement.bindLong(7, entity.getAvgHeartRate());
        statement.bindLong(8, entity.getPeakHeartRate());
        statement.bindLong(9, entity.getAvgCadence());
        statement.bindLong(10, entity.getPeakCadence());
        statement.bindLong(11, entity.getAvgPaceSecPerKm());
        statement.bindLong(12, entity.getActiveMinutes());
        statement.bindDouble(13, entity.getElevationGainMeters());
        statement.bindString(14, __ActivityType_enumToString(entity.getActivityType()));
        final int _tmp_2 = entity.isCompleted() ? 1 : 0;
        statement.bindLong(15, _tmp_2);
        statement.bindString(16, entity.getNotes());
        statement.bindLong(17, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM step_sessions WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertSession(final StepSession session,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfStepSession.insertAndReturnId(session);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteSession(final StepSession session,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfStepSession.handle(session);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateSession(final StepSession session,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfStepSession.handle(session);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteById(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteById.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object getSessionById(final long id, final Continuation<? super StepSession> $completion) {
    final String _sql = "SELECT * FROM step_sessions WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<StepSession>() {
      @Override
      @Nullable
      public StepSession call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfStartTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startTime");
          final int _cursorIndexOfEndTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endTime");
          final int _cursorIndexOfSteps = CursorUtil.getColumnIndexOrThrow(_cursor, "steps");
          final int _cursorIndexOfDistanceMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "distanceMeters");
          final int _cursorIndexOfCaloriesBurned = CursorUtil.getColumnIndexOrThrow(_cursor, "caloriesBurned");
          final int _cursorIndexOfAvgHeartRate = CursorUtil.getColumnIndexOrThrow(_cursor, "avgHeartRate");
          final int _cursorIndexOfPeakHeartRate = CursorUtil.getColumnIndexOrThrow(_cursor, "peakHeartRate");
          final int _cursorIndexOfAvgCadence = CursorUtil.getColumnIndexOrThrow(_cursor, "avgCadence");
          final int _cursorIndexOfPeakCadence = CursorUtil.getColumnIndexOrThrow(_cursor, "peakCadence");
          final int _cursorIndexOfAvgPaceSecPerKm = CursorUtil.getColumnIndexOrThrow(_cursor, "avgPaceSecPerKm");
          final int _cursorIndexOfActiveMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "activeMinutes");
          final int _cursorIndexOfElevationGainMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "elevationGainMeters");
          final int _cursorIndexOfActivityType = CursorUtil.getColumnIndexOrThrow(_cursor, "activityType");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final StepSession _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final Date _tmpStartTime;
            final Long _tmp;
            if (_cursor.isNull(_cursorIndexOfStartTime)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getLong(_cursorIndexOfStartTime);
            }
            final Date _tmp_1 = __converters.fromTimestamp(_tmp);
            if (_tmp_1 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.Date', but it was NULL.");
            } else {
              _tmpStartTime = _tmp_1;
            }
            final Date _tmpEndTime;
            final Long _tmp_2;
            if (_cursor.isNull(_cursorIndexOfEndTime)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getLong(_cursorIndexOfEndTime);
            }
            _tmpEndTime = __converters.fromTimestamp(_tmp_2);
            final int _tmpSteps;
            _tmpSteps = _cursor.getInt(_cursorIndexOfSteps);
            final float _tmpDistanceMeters;
            _tmpDistanceMeters = _cursor.getFloat(_cursorIndexOfDistanceMeters);
            final float _tmpCaloriesBurned;
            _tmpCaloriesBurned = _cursor.getFloat(_cursorIndexOfCaloriesBurned);
            final int _tmpAvgHeartRate;
            _tmpAvgHeartRate = _cursor.getInt(_cursorIndexOfAvgHeartRate);
            final int _tmpPeakHeartRate;
            _tmpPeakHeartRate = _cursor.getInt(_cursorIndexOfPeakHeartRate);
            final int _tmpAvgCadence;
            _tmpAvgCadence = _cursor.getInt(_cursorIndexOfAvgCadence);
            final int _tmpPeakCadence;
            _tmpPeakCadence = _cursor.getInt(_cursorIndexOfPeakCadence);
            final int _tmpAvgPaceSecPerKm;
            _tmpAvgPaceSecPerKm = _cursor.getInt(_cursorIndexOfAvgPaceSecPerKm);
            final int _tmpActiveMinutes;
            _tmpActiveMinutes = _cursor.getInt(_cursorIndexOfActiveMinutes);
            final float _tmpElevationGainMeters;
            _tmpElevationGainMeters = _cursor.getFloat(_cursorIndexOfElevationGainMeters);
            final ActivityType _tmpActivityType;
            _tmpActivityType = __ActivityType_stringToEnum(_cursor.getString(_cursorIndexOfActivityType));
            final boolean _tmpIsCompleted;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfIsCompleted);
            _tmpIsCompleted = _tmp_3 != 0;
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            _result = new StepSession(_tmpId,_tmpStartTime,_tmpEndTime,_tmpSteps,_tmpDistanceMeters,_tmpCaloriesBurned,_tmpAvgHeartRate,_tmpPeakHeartRate,_tmpAvgCadence,_tmpPeakCadence,_tmpAvgPaceSecPerKm,_tmpActiveMinutes,_tmpElevationGainMeters,_tmpActivityType,_tmpIsCompleted,_tmpNotes);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<StepSession>> getAllSessions() {
    final String _sql = "SELECT * FROM step_sessions ORDER BY startTime DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"step_sessions"}, new Callable<List<StepSession>>() {
      @Override
      @NonNull
      public List<StepSession> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfStartTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startTime");
          final int _cursorIndexOfEndTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endTime");
          final int _cursorIndexOfSteps = CursorUtil.getColumnIndexOrThrow(_cursor, "steps");
          final int _cursorIndexOfDistanceMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "distanceMeters");
          final int _cursorIndexOfCaloriesBurned = CursorUtil.getColumnIndexOrThrow(_cursor, "caloriesBurned");
          final int _cursorIndexOfAvgHeartRate = CursorUtil.getColumnIndexOrThrow(_cursor, "avgHeartRate");
          final int _cursorIndexOfPeakHeartRate = CursorUtil.getColumnIndexOrThrow(_cursor, "peakHeartRate");
          final int _cursorIndexOfAvgCadence = CursorUtil.getColumnIndexOrThrow(_cursor, "avgCadence");
          final int _cursorIndexOfPeakCadence = CursorUtil.getColumnIndexOrThrow(_cursor, "peakCadence");
          final int _cursorIndexOfAvgPaceSecPerKm = CursorUtil.getColumnIndexOrThrow(_cursor, "avgPaceSecPerKm");
          final int _cursorIndexOfActiveMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "activeMinutes");
          final int _cursorIndexOfElevationGainMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "elevationGainMeters");
          final int _cursorIndexOfActivityType = CursorUtil.getColumnIndexOrThrow(_cursor, "activityType");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final List<StepSession> _result = new ArrayList<StepSession>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final StepSession _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final Date _tmpStartTime;
            final Long _tmp;
            if (_cursor.isNull(_cursorIndexOfStartTime)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getLong(_cursorIndexOfStartTime);
            }
            final Date _tmp_1 = __converters.fromTimestamp(_tmp);
            if (_tmp_1 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.Date', but it was NULL.");
            } else {
              _tmpStartTime = _tmp_1;
            }
            final Date _tmpEndTime;
            final Long _tmp_2;
            if (_cursor.isNull(_cursorIndexOfEndTime)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getLong(_cursorIndexOfEndTime);
            }
            _tmpEndTime = __converters.fromTimestamp(_tmp_2);
            final int _tmpSteps;
            _tmpSteps = _cursor.getInt(_cursorIndexOfSteps);
            final float _tmpDistanceMeters;
            _tmpDistanceMeters = _cursor.getFloat(_cursorIndexOfDistanceMeters);
            final float _tmpCaloriesBurned;
            _tmpCaloriesBurned = _cursor.getFloat(_cursorIndexOfCaloriesBurned);
            final int _tmpAvgHeartRate;
            _tmpAvgHeartRate = _cursor.getInt(_cursorIndexOfAvgHeartRate);
            final int _tmpPeakHeartRate;
            _tmpPeakHeartRate = _cursor.getInt(_cursorIndexOfPeakHeartRate);
            final int _tmpAvgCadence;
            _tmpAvgCadence = _cursor.getInt(_cursorIndexOfAvgCadence);
            final int _tmpPeakCadence;
            _tmpPeakCadence = _cursor.getInt(_cursorIndexOfPeakCadence);
            final int _tmpAvgPaceSecPerKm;
            _tmpAvgPaceSecPerKm = _cursor.getInt(_cursorIndexOfAvgPaceSecPerKm);
            final int _tmpActiveMinutes;
            _tmpActiveMinutes = _cursor.getInt(_cursorIndexOfActiveMinutes);
            final float _tmpElevationGainMeters;
            _tmpElevationGainMeters = _cursor.getFloat(_cursorIndexOfElevationGainMeters);
            final ActivityType _tmpActivityType;
            _tmpActivityType = __ActivityType_stringToEnum(_cursor.getString(_cursorIndexOfActivityType));
            final boolean _tmpIsCompleted;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfIsCompleted);
            _tmpIsCompleted = _tmp_3 != 0;
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            _item = new StepSession(_tmpId,_tmpStartTime,_tmpEndTime,_tmpSteps,_tmpDistanceMeters,_tmpCaloriesBurned,_tmpAvgHeartRate,_tmpPeakHeartRate,_tmpAvgCadence,_tmpPeakCadence,_tmpAvgPaceSecPerKm,_tmpActiveMinutes,_tmpElevationGainMeters,_tmpActivityType,_tmpIsCompleted,_tmpNotes);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<StepSession>> getSessionsInRange(final long fromMs, final long toMs) {
    final String _sql = "\n"
            + "        SELECT * FROM step_sessions \n"
            + "        WHERE startTime >= ? AND startTime <= ?\n"
            + "        ORDER BY startTime DESC\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, fromMs);
    _argIndex = 2;
    _statement.bindLong(_argIndex, toMs);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"step_sessions"}, new Callable<List<StepSession>>() {
      @Override
      @NonNull
      public List<StepSession> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfStartTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startTime");
          final int _cursorIndexOfEndTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endTime");
          final int _cursorIndexOfSteps = CursorUtil.getColumnIndexOrThrow(_cursor, "steps");
          final int _cursorIndexOfDistanceMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "distanceMeters");
          final int _cursorIndexOfCaloriesBurned = CursorUtil.getColumnIndexOrThrow(_cursor, "caloriesBurned");
          final int _cursorIndexOfAvgHeartRate = CursorUtil.getColumnIndexOrThrow(_cursor, "avgHeartRate");
          final int _cursorIndexOfPeakHeartRate = CursorUtil.getColumnIndexOrThrow(_cursor, "peakHeartRate");
          final int _cursorIndexOfAvgCadence = CursorUtil.getColumnIndexOrThrow(_cursor, "avgCadence");
          final int _cursorIndexOfPeakCadence = CursorUtil.getColumnIndexOrThrow(_cursor, "peakCadence");
          final int _cursorIndexOfAvgPaceSecPerKm = CursorUtil.getColumnIndexOrThrow(_cursor, "avgPaceSecPerKm");
          final int _cursorIndexOfActiveMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "activeMinutes");
          final int _cursorIndexOfElevationGainMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "elevationGainMeters");
          final int _cursorIndexOfActivityType = CursorUtil.getColumnIndexOrThrow(_cursor, "activityType");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final List<StepSession> _result = new ArrayList<StepSession>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final StepSession _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final Date _tmpStartTime;
            final Long _tmp;
            if (_cursor.isNull(_cursorIndexOfStartTime)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getLong(_cursorIndexOfStartTime);
            }
            final Date _tmp_1 = __converters.fromTimestamp(_tmp);
            if (_tmp_1 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.Date', but it was NULL.");
            } else {
              _tmpStartTime = _tmp_1;
            }
            final Date _tmpEndTime;
            final Long _tmp_2;
            if (_cursor.isNull(_cursorIndexOfEndTime)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getLong(_cursorIndexOfEndTime);
            }
            _tmpEndTime = __converters.fromTimestamp(_tmp_2);
            final int _tmpSteps;
            _tmpSteps = _cursor.getInt(_cursorIndexOfSteps);
            final float _tmpDistanceMeters;
            _tmpDistanceMeters = _cursor.getFloat(_cursorIndexOfDistanceMeters);
            final float _tmpCaloriesBurned;
            _tmpCaloriesBurned = _cursor.getFloat(_cursorIndexOfCaloriesBurned);
            final int _tmpAvgHeartRate;
            _tmpAvgHeartRate = _cursor.getInt(_cursorIndexOfAvgHeartRate);
            final int _tmpPeakHeartRate;
            _tmpPeakHeartRate = _cursor.getInt(_cursorIndexOfPeakHeartRate);
            final int _tmpAvgCadence;
            _tmpAvgCadence = _cursor.getInt(_cursorIndexOfAvgCadence);
            final int _tmpPeakCadence;
            _tmpPeakCadence = _cursor.getInt(_cursorIndexOfPeakCadence);
            final int _tmpAvgPaceSecPerKm;
            _tmpAvgPaceSecPerKm = _cursor.getInt(_cursorIndexOfAvgPaceSecPerKm);
            final int _tmpActiveMinutes;
            _tmpActiveMinutes = _cursor.getInt(_cursorIndexOfActiveMinutes);
            final float _tmpElevationGainMeters;
            _tmpElevationGainMeters = _cursor.getFloat(_cursorIndexOfElevationGainMeters);
            final ActivityType _tmpActivityType;
            _tmpActivityType = __ActivityType_stringToEnum(_cursor.getString(_cursorIndexOfActivityType));
            final boolean _tmpIsCompleted;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfIsCompleted);
            _tmpIsCompleted = _tmp_3 != 0;
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            _item = new StepSession(_tmpId,_tmpStartTime,_tmpEndTime,_tmpSteps,_tmpDistanceMeters,_tmpCaloriesBurned,_tmpAvgHeartRate,_tmpPeakHeartRate,_tmpAvgCadence,_tmpPeakCadence,_tmpAvgPaceSecPerKm,_tmpActiveMinutes,_tmpElevationGainMeters,_tmpActivityType,_tmpIsCompleted,_tmpNotes);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getActiveSession(final Continuation<? super StepSession> $completion) {
    final String _sql = "SELECT * FROM step_sessions WHERE isCompleted = 0 ORDER BY startTime DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<StepSession>() {
      @Override
      @Nullable
      public StepSession call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfStartTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startTime");
          final int _cursorIndexOfEndTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endTime");
          final int _cursorIndexOfSteps = CursorUtil.getColumnIndexOrThrow(_cursor, "steps");
          final int _cursorIndexOfDistanceMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "distanceMeters");
          final int _cursorIndexOfCaloriesBurned = CursorUtil.getColumnIndexOrThrow(_cursor, "caloriesBurned");
          final int _cursorIndexOfAvgHeartRate = CursorUtil.getColumnIndexOrThrow(_cursor, "avgHeartRate");
          final int _cursorIndexOfPeakHeartRate = CursorUtil.getColumnIndexOrThrow(_cursor, "peakHeartRate");
          final int _cursorIndexOfAvgCadence = CursorUtil.getColumnIndexOrThrow(_cursor, "avgCadence");
          final int _cursorIndexOfPeakCadence = CursorUtil.getColumnIndexOrThrow(_cursor, "peakCadence");
          final int _cursorIndexOfAvgPaceSecPerKm = CursorUtil.getColumnIndexOrThrow(_cursor, "avgPaceSecPerKm");
          final int _cursorIndexOfActiveMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "activeMinutes");
          final int _cursorIndexOfElevationGainMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "elevationGainMeters");
          final int _cursorIndexOfActivityType = CursorUtil.getColumnIndexOrThrow(_cursor, "activityType");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final StepSession _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final Date _tmpStartTime;
            final Long _tmp;
            if (_cursor.isNull(_cursorIndexOfStartTime)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getLong(_cursorIndexOfStartTime);
            }
            final Date _tmp_1 = __converters.fromTimestamp(_tmp);
            if (_tmp_1 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.util.Date', but it was NULL.");
            } else {
              _tmpStartTime = _tmp_1;
            }
            final Date _tmpEndTime;
            final Long _tmp_2;
            if (_cursor.isNull(_cursorIndexOfEndTime)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getLong(_cursorIndexOfEndTime);
            }
            _tmpEndTime = __converters.fromTimestamp(_tmp_2);
            final int _tmpSteps;
            _tmpSteps = _cursor.getInt(_cursorIndexOfSteps);
            final float _tmpDistanceMeters;
            _tmpDistanceMeters = _cursor.getFloat(_cursorIndexOfDistanceMeters);
            final float _tmpCaloriesBurned;
            _tmpCaloriesBurned = _cursor.getFloat(_cursorIndexOfCaloriesBurned);
            final int _tmpAvgHeartRate;
            _tmpAvgHeartRate = _cursor.getInt(_cursorIndexOfAvgHeartRate);
            final int _tmpPeakHeartRate;
            _tmpPeakHeartRate = _cursor.getInt(_cursorIndexOfPeakHeartRate);
            final int _tmpAvgCadence;
            _tmpAvgCadence = _cursor.getInt(_cursorIndexOfAvgCadence);
            final int _tmpPeakCadence;
            _tmpPeakCadence = _cursor.getInt(_cursorIndexOfPeakCadence);
            final int _tmpAvgPaceSecPerKm;
            _tmpAvgPaceSecPerKm = _cursor.getInt(_cursorIndexOfAvgPaceSecPerKm);
            final int _tmpActiveMinutes;
            _tmpActiveMinutes = _cursor.getInt(_cursorIndexOfActiveMinutes);
            final float _tmpElevationGainMeters;
            _tmpElevationGainMeters = _cursor.getFloat(_cursorIndexOfElevationGainMeters);
            final ActivityType _tmpActivityType;
            _tmpActivityType = __ActivityType_stringToEnum(_cursor.getString(_cursorIndexOfActivityType));
            final boolean _tmpIsCompleted;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfIsCompleted);
            _tmpIsCompleted = _tmp_3 != 0;
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            _result = new StepSession(_tmpId,_tmpStartTime,_tmpEndTime,_tmpSteps,_tmpDistanceMeters,_tmpCaloriesBurned,_tmpAvgHeartRate,_tmpPeakHeartRate,_tmpAvgCadence,_tmpPeakCadence,_tmpAvgPaceSecPerKm,_tmpActiveMinutes,_tmpElevationGainMeters,_tmpActivityType,_tmpIsCompleted,_tmpNotes);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<Integer> getTodaySteps(final long dayStartMs, final long dayEndMs) {
    final String _sql = "\n"
            + "        SELECT SUM(steps) FROM step_sessions\n"
            + "        WHERE startTime >= ? AND startTime <= ?\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, dayStartMs);
    _argIndex = 2;
    _statement.bindLong(_argIndex, dayEndMs);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"step_sessions"}, new Callable<Integer>() {
      @Override
      @Nullable
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<SessionAggregate> getAggregateFrom(final long fromMs) {
    final String _sql = "\n"
            + "        SELECT SUM(steps) as steps,\n"
            + "               SUM(distanceMeters) as distance,\n"
            + "               SUM(caloriesBurned) as calories\n"
            + "        FROM step_sessions\n"
            + "        WHERE startTime >= ?\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, fromMs);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"step_sessions"}, new Callable<SessionAggregate>() {
      @Override
      @Nullable
      public SessionAggregate call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfSteps = 0;
          final int _cursorIndexOfDistance = 1;
          final int _cursorIndexOfCalories = 2;
          final SessionAggregate _result;
          if (_cursor.moveToFirst()) {
            final int _tmpSteps;
            _tmpSteps = _cursor.getInt(_cursorIndexOfSteps);
            final float _tmpDistance;
            _tmpDistance = _cursor.getFloat(_cursorIndexOfDistance);
            final float _tmpCalories;
            _tmpCalories = _cursor.getFloat(_cursorIndexOfCalories);
            _result = new SessionAggregate(_tmpSteps,_tmpDistance,_tmpCalories);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getSessionCount(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM step_sessions";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }

  private String __ActivityType_enumToString(@NonNull final ActivityType _value) {
    switch (_value) {
      case WALKING: return "WALKING";
      case RUNNING: return "RUNNING";
      case HIKING: return "HIKING";
      case CYCLING: return "CYCLING";
      default: throw new IllegalArgumentException("Can't convert enum to string, unknown enum value: " + _value);
    }
  }

  private ActivityType __ActivityType_stringToEnum(@NonNull final String _value) {
    switch (_value) {
      case "WALKING": return ActivityType.WALKING;
      case "RUNNING": return ActivityType.RUNNING;
      case "HIKING": return ActivityType.HIKING;
      case "CYCLING": return ActivityType.CYCLING;
      default: throw new IllegalArgumentException("Can't convert value to enum, unknown value: " + _value);
    }
  }
}
