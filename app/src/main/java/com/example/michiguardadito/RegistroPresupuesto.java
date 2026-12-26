package com.example.michiguardadito;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Locale;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class RegistroPresupuesto extends AppCompatActivity {
    private EditText presupuesto;
    private TextView mostr;
    public static final String EXTRA_MESSAGE = "Usuario";
    private Button agreg;
    private String us;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registro_presupuesto);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        us = intent.getStringExtra("Usuario");
        Log.d("DEBUG_ID", "ID Usuario recibido: " + us);

        presupuesto = findViewById(R.id.editTextP);
        mostr = findViewById(R.id.textViewpres);
        agreg = findViewById(R.id.btnAgregar);

        // Micro-animación: entrada suave y escalonada
        animarEntrada(presupuesto, 0L);
        animarEntrada(agreg, 70L);
        animarEntrada(mostr, 140L);

        cargarPresupuestos();

        agreg.setOnClickListener(v -> regisPresupuesto());
    }

    private void animarEntrada(View vista, long delayMs) {
        if (vista == null) return;
        vista.setAlpha(0f);
        vista.setTranslationY(24f);
        vista.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(320)
                .setStartDelay(delayMs)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    public void regresarP(View view) {
        Intent regr = new Intent(this, PresupuestoActivity.class);
        regr.putExtra("Usuario", us);
        startActivity(regr);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    public void regisPresupuesto() {
        String cantidadStr = presupuesto.getText().toString().trim();

        if (us == null || us.isEmpty() || cantidadStr.isEmpty()) {
            Toast.makeText(this, "Faltan datos", Toast.LENGTH_SHORT).show();
            return;
        }

        double cantidad;
        try {
            cantidad = Double.parseDouble(cantidadStr);
            if (cantidad <= 0) {
                Toast.makeText(this, "Ingresa una cantidad mayor a 0", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Cantidad inválida", Toast.LENGTH_SHORT).show();
            return;
        }

        agreg.setEnabled(false);
        agreg.setText("Registrando...");

        SupabaseClient.registrarPresupuesto(us, cantidad, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    restaurarBoton();
                    Toast.makeText(RegistroPresupuesto.this, "Error de conexión", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String respuestaBody = response.body() != null ? response.body().string().trim() : "";

                runOnUiThread(() -> {
                    restaurarBoton();
                    if (response.isSuccessful() && respuestaBody.equals("true")) {
                        Toast.makeText(RegistroPresupuesto.this, "¡Presupuesto registrado!", Toast.LENGTH_SHORT).show();
                        presupuesto.setText("");
                        cargarPresupuestos();
                    } else {
                        Log.e("RegistroPresupuesto", "Error " + response.code() + ": " + respuestaBody);
                        Toast.makeText(RegistroPresupuesto.this, "Error al registrar: " + response.code(), Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }

    private void restaurarBoton() {
        if (agreg != null) {
            agreg.setEnabled(true);
            agreg.setText("Registrar");
        }
    }

    private void cargarPresupuestos() {
        if (us == null || us.isEmpty()) return;

        SupabaseClient.obtenerListaPresupuestos(us, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() ->
                        Log.e("RegistroPresupuesto", "Error de red al cargar lista: " + e.getMessage())
                );
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String respuestaBody = response.body() != null ? response.body().string().trim() : "";

                runOnUiThread(() -> {
                    if (response.isSuccessful()) {
                        try {
                            JSONArray presupuestosArray = new JSONArray(respuestaBody);
                            StringBuilder listaPresupuestos = new StringBuilder();

                            for (int i = 0; i < presupuestosArray.length(); i++) {
                                JSONObject item = presupuestosArray.getJSONObject(i);
                                double cantidad = item.optDouble("cantidad", 0.0);
                                listaPresupuestos.append(" $")
                                        .append(String.format(Locale.US, "%.2f", cantidad))
                                        .append("\n");
                            }

                            mostr.setAlpha(0f);
                            mostr.setText(listaPresupuestos.length() > 0
                                    ? listaPresupuestos.toString()
                                    : "No hay presupuestos registrados.");
                            mostr.animate().alpha(1f).setDuration(250).start();
                        } catch (JSONException e) {
                            Log.e("RegistroPresupuesto", "Error al parsear JSON: " + e.getMessage());
                        }
                    } else {
                        Log.e("RegistroPresupuesto", "Error " + response.code() + ": " + respuestaBody);
                    }
                });
            }
        });
    }
}