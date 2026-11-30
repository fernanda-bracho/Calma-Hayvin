package com.example.calmafinal;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Set;

public class RespiracionActivity extends AppCompatActivity {

    private View circleView;
    private TextView tvInstruccion, tvSegundosFase, tvContadorCiclos, tvTiempoSesion, tvResumenTecnica;
    private Button btnIniciarCiclo, btnTerminarSesion;
    private Button btnTecnica444, btnTecnica478;
    private ImageButton btnBackRespiracion;
    private androidx.appcompat.widget.AppCompatButton btnSosRespiracion;
    private ProgressBar progressBarRespiracion;
    private LinearLayout navInicioResp, navAudiosResp, navRegistroResp;

    private AnimatorSet animatorSet;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private TextToSpeech textToSpeech;
    private boolean ttsListo = false;
    private Vibrator vibrator;

    private static final int MAX_CYCLES = 4;
    private static final float SCALE_MIN = 1.0f;
    private static final float SCALE_MAX = 1.45f;

    private String tecnicaActual = "4-7-8";
    private int segInhala = 4;
    private int segSostener1 = 7;
    private int segExhala = 8;

    private int currentCycle = 1;
    private int segundosTranscurridos = 0;
    private int segundosRestantesFase = 4;
    private String faseActual = "Inhala";

    private boolean sesionEnCurso = false;
    private boolean estaPausada = false;

