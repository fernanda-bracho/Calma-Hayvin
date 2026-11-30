package com.example.calmafinal;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class CitaConfirmadaActivity extends AppCompatActivity {

    private String psicologo = "Psic. Laura Méndez";
    private String fecha = "Mar 24";
    private String hora = "16:00";
    private String folio = "CAL-10001";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cita_confirmada);

        String extraPsicologo = getIntent().getStringExtra("psicologo");
        String extraFecha = getIntent().getStringExtra("fecha");
        String extraHora = getIntent().getStringExtra("hora");
        String extraFolio = getIntent().getStringExtra("folio");

        if (extraPsicologo != null && !extraPsicologo.trim().isEmpty()) {
            psicologo = extraPsicologo.trim();
        }
        if (extraFecha != null && !extraFecha.trim().isEmpty()) {
            fecha = extraFecha.trim();
        }
        if (extraHora != null && !extraHora.trim().isEmpty()) {
            hora = extraHora.trim();
        }
        if (extraFolio != null && !extraFolio.trim().isEmpty()) {
            folio = extraFolio.trim();
        }

        TextView tvCompPsicologa = findViewById(R.id.tvCompPsicologa);
        TextView tvCompFechaHora = findViewById(R.id.tvCompFechaHora);
        TextView tvCompDuracion = findViewById(R.id.tvCompDuracion);
        TextView tvCompModalidad = findViewById(R.id.tvCompModalidad);
        TextView tvCompCosto = findViewById(R.id.tvCompCosto);
        TextView tvCompFolio = findViewById(R.id.tvCompFolio);

        tvCompPsicologa.setText(psicologo);
        tvCompFechaHora.setText(fecha + " · " + hora);
        tvCompDuracion.setText("50 min");
        tvCompModalidad.setText("Videollamada");
        tvCompCosto.setText("$0.00 · convenio Textiles Altamira");
        tvCompFolio.setText(folio);

        ImageButton btnCerrar = findViewById(R.id.btnCerrarComprobante);
        androidx.appcompat.widget.AppCompatButton btnSos = findViewById(R.id.btnSosComprobante);
        Button btnCambiarCancelar = findViewById(R.id.btnCambiarCancelarCita);
        Button btnVolverInicio = findViewById(R.id.btnVolverInicioComprobante);

        btnCerrar.setOnClickListener(v -> irAInicio());
        btnVolverInicio.setOnClickListener(v -> irAInicio());

        btnSos.setOnClickListener(v ->
                startActivity(new Intent(this, EmergencyActivity.class)));

        btnCambiarCancelar.setOnClickListener(v -> mostrarOpcionesCambiarCancelar());
    }

    private void mostrarOpcionesCambiarCancelar() {
        new AlertDialog.Builder(this)
                .setTitle("Gestionar cita")
                .setMessage("Folio " + folio + " · " + fecha + " a las " + hora)
                .setPositiveButton("Cambiar cita", (d, w) -> {
                    Intent intent = new Intent(this, AppointmentActivity.class);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancelar cita", (d, w) -> cancelarUltimaCita())
                .setNeutralButton("Cerrar", null)
                .show();
    }

    private void cancelarUltimaCita() {
        SharedPreferences prefs = getSharedPreferences("calma_citas_prefs", MODE_PRIVATE);
        String jsonStr = prefs.getString("citas_agendadas_json", "[]");
        try {
            JSONArray array = new JSONArray(jsonStr);
            if (array.length() > 0) {
                JSONArray nuevoArray = new JSONArray();
                for (int i = 0; i < array.length() - 1; i++) {
                    nuevoArray.put(array.getJSONObject(i));
                }
                prefs.edit().putString("citas_agendadas_json", nuevoArray.toString()).apply();
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        Toast.makeText(this, "Cita cancelada", Toast.LENGTH_SHORT).show();
        irAInicio();
    }

    private void irAInicio() {
        Intent intent = new Intent(this, homeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}