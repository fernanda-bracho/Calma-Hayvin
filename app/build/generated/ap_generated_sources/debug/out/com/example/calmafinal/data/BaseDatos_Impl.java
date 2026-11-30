package com.example.calmafinal.data;

import androidx.annotation.NonNull;
import androidx.room.InvalidationTracker;
import androidx.room.RoomOpenDelegate;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.SQLite;
import androidx.sqlite.SQLiteConnection;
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
@SuppressWarnings({"unchecked", "deprecation", "removal"})
public final class BaseDatos_Impl extends BaseDatos {
  private volatile UsuarioDao _usuarioDao;

  private volatile ContactoDao _contactoDao;

  @Override
  @NonNull
  protected RoomOpenDelegate createOpenDelegate() {
    final RoomOpenDelegate _openDelegate = new RoomOpenDelegate(2, "8eecffc089a9d3067804a7fd9a13a12c", "545d4bcad1b4f3b21286a52fa31985b3") {
      @Override
      public void createAllTables(@NonNull final SQLiteConnection connection) {
        SQLite.execSQL(connection, "CREATE TABLE IF NOT EXISTS `usuario` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `nombreUsuario` TEXT, `correo` TEXT, `password` TEXT, `tipoPerfil` TEXT, `codigoEmpresa` TEXT, `aceptoPrivacidad` INTEGER NOT NULL)");
        SQLite.execSQL(connection, "CREATE TABLE IF NOT EXISTS `tabla_contactos_emergencia` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `nombre` TEXT, `telefono` TEXT, `relacion` TEXT)");
        SQLite.execSQL(connection, "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        SQLite.execSQL(connection, "INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '8eecffc089a9d3067804a7fd9a13a12c')");
      }

      @Override
      public void dropAllTables(@NonNull final SQLiteConnection connection) {
        SQLite.execSQL(connection, "DROP TABLE IF EXISTS `usuario`");
        SQLite.execSQL(connection, "DROP TABLE IF EXISTS `tabla_contactos_emergencia`");
      }

      @Override
      public void onCreate(@NonNull final SQLiteConnection connection) {
      }

      @Override
      public void onOpen(@NonNull final SQLiteConnection connection) {
        internalInitInvalidationTracker(connection);
      }

      @Override
      public void onPreMigrate(@NonNull final SQLiteConnection connection) {
        DBUtil.dropFtsSyncTriggers(connection);
      }

      @Override
      public void onPostMigrate(@NonNull final SQLiteConnection connection) {
      }

      @Override
      @NonNull
      public RoomOpenDelegate.ValidationResult onValidateSchema(
          @NonNull final SQLiteConnection connection) {
        final Map<String, TableInfo.Column> _columnsUsuario = new HashMap<String, TableInfo.Column>(7);
        _columnsUsuario.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsuario.put("nombreUsuario", new TableInfo.Column("nombreUsuario", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsuario.put("correo", new TableInfo.Column("correo", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsuario.put("password", new TableInfo.Column("password", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsuario.put("tipoPerfil", new TableInfo.Column("tipoPerfil", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsuario.put("codigoEmpresa", new TableInfo.Column("codigoEmpresa", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsuario.put("aceptoPrivacidad", new TableInfo.Column("aceptoPrivacidad", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final Set<TableInfo.ForeignKey> _foreignKeysUsuario = new HashSet<TableInfo.ForeignKey>(0);
        final Set<TableInfo.Index> _indicesUsuario = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoUsuario = new TableInfo("usuario", _columnsUsuario, _foreignKeysUsuario, _indicesUsuario);
        final TableInfo _existingUsuario = TableInfo.read(connection, "usuario");
        if (!_infoUsuario.equals(_existingUsuario)) {
          return new RoomOpenDelegate.ValidationResult(false, "usuario(com.example.calmafinal.data.Usuario).\n"
                  + " Expected:\n" + _infoUsuario + "\n"
                  + " Found:\n" + _existingUsuario);
        }
        final Map<String, TableInfo.Column> _columnsTablaContactosEmergencia = new HashMap<String, TableInfo.Column>(4);
        _columnsTablaContactosEmergencia.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTablaContactosEmergencia.put("nombre", new TableInfo.Column("nombre", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTablaContactosEmergencia.put("telefono", new TableInfo.Column("telefono", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTablaContactosEmergencia.put("relacion", new TableInfo.Column("relacion", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final Set<TableInfo.ForeignKey> _foreignKeysTablaContactosEmergencia = new HashSet<TableInfo.ForeignKey>(0);
        final Set<TableInfo.Index> _indicesTablaContactosEmergencia = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoTablaContactosEmergencia = new TableInfo("tabla_contactos_emergencia", _columnsTablaContactosEmergencia, _foreignKeysTablaContactosEmergencia, _indicesTablaContactosEmergencia);
        final TableInfo _existingTablaContactosEmergencia = TableInfo.read(connection, "tabla_contactos_emergencia");
        if (!_infoTablaContactosEmergencia.equals(_existingTablaContactosEmergencia)) {
          return new RoomOpenDelegate.ValidationResult(false, "tabla_contactos_emergencia(com.example.calmafinal.ContactoEmergencia).\n"
                  + " Expected:\n" + _infoTablaContactosEmergencia + "\n"
                  + " Found:\n" + _existingTablaContactosEmergencia);
        }
        return new RoomOpenDelegate.ValidationResult(true, null);
      }
    };
    return _openDelegate;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final Map<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final Map<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "usuario", "tabla_contactos_emergencia");
  }

  @Override
  public void clearAllTables() {
    super.performClear(false, "usuario", "tabla_contactos_emergencia");
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final Map<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(UsuarioDao.class, UsuarioDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ContactoDao.class, ContactoDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final Set<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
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
  public UsuarioDao usuarioDao() {
    if (_usuarioDao != null) {
      return _usuarioDao;
    } else {
      synchronized(this) {
        if(_usuarioDao == null) {
          _usuarioDao = new UsuarioDao_Impl(this);
        }
        return _usuarioDao;
      }
    }
  }

  @Override
  public ContactoDao contactoDao() {
    if (_contactoDao != null) {
      return _contactoDao;
    } else {
      synchronized(this) {
        if(_contactoDao == null) {
          _contactoDao = new ContactoDao_Impl(this);
        }
        return _contactoDao;
      }
    }
  }
}
