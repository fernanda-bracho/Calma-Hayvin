package com.example.calmafinal;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class MusicaActivity extends AppCompatActivity {

    private static final String PIXABAY_URL = "https://pixabay.com/es/sound-effects/search/relajante/";

    private static class PistaAudio {
        final String titulo;
        final String categoria;
        final String duracion;

        PistaAudio(String titulo, String categoria, String duracion) {
            this.titulo = titulo;
            this.categoria = categoria;
            this.duracion = duracion;
        }
    }

    private final List<PistaAudio> todasLasPistas = new ArrayList<>();
    private LinearLayout contenedorListaPistas;
    private TextView tvSonandoTitulo;
    private Button btnPlayPauseMini;
    private Button btnFiltroTodos, btnFiltroNaturaleza, btnFiltroLluvia, btnFiltroInstrumental;

    private String categoriaActiva = "Todos";
    private int indicePistaActiva = 1;
    private boolean estaReproduciendo = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_musica);

        cargarCatalogoPistas();

        contenedorListaPistas = findViewById(R.id.contenedorListaPistas);
        tvSonandoTitulo = findViewById(R.id.tvSonandoTitulo);
        btnPlayPauseMini = findViewById(R.id.btnPlayPauseMini);

        btnFiltroTodos = findViewById(R.id.btnFiltroTodos);
        btnFiltroNaturaleza = findViewById(R.id.btnFiltroNaturaleza);
        btnFiltroLluvia = findViewById(R.id.btnFiltroLluvia);
        btnFiltroInstrumental = findViewById(R.id.btnFiltroInstrumental);

        ImageButton btnBackMusica = findViewById(R.id.btnBackMusica);
        androidx.appcompat.widget.AppCompatButton btnSosMusica = findViewById(R.id.btnSosMusica);
        Button btnIrPixabay = findViewById(R.id.btn_ir_youtube);

        LinearLayout navInicioAudios = findViewById(R.id.navInicioAudios);
        LinearLayout navRespirarAudios = findViewById(R.id.navRespirarAudios);
        LinearLayout navRegistroAudios = findViewById(R.id.navRegistroAudios);

        btnFiltroTodos.setOnClickListener(v -> cambiarCategoria("Todos"));
        btnFiltroNaturaleza.setOnClickListener(v -> cambiarCategoria("Naturaleza"));
        btnFiltroLluvia.setOnClickListener(v -> cambiarCategoria("Lluvia"));
        btnFiltroInstrumental.setOnClickListener(v -> cambiarCategoria("Instrumental"));

        btnIrPixabay.setOnClickListener(v -> mostrarAdvertenciaSalida());

        btnPlayPauseMini.setOnClickListener(v -> {
            estaReproduciendo = !estaReproduciendo;
            actualizarEstadoReproductor();
            renderizarListaPistas();
        });

        btnBackMusica.setOnClickListener(v -> finish());
        navInicioAudios.setOnClickListener(v -> finish());

        btnSosMusica.setOnClickListener(v ->
                startActivity(new Intent(this, EmergencyActivity.class)));

        navRespirarAudios.setOnClickListener(v ->
                startActivity(new Intent(this, RespiracionActivity.class)));

        navRegistroAudios.setOnClickListener(v ->
                startActivity(new Intent(this, RegistroDiarioActivity.class)));

        actualizarEstilosFiltros();
        actualizarEstadoReproductor();
        renderizarListaPistas();
    }

    private void cargarCatalogoPistas() {
        todasLasPistas.add(new PistaAudio("Bosque al amanecer", "Naturaleza", "10:00"));
        todasLasPistas.add(new PistaAudio("Lluvia en la ventana", "Lluvia", "15:00"));
        todasLasPistas.add(new PistaAudio("Piano para respirar", "Instrumental", "08:00"));
        todasLasPistas.add(new PistaAudio("Olas en calma", "Naturaleza", "12:00"));
        todasLasPistas.add(new PistaAudio("Tormenta lejana", "Lluvia", "20:00"));
        todasLasPistas.add(new PistaAudio("Cuerdas suaves", "Instrumental", "09:30"));
    }

    private void cambiarCategoria(String categoria) {
        categoriaActiva = categoria;
        actualizarEstilosFiltros();
        renderizarListaPistas();
    }

    private void actualizarEstilosFiltros() {
        Button[] botones = {btnFiltroTodos, btnFiltroNaturaleza, btnFiltroLluvia, btnFiltroInstrumental};
        String[] categorias = {"Todos", "Naturaleza", "Lluvia", "Instrumental"};

        for (int i = 0; i < botones.length; i++) {
            boolean seleccionada = categorias[i].equals(categoriaActiva);
            botones[i].setBackgroundResource(seleccionada ? R.drawable.bg_btn_primary_calma : R.drawable.bg_card_calma);
            botones[i].setTextColor(ContextCompat.getColor(
                    this,
                    seleccionada ? R.color.white : R.color.text_secondary
            ));
        }
    }

    private void renderizarListaPistas() {
        contenedorListaPistas.removeAllViews();

        float density = getResources().getDisplayMetrics().density;
        int padH = (int) (14 * density);
        int padV = (int) (12 * density);
        int marginBottom = (int) (10 * density);

        for (int i = 0; i < todasLasPistas.size(); i++) {
            PistaAudio pista = todasLasPistas.get(i);
            if (!"Todos".equals(categoriaActiva) && !pista.categoria.equalsIgnoreCase(categoriaActiva)) {
                continue;
            }

            final int indiceGlobal = i;
            boolean esActiva = (indiceGlobal == indicePistaActiva);

            LinearLayout tarjeta = new LinearLayout(this);
            tarjeta.setOrientation(LinearLayout.HORIZONTAL);
            tarjeta.setGravity(Gravity.CENTER_VERTICAL);
            tarjeta.setPadding(padH, padV, padH, padV);
            tarjeta.setBackgroundResource(esActiva ? R.drawable.bg_segment_container : R.drawable.bg_card_calma);

            LinearLayout.LayoutParams paramsTarjeta = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            paramsTarjeta.bottomMargin = marginBottom;
            tarjeta.setLayoutParams(paramsTarjeta);

            TextView iconoNota = new TextView(this);
            iconoNota.setText("🎵");
            iconoNota.setTextSize(15f);
            LinearLayout.LayoutParams paramsIcono = new LinearLayout.LayoutParams(
                    (int) (36 * density),
                    (int) (36 * density)
            );
            paramsIcono.rightMargin = (int) (12 * density);
            iconoNota.setLayoutParams(paramsIcono);
            iconoNota.setGravity(Gravity.CENTER);

            LinearLayout textos = new LinearLayout(this);
            textos.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams paramsTextos = new LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
            );
            textos.setLayoutParams(paramsTextos);

            TextView tvTitulo = new TextView(this);
            tvTitulo.setText(pista.titulo);
            tvTitulo.setTextSize(14f);
            tvTitulo.setTypeface(null, Typeface.BOLD);
            tvTitulo.setTextColor(ContextCompat.getColor(
                    this,
                    esActiva ? R.color.calma_login_link : R.color.text_dark
            ));

            TextView tvSub = new TextView(this);
            tvSub.setText(pista.categoria + " · " + pista.duracion);
            tvSub.setTextSize(12f);
            tvSub.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));

            textos.addView(tvTitulo);
            textos.addView(tvSub);

            TextView btnAccionPista = new TextView(this);
            boolean mostrandoPausa = esActiva && estaReproduciendo;
            btnAccionPista.setText(mostrandoPausa ? "⏸" : "▶");
            btnAccionPista.setTextSize(14f);
            btnAccionPista.setGravity(Gravity.CENTER);
            btnAccionPista.setTextColor(ContextCompat.getColor(
                    this,
                    mostrandoPausa ? R.color.white : R.color.calma_login_link
            ));
            int tamBoton = (int) (34 * density);
            btnAccionPista.setLayoutParams(new LinearLayout.LayoutParams(tamBoton, tamBoton));
            btnAccionPista.setBackgroundResource(
                    mostrandoPausa ? R.drawable.bg_btn_primary_calma : R.drawable.bg_card_calma
            );

            View.OnClickListener alSeleccionar = v -> {
                if (indicePistaActiva == indiceGlobal) {
                    estaReproduciendo = !estaReproduciendo;
                } else {
                    indicePistaActiva = indiceGlobal;
                    estaReproduciendo = true;
                }
                actualizarEstadoReproductor();
                renderizarListaPistas();
            };

            tarjeta.setOnClickListener(alSeleccionar);
            btnAccionPista.setOnClickListener(alSeleccionar);

            tarjeta.addView(iconoNota);
            tarjeta.addView(textos);
            tarjeta.addView(btnAccionPista);

            contenedorListaPistas.addView(tarjeta);
        }
    }

    private void actualizarEstadoReproductor() {
        PistaAudio actual = todasLasPistas.get(indicePistaActiva);
        String prefijo = estaReproduciendo ? "Sonando: " : "Pausado: ";
        tvSonandoTitulo.setText(prefijo + actual.titulo);
        btnPlayPauseMini.setText(estaReproduciendo ? "⏸" : "▶");
    }

    private void mostrarAdvertenciaSalida() {
        new AlertDialog.Builder(MusicaActivity.this)
                .setTitle("🎵 Saliendo de CALMA+")
                .setMessage("Estás a punto de salir de la aplicación para abrir una fuente externa de sonidos relajantes en Pixabay. ¿Deseas continuar?")
                .setPositiveButton("Sí, continuar", (dialog, which) -> openMusicSource())
                .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void openMusicSource() {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(Uri.parse(PIXABAY_URL));

        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "No se pudo abrir la aplicación externa.", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }
}