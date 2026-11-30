package com.example.calmafinal.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "usuario")
public class Usuario {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String nombreUsuario;
    private String correo;
    private String password;
    private String tipoPerfil;
    private String codigoEmpresa;
    private boolean aceptoPrivacidad;

    // 🔹 Constructor vacío (Room lo necesita)
    public Usuario() {}

    // 🔹 Constructor compatible con código anterior
    public Usuario(String nombreUsuario, String correo, String password) {
        this.nombreUsuario = nombreUsuario;
        this.correo = correo;
        this.password = password;
        this.tipoPerfil = "Particular";
        this.codigoEmpresa = "";
        this.aceptoPrivacidad = true;
    }

    // 🔹 Constructor completo para el nuevo registro
    public Usuario(String nombreUsuario, String correo, String password,
                   String tipoPerfil, String codigoEmpresa, boolean aceptoPrivacidad) {
        this.nombreUsuario = nombreUsuario;
        this.correo = correo;
        this.password = password;
        this.tipoPerfil = tipoPerfil;
        this.codigoEmpresa = codigoEmpresa;
        this.aceptoPrivacidad = aceptoPrivacidad;
    }

    // ====== GETTERS Y SETTERS ======

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getTipoPerfil() {
        return tipoPerfil;
    }

    public void setTipoPerfil(String tipoPerfil) {
        this.tipoPerfil = tipoPerfil;
    }

    public String getCodigoEmpresa() {
        return codigoEmpresa;
    }

    public void setCodigoEmpresa(String codigoEmpresa) {
        this.codigoEmpresa = codigoEmpresa;
    }

    public boolean isAceptoPrivacidad() {
        return aceptoPrivacidad;
    }

    public void setAceptoPrivacidad(boolean aceptoPrivacidad) {
        this.aceptoPrivacidad = aceptoPrivacidad;
    }
}