package com.fittrack.app.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.fittrack.app.models.DailySummary;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Float;
import java.lang.Integer;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class DailySummaryDao_Impl implements DailySummaryDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<DailySummary> __insertionAdapterOfDailySummary;

  private final SharedSQLiteStatement __preparedStmtOfDeleteForDate;

  public DailySummaryDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfDailySummary = new EntityInsertionAdapter<DailySummary>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `daily_summaries` (`year`,`month`,`day`,`totalSteps`,`totalDistanceMeters`,`totalCaloriesBurned`,`totalActiveMinutes`,`peakHeartRate`,`avgHeartRate`,`sessionCount`,`stepGoal`,`goalAchieved`,`lastUpdated`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DailySummary entity) {
        statement.bindLong(1, entity.getYear());
        statement.bindLong(2, entity.getMonth());
        statement.bindLong(3, entity.getDay());
        statement.bindLong(4, entity.getTotalSteps());
        statement.bindDouble(5, entity.getTotalDistanceMeters());
        statement.bindDouble(6, entity.getTotalCaloriesBurned());
        statement.bindLong(7, entity.getTotalActiveMinutes());
        statement.bindLong(8, entity.getPeakHeartRate());
        statement.bindLong(9, entity.getAvgHeartRate());
        statement.bindLong(10, entity.getSessionCount());
        statement.bindLong(11, entity.getStepGoal());
        final int _tmp = entity.getGoalAchieved() ? 1 : 0;
        statement.bindLong(12, _tmp);
        statement.bindLong(13, entity.getLastUpdated());
      }
    };
    this.__preparedStmtOfDeleteForDate = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM daily_summaries WHERE year=? AND month=? AND day=?";
        return _query;
      }
    };
  }

  @Override
  public Object insertOrReplace(final DailySummary summary,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfDailySummary.insert(summary);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteForDate(final int y, final int m, final int d,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteForDate.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, y);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, m);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, d);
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
          __preparedStmtOfDeleteForDate.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object getForDate(final int y, final int m, final int d,
      final Continuation<? super DailySummary> $completion) {
    final String _sql = "SELECT * FROM daily_summaries WHERE year=? AND month=? AND day=?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 3);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, y);
    _argIndex = 2;
    _statement.bindLong(_argIndex, m);
    _argIndex = 3;
    _statement.bindLong(_argIndex, d);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<DailySummary>() {
      @Override
      @Nullable
      public DailySummary call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfYear = CursorUtil.getColumnIndexOrThrow(_cursor, "year");
          final int _cursorIndexOfMonth = CursorUtil.getColumnIndexOrThrow(_cursor, "month");
          final int _cursorIndexOfDay = CursorUtil.getColumnIndexOrThrow(_cursor, "day");
          final int _cursorIndexOfTotalSteps = CursorUtil.getColumnIndexOrThrow(_cursor, "totalSteps");
          final int _cursorIndexOfTotalDistanceMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "totalDistanceMeters");
          final int _cursorIndexOfTotalCaloriesBurned = CursorUtil.getColumnIndexOrThrow(_cursor, "totalCaloriesBurned");
          final int _cursorIndexOfTotalActiveMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "totalActiveMinutes");
          final int _cursorIndexOfPeakHeartRate = CursorUtil.getColumnIndexOrThrow(_cursor, "peakHeartRate");
          final int _cursorIndexOfAvgHeartRate = CursorUtil.getColumnIndexOrThrow(_cursor, "avgHeartRate");
          final int _cursorIndexOfSessionCount = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionCount");
          final int _cursorIndexOfStepGoal = CursorUtil.getColumnIndexOrThrow(_cursor, "stepGoal");
          final int _cursorIndexOfGoalAchieved = CursorUtil.getColumnIndexOrThrow(_cursor, "goalAchieved");
          final int _cursorIndexOfLastUpdated = CursorUtil.getColumnIndexOrThrow(_cursor, "lastUpdated");
          final DailySummary _result;
          if (_cursor.moveToFirst()) {
            final int _tmpYear;
            _tmpYear = _cursor.getInt(_cursorIndexOfYear);
            final int _tmpMonth;
            _tmpMonth = _cursor.getInt(_cursorIndexOfMonth);
            final int _tmpDay;
            _tmpDay = _cursor.getInt(_cursorIndexOfDay);
            final int _tmpTotalSteps;
            _tmpTotalSteps = _cursor.getInt(_cursorIndexOfTotalSteps);
            final float _tmpTotalDistanceMeters;
            _tmpTotalDistanceMeters = _cursor.getFloat(_cursorIndexOfTotalDistanceMeters);
            final float _tmpTotalCaloriesBurned;
            _tmpTotalCaloriesBurned = _cursor.getFloat(_cursorIndexOfTotalCaloriesBurned);
            final int _tmpTotalActiveMinutes;
            _tmpTotalActiveMinutes = _cursor.getInt(_cursorIndexOfTotalActiveMinutes);
            final int _tmpPeakHeartRate;
            _tmpPeakHeartRate = _cursor.getInt(_cursorIndexOfPeakHeartRate);
            final int _tmpAvgHeartRate;
            _tmpAvgHeartRate = _cursor.getInt(_cursorIndexOfAvgHeartRate);
            final int _tmpSessionCount;
            _tmpSessionCount = _cursor.getInt(_cursorIndexOfSessionCount);
            final int _tmpStepGoal;
            _tmpStepGoal = _cursor.getInt(_cursorIndexOfStepGoal);
            final boolean _tmpGoalAchieved;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfGoalAchieved);
            _tmpGoalAchieved = _tmp != 0;
            final long _tmpLastUpdated;
            _tmpLastUpdated = _cursor.getLong(_cursorIndexOfLastUpdated);
            _result = new DailySummary(_tmpYear,_tmpMonth,_tmpDay,_tmpTotalSteps,_tmpTotalDistanceMeters,_tmpTotalCaloriesBurned,_tmpTotalActiveMinutes,_tmpPeakHeartRate,_tmpAvgHeartRate,_tmpSessionCount,_tmpStepGoal,_tmpGoalAchieved,_tmpLastUpdated);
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
  public Flow<List<DailySummary>> getRecent(final int limit) {
    final String _sql = "\n"
            + "        SELECT * FROM daily_summaries\n"
            + "        ORDER BY year DESC, month DESC, day DESC\n"
            + "        LIMIT ?\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"daily_summaries"}, new Callable<List<DailySummary>>() {
      @Override
      @NonNull
      public List<DailySummary> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfYear = CursorUtil.getColumnIndexOrThrow(_cursor, "year");
          final int _cursorIndexOfMonth = CursorUtil.getColumnIndexOrThrow(_cursor, "month");
          final int _cursorIndexOfDay = CursorUtil.getColumnIndexOrThrow(_cursor, "day");
          final int _cursorIndexOfTotalSteps = CursorUtil.getColumnIndexOrThrow(_cursor, "totalSteps");
          final int _cursorIndexOfTotalDistanceMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "totalDistanceMeters");
          final int _cursorIndexOfTotalCaloriesBurned = CursorUtil.getColumnIndexOrThrow(_cursor, "totalCaloriesBurned");
          final int _cursorIndexOfTotalActiveMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "totalActiveMinutes");
          final int _cursorIndexOfPeakHeartRate = CursorUtil.getColumnIndexOrThrow(_cursor, "peakHeartRate");
          final int _cursorIndexOfAvgHeartRate = CursorUtil.getColumnIndexOrThrow(_cursor, "avgHeartRate");
          final int _cursorIndexOfSessionCount = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionCount");
          final int _cursorIndexOfStepGoal = CursorUtil.getColumnIndexOrThrow(_cursor, "stepGoal");
          final int _cursorIndexOfGoalAchieved = CursorUtil.getColumnIndexOrThrow(_cursor, "goalAchieved");
          final int _cursorIndexOfLastUpdated = CursorUtil.getColumnIndexOrThrow(_cursor, "lastUpdated");
          final List<DailySummary> _result = new ArrayList<DailySummary>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DailySummary _item;
            final int _tmpYear;
            _tmpYear = _cursor.getInt(_cursorIndexOfYear);
            final int _tmpMonth;
            _tmpMonth = _cursor.getInt(_cursorIndexOfMonth);
            final int _tmpDay;
            _tmpDay = _cursor.getInt(_cursorIndexOfDay);
            final int _tmpTotalSteps;
            _tmpTotalSteps = _cursor.getInt(_cursorIndexOfTotalSteps);
            final float _tmpTotalDistanceMeters;
            _tmpTotalDistanceMeters = _cursor.getFloat(_cursorIndexOfTotalDistanceMeters);
            final float _tmpTotalCaloriesBurned;
            _tmpTotalCaloriesBurned = _cursor.getFloat(_cursorIndexOfTotalCaloriesBurned);
            final int _tmpTotalActiveMinutes;
            _tmpTotalActiveMinutes = _cursor.getInt(_cursorIndexOfTotalActiveMinutes);
            final int _tmpPeakHeartRate;
            _tmpPeakHeartRate = _cursor.getInt(_cursorIndexOfPeakHeartRate);
            final int _tmpAvgHeartRate;
            _tmpAvgHeartRate = _cursor.getInt(_cursorIndexOfAvgHeartRate);
            final int _tmpSessionCount;
            _tmpSessionCount = _cursor.getInt(_cursorIndexOfSessionCount);
            final int _tmpStepGoal;
            _tmpStepGoal = _cursor.getInt(_cursorIndexOfStepGoal);
            final boolean _tmpGoalAchieved;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfGoalAchieved);
            _tmpGoalAchieved = _tmp != 0;
            final long _tmpLastUpdated;
            _tmpLastUpdated = _cursor.getLong(_cursorIndexOfLastUpdated);
            _item = new DailySummary(_tmpYear,_tmpMonth,_tmpDay,_tmpTotalSteps,_tmpTotalDistanceMeters,_tmpTotalCaloriesBurned,_tmpTotalActiveMinutes,_tmpPeakHeartRate,_tmpAvgHeartRate,_tmpSessionCount,_tmpStepGoal,_tmpGoalAchieved,_tmpLastUpdated);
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
  public Flow<List<DailySummary>> getForMonth(final int year, final int month) {
    final String _sql = "\n"
            + "        SELECT * FROM daily_summaries\n"
            + "        WHERE year=? AND month=?\n"
            + "        ORDER BY day ASC\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, year);
    _argIndex = 2;
    _statement.bindLong(_argIndex, month);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"daily_summaries"}, new Callable<List<DailySummary>>() {
      @Override
      @NonNull
      public List<DailySummary> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfYear = CursorUtil.getColumnIndexOrThrow(_cursor, "year");
          final int _cursorIndexOfMonth = CursorUtil.getColumnIndexOrThrow(_cursor, "month");
          final int _cursorIndexOfDay = CursorUtil.getColumnIndexOrThrow(_cursor, "day");
          final int _cursorIndexOfTotalSteps = CursorUtil.getColumnIndexOrThrow(_cursor, "totalSteps");
          final int _cursorIndexOfTotalDistanceMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "totalDistanceMeters");
          final int _cursorIndexOfTotalCaloriesBurned = CursorUtil.getColumnIndexOrThrow(_cursor, "totalCaloriesBurned");
          final int _cursorIndexOfTotalActiveMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "totalActiveMinutes");
          final int _cursorIndexOfPeakHeartRate = CursorUtil.getColumnIndexOrThrow(_cursor, "peakHeartRate");
          final int _cursorIndexOfAvgHeartRate = CursorUtil.getColumnIndexOrThrow(_cursor, "avgHeartRate");
          final int _cursorIndexOfSessionCount = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionCount");
          final int _cursorIndexOfStepGoal = CursorUtil.getColumnIndexOrThrow(_cursor, "stepGoal");
          final int _cursorIndexOfGoalAchieved = CursorUtil.getColumnIndexOrThrow(_cursor, "goalAchieved");
          final int _cursorIndexOfLastUpdated = CursorUtil.getColumnIndexOrThrow(_cursor, "lastUpdated");
          final List<DailySummary> _result = new ArrayList<DailySummary>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DailySummary _item;
            final int _tmpYear;
            _tmpYear = _cursor.getInt(_cursorIndexOfYear);
            final int _tmpMonth;
            _tmpMonth = _cursor.getInt(_cursorIndexOfMonth);
            final int _tmpDay;
            _tmpDay = _cursor.getInt(_cursorIndexOfDay);
            final int _tmpTotalSteps;
            _tmpTotalSteps = _cursor.getInt(_cursorIndexOfTotalSteps);
            final float _tmpTotalDistanceMeters;
            _tmpTotalDistanceMeters = _cursor.getFloat(_cursorIndexOfTotalDistanceMeters);
            final float _tmpTotalCaloriesBurned;
            _tmpTotalCaloriesBurned = _cursor.getFloat(_cursorIndexOfTotalCaloriesBurned);
            final int _tmpTotalActiveMinutes;
            _tmpTotalActiveMinutes = _cursor.getInt(_cursorIndexOfTotalActiveMinutes);
            final int _tmpPeakHeartRate;
            _tmpPeakHeartRate = _cursor.getInt(_cursorIndexOfPeakHeartRate);
            final int _tmpAvgHeartRate;
            _tmpAvgHeartRate = _cursor.getInt(_cursorIndexOfAvgHeartRate);
            final int _tmpSessionCount;
            _tmpSessionCount = _cursor.getInt(_cursorIndexOfSessionCount);
            final int _tmpStepGoal;
            _tmpStepGoal = _cursor.getInt(_cursorIndexOfStepGoal);
            final boolean _tmpGoalAchieved;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfGoalAchieved);
            _tmpGoalAchieved = _tmp != 0;
            final long _tmpLastUpdated;
            _tmpLastUpdated = _cursor.getLong(_cursorIndexOfLastUpdated);
            _item = new DailySummary(_tmpYear,_tmpMonth,_tmpDay,_tmpTotalSteps,_tmpTotalDistanceMeters,_tmpTotalCaloriesBurned,_tmpTotalActiveMinutes,_tmpPeakHeartRate,_tmpAvgHeartRate,_tmpSessionCount,_tmpStepGoal,_tmpGoalAchieved,_tmpLastUpdated);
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
  public Flow<Float> getAverageSteps() {
    final String _sql = "SELECT AVG(totalSteps) FROM daily_summaries WHERE totalSteps > 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"daily_summaries"}, new Callable<Float>() {
      @Override
      @Nullable
      public Float call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Float _result;
          if (_cursor.moveToFirst()) {
            final Float _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getFloat(0);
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
  public Flow<Integer> getGoalAchievedCount() {
    final String _sql = "SELECT COUNT(*) FROM daily_summaries WHERE goalAchieved = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"daily_summaries"}, new Callable<Integer>() {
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
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<Integer> getBestDaySteps() {
    final String _sql = "SELECT MAX(totalSteps) FROM daily_summaries";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"daily_summaries"}, new Callable<Integer>() {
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
