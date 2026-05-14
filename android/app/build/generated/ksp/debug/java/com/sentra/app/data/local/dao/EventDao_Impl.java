package com.sentra.app.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.sentra.app.data.local.entity.CapturedEventEntity;
import com.sentra.app.data.local.entity.CapturedPhotoEntity;
import java.lang.Class;
import java.lang.Double;
import java.lang.Exception;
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
public final class EventDao_Impl implements EventDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<CapturedEventEntity> __insertionAdapterOfCapturedEventEntity;

  private final EntityInsertionAdapter<CapturedPhotoEntity> __insertionAdapterOfCapturedPhotoEntity;

  private final SharedSQLiteStatement __preparedStmtOfMarkEventUploaded;

  private final SharedSQLiteStatement __preparedStmtOfMarkPhotoUploaded;

  public EventDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCapturedEventEntity = new EntityInsertionAdapter<CapturedEventEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `captured_events` (`id`,`trigger_type`,`triggered_at`,`lat`,`lng`,`accuracy_m`,`remote_event_id`,`uploaded`,`created_at`) VALUES (?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CapturedEventEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getTriggerType());
        statement.bindLong(3, entity.getTriggeredAt());
        statement.bindDouble(4, entity.getLat());
        statement.bindDouble(5, entity.getLng());
        if (entity.getAccuracyM() == null) {
          statement.bindNull(6);
        } else {
          statement.bindDouble(6, entity.getAccuracyM());
        }
        if (entity.getRemoteEventId() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getRemoteEventId());
        }
        final int _tmp = entity.getUploaded() ? 1 : 0;
        statement.bindLong(8, _tmp);
        statement.bindLong(9, entity.getCreatedAt());
      }
    };
    this.__insertionAdapterOfCapturedPhotoEntity = new EntityInsertionAdapter<CapturedPhotoEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `captured_photos` (`id`,`event_id`,`file_path`,`blob_key`,`uploaded`,`created_at`) VALUES (?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CapturedPhotoEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getEventId());
        statement.bindString(3, entity.getFilePath());
        if (entity.getBlobKey() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getBlobKey());
        }
        final int _tmp = entity.getUploaded() ? 1 : 0;
        statement.bindLong(5, _tmp);
        statement.bindLong(6, entity.getCreatedAt());
      }
    };
    this.__preparedStmtOfMarkEventUploaded = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE captured_events SET uploaded = 1, remote_event_id = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfMarkPhotoUploaded = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE captured_photos SET uploaded = 1, blob_key = ? WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertEvent(final CapturedEventEntity event,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfCapturedEventEntity.insert(event);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertPhoto(final CapturedPhotoEntity photo,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfCapturedPhotoEntity.insert(photo);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object markEventUploaded(final String localId, final String remoteId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfMarkEventUploaded.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, remoteId);
        _argIndex = 2;
        _stmt.bindString(_argIndex, localId);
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
          __preparedStmtOfMarkEventUploaded.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object markPhotoUploaded(final String photoId, final String blobKey,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfMarkPhotoUploaded.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, blobKey);
        _argIndex = 2;
        _stmt.bindString(_argIndex, photoId);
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
          __preparedStmtOfMarkPhotoUploaded.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object getPendingEvents(
      final Continuation<? super List<CapturedEventEntity>> $completion) {
    final String _sql = "SELECT * FROM captured_events WHERE uploaded = 0 ORDER BY created_at ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<CapturedEventEntity>>() {
      @Override
      @NonNull
      public List<CapturedEventEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTriggerType = CursorUtil.getColumnIndexOrThrow(_cursor, "trigger_type");
          final int _cursorIndexOfTriggeredAt = CursorUtil.getColumnIndexOrThrow(_cursor, "triggered_at");
          final int _cursorIndexOfLat = CursorUtil.getColumnIndexOrThrow(_cursor, "lat");
          final int _cursorIndexOfLng = CursorUtil.getColumnIndexOrThrow(_cursor, "lng");
          final int _cursorIndexOfAccuracyM = CursorUtil.getColumnIndexOrThrow(_cursor, "accuracy_m");
          final int _cursorIndexOfRemoteEventId = CursorUtil.getColumnIndexOrThrow(_cursor, "remote_event_id");
          final int _cursorIndexOfUploaded = CursorUtil.getColumnIndexOrThrow(_cursor, "uploaded");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final List<CapturedEventEntity> _result = new ArrayList<CapturedEventEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CapturedEventEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTriggerType;
            _tmpTriggerType = _cursor.getString(_cursorIndexOfTriggerType);
            final long _tmpTriggeredAt;
            _tmpTriggeredAt = _cursor.getLong(_cursorIndexOfTriggeredAt);
            final double _tmpLat;
            _tmpLat = _cursor.getDouble(_cursorIndexOfLat);
            final double _tmpLng;
            _tmpLng = _cursor.getDouble(_cursorIndexOfLng);
            final Double _tmpAccuracyM;
            if (_cursor.isNull(_cursorIndexOfAccuracyM)) {
              _tmpAccuracyM = null;
            } else {
              _tmpAccuracyM = _cursor.getDouble(_cursorIndexOfAccuracyM);
            }
            final String _tmpRemoteEventId;
            if (_cursor.isNull(_cursorIndexOfRemoteEventId)) {
              _tmpRemoteEventId = null;
            } else {
              _tmpRemoteEventId = _cursor.getString(_cursorIndexOfRemoteEventId);
            }
            final boolean _tmpUploaded;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfUploaded);
            _tmpUploaded = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new CapturedEventEntity(_tmpId,_tmpTriggerType,_tmpTriggeredAt,_tmpLat,_tmpLng,_tmpAccuracyM,_tmpRemoteEventId,_tmpUploaded,_tmpCreatedAt);
            _result.add(_item);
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
  public Flow<List<CapturedEventEntity>> observeAllEvents() {
    final String _sql = "SELECT * FROM captured_events ORDER BY created_at DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"captured_events"}, new Callable<List<CapturedEventEntity>>() {
      @Override
      @NonNull
      public List<CapturedEventEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTriggerType = CursorUtil.getColumnIndexOrThrow(_cursor, "trigger_type");
          final int _cursorIndexOfTriggeredAt = CursorUtil.getColumnIndexOrThrow(_cursor, "triggered_at");
          final int _cursorIndexOfLat = CursorUtil.getColumnIndexOrThrow(_cursor, "lat");
          final int _cursorIndexOfLng = CursorUtil.getColumnIndexOrThrow(_cursor, "lng");
          final int _cursorIndexOfAccuracyM = CursorUtil.getColumnIndexOrThrow(_cursor, "accuracy_m");
          final int _cursorIndexOfRemoteEventId = CursorUtil.getColumnIndexOrThrow(_cursor, "remote_event_id");
          final int _cursorIndexOfUploaded = CursorUtil.getColumnIndexOrThrow(_cursor, "uploaded");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final List<CapturedEventEntity> _result = new ArrayList<CapturedEventEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CapturedEventEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTriggerType;
            _tmpTriggerType = _cursor.getString(_cursorIndexOfTriggerType);
            final long _tmpTriggeredAt;
            _tmpTriggeredAt = _cursor.getLong(_cursorIndexOfTriggeredAt);
            final double _tmpLat;
            _tmpLat = _cursor.getDouble(_cursorIndexOfLat);
            final double _tmpLng;
            _tmpLng = _cursor.getDouble(_cursorIndexOfLng);
            final Double _tmpAccuracyM;
            if (_cursor.isNull(_cursorIndexOfAccuracyM)) {
              _tmpAccuracyM = null;
            } else {
              _tmpAccuracyM = _cursor.getDouble(_cursorIndexOfAccuracyM);
            }
            final String _tmpRemoteEventId;
            if (_cursor.isNull(_cursorIndexOfRemoteEventId)) {
              _tmpRemoteEventId = null;
            } else {
              _tmpRemoteEventId = _cursor.getString(_cursorIndexOfRemoteEventId);
            }
            final boolean _tmpUploaded;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfUploaded);
            _tmpUploaded = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new CapturedEventEntity(_tmpId,_tmpTriggerType,_tmpTriggeredAt,_tmpLat,_tmpLng,_tmpAccuracyM,_tmpRemoteEventId,_tmpUploaded,_tmpCreatedAt);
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
  public Object getPhotosForEvent(final String eventId,
      final Continuation<? super List<CapturedPhotoEntity>> $completion) {
    final String _sql = "SELECT * FROM captured_photos WHERE event_id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, eventId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<CapturedPhotoEntity>>() {
      @Override
      @NonNull
      public List<CapturedPhotoEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfEventId = CursorUtil.getColumnIndexOrThrow(_cursor, "event_id");
          final int _cursorIndexOfFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "file_path");
          final int _cursorIndexOfBlobKey = CursorUtil.getColumnIndexOrThrow(_cursor, "blob_key");
          final int _cursorIndexOfUploaded = CursorUtil.getColumnIndexOrThrow(_cursor, "uploaded");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final List<CapturedPhotoEntity> _result = new ArrayList<CapturedPhotoEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CapturedPhotoEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpEventId;
            _tmpEventId = _cursor.getString(_cursorIndexOfEventId);
            final String _tmpFilePath;
            _tmpFilePath = _cursor.getString(_cursorIndexOfFilePath);
            final String _tmpBlobKey;
            if (_cursor.isNull(_cursorIndexOfBlobKey)) {
              _tmpBlobKey = null;
            } else {
              _tmpBlobKey = _cursor.getString(_cursorIndexOfBlobKey);
            }
            final boolean _tmpUploaded;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfUploaded);
            _tmpUploaded = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new CapturedPhotoEntity(_tmpId,_tmpEventId,_tmpFilePath,_tmpBlobKey,_tmpUploaded,_tmpCreatedAt);
            _result.add(_item);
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
  public Object getPendingPhotos(
      final Continuation<? super List<CapturedPhotoEntity>> $completion) {
    final String _sql = "SELECT * FROM captured_photos WHERE uploaded = 0 ORDER BY created_at ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<CapturedPhotoEntity>>() {
      @Override
      @NonNull
      public List<CapturedPhotoEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfEventId = CursorUtil.getColumnIndexOrThrow(_cursor, "event_id");
          final int _cursorIndexOfFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "file_path");
          final int _cursorIndexOfBlobKey = CursorUtil.getColumnIndexOrThrow(_cursor, "blob_key");
          final int _cursorIndexOfUploaded = CursorUtil.getColumnIndexOrThrow(_cursor, "uploaded");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final List<CapturedPhotoEntity> _result = new ArrayList<CapturedPhotoEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CapturedPhotoEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpEventId;
            _tmpEventId = _cursor.getString(_cursorIndexOfEventId);
            final String _tmpFilePath;
            _tmpFilePath = _cursor.getString(_cursorIndexOfFilePath);
            final String _tmpBlobKey;
            if (_cursor.isNull(_cursorIndexOfBlobKey)) {
              _tmpBlobKey = null;
            } else {
              _tmpBlobKey = _cursor.getString(_cursorIndexOfBlobKey);
            }
            final boolean _tmpUploaded;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfUploaded);
            _tmpUploaded = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new CapturedPhotoEntity(_tmpId,_tmpEventId,_tmpFilePath,_tmpBlobKey,_tmpUploaded,_tmpCreatedAt);
            _result.add(_item);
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
  public Flow<Integer> observeEventCount() {
    final String _sql = "SELECT COUNT(*) FROM captured_events";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"captured_events"}, new Callable<Integer>() {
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
