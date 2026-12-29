package com.example.michiguardadito;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class GastoActivity2 extends AppCompatActivity {
    public static final String EXTRA_MESSAGE = "Usuario";

    private View rootView;
    private Spinner sp;
    private EditText cantAho;
    private Button btnRegistrar;
    private String usuario;

    private RecyclerView rvMovimientos;
    private GastoAdapter gastoAdapter;
    private ProgressBar pbCargando;
    private View layoutEstadoVacio;
    private TextView tvMensajeVacio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gasto2);

        rootView = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        usuario = intent.getStringExtra(MainActivity.EXTRA_MESSAGE);

        rvMovimientos = findViewById(R.id.rvMovimientos);
        pbCargando = findViewById(R.id.pbCargandoGastos);
        layoutEstadoVacio = findViewById(R.id.layoutEstadoVacioGastos);
        tvMensajeVacio = findViewById(R.id.tvMensajeVacio);
        btnRegistrar = findViewById(R.id.ahorro);

        rvMovimientos.setLayoutManager(new LinearLayoutManager(this));
        gastoAdapter = new GastoAdapter(new ArrayList<>());
        rvMovimientos.setAdapter(gastoAdapter);

        cantAho = findViewById(R.id.Cantahorro);
        sp = findViewById(R.id.spinner);
        String[] opcGasto = {
                "Seleccione una categoría", "Renta", "Reparaciones", "Transporte",
                "Alimentación", "Deudas", "Servicios", "Salud",
                "Cuidado Personal", "Entretenimiento", "Educación", "Extras"
        };

        ArrayAdapter<String> lista = new ArrayAdapter<>(this, R.layout.item_spinner_michi, opcGasto);
        lista.setDropDownViewResource(R.layout.item_spinner_dropdown_michi);
        sp.setAdapter(lista);

        // Micro-animación: entrada suave y escalonada de las secciones
        animarEntrada(findViewById(R.id.linearLayout), 0L);
        animarEntrada(findViewById(R.id.linearLayout2), 100L);

        cargarMovimientosGasto();
    }

    private void animarEntrada(View vista, long delayMs) {
        if (vista == null) return;
        vista.setAlpha(0f);
        vista.setTranslationY(28f);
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

    private void navegarAGastos() {
        ocultarTeclado();
        Intent intent = new Intent(GastoActivity2.this, GastoActivity.class);
        intent.putExtra(EXTRA_MESSAGE, usuario);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    public void IngresoGast(View view) {
        ocultarTeclado();
        String cantidadStr = cantAho.getText().toString().trim();
        String motivo = sp.getSelectedItem().toString();

        if (usuario == null || usuario.isEmpty() || cantidadStr.isEmpty() || sp.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Ingresa una cantidad y selecciona una categoría", Toast.LENGTH_SHORT).show();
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

        // Evitar dobles clics y dar feedback inmediato
        if (btnRegistrar != null) {
            btnRegistrar.setEnabled(false);
            btnRegistrar.setText("Registrando...");
        }

        SupabaseClient.registrarGasto(usuario, motivo, cantidad, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    restaurarBoton();
                    Toast.makeText(GastoActivity2.this, "Error de conexión", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String respuestaBody;
                boolean exitoso;
                int codigo;
                try (Response res = response){
                    respuestaBody = response.body() != null ? response.body().string().trim() : "";
                    exitoso = res.isSuccessful();
                    codigo = res.code();
                }
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    restaurarBoton();
                    if (exitoso && respuestaBody.equals("true")) {
                        Toast.makeText(GastoActivity2.this, "¡Gasto Registrado!", Toast.LENGTH_SHORT).show();
                        navegarAGastos();
                    } else {
                        Log.e("GastoActivity2", "Error " + codigo + ": " + respuestaBody);
                        Toast.makeText(GastoActivity2.this, "Error al registrar: " + response.code(), Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }

    private void restaurarBoton() {
        if (btnRegistrar != null) {
            btnRegistrar.setEnabled(true);
            btnRegistrar.setText("Registrar");
        }
    }

    public void regresar(View view) {
        navegarAGastos();
    }

    private void cargarMovimientosGasto() {
        if (usuario == null || usuario.isEmpty()) {
            pbCargando.setVisibility(View.GONE);
            rvMovimientos.setVisibility(View.GONE);
            layoutEstadoVacio.setVisibility(View.VISIBLE);
            tvMensajeVacio.setText("No se puede cargar movimientos.");
            return;
        }

        pbCargando.setVisibility(View.VISIBLE);
        rvMovimientos.setVisibility(View.GONE);
        layoutEstadoVacio.setVisibility(View.GONE);

        SupabaseClient.obtenerListaGastos(usuario, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    Log.e("CargarMovimientos", "Error de red: " + e.getMessage());
                    pbCargando.setVisibility(View.GONE);
                    rvMovimientos.setVisibility(View.GONE);
                    layoutEstadoVacio.setVisibility(View.VISIBLE);
                    tvMensajeVacio.setText("Error de red o conexión al cargar movimientos.");
                    Snackbar.make(rootView, "Sin conexión al cargar movimientos", Snackbar.LENGTH_LONG)
                            .setAction("Reintentar", v -> cargarMovimientosGasto())
                            .show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String respuestaBody;
                boolean exitoso;
                int codigo;
                try(Response res = response){
                    respuestaBody = response.body() != null ? response.body().string().trim() : "";
                    exitoso = res.isSuccessful();
                    codigo = res.code();
                }
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    pbCargando.setVisibility(View.GONE);

                    if (exitoso) {
                        try {
                            JSONArray datosArray = new JSONArray(respuestaBody);
                            if (datosArray.length() > 0) {
                                List<Gasto> listaGastos = new ArrayList<>();
                                for (int i = 0; i < datosArray.length(); i++) {
                                    JSONObject movimientoJson = datosArray.getJSONObject(i);
                                    String motivo = movimientoJson.optString("motivo", "Gasto");
                                    double cantidad = movimientoJson.optDouble("cantidad", 0.0);
                                    listaGastos.add(new Gasto(motivo, cantidad));
                                }
                                gastoAdapter.actualizarLista(listaGastos);
                                rvMovimientos.setAlpha(0f);
                                rvMovimientos.setVisibility(View.VISIBLE);
                                rvMovimientos.animate().alpha(1f).setDuration(250).start();
                                layoutEstadoVacio.setVisibility(View.GONE);
                            } else {
                                rvMovimientos.setVisibility(View.GONE);
                                layoutEstadoVacio.setVisibility(View.VISIBLE);
                                tvMensajeVacio.setText("Aún no hay gastos registrados.");
                            }
                        } catch (JSONException e) {
                            Log.e("CargarMovimientos", "Error de parseo JSON: " + e.getMessage());
                            rvMovimientos.setVisibility(View.GONE);
                            layoutEstadoVacio.setVisibility(View.VISIBLE);
                            tvMensajeVacio.setText("Error al procesar los datos de movimientos.");
                        }
                    } else {
                        Log.e("CargarMovimientos", "Error " + codigo + ": " + respuestaBody);
                        rvMovimientos.setVisibility(View.GONE);
                        layoutEstadoVacio.setVisibility(View.VISIBLE);
                        tvMensajeVacio.setText("Error al cargar: " + response.code());
                        Snackbar.make(rootView, "Error al cargar movimientos (" + response.code() + ")", Snackbar.LENGTH_LONG)
                                .setAction("Reintentar", v -> cargarMovimientosGasto())
                                .show();
                    }
                });
            }
        });
    }
}