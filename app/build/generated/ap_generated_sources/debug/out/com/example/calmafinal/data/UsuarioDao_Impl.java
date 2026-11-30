package com.example.calmafinal.data;

import androidx.annotation.NonNull;
import androidx.room.EntityInsertAdapter;
import androidx.room.RoomDatabase;
import androidx.room.util.DBUtil;
import androidx.room.util.SQLiteStatementUtil;
import androidx.sqlite.SQLiteStatement;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.Collections;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation", "removal"})
public final class UsuarioDao_Impl implements UsuarioDao {
  private final RoomDatabase __db;

  private final EntityInsertAdapter<Usuario> __insertAdapterOfUsuario;

  public UsuarioDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertAdapterOfUsuario = new EntityInsertAdapter<Usuario>() {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `usuario` (`id`,`nombreUsuario`,`correo`,`password`,`tipoPerfil`,`codigoEmpresa`,`aceptoPrivacidad`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SQLiteStatement statement, final Usuario entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getNombreUsuario() == null) {
          statement.bindNull(2);
        } else {
          statement.bindText(2, entity.getNombreUsuario());
        }
        if (entity.getCorreo() == null) {
          statement.bindNull(3);
        } else {
          statement.bindText(3, entity.getCorreo());
        }
        if (entity.getPassword() == null) {
          statement.bindNull(4);
        } else {
          statement.bindText(4, entity.getPassword());
        }
        if (entity.getTipoPerfil() == null) {
          statement.bindNull(5);
        } else {
          statement.bindText(5, entity.getTipoPerfil());
        }
        if (entity.getCodigoEmpresa() == null) {
          statement.bindNull(6);
        } else {
          statement.bindText(6, entity.getCodigoEmpresa());
        }
        final int _tmp = entity.isAceptoPrivacidad() ? 1 : 0;
        statement.bindLong(7, _tmp);
      }
    };
  }

  @Override
  public long insert(final Usuario usuario) {
    return DBUtil.performBlocking(__db, false, true, (_connection) -> {
      return __insertAdapterOfUsuario.insertAndReturnId(_connection, usuario);
    });
  }

  @Override
  public Usuario login(final String correo, final String password) {
    final String _sql = "SELECT * FROM Usuario WHERE correo = ? AND password = ? LIMIT 1";
    return DBUtil.performBlocking(__db, true, false, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        int _argIndex = 1;
        if (correo == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindText(_argIndex, correo);
        }
        _argIndex = 2;
        if (password == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindText(_argIndex, password);
        }
        final int _columnIndexOfId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "id");
        final int _columnIndexOfNombreUsuario = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "nombreUsuario");
        final int _columnIndexOfCorreo = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "correo");
        final int _columnIndexOfPassword = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "password");
        final int _columnIndexOfTipoPerfil = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "tipoPerfil");
        final int _columnIndexOfCodigoEmpresa = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "codigoEmpresa");
        final int _columnIndexOfAceptoPrivacidad = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "aceptoPrivacidad");
        final Usuario _result;
        if (_stmt.step()) {
          _result = new Usuario();
          final int _tmpId;
          _tmpId = (int) (_stmt.getLong(_columnIndexOfId));
          _result.setId(_tmpId);
          final String _tmpNombreUsuario;
          if (_stmt.isNull(_columnIndexOfNombreUsuario)) {
            _tmpNombreUsuario = null;
          } else {
            _tmpNombreUsuario = _stmt.getText(_columnIndexOfNombreUsuario);
          }
          _result.setNombreUsuario(_tmpNombreUsuario);
          final String _tmpCorreo;
          if (_stmt.isNull(_columnIndexOfCorreo)) {
            _tmpCorreo = null;
          } else {
            _tmpCorreo = _stmt.getText(_columnIndexOfCorreo);
          }
          _result.setCorreo(_tmpCorreo);
          final String _tmpPassword;
          if (_stmt.isNull(_columnIndexOfPassword)) {
            _tmpPassword = null;
          } else {
            _tmpPassword = _stmt.getText(_columnIndexOfPassword);
          }
          _result.setPassword(_tmpPassword);
          final String _tmpTipoPerfil;
          if (_stmt.isNull(_columnIndexOfTipoPerfil)) {
            _tmpTipoPerfil = null;
          } else {
            _tmpTipoPerfil = _stmt.getText(_columnIndexOfTipoPerfil);
          }
          _result.setTipoPerfil(_tmpTipoPerfil);
          final String _tmpCodigoEmpresa;
          if (_stmt.isNull(_columnIndexOfCodigoEmpresa)) {
            _tmpCodigoEmpresa = null;
          } else {
            _tmpCodigoEmpresa = _stmt.getText(_columnIndexOfCodigoEmpresa);
          }
          _result.setCodigoEmpresa(_tmpCodigoEmpresa);
          final boolean _tmpAceptoPrivacidad;
          final int _tmp;
          _tmp = (int) (_stmt.getLong(_columnIndexOfAceptoPrivacidad));
          _tmpAceptoPrivacidad = _tmp != 0;
          _result.setAceptoPrivacidad(_tmpAceptoPrivacidad);
        } else {
          _result = null;
        }
        return _result;
      } finally {
        _stmt.close();
      }
    });
  }

  @Override
  public Usuario findByUsername(final String username) {
    final String _sql = "SELECT * FROM Usuario WHERE nombreUsuario = ? OR correo = ? LIMIT 1";
    return DBUtil.performBlocking(__db, true, false, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        int _argIndex = 1;
        if (username == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindText(_argIndex, username);
        }
        _argIndex = 2;
        if (username == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindText(_argIndex, username);
        }
        final int _columnIndexOfId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "id");
        final int _columnIndexOfNombreUsuario = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "nombreUsuario");
        final int _columnIndexOfCorreo = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "correo");
        final int _columnIndexOfPassword = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "password");
        final int _columnIndexOfTipoPerfil = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "tipoPerfil");
        final int _columnIndexOfCodigoEmpresa = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "codigoEmpresa");
        final int _columnIndexOfAceptoPrivacidad = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "aceptoPrivacidad");
        final Usuario _result;
        if (_stmt.step()) {
          _result = new Usuario();
          final int _tmpId;
          _tmpId = (int) (_stmt.getLong(_columnIndexOfId));
          _result.setId(_tmpId);
          final String _tmpNombreUsuario;
          if (_stmt.isNull(_columnIndexOfNombreUsuario)) {
            _tmpNombreUsuario = null;
          } else {
            _tmpNombreUsuario = _stmt.getText(_columnIndexOfNombreUsuario);
          }
          _result.setNombreUsuario(_tmpNombreUsuario);
          final String _tmpCorreo;
          if (_stmt.isNull(_columnIndexOfCorreo)) {
            _tmpCorreo = null;
          } else {
            _tmpCorreo = _stmt.getText(_columnIndexOfCorreo);
          }
          _result.setCorreo(_tmpCorreo);
          final String _tmpPassword;
          if (_stmt.isNull(_columnIndexOfPassword)) {
            _tmpPassword = null;
          } else {
            _tmpPassword = _stmt.getText(_columnIndexOfPassword);
          }
          _result.setPassword(_tmpPassword);
          final String _tmpTipoPerfil;
          if (_stmt.isNull(_columnIndexOfTipoPerfil)) {
            _tmpTipoPerfil = null;
          } else {
            _tmpTipoPerfil = _stmt.getText(_columnIndexOfTipoPerfil);
          }
          _result.setTipoPerfil(_tmpTipoPerfil);
          final String _tmpCodigoEmpresa;
          if (_stmt.isNull(_columnIndexOfCodigoEmpresa)) {
            _tmpCodigoEmpresa = null;
          } else {
            _tmpCodigoEmpresa = _stmt.getText(_columnIndexOfCodigoEmpresa);
          }
          _result.setCodigoEmpresa(_tmpCodigoEmpresa);
          final boolean _tmpAceptoPrivacidad;
          final int _tmp;
          _tmp = (int) (_stmt.getLong(_columnIndexOfAceptoPrivacidad));
          _tmpAceptoPrivacidad = _tmp != 0;
          _result.setAceptoPrivacidad(_tmpAceptoPrivacidad);
        } else {
          _result = null;
        }
        return _result;
      } finally {
        _stmt.close();
      }
    });
  }

  @Override
  public Usuario obtenerUsuarioPorCorreo(final String correo) {
    final String _sql = "SELECT * FROM Usuario WHERE correo = ? LIMIT 1";
    return DBUtil.performBlocking(__db, true, false, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        int _argIndex = 1;
        if (correo == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindText(_argIndex, correo);
        }
        final int _columnIndexOfId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "id");
        final int _columnIndexOfNombreUsuario = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "nombreUsuario");
        final int _columnIndexOfCorreo = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "correo");
        final int _columnIndexOfPassword = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "password");
        final int _columnIndexOfTipoPerfil = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "tipoPerfil");
        final int _columnIndexOfCodigoEmpresa = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "codigoEmpresa");
        final int _columnIndexOfAceptoPrivacidad = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "aceptoPrivacidad");
        final Usuario _result;
        if (_stmt.step()) {
          _result = new Usuario();
          final int _tmpId;
          _tmpId = (int) (_stmt.getLong(_columnIndexOfId));
          _result.setId(_tmpId);
          final String _tmpNombreUsuario;
          if (_stmt.isNull(_columnIndexOfNombreUsuario)) {
            _tmpNombreUsuario = null;
          } else {
            _tmpNombreUsuario = _stmt.getText(_columnIndexOfNombreUsuario);
          }
          _result.setNombreUsuario(_tmpNombreUsuario);
          final String _tmpCorreo;
          if (_stmt.isNull(_columnIndexOfCorreo)) {
            _tmpCorreo = null;
          } else {
            _tmpCorreo = _stmt.getText(_columnIndexOfCorreo);
          }
          _result.setCorreo(_tmpCorreo);
          final String _tmpPassword;
          if (_stmt.isNull(_columnIndexOfPassword)) {
            _tmpPassword = null;
          } else {
            _tmpPassword = _stmt.getText(_columnIndexOfPassword);
          }
          _result.setPassword(_tmpPassword);
          final String _tmpTipoPerfil;
          if (_stmt.isNull(_columnIndexOfTipoPerfil)) {
            _tmpTipoPerfil = null;
          } else {
            _tmpTipoPerfil = _stmt.getText(_columnIndexOfTipoPerfil);
          }
          _result.setTipoPerfil(_tmpTipoPerfil);
          final String _tmpCodigoEmpresa;
          if (_stmt.isNull(_columnIndexOfCodigoEmpresa)) {
            _tmpCodigoEmpresa = null;
          } else {
            _tmpCodigoEmpresa = _stmt.getText(_columnIndexOfCodigoEmpresa);
          }
          _result.setCodigoEmpresa(_tmpCodigoEmpresa);
          final boolean _tmpAceptoPrivacidad;
          final int _tmp;
          _tmp = (int) (_stmt.getLong(_columnIndexOfAceptoPrivacidad));
          _tmpAceptoPrivacidad = _tmp != 0;
          _result.setAceptoPrivacidad(_tmpAceptoPrivacidad);
        } else {
          _result = null;
        }
        return _result;
      } finally {
        _stmt.close();
      }
    });
  }

  @Override
  public void actualizarPassword(final String correo, final String nuevaPassword) {
    final String _sql = "UPDATE Usuario SET password = ? WHERE correo = ?";
    DBUtil.performBlocking(__db, false, true, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        int _argIndex = 1;
        if (nuevaPassword == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindText(_argIndex, nuevaPassword);
        }
        _argIndex = 2;
        if (correo == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindText(_argIndex, correo);
        }
        _stmt.step();
        return null;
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
