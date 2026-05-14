package com.sentra.app.data.local;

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
import com.sentra.app.data.local.dao.EventDao;
import com.sentra.app.data.local.dao.EventDao_Impl;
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
public final class SentraDatabase_Impl extends SentraDatabase {
  private volatile EventDao _eventDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `captured_events` (`id` TEXT NOT NULL, `trigger_type` TEXT NOT NULL, `triggered_at` INTEGER NOT NULL, `lat` REAL NOT NULL, `lng` REAL NOT NULL, `accuracy_m` REAL, `remote_event_id` TEXT, `uploaded` INTEGER NOT NULL, `created_at` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `captured_photos` (`id` TEXT NOT NULL, `event_id` TEXT NOT NULL, `file_path` TEXT NOT NULL, `blob_key` TEXT, `uploaded` INTEGER NOT NULL, `created_at` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '642e91ddbfb2b30913a0a00fb530e335')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `captured_events`");
        db.execSQL("DROP TABLE IF EXISTS `captured_photos`");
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
        final HashMap<String, TableInfo.Column> _columnsCapturedEvents = new HashMap<String, TableInfo.Column>(9);
        _columnsCapturedEvents.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCapturedEvents.put("trigger_type", new TableInfo.Column("trigger_type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCapturedEvents.put("triggered_at", new TableInfo.Column("triggered_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCapturedEvents.put("lat", new TableInfo.Column("lat", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCapturedEvents.put("lng", new TableInfo.Column("lng", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCapturedEvents.put("accuracy_m", new TableInfo.Column("accuracy_m", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCapturedEvents.put("remote_event_id", new TableInfo.Column("remote_event_id", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCapturedEvents.put("uploaded", new TableInfo.Column("uploaded", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCapturedEvents.put("created_at", new TableInfo.Column("created_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCapturedEvents = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCapturedEvents = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoCapturedEvents = new TableInfo("captured_events", _columnsCapturedEvents, _foreignKeysCapturedEvents, _indicesCapturedEvents);
        final TableInfo _existingCapturedEvents = TableInfo.read(db, "captured_events");
        if (!_infoCapturedEvents.equals(_existingCapturedEvents)) {
          return new RoomOpenHelper.ValidationResult(false, "captured_events(com.sentra.app.data.local.entity.CapturedEventEntity).\n"
                  + " Expected:\n" + _infoCapturedEvents + "\n"
                  + " Found:\n" + _existingCapturedEvents);
        }
        final HashMap<String, TableInfo.Column> _columnsCapturedPhotos = new HashMap<String, TableInfo.Column>(6);
        _columnsCapturedPhotos.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCapturedPhotos.put("event_id", new TableInfo.Column("event_id", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCapturedPhotos.put("file_path", new TableInfo.Column("file_path", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCapturedPhotos.put("blob_key", new TableInfo.Column("blob_key", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCapturedPhotos.put("uploaded", new TableInfo.Column("uploaded", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCapturedPhotos.put("created_at", new TableInfo.Column("created_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCapturedPhotos = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCapturedPhotos = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoCapturedPhotos = new TableInfo("captured_photos", _columnsCapturedPhotos, _foreignKeysCapturedPhotos, _indicesCapturedPhotos);
        final TableInfo _existingCapturedPhotos = TableInfo.read(db, "captured_photos");
        if (!_infoCapturedPhotos.equals(_existingCapturedPhotos)) {
          return new RoomOpenHelper.ValidationResult(false, "captured_photos(com.sentra.app.data.local.entity.CapturedPhotoEntity).\n"
                  + " Expected:\n" + _infoCapturedPhotos + "\n"
                  + " Found:\n" + _existingCapturedPhotos);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "642e91ddbfb2b30913a0a00fb530e335", "fcf6411a73a096b2429be56ab23af76c");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "captured_events","captured_photos");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `captured_events`");
      _db.execSQL("DELETE FROM `captured_photos`");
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
    _typeConvertersMap.put(EventDao.class, EventDao_Impl.getRequiredConverters());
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
  public EventDao eventDao() {
    if (_eventDao != null) {
      return _eventDao;
    } else {
      synchronized(this) {
        if(_eventDao == null) {
          _eventDao = new EventDao_Impl(this);
        }
        return _eventDao;
      }
    }
  }
}
