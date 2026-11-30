package com.example.calmafinal.data;

import androidx.annotation.NonNull;
import androidx.room.EntityDeleteOrUpdateAdapter;
import androidx.room.EntityInsertAdapter;
import androidx.room.RoomDatabase;
import androidx.room.util.DBUtil;
import androidx.room.util.SQLiteStatementUtil;
import androidx.sqlite.SQLiteStatement;
import com.example.calmafinal.ContactoEmergencia;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation", "removal"})
public final class ContactoDao_Impl implements ContactoDao {
  private final RoomDatabase __db;

  private final EntityInsertAdapter<ContactoEmergencia> __insertAdapterOfContactoEmergencia;

  private final EntityDeleteOrUpdateAdapter<ContactoEmergencia> __deleteAdapterOfContactoEmergencia;

  public ContactoDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertAdapterOfContactoEmergencia = new EntityInsertAdapter<ContactoEmergencia>() {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `tabla_contactos_emergencia` (`id`,`nombre`,`telefono`,`relacion`) VALUES (nullif(?, 0),?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SQLiteStatement statement,
          final ContactoEmergencia entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getNombre() == null) {
          statement.bindNull(2);
        } else {
          statement.bindText(2, entity.getNombre());
        }
        if (entity.getTelefono() == null) {
          statement.bindNull(3);
        } else {
          statement.bindText(3, entity.getTelefono());
        }
        if (entity.getRelacion() == null) {
          statement.bindNull(4);
        } else {
          statement.bindText(4, entity.getRelacion());
        }
      }
    };
    this.__deleteAdapterOfContactoEmergencia = new EntityDeleteOrUpdateAdapter<ContactoEmergencia>() {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `tabla_contactos_emergencia` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SQLiteStatement statement,
          final ContactoEmergencia entity) {
        statement.bindLong(1, entity.getId());
      }
    };
  }

  @Override
  public void insertar(final ContactoEmergencia contacto) {
    DBUtil.performBlocking(__db, false, true, (_connection) -> {
      __insertAdapterOfContactoEmergencia.insert(_connection, contacto);
      return null;
    });
  }

  @Override
  public void eliminar(final ContactoEmergencia contacto) {
    DBUtil.performBlocking(__db, false, true, (_connection) -> {
      __deleteAdapterOfContactoEmergencia.handle(_connection, contacto);
      return null;
    });
  }

  @Override
  public List<ContactoEmergencia> obtenerTodos() {
    final String _sql = "SELECT * FROM tabla_contactos_emergencia";
    return DBUtil.performBlocking(__db, true, false, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        final int _columnIndexOfId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "id");
        final int _columnIndexOfNombre = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "nombre");
        final int _columnIndexOfTelefono = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "telefono");
        final int _columnIndexOfRelacion = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "relacion");
        final List<ContactoEmergencia> _result = new ArrayList<ContactoEmergencia>();
        while (_stmt.step()) {
          final ContactoEmergencia _item;
          final String _tmpNombre;
          if (_stmt.isNull(_columnIndexOfNombre)) {
            _tmpNombre = null;
          } else {
            _tmpNombre = _stmt.getText(_columnIndexOfNombre);
          }
          final String _tmpTelefono;
          if (_stmt.isNull(_columnIndexOfTelefono)) {
            _tmpTelefono = null;
          } else {
            _tmpTelefono = _stmt.getText(_columnIndexOfTelefono);
          }
          final String _tmpRelacion;
          if (_stmt.isNull(_columnIndexOfRelacion)) {
            _tmpRelacion = null;
          } else {
            _tmpRelacion = _stmt.getText(_columnIndexOfRelacion);
          }
          _item = new ContactoEmergencia(_tmpNombre,_tmpTelefono,_tmpRelacion);
          final int _tmpId;
          _tmpId = (int) (_stmt.getLong(_columnIndexOfId));
          _item.setId(_tmpId);
          _result.add(_item);
        }
        return _result;
      } finally {
        _stmt.close();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
