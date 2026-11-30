package com.example.calmafinal;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RegistroDiarioActivity extends AppCompatActivity {

    private int estadoAnimo = 0;      // 1 a 5 (0 = sin seleccionar)
    private int nivelTension = 0;     // 1 a 5
    private int calidadDescanso = 0;  // 1 a 5

    private boolean sensCabeza = false;
    private boolean sensTension = false;
    private boolean sensCansancio = false;
    private boolean sensNinguna = false;

    private boolean hayCambiosSinGuardar = false;

    private Button[] btnsAnimo;
    private Button[] btnsTension;
    private Button[] btnsDescanso;

    private Button btnSensCabeza, btnSensTension, btnSensCansancio, btnSensNinguna;
    private EditText etNotasRegistro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro_diario);

        TextView tvSubtitulo = findViewById(R.id.tvSubtituloRegistro);
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE d 'de' MMMM", new Locale("es", "ES"));
        String fechaHoy = sdf.format(new Date());
        if (!fechaHoy.isEmpty()) {
            fechaHoy = fechaHoy.substring(0, 1).toUpperCase(new Locale("es", "ES")) + fechaHoy.substring(1);
        }
        tvSubtitulo.setText("Hoy, " + fechaHoy + " · menos de 1 minuto");

        btnsAnimo = new Button[]{
                findViewById(R.id.btnAnimo1),
                findViewById(R.id.btnAnimo2),
                findViewById(R.id.btnAnimo3),
                findViewById(R.id.btnAnimo4),
                findViewById(R.id.btnAnimo5)
        };

        btnsTension = new Button[]{
                findViewById(R.id.btnTension1),
                findViewById(R.id.btnTension2),
                findViewById(R.id.btnTension3),
                findViewById(R.id.btnTension4),
                findViewById(R.id.btnTension5)
        };

        btnsDescanso = new Button[]{
                findViewById(R.id.btnDescanso1),
                findViewById(R.id.btnDescanso2),
                findViewById(R.id.btnDescanso3),
                findViewById(R.id.btnDescanso4),
                findViewById(R.id.btnDescanso5)
        };

        for (int i = 0; i < 5; i++) {
            final int valor = i + 1;
            btnsAnimo[i].setOnClickListener(v -> {
                estadoAnimo = valor;
                hayCambiosSinGuardar = true;
                pintarEscala(btnsAnimo, estadoAnimo);
            });

            btnsTension[i].setOnClickListener(v -> {
                nivelTension = valor;
                hayCambiosSinGuardar = true;
                pintarEscala(btnsTension, nivelTension);
            });

            btnsDescanso[i].setOnClickListener(v -> {
                calidadDescanso = valor;
                hayCambiosSinGuardar = true;
                pintarEscala(btnsDescanso, calidadDescanso);
            });
        }

        btnSensCabeza = findViewById(R.id.btnSensCabeza);
        btnSensTension = findViewById(R.id.btnSensTension);
        btnSensCansancio = findViewById(R.id.btnSensCansancio);
        btnSensNinguna = findViewById(R.id.btnSensNinguna);
        etNotasRegistro = findViewById(R.id.etNotasRegistro);

        btnSensCabeza.setOnClickListener(v -> {
            sensNinguna = false;
            sensCabeza = !sensCabeza;
            hayCambiosSinGuardar = true;
            pintarSensaciones();
        });

        btnSensTension.setOnClickListener(v -> {
            sensNinguna = false;
            sensTension = !sensTension;
            hayCambiosSinGuardar = true;
            pintarSensaciones();
        });

        btnSensCansancio.setOnClickListener(v -> {
            sensNinguna = false;
            sensCansancio = !sensCansancio;
            hayCambiosSinGuardar = true;
            pintarSensaciones();
        });

        btnSensNinguna.setOnClickListener(v -> {
            sensNinguna = !sensNinguna;
            if (sensNinguna) {
                sensCabeza = false;
                sensTension = false;
                sensCansancio = false;
            }
            hayCambiosSinGuardar = true;
            pintarSensaciones();
        });

        etNotasRegistro.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                hayCambiosSinGuardar = true;
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        Button btnGuardarRegistro = findViewById(R.id.btnGuardarRegistro);
        btnGuardarRegistro.setOnClickListener(v -> validarYGuardar());

        ImageButton btnBackRegistro = findViewById(R.id.btnBackRegistro);
        androidx.appcompat.widget.AppCompatButton btnSosRegistro = findViewById(R.id.btnSosRegistro);

        LinearLayout navInicioReg = findViewById(R.id.navInicioReg);
        LinearLayout navRespirarReg = findViewById(R.id.navRespirarReg);
        LinearLayout navAudiosReg = findViewById(R.id.navAudiosReg);

        btnBackRegistro.setOnClickListener(v -> confirmarSalidaSiHayCambios(() -> finish()));
        navInicioReg.setOnClickListener(v -> confirmarSalidaSiHayCambios(() -> finish()));

        btnSosRegistro.setOnClickListener(v ->
                startActivity(new Intent(this, EmergencyActivity.class)));

        navRespirarReg.setOnClickListener(v -> confirmarSalidaSiHayCambios(() ->
                startActivity(new Intent(this, RespiracionActivity.class))));

        navAudiosReg.setOnClickListener(v -> confirmarSalidaSiHayCambios(() ->
                startActivity(new Intent(this, MusicaActivity.class))));

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                confirmarSalidaSiHayCambios(() -> finish());
            }
        });
    }

    private void pintarEscala(Button[] grupo, int seleccionado) {
        for (int i = 0; i < grupo.length; i++) {
            boolean activo = (i + 1) == seleccionado;
            grupo[i].setBackgroundResource(activo ? R.drawable.bg_btn_primary_calma : R.drawable.bg_scale_circle);
            grupo[i].setTextColor(ContextCompat.getColor(
                    this,
                    activo ? R.color.white : R.color.text_dark
            ));
        }
    }

    private void pintarSensaciones() {
        estilizarChip(btnSensCabeza, sensCabeza);
        estilizarChip(btnSensTension, sensTension);
        estilizarChip(btnSensCansancio, sensCansancio);
        estilizarChip(btnSensNinguna, sensNinguna);
    }

    private void estilizarChip(Button chip, boolean activo) {
        chip.setBackgroundResource(activo ? R.drawable.bg_btn_primary_calma : R.drawable.bg_card_calma);
        chip.setTextColor(ContextCompat.getColor(
                this,
                activo ? R.color.white : R.color.text_dark
        ));
    }

    private void validarYGuardar() {
        List<String> faltantes = new ArrayList<>();
        if (estadoAnimo == 0) faltantes.add("Estado de ánimo");
        if (nivelTension == 0) faltantes.add("Nivel de tensión");
        if (calidadDescanso == 0) faltantes.add("Calidad del descanso");

        if (!faltantes.isEmpty()) {
            Toast.makeText(
                    this,
                    "Completa: " + String.join(", ", faltantes),
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        List<String> sensaciones = new ArrayList<>();
        if (sensCabeza) sensaciones.add("Dolor de cabeza");
        if (sensTension) sensaciones.add("Tensión muscular");
        if (sensCansancio) sensaciones.add("Cansancio");
        if (sensNinguna) sensaciones.add("Ninguna");

        String textoSensaciones = sensaciones.isEmpty() ? "Sin sensación marcada" : String.join(" · ", sensaciones);
        String notas = etNotasRegistro.getText().toString().trim();
        String fechaHora = new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(new Date());

        String resumen = "Ánimo " + estadoAnimo + "/5 · Tensión " + nivelTension + "/5 · Descanso " + calidadDescanso + "/5";
        if (!sensaciones.isEmpty()) {
            resumen += " · " + textoSensaciones;
        }

        SharedPreferences prefs = getSharedPreferences("calma_historial_prefs", MODE_PRIVATE);
        int totalRegistros = prefs.getInt("total_registros_diarios", 0) + 1;
        prefs.edit()
                .putInt("total_registros_diarios", totalRegistros)
                .putString("ultimo_registro_fecha", fechaHora)
                .putString("ultimo_registro_resumen", resumen)
                .putString("ultimo_registro_notas", notas)
                .apply();

        String jsonActual = prefs.getString("historial_registros_json", "[]");
        try {
            JSONArray array = new JSONArray(jsonActual);
            JSONObject nuevo = new JSONObject();
            nuevo.put("fecha", "Hoy · " + fechaHora);
            nuevo.put("animo", estadoAnimo);
            nuevo.put("tension", nivelTension);
            nuevo.put("descanso", calidadDescanso);
            nuevo.put("sensaciones", textoSensaciones.replace(" · ", "\n"));
            nuevo.put("notas", notas);

            JSONArray actualizado = new JSONArray();
            actualizado.put(nuevo);
            for (int i = 0; i < array.length(); i++) {
                actualizado.put(array.get(i));
            }
            prefs.edit().putString("historial_registros_json", actualizado.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }

        hayCambiosSinGuardar = false;
        Toast.makeText(this, "Registro guardado correctamente.", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, EvolucionActivity.class));
        finish();
    }

    private void confirmarSalidaSiHayCambios(Runnable accionAlSalir) {
        if (!hayCambiosSinGuardar) {
            accionAlSalir.run();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("¿Salir sin guardar?")
                .setMessage("Tienes cambios en tu registro de hoy que aún no se han guardado.")
                .setPositiveButton("Salir", (dialog, which) -> {
                    hayCambiosSinGuardar = false;
                    accionAlSalir.run();
                })
                .setNegativeButton("Seguir editando", null)
                .show();
    }
}