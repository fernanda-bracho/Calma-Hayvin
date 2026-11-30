package com.example.calmafinal;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class homeActivity extends AppCompatActivity {

    private Button btnMusica, btnRespiracion, btnContacto, btnPanico, btnCitas, btnRegistroDiario;
    private Button btnSubirBrillo, btnBajarBrillo;
    private TextView tvFechaHoy, tvSaludoUsuario, tvBadgePerfil, tvDetalleUltimoRegistro, tvProximaCita;
    private LinearLayout navRespirar, navAudios, navRegistro;
    private float brilloActual = 0.5f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        tvFechaHoy = findViewById(R.id.tvFechaHoy);
        tvSaludoUsuario = findViewById(R.id.tvSaludoUsuario);
        tvBadgePerfil = findViewById(R.id.tvBadgePerfil);
        tvDetalleUltimoRegistro = findViewById(R.id.tvDetalleUltimoRegistro);
        tvProximaCita = localizarTextViewProximaCita();

        configurarEncabezadoUsuario();
        actualizarUltimoRegistroEnInicio();
        configurarAccesoEvolucionDesdeUltimoRegistro();

        // 1. Inicializar botones de navegación
        btnMusica = findViewById(R.id.btn_musica);
        btnRespiracion = findViewById(R.id.btn_respiracion);
        btnContacto = findViewById(R.id.btn_contacto);
        btnPanico = findViewById(R.id.btn_panico);
        btnCitas = findViewById(R.id.btn_citas);
        btnRegistroDiario = findViewById(R.id.btn_registro_diario);

        navRespirar = findViewById(R.id.navRespirar);
        navAudios = findViewById(R.id.navAudios);
        navRegistro = findViewById(R.id.navRegistro);

        // 2. Inicializar botones de brillo
        btnSubirBrillo = findViewById(R.id.btnSubirBrillo);
        btnBajarBrillo = findViewById(R.id.btnBajarBrillo);

        // Navegación a Audios
        View.OnClickListener irMusica = v ->
                startActivity(new Intent(homeActivity.this, MusicaActivity.class));
        btnMusica.setOnClickListener(irMusica);
        navAudios.setOnClickListener(irMusica);

        // Navegación a Respiración
        View.OnClickListener irRespiracion = v ->
                startActivity(new Intent(homeActivity.this, RespiracionActivity.class));
        btnRespiracion.setOnClickListener(irRespiracion);
        navRespirar.setOnClickListener(irRespiracion);

        // Navegación a Contactos de emergencia (botón "Ver contactos" y tarjeta)
        View.OnClickListener irContactosEmergencia = v ->
                startActivity(new Intent(homeActivity.this, ContactosEmergenciaActivity.class));

        if (btnContacto != null) {
            btnContacto.setOnClickListener(irContactosEmergencia);
        }

        View cardContactos = findViewById(R.id.cardContactos);
        if (cardContactos != null) {
            cardContactos.setOnClickListener(irContactosEmergencia);
        }

        // Respaldo adicional por si existen otras vistas o etiquetas "Contactos"
        configurarAccesoContactosEmergencia();

        // Navegación al Botón de Pánico / Emergencia SOS
        btnPanico.setOnClickListener(v ->
                startActivity(new Intent(homeActivity.this, EmergencyActivity.class)));

        // Acceso a Citas Psicológicas (restringido para Particular sin pago; $50.000 con tarjeta)
        View.OnClickListener accionCitas = v -> gestionarAccesoCitas();
        if (btnCitas != null) {
            btnCitas.setOnClickListener(accionCitas);
        }
        View cardAgendarCita = findViewById(R.id.cardAgendarCita);
        if (cardAgendarCita != null) {
            cardAgendarCita.setOnClickListener(accionCitas);
        }

        // Navegación al Registro Diario
        View.OnClickListener irRegistro = v ->
                startActivity(new Intent(homeActivity.this, RegistroDiarioActivity.class));
        btnRegistroDiario.setOnClickListener(irRegistro);
        navRegistro.setOnClickListener(irRegistro);

        // Control de brillo inicial de la ventana
        WindowManager.LayoutParams layoutParams = getWindow().getAttributes();
        if (layoutParams.screenBrightness >= 0) {
            brilloActual = layoutParams.screenBrightness;
        }

        // Configurar control de brillo (+)
        btnSubirBrillo.setOnClickListener(v -> {
            brilloActual += 0.2f;
            if (brilloActual > 1.0f) {
                brilloActual = 1.0f;
                Toast.makeText(this, "Brillo al máximo ☀️", Toast.LENGTH_SHORT).show();
            }
            cambiarBrillo(brilloActual);
        });

        // Configurar control de brillo (-)
        btnBajarBrillo.setOnClickListener(v -> {
            brilloActual -= 0.2f;
            if (brilloActual < 0.1f) {
                brilloActual = 0.1f;
                Toast.makeText(this, "Brillo al mínimo 🌙", Toast.LENGTH_SHORT).show();
            }
            cambiarBrillo(brilloActual);
        });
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

    private boolean tienePagoParticularAprobado() {
        SharedPreferences prefs = getSharedPreferences("calma_citas_prefs", MODE_PRIVATE);
        return prefs.getBoolean("pago_particular_aprobado", false);
    }

    private void gestionarAccesoCitas() {
        if (esUsuarioParticular()) {
            new AlertDialog.Builder(this)
                    .setTitle("Citas psicológicas · Usuario Particular")
                    .setMessage("Por el momento, el agendamiento sin costo está habilitado únicamente para usuarios de empresa.\n\n"
                            + "Como usuario particular, puedes acceder al servicio pagando con tarjeta de crédito.\n"
                            + "Valor de la consulta: $50.000 COP.")
                    .setPositiveButton("Pagar $50.000 con tarjeta", (dialog, which) -> mostrarDialogoPagoTarjetaParticular())
                    .setNegativeButton("Cerrar", null)
                    .show();
        } else {
            abrirPantallaCitas();
        }
    }

    private void mostrarDialogoPagoTarjetaParticular() {
        LinearLayout contenedor = new LinearLayout(this);
        contenedor.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        contenedor.setPadding(pad, pad / 2, pad, 0);

        TextView tvValor = new TextView(this);
        tvValor.setText("Total a pagar: $50.000 COP");
        tvValor.setTextColor(Color.parseColor("#0F4C3A"));
        tvValor.setTextSize(15f);
        tvValor.setTypeface(null, Typeface.BOLD);
        tvValor.setPadding(0, 0, 0, pad / 2);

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

        contenedor.addView(tvValor);
        contenedor.addView(etNumeroTarjeta);
        contenedor.addView(etTitular);
        contenedor.addView(filaSeguridad);

        new AlertDialog.Builder(this)
                .setTitle("Pago con tarjeta de crédito")
                .setView(contenedor)
                .setPositiveButton("Confirmar pago ($50.000)", (dialog, which) -> {
                    String tarjeta = etNumeroTarjeta.getText().toString().replaceAll("\\s+", "");
                    String titular = etTitular.getText().toString().trim();
                    String vence = etVence.getText().toString().trim();
                    String cvv = etCvv.getText().toString().trim();

                    if (tarjeta.length() < 13 || titular.isEmpty() || vence.length() < 4 || cvv.length() < 3) {
                        Toast.makeText(this, "Completa los datos de la tarjeta para continuar.", Toast.LENGTH_LONG).show();
                        return;
                    }

                    getSharedPreferences("calma_citas_prefs", MODE_PRIVATE)
                            .edit()
                            .putBoolean("pago_particular_aprobado", true)
                            .putInt("valor_consulta_particular", 50000)
                            .apply();

                    Toast.makeText(this, "Pago de $50.000 aprobado. Ya puedes agendar tu cita.", Toast.LENGTH_LONG).show();
                    abrirPantallaCitas();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void abrirPantallaCitas() {
        Intent intent = new Intent(homeActivity.this, AppointmentActivity.class);
        if (esUsuarioParticular()) {
            intent.putExtra("tipoPerfil", "Particular");
            intent.putExtra("pagoAprobado", tienePagoParticularAprobado());
            intent.putExtra("valorConsulta", 50000);
        }
        startActivity(intent);
    }

    private TextView localizarTextViewProximaCita() {
        int idProxima = getResources().getIdentifier("tvProximaCita", "id", getPackageName());
        if (idProxima != 0) {
            View vista = findViewById(idProxima);
            if (vista instanceof TextView) {
                return (TextView) vista;
            }
        }
        View root = findViewById(android.R.id.content);
        if (root instanceof ViewGroup) {
            return buscarTextViewPorPrefijo((ViewGroup) root, "próxima cita");
        }
        return null;
    }

    private TextView buscarTextViewPorPrefijo(ViewGroup grupo, String prefijoMinuscula) {
        for (int i = 0; i < grupo.getChildCount(); i++) {
            View hijo = grupo.getChildAt(i);
            if (hijo instanceof TextView) {
                CharSequence texto = ((TextView) hijo).getText();
                if (texto != null && texto.toString().trim().toLowerCase(Locale.ROOT).startsWith(prefijoMinuscula)) {
                    return (TextView) hijo;
                }
            } else if (hijo instanceof ViewGroup) {
                TextView encontrado = buscarTextViewPorPrefijo((ViewGroup) hijo, prefijoMinuscula);
                if (encontrado != null) {
                    return encontrado;
                }
            }
        }
        return null;
    }

    private void configurarAccesoContactosEmergencia() {
        View.OnClickListener irContactos = v ->
                startActivity(new Intent(homeActivity.this, ContactosEmergenciaActivity.class));

        int idTvContactos = getResources().getIdentifier("tvContactosInicio", "id", getPackageName());
        if (idTvContactos != 0) {
            View vContactos = findViewById(idTvContactos);
            if (vContactos != null) {
                vContactos.setClickable(true);
                vContactos.setFocusable(true);
                vContactos.setOnClickListener(irContactos);
                ViewParent parent = vContactos.getParent();
                if (parent instanceof View) {
                    View tarjeta = (View) parent;
                    tarjeta.setClickable(true);
                    tarjeta.setFocusable(true);
                    tarjeta.setOnClickListener(irContactos);
                }
                return;
            }
        }

        int idBtnContactos = getResources().getIdentifier("btnContactosEmergencia", "id", getPackageName());
        if (idBtnContactos != 0) {
            View btn = findViewById(idBtnContactos);
            if (btn != null) {
                btn.setOnClickListener(irContactos);
                return;
            }
        }

        View root = findViewById(android.R.id.content);
        if (root instanceof ViewGroup) {
            conectarSiTextoEsContactos((ViewGroup) root, irContactos);
        }
    }

    private void conectarSiTextoEsContactos(ViewGroup grupo, View.OnClickListener listener) {
        for (int i = 0; i < grupo.getChildCount(); i++) {
            View hijo = grupo.getChildAt(i);
            if (hijo instanceof TextView) {
                CharSequence texto = ((TextView) hijo).getText();
                if (texto != null && "Contactos".equalsIgnoreCase(texto.toString().trim())) {
                    hijo.setClickable(true);
                    hijo.setFocusable(true);
                    hijo.setOnClickListener(listener);
                    ViewParent parent = hijo.getParent();
                    if (parent instanceof View) {
                        View contenedor = (View) parent;
                        contenedor.setClickable(true);
                        contenedor.setFocusable(true);
                        contenedor.setOnClickListener(listener);
                    }
                }
            } else if (hijo instanceof ViewGroup) {
                conectarSiTextoEsContactos((ViewGroup) hijo, listener);
            }
        }
    }

    private void configurarAccesoEvolucionDesdeUltimoRegistro() {
        if (tvDetalleUltimoRegistro == null) return;
        View.OnClickListener irEvolucion = v ->
                startActivity(new Intent(homeActivity.this, EvolucionActivity.class));

        tvDetalleUltimoRegistro.setClickable(true);
        tvDetalleUltimoRegistro.setFocusable(true);
        tvDetalleUltimoRegistro.setOnClickListener(irEvolucion);

        ViewParent parent = tvDetalleUltimoRegistro.getParent();
        if (parent instanceof View) {
            View tarjetaPadre = (View) parent;
            tarjetaPadre.setClickable(true);
            tarjetaPadre.setFocusable(true);
            tarjetaPadre.setOnClickListener(irEvolucion);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (tvProximaCita == null) {
            tvProximaCita = localizarTextViewProximaCita();
        }
        actualizarUltimoRegistroEnInicio();
    }

    private void actualizarUltimoRegistroEnInicio() {
        SharedPreferences prefsHistorial = getSharedPreferences("calma_historial_prefs", MODE_PRIVATE);
        int totalRegistros = prefsHistorial.getInt("total_registros_diarios", 0);
        String resumenGuardado = prefsHistorial.getString("ultimo_registro_resumen", null);

        SharedPreferences prefsCitas = getSharedPreferences("calma_citas_prefs", MODE_PRIVATE);
        String citasJson = prefsCitas.getString("citas_agendadas_json", "[]");
        JSONObject ultimaCita = null;
        String textoCita = null;

        try {
            JSONArray arrayCitas = new JSONArray(citasJson);
            if (arrayCitas.length() > 0) {
                ultimaCita = arrayCitas.getJSONObject(arrayCitas.length() - 1);
                String fecha = ultimaCita.optString("fecha", "").trim();
                String hora = ultimaCita.optString("hora", "").trim();
                String psicologoCompleto = ultimaCita.optString("psicologo", "").trim();
                String nombreCorto = psicologoCompleto.contains(" (")
                        ? psicologoCompleto.substring(0, psicologoCompleto.indexOf(" (")).trim()
                        : psicologoCompleto;

                textoCita = "Próxima cita: " + fecha
                        + (hora.isEmpty() ? "" : ", " + hora)
                        + (nombreCorto.isEmpty() ? "" : " con " + nombreCorto);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        if (tvProximaCita != null) {
            if (textoCita != null) {
                tvProximaCita.setText(textoCita);
                final JSONObject citaFinal = ultimaCita;
                View.OnClickListener abrirComprobante = v -> {
                    Intent intent = new Intent(homeActivity.this, CitaConfirmadaActivity.class);
                    intent.putExtra("psicologo", citaFinal.optString("psicologo", "Psic. Laura Méndez"));
                    intent.putExtra("fecha", citaFinal.optString("fecha", "Mar 24"));
                    intent.putExtra("hora", citaFinal.optString("hora", "16:00"));
                    intent.putExtra("folio", citaFinal.optString("folio", "CAL-10001"));
                    startActivity(intent);
                };
                tvProximaCita.setClickable(true);
                tvProximaCita.setFocusable(true);
                tvProximaCita.setOnClickListener(abrirComprobante);
                ViewParent parent = tvProximaCita.getParent();
                if (parent instanceof View) {
                    View tarjetaCita = (View) parent;
                    tarjetaCita.setClickable(true);
                    tarjetaCita.setFocusable(true);
                    tarjetaCita.setOnClickListener(abrirComprobante);
                }
            } else {
                tvProximaCita.setText("Próxima cita: Sin cita programada");
                View.OnClickListener irAgendar = v -> gestionarAccesoCitas();
                tvProximaCita.setClickable(true);
                tvProximaCita.setFocusable(true);
                tvProximaCita.setOnClickListener(irAgendar);
                ViewParent parent = tvProximaCita.getParent();
                if (parent instanceof View) {
                    View tarjetaCita = (View) parent;
                    tarjetaCita.setClickable(true);
                    tarjetaCita.setFocusable(true);
                    tarjetaCita.setOnClickListener(irAgendar);
                }
            }
        }

        if (tvDetalleUltimoRegistro != null) {
            String parteRegistro = (totalRegistros > 0 && resumenGuardado != null && !resumenGuardado.trim().isEmpty())
                    ? resumenGuardado + " · (" + totalRegistros + ")"
                    : "0 registros guardados";

            if (textoCita != null) {
                tvDetalleUltimoRegistro.setText(textoCita.replace("Próxima cita: ", "Cita: ") + " | " + parteRegistro);
            } else if (totalRegistros > 0 && resumenGuardado != null && !resumenGuardado.trim().isEmpty()) {
                tvDetalleUltimoRegistro.setText(parteRegistro);
            } else {
                tvDetalleUltimoRegistro.setText("0 registros guardados · Registra tu día");
            }
        }
    }

    private void configurarEncabezadoUsuario() {
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE d 'de' MMMM", new Locale("es", "ES"));
        String fechaFormateada = sdf.format(new Date());
        if (!fechaFormateada.isEmpty()) {
            fechaFormateada = fechaFormateada.substring(0, 1).toUpperCase(new Locale("es", "ES"))
                    + fechaFormateada.substring(1);
        }
        tvFechaHoy.setText(fechaFormateada);

        String nombre = getIntent().getStringExtra("nombreUsuario");
        String perfil = getIntent().getStringExtra("tipoPerfil");
        String codigo = getIntent().getStringExtra("codigoEmpresa");

        String primerNombre = (nombre != null && !nombre.trim().isEmpty())
                ? nombre.trim().split("\\s+")[0]
                : "Mariana";
        tvSaludoUsuario.setText("Hola, " + primerNombre);

        if (codigo != null && !codigo.trim().isEmpty()) {
            String empresa = "ALTA-2048".equalsIgnoreCase(codigo.trim())
                    ? "Textiles Altamira"
                    : codigo.trim();
            tvBadgePerfil.setText((perfil != null && !perfil.isEmpty() ? perfil : "Empleado") + " · " + empresa);
        } else if (perfil != null && !perfil.trim().isEmpty()) {
            tvBadgePerfil.setText(perfil.trim());
        } else {
            tvBadgePerfil.setText("Empleado · Textiles Altamira");
        }
    }

    private void cambiarBrillo(float valorBrillo) {
        WindowManager.LayoutParams layoutParams = getWindow().getAttributes();
        layoutParams.screenBrightness = valorBrillo;
        getWindow().setAttributes(layoutParams);
    }
}