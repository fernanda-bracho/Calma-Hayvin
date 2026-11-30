package com.example.calmafinal;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.StyleSpan;
import android.text.style.UnderlineSpan;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.example.calmafinal.data.BaseDatos;
import com.example.calmafinal.data.Usuario;
import com.example.calmafinal.data.UsuarioDao;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RegistroActivity extends AppCompatActivity {

    private ImageButton btnBackRegistro;
    private EditText etNombre, etEmailRegistro, etPasswordRegistro, etCodigoEmpresa;
    private TextView tvMinCaracteres, tvEstadoConvenio, tvAvisoPrivacidad;
    private RadioGroup rgTipoPerfil;
    private RadioButton rbPerfilParticular, rbPerfilEmpleado;
    private LinearLayout layoutConvenioEstado;
    private CheckBox cbPrivacidad;
    private Button btnRegistrarse;

    private String tipoPerfilSeleccionado = "Empleado";
    private boolean convenioValido = false;
    private String nombreEmpresaConvenio = "";

    private BaseDatos db;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        db = BaseDatos.getDatabase(getApplicationContext());

        btnBackRegistro = findViewById(R.id.btnBackRegistro);
        etNombre = findViewById(R.id.etNombre);
        etEmailRegistro = findViewById(R.id.etEmailRegistro);
        etPasswordRegistro = findViewById(R.id.etPasswordRegistro);
        etCodigoEmpresa = findViewById(R.id.etCodigoEmpresa);
        tvMinCaracteres = findViewById(R.id.tvMinCaracteres);
        tvEstadoConvenio = findViewById(R.id.tvEstadoConvenio);
        tvAvisoPrivacidad = findViewById(R.id.tvAvisoPrivacidad);
        rgTipoPerfil = findViewById(R.id.rgTipoPerfil);
        rbPerfilParticular = findViewById(R.id.rbPerfilParticular);
        rbPerfilEmpleado = findViewById(R.id.rbPerfilEmpleado);
        layoutConvenioEstado = findViewById(R.id.layoutConvenioEstado);
        cbPrivacidad = findViewById(R.id.cbPrivacidad);
        btnRegistrarse = findViewById(R.id.btnRegistrarse);

        btnBackRegistro.setOnClickListener(v -> volverALogin());
        formatearTextoPrivacidad();
        configurarValidacionPassword();
        configurarSelectorPerfil();
        configurarValidacionCodigoEmpresa();

        btnRegistrarse.setOnClickListener(v -> registrarUsuario());
    }

    private void formatearTextoPrivacidad() {
        String texto = "Acepto el aviso de privacidad y el tratamiento protegido de mis datos.";
        SpannableString spannable = new SpannableString(texto);
        int inicio = texto.indexOf("aviso de privacidad");
        int fin = inicio + "aviso de privacidad".length();
        if (inicio >= 0) {
            spannable.setSpan(new StyleSpan(Typeface.BOLD), inicio, fin, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            spannable.setSpan(new UnderlineSpan(), inicio, fin, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        tvAvisoPrivacidad.setText(spannable);
        tvAvisoPrivacidad.setOnClickListener(v ->
                Toast.makeText(this, "Tus datos personales se gestionan bajo políticas de confidencialidad.", Toast.LENGTH_SHORT).show()
        );
    }

    private void configurarValidacionPassword() {
        etPasswordRegistro.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                boolean cumple = s != null && s.length() >= 8;
                tvMinCaracteres.setText((cumple ? "✓ " : "• ") + "Mínimo 8 caracteres");
                tvMinCaracteres.setTextColor(ContextCompat.getColor(
                        RegistroActivity.this,
                        cumple ? R.color.calma_login_link : R.color.text_secondary
                ));
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void configurarSelectorPerfil() {
        actualizarEstilosPerfil(R.id.rbPerfilEmpleado);
        rgTipoPerfil.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbPerfilParticular) {
                tipoPerfilSeleccionado = "Particular";
            } else {
                tipoPerfilSeleccionado = "Empleado";
            }
            actualizarEstilosPerfil(checkedId);
        });
    }

    private void actualizarEstilosPerfil(int checkedId) {
        RadioButton[] botones = {rbPerfilParticular, rbPerfilEmpleado};
        for (RadioButton rb : botones) {
            boolean seleccionado = rb.getId() == checkedId;
            rb.setTypeface(null, seleccionado ? Typeface.BOLD : Typeface.NORMAL);
            rb.setTextColor(ContextCompat.getColor(
                    this,
                    seleccionado ? R.color.text_dark : R.color.text_secondary
            ));
        }
    }

    private void configurarValidacionCodigoEmpresa() {
        etCodigoEmpresa.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                evaluarCodigoEmpresa(s != null ? s.toString().trim() : "");
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void evaluarCodigoEmpresa(String codigo) {
        if (codigo.isEmpty()) {
            convenioValido = false;
            nombreEmpresaConvenio = "";
            layoutConvenioEstado.setVisibility(View.GONE);
            return;
        }

        layoutConvenioEstado.setVisibility(View.VISIBLE);
        if ("ALTA-2048".equalsIgnoreCase(codigo)) {
            convenioValido = true;
            nombreEmpresaConvenio = "Textiles Altamira";
            tvEstadoConvenio.setText("✓ Convenio activo · Textiles Altamira");
            tvEstadoConvenio.setTextColor(ContextCompat.getColor(this, R.color.calma_login_link));
        } else {
            convenioValido = false;
            nombreEmpresaConvenio = "";
            tvEstadoConvenio.setText("! Código no reconocido · Puedes continuar como Particular");
            tvEstadoConvenio.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        }
    }

    private void registrarUsuario() {
        final String nombre = etNombre.getText().toString().trim();
        final String email = etEmailRegistro.getText().toString().trim();
        final String password = etPasswordRegistro.getText().toString().trim();
        final String codigoIngresado = etCodigoEmpresa.getText().toString().trim();
        final boolean aceptoPrivacidad = cbPrivacidad.isChecked();

        if (TextUtils.isEmpty(nombre) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Por favor, completa todos los campos.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Por favor, ingresa un correo electrónico válido.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 8) {
            Toast.makeText(this, "La contraseña debe tener al menos 8 caracteres.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!aceptoPrivacidad) {
            Toast.makeText(this, "Debes aceptar el aviso de privacidad para crear tu cuenta.", Toast.LENGTH_SHORT).show();
            return;
        }

        final String perfilFinal = (!TextUtils.isEmpty(codigoIngresado) && !convenioValido)
                ? "Particular"
                : tipoPerfilSeleccionado;
        final String codigoFinal = convenioValido ? codigoIngresado.toUpperCase() : "";

        executorService.execute(() -> {
            UsuarioDao usuarioDao = db.usuarioDao();
            Usuario existente = usuarioDao.findByUsername(nombre);

            if (existente != null) {
                runOnUiThread(() ->
                        Toast.makeText(this, "El usuario ya existe.", Toast.LENGTH_SHORT).show());
            } else {
                Usuario nuevo = new Usuario(
                        nombre,
                        email,
                        password,
                        perfilFinal,
                        codigoFinal,
                        aceptoPrivacidad
                );
                long id = usuarioDao.insert(nuevo);

                runOnUiThread(() -> {
                    if (id > 0) {
                        String mensaje = convenioValido
                                ? "Convenio activo · " + nombreEmpresaConvenio + ". Cuenta creada."
                                : "Registro exitoso";
                        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
                        volverALogin();
                    } else {
                        Toast.makeText(this, "Error al registrar.", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private void volverALogin() {
        Intent intent = new Intent(this, loginActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}