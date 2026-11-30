package com.example.calmafinal;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Locale;

public class AppointmentActivity extends AppCompatActivity {

    private static final int VALOR_CONSULTA_PARTICULAR = 50000;

    private LinearLayout cardPsicologo1, cardPsicologo2;
    private TextView tvCheckPsicologo1, tvCheckPsicologo2, tvEstadoCitasGuardadas;
    private Button btnFecha1, btnFecha2, btnFecha3, btnFecha4;
    private Button btnHora1, btnHora2, btnHora3, btnHora4;
    private Button btnConfirmarCita;

    private String psicologoSeleccionado = "Psic. Laura Méndez (Ansiedad y estrés laboral)";
    private String fechaSeleccionada = "Mar 24";
    private String horaSeleccionada = "16:00";
    private boolean pagoValidadoEnSesion = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointment);

        pagoValidadoEnSesion = getIntent().getBooleanExtra("pagoAprobado", false);

        cardPsicologo1 = findViewById(R.id.cardPsicologo1);
        cardPsicologo2 = findViewById(R.id.cardPsicologo2);
        tvCheckPsicologo1 = findViewById(R.id.tvCheckPsicologo1);
        tvCheckPsicologo2 = findViewById(R.id.tvCheckPsicologo2);
        tvEstadoCitasGuardadas = findViewById(R.id.tvEstadoCitasGuardadas);

        btnFecha1 = findViewById(R.id.btnFecha1);
        btnFecha2 = findViewById(R.id.btnFecha2);
        btnFecha3 = findViewById(R.id.btnFecha3);
        btnFecha4 = findViewById(R.id.btnFecha4);

        btnHora1 = findViewById(R.id.btnHora1);
        btnHora2 = findViewById(R.id.btnHora2);
        btnHora3 = findViewById(R.id.btnHora3);
        btnHora4 = findViewById(R.id.btnHora4);

        btnConfirmarCita = findViewById(R.id.btnConfirmarCita);
        TextView btnWhatsappCita = findViewById(R.id.btnWhatsappCita);

        ImageButton btnBackCita = findViewById(R.id.btnBackCita);
        androidx.appcompat.widget.AppCompatButton btnSosCita = findViewById(R.id.btnSosCita);

        LinearLayout navInicioCita = findViewById(R.id.navInicioCita);
        LinearLayout navRespirarCita = findViewById(R.id.navRespirarCita);
        LinearLayout navAudiosCita = findViewById(R.id.navAudiosCita);
        LinearLayout navRegistroCita = findViewById(R.id.navRegistroCita);

        btnBackCita.setOnClickListener(v -> finish());
        navInicioCita.setOnClickListener(v -> finish());

        btnSosCita.setOnClickListener(v ->
                startActivity(new Intent(this, EmergencyActivity.class)));

        navRespirarCita.setOnClickListener(v ->
                startActivity(new Intent(this, RespiracionActivity.class)));

        navAudiosCita.setOnClickListener(v ->
                startActivity(new Intent(this, MusicaActivity.class)));

        navRegistroCita.setOnClickListener(v ->
                startActivity(new Intent(this, RegistroDiarioActivity.class)));

        cardPsicologo1.setOnClickListener(v -> seleccionarPsicologo(1));
        cardPsicologo2.setOnClickListener(v -> seleccionarPsicologo(2));

        btnFecha1.setOnClickListener(v -> seleccionarFecha(btnFecha1));
        btnFecha2.setOnClickListener(v -> seleccionarFecha(btnFecha2));
        btnFecha3.setOnClickListener(v -> seleccionarFecha(btnFecha3));
        btnFecha4.setOnClickListener(v -> seleccionarFecha(btnFecha4));

        btnHora1.setOnClickListener(v -> seleccionarHora(btnHora1));
        btnHora2.setOnClickListener(v -> seleccionarHora(btnHora2));
        btnHora3.setOnClickListener(v -> seleccionarHora(btnHora3));
        btnHora4.setOnClickListener(v -> seleccionarHora(btnHora4));

        btnConfirmarCita.setOnClickListener(v -> intentarConfirmarCita());

        btnWhatsappCita.setOnClickListener(v -> {
            Intent intentWa = new Intent(this, PreviewWhatsAppActivity.class);
            intentWa.putExtra("psicologoSeleccionado", psicologoSeleccionado);
            startActivity(intentWa);
        });

        actualizarUiPsicologo(1);
        actualizarEstadoBotonParticular();
        actualizarResumenCitasGuardadas();
    }

    private boolean esUsuarioParticular() {
        String perfil = getIntent().getStringExtra("tipoPerfil");
        String codigo = getIntent().getStringExtra("codigoEmpresa");

        if ((perfil == null || perfil.trim().isEmpty()) || (codigo == null || codigo.trim().isEmpty())) {
            SharedPreferences sesionPrefs = getSharedPreferences("calma_sesion_prefs", MODE_PRIVATE);
            if (perfil == null || perfil.trim().isEmpty()) {
                perfil = sesionPrefs.getString("tipoPerfil", "");
            }
            if (codigo == null || codigo.trim().isEmpty()) {
                codigo = sesionPrefs.getString("codigoEmpresa", "");
            }
        }

        if (codigo != null && !codigo.trim().isEmpty()) {
            return false;
        }

        if (perfil != null && !perfil.trim().isEmpty()) {
            String p = perfil.trim().toLowerCase(Locale.ROOT);
            if (p.contains("empleado") || p.contains("empresa") || p.contains("convenio")) {
                return false;
            }
            return true;
        }

        return false;
    }

    private boolean requierePagoParticular() {
        return esUsuarioParticular() && !pagoValidadoEnSesion;
    }

    private void actualizarEstadoBotonParticular() {
        if (requierePagoParticular()) {
            btnConfirmarCita.setText("Pagar $50.000 con tarjeta y confirmar");
        } else {
            btnConfirmarCita.setText("Confirmar cita");
        }
    }

    private void intentarConfirmarCita() {
        if (requierePagoParticular()) {
            mostrarDialogoPagoTarjeta();
        } else {
            confirmarYGuardarCita();
        }
    }

    private void mostrarDialogoPagoTarjeta() {
        LinearLayout contenedor = new LinearLayout(this);
        contenedor.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        contenedor.setPadding(pad, pad / 2, pad, 0);

        TextView tvInfo = new TextView(this);
        tvInfo.setText("Servicio habilitado sin costo solo para empresa.\nValor consulta particular: $50.000 COP");
        tvInfo.setTextColor(Color.parseColor("#0F4C3A"));
        tvInfo.setTextSize(13f);
        tvInfo.setTypeface(null, Typeface.BOLD);
        tvInfo.setPadding(0, 0, 0, pad / 2);

        EditText etNumeroTarjeta = new EditText(this);
        etNumeroTarjeta.setHint("Número de tarjeta (16 dígitos)");
        etNumeroTarjeta.setInputType(InputType.TYPE_CLASS_NUMBER);

        EditText etTitular = new EditText(this);
        etTitular.setHint("Nombre del titular");
        etTitular.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);

        LinearLayout filaSeguridad = new LinearLayout(this);
        filaSeguridad.setOrientation(LinearLayout.HORIZONTAL);

        EditText etVence = new EditText(this);
        etVence.setHint("MM/AA");
        etVence.setInputType(InputType.TYPE_CLASS_DATETIME);
        etVence.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        EditText etCvv = new EditText(this);
        etCvv.setHint("CVV");
        etCvv.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        etCvv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        filaSeguridad.addView(etVence);
        filaSeguridad.addView(etCvv);

        contenedor.addView(tvInfo);
        contenedor.addView(etNumeroTarjeta);
        contenedor.addView(etTitular);
        contenedor.addView(filaSeguridad);

        new AlertDialog.Builder(this)
                .setTitle("Pago con tarjeta de crédito ($50.000)")
                .setView(contenedor)
                .setPositiveButton("Pagar y agendar", (dialog, which) -> {
                    String tarjeta = etNumeroTarjeta.getText().toString().replaceAll("\\s+", "");
                    String titular = etTitular.getText().toString().trim();
                    String vence = etVence.getText().toString().trim();
                    String cvv = etCvv.getText().toString().trim();

                    if (tarjeta.length() < 13 || titular.isEmpty() || vence.length() < 4 || cvv.length() < 3) {
                        Toast.makeText(this, "Ingresa datos válidos de tarjeta para continuar.", Toast.LENGTH_LONG).show();
                        return;
                    }

                    pagoValidadoEnSesion = true;
                    getSharedPreferences("calma_citas_prefs", MODE_PRIVATE)
                            .edit()
                            .putBoolean("pago_particular_aprobado", true)
                            .putInt("valor_consulta_particular", VALOR_CONSULTA_PARTICULAR)
                            .apply();

                    actualizarEstadoBotonParticular();
                    Toast.makeText(this, "Pago de $50.000 aprobado.", Toast.LENGTH_SHORT).show();
                    confirmarYGuardarCita();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void seleccionarPsicologo(int opcion) {
        if (opcion == 1) {
            psicologoSeleccionado = "Psic. Laura Méndez (Ansiedad y estrés laboral)";
        } else {
            psicologoSeleccionado = "Psic. Diego Ramírez (Orientación emocional)";
        }
        actualizarUiPsicologo(opcion);
    }

    private void actualizarUiPsicologo(int opcion) {
        boolean esUno = (opcion == 1);
        tvCheckPsicologo1.setText(esUno ? "◉" : "○");
        tvCheckPsicologo1.setTextColor(Color.parseColor(esUno ? "#0F4C3A" : "#555555"));

        tvCheckPsicologo2.setText(!esUno ? "◉" : "○");
        tvCheckPsicologo2.setTextColor(Color.parseColor(!esUno ? "#0F4C3A" : "#555555"));
    }

    private void seleccionarFecha(Button botonActivo) {
        fechaSeleccionada = botonActivo.getText().toString().trim();
        Button[] todos = new Button[]{btnFecha1, btnFecha2, btnFecha3, btnFecha4};
        for (Button b : todos) {
            boolean activo = (b == botonActivo);
            b.setBackgroundResource(activo ? R.drawable.bg_btn_primary_calma : R.drawable.bg_card_calma);
            b.setTextColor(Color.parseColor(activo ? "#FFFFFF" : "#000000"));
        }
    }

    private void seleccionarHora(Button botonActivo) {
        horaSeleccionada = botonActivo.getText().toString().trim();
        Button[] todos = new Button[]{btnHora1, btnHora2, btnHora3, btnHora4};
        for (Button b : todos) {
            boolean activo = (b == botonActivo);
            b.setBackgroundResource(activo ? R.drawable.bg_btn_primary_calma : R.drawable.bg_card_calma);
            b.setTextColor(Color.parseColor(activo ? "#FFFFFF" : "#000000"));
        }
    }

    private void confirmarYGuardarCita() {
        SharedPreferences prefs = getSharedPreferences("calma_citas_prefs", MODE_PRIVATE);
        String jsonStr = prefs.getString("citas_agendadas_json", "[]");
        JSONArray array;
        try {
            array = new JSONArray(jsonStr);
        } catch (JSONException e) {
            array = new JSONArray();
        }

        String folioGenerado = "CAL-" + (10000 + array.length() + 1);
        boolean esParticular = esUsuarioParticular();
        String costoTexto = esParticular
                ? "$50.000 · particular (tarjeta)"
                : "$0.00 · convenio Textiles Altamira";

        JSONObject nuevaCita = new JSONObject();
        try {
            nuevaCita.put("psicologo", psicologoSeleccionado);
            nuevaCita.put("fecha", fechaSeleccionada);
            nuevaCita.put("hora", horaSeleccionada);
            nuevaCita.put("costo", costoTexto);
            nuevaCita.put("folio", folioGenerado);
            array.put(nuevaCita);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        prefs.edit().putString("citas_agendadas_json", array.toString()).apply();
        actualizarResumenCitasGuardadas();

        String mensajeToast = esParticular
                ? "Cita agendada ($50.000 · " + folioGenerado + ")"
                : "Cita agendada sin costo (" + folioGenerado + ")";
        Toast.makeText(this, mensajeToast, Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, CitaConfirmadaActivity.class);
        intent.putExtra("psicologo", psicologoSeleccionado);
        intent.putExtra("fecha", fechaSeleccionada);
        intent.putExtra("hora", horaSeleccionada);
        intent.putExtra("folio", folioGenerado);
        startActivity(intent);
        finish();
    }

    private void actualizarResumenCitasGuardadas() {
        SharedPreferences prefs = getSharedPreferences("calma_citas_prefs", MODE_PRIVATE);
        String jsonStr = prefs.getString("citas_agendadas_json", "[]");
        try {
            JSONArray array = new JSONArray(jsonStr);
            int total = array.length();
            if (total == 0) {
                tvEstadoCitasGuardadas.setText("Citas agendadas: 0");
            } else {
                JSONObject ultima = array.getJSONObject(total - 1);
                tvEstadoCitasGuardadas.setText("Citas agendadas: " + total
                        + " · Última: " + ultima.optString("fecha", "")
                        + " a las " + ultima.optString("hora", "")
                        + " (" + ultima.optString("psicologo", "") + ")");
            }
        } catch (JSONException e) {
            tvEstadoCitasGuardadas.setText("Citas agendadas: 0");
        }
    }
}