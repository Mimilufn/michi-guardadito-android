package com.example.michiguardadito;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class RegistroPresupuesto extends AppCompatActivity {
    public static final String EXTRA_MESSAGE = "Usuario";

    private EditText presupuesto;
    private Button agreg;
    private String us;

    private RecyclerView rvPresupuestos;
    private PresupuestoAdapter presupuestoAdapter;
    private ProgressBar pbCargando;
    private View layoutEstadoVacio;
    private TextView tvMensajeVacio;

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

        presupuesto = findViewById(R.id.editTextP);
        agreg = findViewById(R.id.btnAgregar);

        rvPresupuestos = findViewById(R.id.rvPresupuestos);
        pbCargando = findViewById(R.id.pbCargandoPresupuestos);
        layoutEstadoVacio = findViewById(R.id.layoutEstadoVacioPresupuestos);
        tvMensajeVacio = findViewById(R.id.tvMensajeVacioPresupuesto);

        rvPresupuestos.setLayoutManager(new LinearLayoutManager(this));
        presupuestoAdapter = new PresupuestoAdapter(new ArrayList<>());
        rvPresupuestos.setAdapter(presupuestoAdapter);

        // Micro-animación: entrada suave y escalonada
        animarEntrada(presupuesto, 0L);
        animarEntrada(agreg, 70L);
        animarEntrada(findViewById(R.id.cardHistorialPresupuesto), 140L);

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

    private void ocultarTeclado() {
        View currentFocus = getCurrentFocus();
        if (currentFocus != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(currentFocus.getWindowToken(), 0);
            }
        }
    }

    public void regresarP(View view) {
        ocultarTeclado();
        Intent regr = new Intent(this, PresupuestoActivity.class);
        regr.putExtra("Usuario", us);
        startActivity(regr);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    public void regisPresupuesto() {
        ocultarTeclado();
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
                    if (isFinishing() || isDestroyed()) return;
                    restaurarBoton();
                    Toast.makeText(RegistroPresupuesto.this, "Error de conexión", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String respuestaBody;
                boolean exitoso;
                int codigo;
                try (Response res = response) {
                    respuestaBody = res.body() != null ? res.body().string().trim() : "";
                    exitoso = res.isSuccessful();
                    codigo = res.code();
                }

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    restaurarBoton();
                    if (exitoso && respuestaBody.equals("true")) {
                        Toast.makeText(RegistroPresupuesto.this, "¡Presupuesto registrado!", Toast.LENGTH_SHORT).show();
                        presupuesto.setText("");
                        cargarPresupuestos();
                    } else {
                        Log.e("RegistroPresupuesto", "Error " + codigo + ": " + respuestaBody);
                        Toast.makeText(RegistroPresupuesto.this, "Error al registrar: " + codigo, Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }

    private void restaurarBoton() {
        if (agreg != null) {
            agreg.setEnabled(true);
            agreg.setText("Agregar");
        }
    }

    private void cargarPresupuestos() {
        if (us == null || us.isEmpty()) {
            pbCargando.setVisibility(View.GONE);
            rvPresupuestos.setVisibility(View.GONE);
            layoutEstadoVacio.setVisibility(View.VISIBLE);
            tvMensajeVacio.setText("No se puede cargar el historial.");
            return;
        }

        pbCargando.setVisibility(View.VISIBLE);
        rvPresupuestos.setVisibility(View.GONE);
        layoutEstadoVacio.setVisibility(View.GONE);

        SupabaseClient.obtenerListaPresupuestos(us, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    Log.e("RegistroPresupuesto", "Error de red al cargar lista: " + e.getMessage());
                    pbCargando.setVisibility(View.GONE);
                    rvPresupuestos.setVisibility(View.GONE);
                    layoutEstadoVacio.setVisibility(View.VISIBLE);
                    tvMensajeVacio.setText("Error de conexión al cargar el historial.");
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String respuestaBody;
                boolean exitoso;
                int codigo;
                try (Response res = response) {
                    respuestaBody = res.body() != null ? res.body().string().trim() : "";
                    exitoso = res.isSuccessful();
                    codigo = res.code();
                }

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    pbCargando.setVisibility(View.GONE);
                    if (exitoso) {
                        try {
                            JSONArray presupuestosArray = new JSONArray(respuestaBody);
                            if (presupuestosArray.length() > 0) {
                                List<Double> lista = new ArrayList<>();
                                for (int i = 0; i < presupuestosArray.length(); i++) {
                                    JSONObject item = presupuestosArray.getJSONObject(i);
                                    lista.add(item.optDouble("cantidad", 0.0));
                                }
                                presupuestoAdapter.actualizarLista(lista);
                                rvPresupuestos.setAlpha(0f);
                                rvPresupuestos.setVisibility(View.VISIBLE);
                                rvPresupuestos.animate().alpha(1f).setDuration(250).start();
                                layoutEstadoVacio.setVisibility(View.GONE);
                            } else {
                                rvPresupuestos.setVisibility(View.GONE);
                                layoutEstadoVacio.setVisibility(View.VISIBLE);
                                tvMensajeVacio.setText("Aún no hay presupuestos registrados.");
                            }
                        } catch (JSONException e) {
                            Log.e("RegistroPresupuesto", "Error al parsear JSON: " + e.getMessage());
                            rvPresupuestos.setVisibility(View.GONE);
                            layoutEstadoVacio.setVisibility(View.VISIBLE);
                            tvMensajeVacio.setText("Error al procesar los datos.");
                        }
                    } else {
                        Log.e("RegistroPresupuesto", "Error " + codigo + ": " + respuestaBody);
                        rvPresupuestos.setVisibility(View.GONE);
                        layoutEstadoVacio.setVisibility(View.VISIBLE);
                        tvMensajeVacio.setText("Error al cargar: " + codigo);
                    }
                });
            }
        });
    }
}