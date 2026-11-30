package com.example.calmafinal;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ContactosEmergenciaActivity extends AppCompatActivity {

    private static class ContactoItem {
        final String nombre;
        final String telefono;
        final String relacion;

        ContactoItem(String nombre, String telefono, String relacion) {
            this.nombre = nombre;
            this.telefono = telefono;
            this.relacion = relacion;
        }
    }

    private EditText etNombreContacto, etTelefonoContacto, etRelacionContacto;
    private LinearLayout contenedorListaContactos;
    private final List<ContactoItem> listaContactos = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contactos_emergencia);

        etNombreContacto = findViewById(R.id.etNombreContacto);
        etTelefonoContacto = findViewById(R.id.etTelefonoContacto);
        etRelacionContacto = findViewById(R.id.etRelacionContacto);
        contenedorListaContactos = findViewById(R.id.contenedorListaContactos);

        Button btnGuardarContacto = findViewById(R.id.btnGuardarContacto);
        btnGuardarContacto.setOnClickListener(v -> agregarContacto());

        ImageButton btnBackContactos = findViewById(R.id.btnBackContactos);
        androidx.appcompat.widget.AppCompatButton btnSosContactos = findViewById(R.id.btnSosContactos);

        LinearLayout navInicioCon = findViewById(R.id.navInicioCon);
        LinearLayout navRespirarCon = findViewById(R.id.navRespirarCon);
        LinearLayout navAudiosCon = findViewById(R.id.navAudiosCon);
        LinearLayout navRegistroCon = findViewById(R.id.navRegistroCon);

        btnBackContactos.setOnClickListener(v -> finish());
        navInicioCon.setOnClickListener(v -> {
            Intent intent = new Intent(this, homeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        btnSosContactos.setOnClickListener(v ->
                startActivity(new Intent(this, EmergencyActivity.class)));

        navRespirarCon.setOnClickListener(v ->
                startActivity(new Intent(this, RespiracionActivity.class)));

        navAudiosCon.setOnClickListener(v ->
                startActivity(new Intent(this, MusicaActivity.class)));

        navRegistroCon.setOnClickListener(v ->
                startActivity(new Intent(this, RegistroDiarioActivity.class)));

        cargarContactos();
        renderizarContactos();
    }

    private void cargarContactos() {
        listaContactos.clear();
        SharedPreferences prefs = getSharedPreferences("calma_emergencia_prefs", MODE_PRIVATE);
        String jsonStr = prefs.getString("contactos_emergencia_json", "[]");

        try {
            JSONArray array = new JSONArray(jsonStr);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                String nombre = obj.optString("nombre", "").trim();
                String telefono = obj.optString("telefono", "").trim();
                String relacion = obj.optString("relacion", "").trim();
                if (!nombre.isEmpty() && !telefono.isEmpty()) {
                    listaContactos.add(new ContactoItem(nombre, telefono, relacion));
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void guardarContactosEnPrefs() {
        JSONArray array = new JSONArray();
        for (ContactoItem c : listaContactos) {
            JSONObject obj = new JSONObject();
            try {
                obj.put("nombre", c.nombre);
                obj.put("telefono", c.telefono);
                obj.put("relacion", c.relacion);
                array.put(obj);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        SharedPreferences prefs = getSharedPreferences("calma_emergencia_prefs", MODE_PRIVATE);
        prefs.edit().putString("contactos_emergencia_json", array.toString()).apply();
    }

    private void agregarContacto() {
        if (listaContactos.size() >= 2) {
            Toast.makeText(
                    this,
                    "Solo puedes agregar hasta 2 contactos de emergencia. Elimina uno para agregar otro.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        String nombre = etNombreContacto.getText().toString().trim();
        String telefono = etTelefonoContacto.getText().toString().trim();
        String relacion = etRelacionContacto.getText().toString().trim();

        if (nombre.isEmpty()) {
            etNombreContacto.setError("Ingresa un nombre");
            etNombreContacto.requestFocus();
            return;
        }
        if (telefono.isEmpty()) {
            etTelefonoContacto.setError("Ingresa un teléfono");
            etTelefonoContacto.requestFocus();
            return;
        }

        listaContactos.add(new ContactoItem(nombre, telefono, relacion));
        guardarContactosEnPrefs();
        renderizarContactos();

        etNombreContacto.setText("");
        etTelefonoContacto.setText("");
        etRelacionContacto.setText("");
        etNombreContacto.clearFocus();
        etTelefonoContacto.clearFocus();
        etRelacionContacto.clearFocus();

        Toast.makeText(this, "Contacto guardado", Toast.LENGTH_SHORT).show();
    }

    private void confirmarEliminarContacto(int posicion) {
        if (posicion < 0 || posicion >= listaContactos.size()) return;
        ContactoItem objetivo = listaContactos.get(posicion);

        new AlertDialog.Builder(this)
                .setTitle("Eliminar contacto")
                .setMessage("¿Quitar a " + objetivo.nombre + " de tus contactos de emergencia?")
                .setPositiveButton("Eliminar", (d, w) -> {
                    listaContactos.remove(posicion);
                    guardarContactosEnPrefs();
                    renderizarContactos();
                    Toast.makeText(this, "Contacto eliminado", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void renderizarContactos() {
        contenedorListaContactos.removeAllViews();
        float density = getResources().getDisplayMetrics().density;

        if (listaContactos.isEmpty()) {
            TextView tvVacio = new TextView(this);
            tvVacio.setText("Aún no tienes contactos guardados (0/2). Agrega uno abajo.");
            tvVacio.setTextColor(Color.parseColor("#555555"));
            tvVacio.setTextSize(12f);
            tvVacio.setBackgroundResource(R.drawable.bg_card_calma);
            tvVacio.setPadding((int) (14 * density), (int) (12 * density), (int) (14 * density), (int) (12 * density));
            contenedorListaContactos.addView(tvVacio);
            return;
        }

        for (int i = 0; i < listaContactos.size(); i++) {
            final int idx = i;
            ContactoItem c = listaContactos.get(i);

            LinearLayout fila = new LinearLayout(this);
            fila.setOrientation(LinearLayout.HORIZONTAL);
            fila.setGravity(Gravity.CENTER_VERTICAL);
            fila.setBackgroundResource(R.drawable.bg_card_calma);
            fila.setPadding((int) (12 * density), (int) (10 * density), (int) (12 * density), (int) (10 * density));

            LinearLayout.LayoutParams paramsFila = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            paramsFila.bottomMargin = (int) (10 * density);
            fila.setLayoutParams(paramsFila);

            TextView tvIniciales = new TextView(this);
            int tamBadge = (int) (36 * density);
            LinearLayout.LayoutParams paramsBadge = new LinearLayout.LayoutParams(tamBadge, tamBadge);
            paramsBadge.rightMargin = (int) (12 * density);
            tvIniciales.setLayoutParams(paramsBadge);
            tvIniciales.setGravity(Gravity.CENTER);
            tvIniciales.setText(obtenerIniciales(c.nombre));
            tvIniciales.setTextColor(Color.parseColor("#0F4C3A"));
            tvIniciales.setTextSize(12f);
            tvIniciales.setTypeface(null, Typeface.BOLD);

            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setShape(GradientDrawable.OVAL);
            badgeBg.setColor(Color.parseColor("#E3EFEA"));
            tvIniciales.setBackground(badgeBg);

            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);
            info.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            TextView tvNombre = new TextView(this);
            tvNombre.setText(c.nombre);
            tvNombre.setTextColor(Color.parseColor("#000000"));
            tvNombre.setTextSize(14f);
            tvNombre.setTypeface(null, Typeface.BOLD);

            String sub = (c.relacion != null && !c.relacion.isEmpty())
                    ? c.relacion + " · " + c.telefono
                    : c.telefono;
            TextView tvSub = new TextView(this);
            tvSub.setText(sub);
            tvSub.setTextColor(Color.parseColor("#555555"));
            tvSub.setTextSize(12f);

            info.addView(tvNombre);
            info.addView(tvSub);

            ImageButton btnEliminar = new ImageButton(this);
            btnEliminar.setLayoutParams(new LinearLayout.LayoutParams((int) (36 * density), (int) (36 * density)));
            btnEliminar.setBackgroundResource(android.R.color.transparent);
            btnEliminar.setImageResource(android.R.drawable.ic_menu_delete);
            btnEliminar.setColorFilter(ContextCompat.getColor(this, android.R.color.holo_red_dark));
            btnEliminar.setContentDescription("Eliminar contacto");
            btnEliminar.setOnClickListener(v -> confirmarEliminarContacto(idx));

            fila.addView(tvIniciales);
            fila.addView(info);
            fila.addView(btnEliminar);
            contenedorListaContactos.addView(fila);
        }
    }

    private String obtenerIniciales(String nombre) {
        String[] partes = nombre.trim().split("\\s+");
        if (partes.length == 0 || partes[0].isEmpty()) return "C";
        if (partes.length == 1) {
            return partes[0].substring(0, Math.min(2, partes[0].length())).toUpperCase(Locale.getDefault());
        }
        String i1 = partes[0].substring(0, 1);
        String i2 = partes[partes.length - 1].substring(0, 1);
        return (i1 + i2).toUpperCase(Locale.getDefault());
    }
}