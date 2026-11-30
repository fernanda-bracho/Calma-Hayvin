package com.example.calmafinal;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EmergencyActivity extends AppCompatActivity {

    private static final int REQUEST_LOCATION_PERMISSION = 201;

    private static class ContactoSos {
        final String nombre;
        final String telefono;
        final String relacion;

        ContactoSos(String nombre, String telefono, String relacion) {
            this.nombre = nombre;
            this.telefono = telefono;
            this.relacion = relacion;
        }
    }

    private final List<ContactoSos> contactosEmergencia = new ArrayList<>();
    private boolean enviarAlActivar = false;
    private TextView tvResumenContactosSos;
    private TextView tvEstadoUbicacionSos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        cargarContactosEmergencia();
        construirInterfazEmergencia();
        actualizarResumenPantalla();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarContactosEmergencia();
        actualizarResumenPantalla();
    }

    private void construirInterfazEmergencia() {
        float d = getResources().getDisplayMetrics().density;

        LinearLayout raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        raiz.setBackgroundColor(Color.parseColor("#F5F6F7"));
        raiz.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
        ));

        // Cabecera superior
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackgroundColor(Color.WHITE);
        header.setPadding((int) (16 * d), (int) (12 * d), (int) (16 * d), (int) (12 * d));

        Button btnVolver = new Button(this);
        btnVolver.setText("← Volver");
        btnVolver.setAllCaps(false);
        btnVolver.setTextColor(Color.parseColor("#000000"));
        btnVolver.setBackgroundColor(Color.TRANSPARENT);
        btnVolver.setOnClickListener(v -> finish());

        TextView tvTituloHeader = new TextView(this);
        tvTituloHeader.setText("Alerta SOS");
        tvTituloHeader.setTextColor(Color.parseColor("#000000"));
        tvTituloHeader.setTextSize(18f);
        tvTituloHeader.setTypeface(null, Typeface.BOLD);
        tvTituloHeader.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        ));

        header.addView(btnVolver);
        header.addView(tvTituloHeader);
        raiz.addView(header);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0, 1f
        ));

        LinearLayout contenido = new LinearLayout(this);
        contenido.setOrientation(LinearLayout.VERTICAL);
        contenido.setPadding((int) (20 * d), (int) (20 * d), (int) (20 * d), (int) (24 * d));

        // Tarjeta de estado SOS y ubicación
        LinearLayout cardEstado = new LinearLayout(this);
        cardEstado.setOrientation(LinearLayout.VERTICAL);
        cardEstado.setBackground(crearFondoTarjeta(d, "#FFFFFF", "#E0E4E3"));
        cardEstado.setPadding((int) (16 * d), (int) (16 * d), (int) (16 * d), (int) (16 * d));

        LinearLayout.LayoutParams paramsCard = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        paramsCard.bottomMargin = (int) (14 * d);
        cardEstado.setLayoutParams(paramsCard);

        TextView tvSubtitulo = new TextView(this);
        tvSubtitulo.setText("Envío de emergencia por WhatsApp");
        tvSubtitulo.setTextColor(Color.parseColor("#000000"));
        tvSubtitulo.setTextSize(16f);
        tvSubtitulo.setTypeface(null, Typeface.BOLD);

        tvResumenContactosSos = new TextView(this);
        tvResumenContactosSos.setTextColor(Color.parseColor("#555555"));
        tvResumenContactosSos.setTextSize(13f);
        tvResumenContactosSos.setPadding(0, (int) (6 * d), 0, (int) (6 * d));

        tvEstadoUbicacionSos = new TextView(this);
        tvEstadoUbicacionSos.setTextColor(Color.parseColor("#0F4C3A"));
        tvEstadoUbicacionSos.setTextSize(12f);
        tvEstadoUbicacionSos.setTypeface(null, Typeface.BOLD);

        cardEstado.addView(tvSubtitulo);
        cardEstado.addView(tvResumenContactosSos);
        cardEstado.addView(tvEstadoUbicacionSos);
        contenido.addView(cardEstado);

        // Botón principal rojo SOS + WhatsApp + Ubicación
        AppCompatButton btnEnviarSos = new AppCompatButton(this);
        btnEnviarSos.setText("🚨 Enviar SOS por WhatsApp con ubicación");
        btnEnviarSos.setAllCaps(false);
        btnEnviarSos.setTextColor(Color.WHITE);
        btnEnviarSos.setTextSize(14f);
        btnEnviarSos.setTypeface(null, Typeface.BOLD);
        btnEnviarSos.setBackground(crearFondoBoton(d, "#C62828"));

        LinearLayout.LayoutParams paramsBtnSos = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                (int) (50 * d)
        );
        paramsBtnSos.bottomMargin = (int) (12 * d);
        btnEnviarSos.setLayoutParams(paramsBtnSos);
        btnEnviarSos.setOnClickListener(v -> enviarSosPorWhatsAppConUbicacion());
        contenido.addView(btnEnviarSos);

        // Botón verde para gestionar contactos (máx. 2)
        AppCompatButton btnGestionarContactos = new AppCompatButton(this);
        btnGestionarContactos.setText("Administrar contactos de emergencia");
        btnGestionarContactos.setAllCaps(false);
        btnGestionarContactos.setTextColor(Color.WHITE);
        btnGestionarContactos.setTextSize(13f);
        btnGestionarContactos.setTypeface(null, Typeface.BOLD);
        btnGestionarContactos.setBackground(crearFondoBoton(d, "#0F4C3A"));
        btnGestionarContactos.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                (int) (44 * d)
        ));
        btnGestionarContactos.setOnClickListener(v ->
                startActivity(new Intent(this, ContactosEmergenciaActivity.class)));
        contenido.addView(btnGestionarContactos);

        scroll.addView(contenido);
        raiz.addView(scroll);
        setContentView(raiz);
    }

    private GradientDrawable crearFondoTarjeta(float d, String colorHex, String bordeHex) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(colorHex));
        gd.setCornerRadius(12 * d);
        gd.setStroke((int) (1 * d), Color.parseColor(bordeHex));
        return gd;
    }

    private GradientDrawable crearFondoBoton(float d, String colorHex) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(colorHex));
        gd.setCornerRadius(10 * d);
        return gd;
    }

    private void actualizarResumenPantalla() {
        if (tvResumenContactosSos != null) {
            if (contactosEmergencia.isEmpty()) {
                tvResumenContactosSos.setText("Contactos configurados: 0/2. Agrega al menos uno para enviar alertas.");
            } else {
                StringBuilder sb = new StringBuilder("Contactos listos (" + contactosEmergencia.size() + "/2): ");
                for (int i = 0; i < contactosEmergencia.size(); i++) {
                    if (i > 0) sb.append(", ");
                    sb.append(contactosEmergencia.get(i).nombre);
                }
                tvResumenContactosSos.setText(sb.toString());
            }
        }

        if (tvEstadoUbicacionSos != null) {
            if (tienePermisoUbicacion()) {
                Location loc = obtenerMejorUbicacion();
                if (loc != null) {
                    tvEstadoUbicacionSos.setText(String.format(
                            Locale.US,
                            "Ubicación detectada: %.5f, %.5f",
                            loc.getLatitude(),
                            loc.getLongitude()
                    ));
                } else {
                    tvEstadoUbicacionSos.setText("Permiso de ubicación activo · Enciende el GPS para mayor precisión");
                }
            } else {
                tvEstadoUbicacionSos.setText("Ubicación: se solicitará permiso al activar SOS");
            }
        }
    }

    protected void enviarSosPorWhatsAppConUbicacion() {
        cargarContactosEmergencia();
        actualizarResumenPantalla();

        if (contactosEmergencia.isEmpty()) {
            Toast.makeText(
                    this,
                    "No tienes contactos de emergencia guardados. Agrega hasta 2 en Contactos.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        if (!tienePermisoUbicacion()) {
            enviarAlActivar = true;
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    REQUEST_LOCATION_PERMISSION
            );
            return;
        }

        procesarEnvioConUbicacionActual();
    }

    private boolean tienePermisoUbicacion() {
        boolean fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        boolean coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        return fine || coarse;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_LOCATION_PERMISSION) {
            actualizarResumenPantalla();
            if (enviarAlActivar) {
                enviarAlActivar = false;
                procesarEnvioConUbicacionActual();
            }
        }
    }

    private void procesarEnvioConUbicacionActual() {
        Location ubicacion = obtenerMejorUbicacion();
        String textoUbicacion;

        if (ubicacion != null) {
            double lat = ubicacion.getLatitude();
            double lon = ubicacion.getLongitude();
            String linkMaps = String.format(Locale.US, "https://maps.google.com/?q=%.6f,%.6f", lat, lon);
            textoUbicacion = "Mi ubicación actual:\n" + linkMaps
                    + String.format(Locale.US, "\n(%.6f, %.6f)", lat, lon);
        } else {
            textoUbicacion = "Ubicación no disponible en este momento (activa el GPS o verifica permisos).";
        }

        String mensajeBase = "🚨 ALERTA SOS - CALMA+\nNecesito ayuda urgentemente.\n\n" + textoUbicacion;

        if (contactosEmergencia.size() == 1) {
            abrirWhatsAppContacto(contactosEmergencia.get(0), mensajeBase);
        } else {
            ContactoSos c1 = contactosEmergencia.get(0);
            ContactoSos c2 = contactosEmergencia.get(1);

            new AlertDialog.Builder(this)
                    .setTitle("Enviar SOS por WhatsApp")
                    .setMessage("Tienes 2 contactos guardados. ¿A quién deseas enviar primero?")
                    .setPositiveButton(c1.nombre, (d, w) -> abrirWhatsAppContacto(c1, mensajeBase))
                    .setNegativeButton(c2.nombre, (d, w) -> abrirWhatsAppContacto(c2, mensajeBase))
                    .setNeutralButton("Cancelar", null)
                    .show();
        }
    }

    private Location obtenerMejorUbicacion() {
        if (!tienePermisoUbicacion()) {
            return null;
        }

        LocationManager locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        if (locationManager == null) {
            return null;
        }

        Location mejorLoc = null;
        try {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {

                Location gpsLoc = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
                        ? locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                        : null;
                Location netLoc = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
                        ? locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                        : null;

                if (gpsLoc != null && netLoc != null) {
                    mejorLoc = gpsLoc.getTime() >= netLoc.getTime() ? gpsLoc : netLoc;
                } else if (gpsLoc != null) {
                    mejorLoc = gpsLoc;
                } else {
                    mejorLoc = netLoc;
                }
            }
        } catch (SecurityException e) {
            e.printStackTrace();
        }

        return mejorLoc;
    }

    private void abrirWhatsAppContacto(ContactoSos contacto, String mensaje) {
        String telefonoLimpio = contacto.telefono.replaceAll("[^0-9]", "");
        if (telefonoLimpio.isEmpty()) {
            Toast.makeText(this, "El teléfono de " + contacto.nombre + " no es válido.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            String url = "https://wa.me/" + telefonoLimpio + "?text=" + URLEncoder.encode(mensaje, "UTF-8");
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "No se pudo abrir WhatsApp.", Toast.LENGTH_SHORT).show();
        }
    }

    private void cargarContactosEmergencia() {
        contactosEmergencia.clear();
        SharedPreferences prefs = getSharedPreferences("calma_emergencia_prefs", MODE_PRIVATE);
        String jsonStr = prefs.getString("contactos_emergencia_json", "[]");

        try {
            JSONArray array = new JSONArray(jsonStr);
            for (int i = 0; i < array.length() && contactosEmergencia.size() < 2; i++) {
                JSONObject obj = array.getJSONObject(i);
                String nombre = obj.optString("nombre", "").trim();
                String telefono = obj.optString("telefono", "").trim();
                String relacion = obj.optString("relacion", "").trim();
                if (!nombre.isEmpty() && !telefono.isEmpty()) {
                    contactosEmergencia.add(new ContactoSos(nombre, telefono, relacion));
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}