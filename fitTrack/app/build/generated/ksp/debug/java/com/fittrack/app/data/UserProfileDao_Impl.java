package com.fittrack.app.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.fittrack.app.models.Gender;
import com.fittrack.app.models.UserProfile;
import java.lang.Class;
import java.lang.Exception;
import java.lang.IllegalArgumentException;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class UserProfileDao_Impl implements UserProfileDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<UserProfile> __insertionAdapterOfUserProfile;

  public UserProfileDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfUserProfile = new EntityInsertionAdapter<UserProfile>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `user_profile` (`id`,`name`,`weightKg`,`heightCm`,`age`,`gender`,`stepGoalDaily`,`calorieGoalDaily`,`distanceGoalDailyKm`,`activeMinGoalDaily`,`strideLength`,`notificationsEnabled`,`goalReminderEnabled`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final UserProfile entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindDouble(3, entity.getWeightKg());
        statement.bindDouble(4, entity.getHeightCm());
        statement.bindLong(5, entity.getAge());
        statement.bindString(6, __Gender_enumToString(entity.getGender()));
        statement.bindLong(7, entity.getStepGoalDaily());
        statement.bindLong(8, entity.getCalorieGoalDaily());
        statement.bindDouble(9, entity.getDistanceGoalDailyKm());
        statement.bindLong(10, entity.getActiveMinGoalDaily());
        statement.bindDouble(11, entity.getStrideLength());
        final int _tmp = entity.getNotificationsEnabled() ? 1 : 0;
        statement.bindLong(12, _tmp);
        final int _tmp_1 = entity.getGoalReminderEnabled() ? 1 : 0;
        statement.bindLong(13, _tmp_1);
      }
    };
  }

  @Override
  public Object insertOrUpdate(final UserProfile profile,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfUserProfile.insert(profile);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<UserProfile> getProfile() {
    final String _sql = "SELECT * FROM user_profile WHERE id = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"user_profile"}, new Callable<UserProfile>() {
      @Override
      @Nullable
      public UserProfile call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfWeightKg = CursorUtil.getColumnIndexOrThrow(_cursor, "weightKg");
          final int _cursorIndexOfHeightCm = CursorUtil.getColumnIndexOrThrow(_cursor, "heightCm");
          final int _cursorIndexOfAge = CursorUtil.getColumnIndexOrThrow(_cursor, "age");
          final int _cursorIndexOfGender = CursorUtil.getColumnIndexOrThrow(_cursor, "gender");
          final int _cursorIndexOfStepGoalDaily = CursorUtil.getColumnIndexOrThrow(_cursor, "stepGoalDaily");
          final int _cursorIndexOfCalorieGoalDaily = CursorUtil.getColumnIndexOrThrow(_cursor, "calorieGoalDaily");
          final int _cursorIndexOfDistanceGoalDailyKm = CursorUtil.getColumnIndexOrThrow(_cursor, "distanceGoalDailyKm");
          final int _cursorIndexOfActiveMinGoalDaily = CursorUtil.getColumnIndexOrThrow(_cursor, "activeMinGoalDaily");
          final int _cursorIndexOfStrideLength = CursorUtil.getColumnIndexOrThrow(_cursor, "strideLength");
          final int _cursorIndexOfNotificationsEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "notificationsEnabled");
          final int _cursorIndexOfGoalReminderEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "goalReminderEnabled");
          final UserProfile _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final float _tmpWeightKg;
            _tmpWeightKg = _cursor.getFloat(_cursorIndexOfWeightKg);
            final float _tmpHeightCm;
            _tmpHeightCm = _cursor.getFloat(_cursorIndexOfHeightCm);
            final int _tmpAge;
            _tmpAge = _cursor.getInt(_cursorIndexOfAge);
            final Gender _tmpGender;
            _tmpGender = __Gender_stringToEnum(_cursor.getString(_cursorIndexOfGender));
            final int _tmpStepGoalDaily;
            _tmpStepGoalDaily = _cursor.getInt(_cursorIndexOfStepGoalDaily);
            final int _tmpCalorieGoalDaily;
            _tmpCalorieGoalDaily = _cursor.getInt(_cursorIndexOfCalorieGoalDaily);
            final float _tmpDistanceGoalDailyKm;
            _tmpDistanceGoalDailyKm = _cursor.getFloat(_cursorIndexOfDistanceGoalDailyKm);
            final int _tmpActiveMinGoalDaily;
            _tmpActiveMinGoalDaily = _cursor.getInt(_cursorIndexOfActiveMinGoalDaily);
            final float _tmpStrideLength;
            _tmpStrideLength = _cursor.getFloat(_cursorIndexOfStrideLength);
            final boolean _tmpNotificationsEnabled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfNotificationsEnabled);
            _tmpNotificationsEnabled = _tmp != 0;
            final boolean _tmpGoalReminderEnabled;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfGoalReminderEnabled);
            _tmpGoalReminderEnabled = _tmp_1 != 0;
            _result = new UserProfile(_tmpId,_tmpName,_tmpWeightKg,_tmpHeightCm,_tmpAge,_tmpGender,_tmpStepGoalDaily,_tmpCalorieGoalDaily,_tmpDistanceGoalDailyKm,_tmpActiveMinGoalDaily,_tmpStrideLength,_tmpNotificationsEnabled,_tmpGoalReminderEnabled);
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
  public Object getProfileOnce(final Continuation<? super UserProfile> $completion) {
    final String _sql = "SELECT * FROM user_profile WHERE id = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<UserProfile>() {
      @Override
      @Nullable
      public UserProfile call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfWeightKg = CursorUtil.getColumnIndexOrThrow(_cursor, "weightKg");
          final int _cursorIndexOfHeightCm = CursorUtil.getColumnIndexOrThrow(_cursor, "heightCm");
          final int _cursorIndexOfAge = CursorUtil.getColumnIndexOrThrow(_cursor, "age");
          final int _cursorIndexOfGender = CursorUtil.getColumnIndexOrThrow(_cursor, "gender");
          final int _cursorIndexOfStepGoalDaily = CursorUtil.getColumnIndexOrThrow(_cursor, "stepGoalDaily");
          final int _cursorIndexOfCalorieGoalDaily = CursorUtil.getColumnIndexOrThrow(_cursor, "calorieGoalDaily");
          final int _cursorIndexOfDistanceGoalDailyKm = CursorUtil.getColumnIndexOrThrow(_cursor, "distanceGoalDailyKm");
          final int _cursorIndexOfActiveMinGoalDaily = CursorUtil.getColumnIndexOrThrow(_cursor, "activeMinGoalDaily");
          final int _cursorIndexOfStrideLength = CursorUtil.getColumnIndexOrThrow(_cursor, "strideLength");
          final int _cursorIndexOfNotificationsEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "notificationsEnabled");
          final int _cursorIndexOfGoalReminderEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "goalReminderEnabled");
          final UserProfile _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final float _tmpWeightKg;
            _tmpWeightKg = _cursor.getFloat(_cursorIndexOfWeightKg);
            final float _tmpHeightCm;
            _tmpHeightCm = _cursor.getFloat(_cursorIndexOfHeightCm);
            final int _tmpAge;
            _tmpAge = _cursor.getInt(_cursorIndexOfAge);
            final Gender _tmpGender;
            _tmpGender = __Gender_stringToEnum(_cursor.getString(_cursorIndexOfGender));
            final int _tmpStepGoalDaily;
            _tmpStepGoalDaily = _cursor.getInt(_cursorIndexOfStepGoalDaily);
            final int _tmpCalorieGoalDaily;
            _tmpCalorieGoalDaily = _cursor.getInt(_cursorIndexOfCalorieGoalDaily);
            final float _tmpDistanceGoalDailyKm;
            _tmpDistanceGoalDailyKm = _cursor.getFloat(_cursorIndexOfDistanceGoalDailyKm);
            final int _tmpActiveMinGoalDaily;
            _tmpActiveMinGoalDaily = _cursor.getInt(_cursorIndexOfActiveMinGoalDaily);
            final float _tmpStrideLength;
            _tmpStrideLength = _cursor.getFloat(_cursorIndexOfStrideLength);
            final boolean _tmpNotificationsEnabled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfNotificationsEnabled);
            _tmpNotificationsEnabled = _tmp != 0;
            final boolean _tmpGoalReminderEnabled;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfGoalReminderEnabled);
            _tmpGoalReminderEnabled = _tmp_1 != 0;
            _result = new UserProfile(_tmpId,_tmpName,_tmpWeightKg,_tmpHeightCm,_tmpAge,_tmpGender,_tmpStepGoalDaily,_tmpCalorieGoalDaily,_tmpDistanceGoalDailyKm,_tmpActiveMinGoalDaily,_tmpStrideLength,_tmpNotificationsEnabled,_tmpGoalReminderEnabled);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }

  private String __Gender_enumToString(@NonNull final Gender _value) {
    switch (_value) {
      case MALE: return "MALE";
      case FEMALE: return "FEMALE";
      case UNSPECIFIED: return "UNSPECIFIED";
      default: throw new IllegalArgumentException("Can't convert enum to string, unknown enum value: " + _value);
    }
  }

  private Gender __Gender_stringToEnum(@NonNull final String _value) {
    switch (_value) {
      case "MALE": return Gender.MALE;
      case "FEMALE": return Gender.FEMALE;
      case "UNSPECIFIED": return Gender.UNSPECIFIED;
      default: throw new IllegalArgumentException("Can't convert value to enum, unknown value: " + _value);
    }
  }
}