    private final Runnable tickerRunnable = new Runnable() {
        @Override
        public void run() {
            if (!sesionEnCurso || estaPausada) {
                return;
            }

            segundosTranscurridos++;
            int totalDuracionSeg = getDuracionTotalSesionSegundos();
            actualizarTiempoYProgreso(totalDuracionSeg);

            if (segundosRestantesFase > 1) {
                segundosRestantesFase--;
                tvSegundosFase.setText(String.valueOf(segundosRestantesFase));
            }

            if (segundosTranscurridos >= totalDuracionSeg) {
                finalizarYGuardarSesion();
                return;
            }

            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_respiracion);

        circleView = findViewById(R.id.circleView);
        tvInstruccion = findViewById(R.id.tvInstruccion);
        tvSegundosFase = findViewById(R.id.tvSegundosFase);
        tvContadorCiclos = findViewById(R.id.tvContadorCiclos);
        tvTiempoSesion = findViewById(R.id.tvTiempoSesion);
        tvResumenTecnica = findViewById(R.id.tvResumenTecnica);
        btnIniciarCiclo = findViewById(R.id.btnIniciarCiclo);
        btnTerminarSesion = findViewById(R.id.btnTerminarSesion);
        btnTecnica444 = findViewById(R.id.btnTecnica444);
        btnTecnica478 = findViewById(R.id.btnTecnica478);
        btnBackRespiracion = findViewById(R.id.btnBackRespiracion);
        btnSosRespiracion = findViewById(R.id.btnSosRespiracion);
        progressBarRespiracion = findViewById(R.id.progressBarRespiracion);

        navInicioResp = findViewById(R.id.navInicioResp);
        navAudiosResp = findViewById(R.id.navAudiosResp);
        navRegistroResp = findViewById(R.id.navRegistroResp);

        inicializarVibrador();
        inicializarVozFemenina();

        seleccionarTecnica("4-7-8");
        resetUI();

        btnTecnica444.setOnClickListener(v -> seleccionarTecnica("4-4-4"));
        btnTecnica478.setOnClickListener(v -> seleccionarTecnica("4-7-8"));

        btnIniciarCiclo.setOnClickListener(v -> manejarBotonPrincipal());
        btnTerminarSesion.setOnClickListener(v -> confirmarSalidaOTerminar(true));

        btnBackRespiracion.setOnClickListener(v -> confirmarSalidaOTerminar(false));
        navInicioResp.setOnClickListener(v -> confirmarSalidaOTerminar(false));

        btnSosRespiracion.setOnClickListener(v ->
                startActivity(new Intent(this, EmergencyActivity.class)));

        navAudiosResp.setOnClickListener(v -> {
            detenerAnimacionYReloj();
            startActivity(new Intent(this, MusicaActivity.class));
        });

        navRegistroResp.setOnClickListener(v -> {
            detenerAnimacionYReloj();
            startActivity(new Intent(this, RegistroDiarioActivity.class));
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                confirmarSalidaOTerminar(false);
            }
        });
    }

    private void inicializarVibrador() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager vibratorManager = (VibratorManager) getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            if (vibratorManager != null) {
                vibrator = vibratorManager.getDefaultVibrator();
            }
        } else {
            @SuppressWarnings("deprecation")
            Vibrator legacyVibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            vibrator = legacyVibrator;
        }
    }

    private void inicializarVozFemenina() {
        textToSpeech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                Locale localeEs = new Locale("es", "ES");
                int resultadoIdioma = textToSpeech.setLanguage(localeEs);
                if (resultadoIdioma == TextToSpeech.LANG_MISSING_DATA || resultadoIdioma == TextToSpeech.LANG_NOT_SUPPORTED) {
                    textToSpeech.setLanguage(Locale.getDefault());
                }

                seleccionarVozFemeninaSiDisponible();
                textToSpeech.setPitch(1.08f);
                textToSpeech.setSpeechRate(0.92f);
                ttsListo = true;
            }
        });
    }

    private void seleccionarVozFemeninaSiDisponible() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP || textToSpeech == null) {
            return;
        }
        Set<Voice> voices = textToSpeech.getVoices();
        if (voices == null) return;

        Voice mejorVozFemenina = null;
        for (Voice voz : voices) {
            Locale loc = voz.getLocale();
            if (loc != null && "es".equalsIgnoreCase(loc.getLanguage())) {
                String nombreVoz = voz.getName().toLowerCase(Locale.ROOT);
                if (nombreVoz.contains("female")
                        || nombreVoz.contains("mujer")
                        || nombreVoz.contains("f0")
                        || nombreVoz.contains("es-es-x-eee")
                        || nombreVoz.contains("es-us-x-sfb")
                        || nombreVoz.contains("helena")
                        || nombreVoz.contains("sofia")
                        || nombreVoz.contains("camila")
                        || nombreVoz.contains("lucia")) {
                    mejorVozFemenina = voz;
                    break;
                }
                if (mejorVozFemenina == null) {
                    mejorVozFemenina = voz;
                }
            }
        }
        if (mejorVozFemenina != null) {
            textToSpeech.setVoice(mejorVozFemenina);
        }
    }

    private void hablarGuia(String mensaje) {
        if (ttsListo && textToSpeech != null) {
            textToSpeech.speak(mensaje, TextToSpeech.QUEUE_FLUSH, null, "guia_respiracion");
        }
    }

    private void vibrarSuave(long milisegundos, int amplitud) {
        if (vibrator == null || !vibrator.hasVibrator()) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            int ampSegura = Math.max(1, Math.min(255, amplitud));
            if (!vibrator.hasAmplitudeControl()) {
                ampSegura = VibrationEffect.DEFAULT_AMPLITUDE;
            }
            vibrator.vibrate(VibrationEffect.createOneShot(milisegundos, ampSegura));
        } else {
            @SuppressWarnings("deprecation")
            long msLegacy = milisegundos;
            vibrator.vibrate(msLegacy);
        }
    }

    private void detenerVibracion() {
        if (vibrator != null && vibrator.hasVibrator()) {
            vibrator.cancel();
        }
    }

    private void seleccionarTecnica(String tecnica) {
        if (sesionEnCurso) {
            Toast.makeText(this, "Termina o pausa la sesión actual para cambiar de técnica.", Toast.LENGTH_SHORT).show();
            return;
        }

        if ("4-4-4".equals(tecnica)) {
            tecnicaActual = "4-4-4";
            segInhala = 4;
            segSostener1 = 4;
            segExhala = 4;
            tvResumenTecnica.setText("Inhala 4 s · Sostén 4 s · Exhala 4 s");
        } else {
            tecnicaActual = "4-7-8";
            segInhala = 4;
            segSostener1 = 7;
            segExhala = 8;
            tvResumenTecnica.setText("Inhala 4 s · Sostén 7 s · Exhala 8 s");
        }

        actualizarEstilosTecnica();
        resetUI();
    }

    private void actualizarEstilosTecnica() {
        Button[] botones = {btnTecnica444, btnTecnica478};
        String[] nombres = {"4-4-4", "4-7-8"};

        for (int i = 0; i < botones.length; i++) {
            boolean activa = nombres[i].equals(tecnicaActual);
            botones[i].setBackgroundResource(activa ? R.drawable.bg_btn_primary_calma : R.drawable.bg_card_calma);
            botones[i].setTextColor(ContextCompat.getColor(
                    this,
                    activa ? R.color.white : R.color.text_secondary
            ));
        }
    }

    private void manejarBotonPrincipal() {
        if (!sesionEnCurso) {
            iniciarSesionRespiracion();
        } else if (!estaPausada) {
            pausarSesion();
        } else {
            reanudarSesion();
        }
    }

    private void iniciarSesionRespiracion() {
        sesionEnCurso = true;
        estaPausada = false;
        currentCycle = 1;
        segundosTranscurridos = 0;

        btnIniciarCiclo.setText("Pausar");
        actualizarTiempoYProgreso(getDuracionTotalSesionSegundos());
        startBreathingCycle();

        handler.removeCallbacks(tickerRunnable);
        handler.postDelayed(tickerRunnable, 1000);
    }

    private void pausarSesion() {
        estaPausada = true;
        btnIniciarCiclo.setText("Reanudar");
        handler.removeCallbacks(tickerRunnable);
        detenerVibracion();
        if (textToSpeech != null) {
            textToSpeech.stop();
        }
        if (animatorSet != null && animatorSet.isRunning()) {
            animatorSet.pause();
        }
    }

    private void reanudarSesion() {
        estaPausada = false;
        btnIniciarCiclo.setText("Pausar");
        if (animatorSet != null && animatorSet.isPaused()) {
            animatorSet.resume();
        }
        hablarGuia(faseActual);
        handler.removeCallbacks(tickerRunnable);
        handler.postDelayed(tickerRunnable, 1000);
    }

    private void activarGuiaFase(String fase, int duracionSegundos, long vibracionMs, int amplitud) {
        faseActual = fase;
        segundosRestantesFase = duracionSegundos;
        tvInstruccion.setText(faseActual);
        tvSegundosFase.setText(String.valueOf(segundosRestantesFase));
        hablarGuia(faseActual);
        vibrarSuave(vibracionMs, amplitud);
    }

    private void startBreathingCycle() {
        if (!sesionEnCurso) return;

        tvContadorCiclos.setText("Ciclo " + currentCycle + " de " + MAX_CYCLES);

        long durInhalaMs = segInhala * 1000L;
        long durSostener1Ms = segSostener1 * 1000L;
        long durExhalaMs = segExhala * 1000L;

        ObjectAnimator scaleUpX = ObjectAnimator.ofFloat(circleView, "scaleX", SCALE_MIN, SCALE_MAX);
        ObjectAnimator scaleUpY = ObjectAnimator.ofFloat(circleView, "scaleY", SCALE_MIN, SCALE_MAX);
        scaleUpX.setDuration(durInhalaMs);
        scaleUpY.setDuration(durInhalaMs);
        scaleUpX.addListener(new SimpleAnimatorListener() {
            @Override
            public void onAnimationStart(Animator animation) {
                activarGuiaFase("Inhala", segInhala, 180L, 110);
            }
        });

        ObjectAnimator hold1X = ObjectAnimator.ofFloat(circleView, "scaleX", SCALE_MAX, SCALE_MAX);
        ObjectAnimator hold1Y = ObjectAnimator.ofFloat(circleView, "scaleY", SCALE_MAX, SCALE_MAX);
        hold1X.setDuration(durSostener1Ms);
        hold1Y.setDuration(durSostener1Ms);
        hold1X.addListener(new SimpleAnimatorListener() {
            @Override
            public void onAnimationStart(Animator animation) {
                activarGuiaFase("Sostén", segSostener1, 90L, 65);
            }
        });

        ObjectAnimator scaleDownX = ObjectAnimator.ofFloat(circleView, "scaleX", SCALE_MAX, SCALE_MIN);
        ObjectAnimator scaleDownY = ObjectAnimator.ofFloat(circleView, "scaleY", SCALE_MAX, SCALE_MIN);
        scaleDownX.setDuration(durExhalaMs);
        scaleDownY.setDuration(durExhalaMs);
        scaleDownX.addListener(new SimpleAnimatorListener() {
            @Override
            public void onAnimationStart(Animator animation) {
                activarGuiaFase("Exhala", segExhala, 220L, 95);
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                if (!sesionEnCurso) return;
                avanzarSiguienteCiclo();
            }
        });

        animatorSet = new AnimatorSet();
        animatorSet.playSequentially(scaleUpX, hold1X, scaleDownX);
        animatorSet.start();
    }

    private void avanzarSiguienteCiclo() {
        currentCycle++;
        if (currentCycle <= MAX_CYCLES) {
            tvContadorCiclos.setText("Ciclo " + currentCycle + " de " + MAX_CYCLES);
            startBreathingCycle();
        } else {
            finalizarYGuardarSesion();
        }
    }

    private void finalizarYGuardarSesion() {
        detenerAnimacionYReloj();
        guardarSesionEnHistorial();
        vibrarSuave(150L, 80);
        hablarGuia("Sesión completada");
        Toast.makeText(this, "Sesión guardada en tu historial (" + tecnicaActual + ").", Toast.LENGTH_SHORT).show();
        resetUI();
    }

    private void guardarSesionEnHistorial() {
        SharedPreferences prefs = getSharedPreferences("calma_historial_prefs", MODE_PRIVATE);
        int totalSesiones = prefs.getInt("total_sesiones_respiracion", 0) + 1;
        String fecha = new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(new Date());
        String resumen = tecnicaActual + " · " + segundosTranscurridos + "s (" + fecha + ")";

        prefs.edit()
                .putInt("total_sesiones_respiracion", totalSesiones)
                .putString("ultima_sesion_respiracion", resumen)
                .apply();
    }

    private void confirmarSalidaOTerminar(boolean esBotonTerminar) {
        if (sesionEnCurso) {
            String titulo = esBotonTerminar ? "Terminar sesión" : "¿Salir de la sesión?";
            String mensaje = esBotonTerminar
                    ? "Si terminas ahora, se guardará el avance de tu sesión en el historial."
                    : "El ejercicio sigue en curso. ¿De verdad quieres salir?";

            new AlertDialog.Builder(this)
                    .setTitle(titulo)
                    .setMessage(mensaje)
                    .setPositiveButton(esBotonTerminar ? "Terminar y guardar" : "Salir", (dialog, which) -> {
                        if (esBotonTerminar) {
                            finalizarYGuardarSesion();
                        } else {
                            detenerAnimacionYReloj();
                            finish();
                        }
                    })
                    .setNegativeButton("Continuar", null)
                    .show();
        } else {
            finish();
        }
    }

    private void detenerAnimacionYReloj() {
        sesionEnCurso = false;
        estaPausada = false;
        handler.removeCallbacks(tickerRunnable);
        detenerVibracion();
        if (textToSpeech != null) {
            textToSpeech.stop();
        }
        if (animatorSet != null) {
            animatorSet.cancel();
            animatorSet = null;
        }
    }

    private void resetUI() {
        currentCycle = 1;
        segundosTranscurridos = 0;
        segundosRestantesFase = segInhala;
        faseActual = "Inhala";

        circleView.setScaleX(SCALE_MIN);
        circleView.setScaleY(SCALE_MIN);

        tvInstruccion.setText(faseActual);
        tvSegundosFase.setText(String.valueOf(segundosRestantesFase));
        tvContadorCiclos.setText("Ciclo 1 de " + MAX_CYCLES);
        btnIniciarCiclo.setText("Iniciar sesión");

        actualizarTiempoYProgreso(getDuracionTotalSesionSegundos());
    }

    private int getDuracionTotalSesionSegundos() {
        return MAX_CYCLES * (segInhala + segSostener1 + segExhala);
    }

    private void actualizarTiempoYProgreso(int totalSegundos) {
        tvTiempoSesion.setText(formatearMMSS(segundosTranscurridos) + " / " + formatearMMSS(totalSegundos));
        int progreso = totalSegundos > 0 ? (int) ((segundosTranscurridos * 100f) / totalSegundos) : 0;
        progressBarRespiracion.setProgress(Math.min(100, Math.max(0, progreso)));
    }

    private String formatearMMSS(int totalSegundos) {
        int minutos = totalSegundos / 60;
        int segundos = totalSegundos % 60;
        return String.format(Locale.getDefault(), "%02d:%02d", minutos, segundos);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sesionEnCurso && !estaPausada) {
            pausarSesion();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        detenerAnimacionYReloj();
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
    }

    private static class SimpleAnimatorListener implements Animator.AnimatorListener {
        @Override
        public void onAnimationStart(Animator animation) {}
        @Override
        public void onAnimationEnd(Animator animation) {}
        @Override
        public void onAnimationCancel(Animator animation) {}
        @Override
        public void onAnimationRepeat(Animator animation) {}
    }
}