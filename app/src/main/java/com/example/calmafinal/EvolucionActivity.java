package com.example.calmafinal;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class EvolucionActivity extends AppCompatActivity {

    private static class ItemHistorial {
        final String fechaEtiqueta;
        final int animo;
        final int tension;
        final int descanso;
        final String sensaciones;
        final String notas;

        ItemHistorial(String fechaEtiqueta, int animo, int tension, int descanso, String sensaciones, String notas) {
            this.fechaEtiqueta = fechaEtiqueta;
            this.animo = animo;
            this.tension = tension;
            this.descanso = descanso;
            this.sensaciones = sensaciones;
            this.notas = notas;
        }
    }

    private GraficoEvolucionView graficoView;
    private TextView tvTituloGrafico, tvPromediosGrafico, tvTextoSugerencia;
    private LinearLayout cardSugerenciaRespiracion, contenedorHistorial;
    private Button btnTabSemana, btnTabMes;

    private String rangoActivo = "Semana";
    // listaHistorial se guarda en orden cronológico inverso (más reciente primero) para el historial
    private final List<ItemHistorial> listaHistorial = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_evolucion);

        FrameLayout contenedorGrafico = findViewById(R.id.contenedorGrafico);
        graficoView = new GraficoEvolucionView(this);
        contenedorGrafico.addView(graficoView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
        ));

        tvTituloGrafico = findViewById(R.id.tvTituloGrafico);
        tvPromediosGrafico = findViewById(R.id.tvPromediosGrafico);
        tvTextoSugerencia = findViewById(R.id.tvTextoSugerencia);
        cardSugerenciaRespiracion = findViewById(R.id.cardSugerenciaRespiracion);
        contenedorHistorial = findViewById(R.id.contenedorHistorial);

        btnTabSemana = findViewById(R.id.btnTabSemana);
        btnTabMes = findViewById(R.id.btnTabMes);

        Button btnIrARespiracionSug = findViewById(R.id.btnIrARespiracionSug);
        ImageButton btnBackEvolucion = findViewById(R.id.btnBackEvolucion);
        androidx.appcompat.widget.AppCompatButton btnSosEvolucion = findViewById(R.id.btnSosEvolucion);

        LinearLayout navInicioEvo = findViewById(R.id.navInicioEvo);
        LinearLayout navRespirarEvo = findViewById(R.id.navRespirarEvo);
        LinearLayout navAudiosEvo = findViewById(R.id.navAudiosEvo);
        LinearLayout navRegistroEvo = findViewById(R.id.navRegistroEvo);

        btnTabSemana.setOnClickListener(v -> cambiarRango("Semana"));
        btnTabMes.setOnClickListener(v -> cambiarRango("Mes"));

        btnIrARespiracionSug.setOnClickListener(v ->
                startActivity(new Intent(this, RespiracionActivity.class)));

        btnBackEvolucion.setOnClickListener(v -> finish());
        navInicioEvo.setOnClickListener(v -> finish());

        btnSosEvolucion.setOnClickListener(v ->
                startActivity(new Intent(this, EmergencyActivity.class)));

        navRespirarEvo.setOnClickListener(v ->
                startActivity(new Intent(this, RespiracionActivity.class)));

        navAudiosEvo.setOnClickListener(v ->
                startActivity(new Intent(this, MusicaActivity.class)));

        navRegistroEvo.setOnClickListener(v ->
                startActivity(new Intent(this, RegistroDiarioActivity.class)));

        cargarHistorial();
        renderizarTodo();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarHistorial();
        renderizarTodo();
    }

    private void cambiarRango(String rango) {
        rangoActivo = rango;
        renderizarTodo();
    }

    private void cargarHistorial() {
        listaHistorial.clear();
        SharedPreferences prefs = getSharedPreferences("calma_historial_prefs", MODE_PRIVATE);
        String jsonStr = prefs.getString("historial_registros_json", "[]");

        if (jsonStr != null && !jsonStr.isEmpty()) {
            try {
                JSONArray array = new JSONArray(jsonStr);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.getJSONObject(i);
                    listaHistorial.add(new ItemHistorial(
                            obj.optString("fecha", "Registro"),
                            obj.optInt("animo", 0),
                            obj.optInt("tension", 0),
                            obj.optInt("descanso", 0),
                            obj.optString("sensaciones", ""),
                            obj.optString("notas", "")
                    ));
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    private void renderizarTodo() {
        boolean esSemana = "Semana".equals(rangoActivo);

        btnTabSemana.setBackgroundResource(esSemana ? R.drawable.bg_card_calma : android.R.color.transparent);
        btnTabSemana.setTextColor(ContextCompat.getColor(this, esSemana ? R.color.text_dark : R.color.text_secondary));
        btnTabSemana.setTypeface(null, esSemana ? Typeface.BOLD : Typeface.NORMAL);

        btnTabMes.setBackgroundResource(!esSemana ? R.drawable.bg_card_calma : android.R.color.transparent);
        btnTabMes.setTextColor(ContextCompat.getColor(this, !esSemana ? R.color.text_dark : R.color.text_secondary));
        btnTabMes.setTypeface(null, !esSemana ? Typeface.BOLD : Typeface.NORMAL);

        int cantidadRegistros = listaHistorial.size();

        if (cantidadRegistros == 0) {
            tvTituloGrafico.setText(esSemana ? "Últimos 7 días · 0 registros" : "Últimas 4 semanas · 0 registros");
            graficoView.setDatos(new float[0], new float[0], new String[0]);
            tvPromediosGrafico.setText("— Tensión · prom. 0.0    --- Ánimo · prom. 0.0");
            cardSugerenciaRespiracion.setVisibility(View.GONE);
            renderizarHistorial();
            return;
        }

        // Orden cronológico (del más antiguo al más reciente) para dibujar el progreso
        List<ItemHistorial> cronologico = new ArrayList<>(listaHistorial);
        Collections.reverse(cronologico);

        int limite = esSemana ? Math.min(7, cronologico.size()) : Math.min(28, cronologico.size());
        List<ItemHistorial> ventana = cronologico.subList(cronologico.size() - limite, cronologico.size());

        tvTituloGrafico.setText(esSemana
                ? "Progreso (" + ventana.size() + " de 7 días)"
                : "Progreso (" + ventana.size() + " registros)");

        float[] tension = new float[ventana.size()];
        float[] animo = new float[ventana.size()];
        String[] etiquetas = new String[ventana.size()];

        for (int i = 0; i < ventana.size(); i++) {
            ItemHistorial reg = ventana.get(i);
            tension[i] = reg.tension;
            animo[i] = reg.animo;
            etiquetas[i] = "R" + (i + 1);
        }

        graficoView.setDatos(tension, animo, etiquetas);

        float promTension = calcularPromedio(tension);
        float promAnimo = calcularPromedio(animo);
        tvPromediosGrafico.setText(String.format(
                Locale.getDefault(),
                "— Tensión · prom. %.1f    --- Ánimo · prom. %.1f",
                promTension,
                promAnimo
        ));

        ItemHistorial ultimo = listaHistorial.get(0);
        boolean tensionAlta = ultimo.tension >= 4 || promTension >= 4.0f;
        cardSugerenciaRespiracion.setVisibility(tensionAlta ? View.VISIBLE : View.GONE);
        if (tensionAlta) {
            tvTextoSugerencia.setText("Tu tensión registró un nivel alto (" + ultimo.tension + "/5). ¿Probamos una respiración 4-7-8?");
        }

        renderizarHistorial();
    }

    private float calcularPromedio(float[] arr) {
        if (arr == null || arr.length == 0) return 0f;
        float suma = 0f;
        for (float v : arr) suma += v;
        return suma / arr.length;
    }

    private void renderizarHistorial() {
        contenedorHistorial.removeAllViews();
        float density = getResources().getDisplayMetrics().density;

        if (listaHistorial.isEmpty()) {
            TextView tvVacio = new TextView(this);
            tvVacio.setText("Aún no tienes registros guardados (0). Completa tu primer Registro de hoy para empezar tu historial.");
            tvVacio.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            tvVacio.setTextSize(12f);
            tvVacio.setBackgroundResource(R.drawable.bg_card_calma);
            tvVacio.setPadding((int) (14 * density), (int) (14 * density), (int) (14 * density), (int) (14 * density));
            contenedorHistorial.addView(tvVacio);
            return;
        }

        for (int i = 0; i < listaHistorial.size(); i++) {
            ItemHistorial item = listaHistorial.get(i);

            LinearLayout fila = new LinearLayout(this);
            fila.setOrientation(LinearLayout.HORIZONTAL);
            fila.setGravity(Gravity.CENTER_VERTICAL);
            fila.setBackgroundResource(R.drawable.bg_card_calma);
            fila.setPadding((int) (14 * density), (int) (12 * density), (int) (14 * density), (int) (12 * density));

            LinearLayout.LayoutParams paramsFila = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            paramsFila.bottomMargin = (int) (10 * density);
            fila.setLayoutParams(paramsFila);

            LinearLayout izquierda = new LinearLayout(this);
            izquierda.setOrientation(LinearLayout.VERTICAL);
            izquierda.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            TextView tvFecha = new TextView(this);
            tvFecha.setText(item.fechaEtiqueta);
            tvFecha.setTextColor(ContextCompat.getColor(this, R.color.text_dark));
            tvFecha.setTextSize(13f);
            tvFecha.setTypeface(null, Typeface.BOLD);

            TextView tvMetricas = new TextView(this);
            tvMetricas.setText("Ánimo " + item.animo + " · Tensión " + item.tension + " · Descanso " + item.descanso);
            tvMetricas.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            tvMetricas.setTextSize(12f);

            izquierda.addView(tvFecha);
            izquierda.addView(tvMetricas);

            if (item.notas != null && !item.notas.trim().isEmpty()) {
                TextView tvNota = new TextView(this);
                tvNota.setText("Nota: " + item.notas.trim());
                tvNota.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
                tvNota.setTextSize(11f);
                izquierda.addView(tvNota);
            }

            TextView tvSensaciones = new TextView(this);
            tvSensaciones.setText(item.sensaciones);
            tvSensaciones.setGravity(Gravity.END);
            tvSensaciones.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            tvSensaciones.setTextSize(11f);

            fila.addView(izquierda);
            fila.addView(tvSensaciones);
            contenedorHistorial.addView(fila);
        }
    }
}