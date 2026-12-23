package com.example.michiguardadito;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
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

public class GastoActivity2 extends AppCompatActivity {
    Spinner sp;
    public static final String EXTRA_MESSAGE = "Usuario";
    TextView movimientos;
    EditText cantAho;
    String usuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gasto2);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        usuario = intent.getStringExtra(MainActivity.EXTRA_MESSAGE);

        movimientos = findViewById(R.id.movimientos);
        movimientos.setMovementMethod(new ScrollingMovementMethod());

        cantAho = findViewById(R.id.Cantahorro);
        sp = findViewById(R.id.spinner);
        String[] opcGasto = {"Selccione una categoria", "Renta", "Reparaciones", "Transporte", "Alimentación", "Deudas", "Servicios", "Salud",
                "Cuidado Personal", "Entretenimiento", "Educación", "Extras"};

        ArrayAdapter<String> lista = new ArrayAdapter<>(this, R.layout.item_spinner_michi, opcGasto);
        lista.setDropDownViewResource(R.layout.item_spinner_dropdown_michi);
        sp.setAdapter(lista);


        cargarMovimientosGasto();
    }

    public void IngresoGast(View view) {
        String cantidadStr = cantAho.getText().toString().trim();
        String motivo = sp.getSelectedItem().toString();

        if (cantidadStr.isEmpty() || motivo.isEmpty()) {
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

        SupabaseClient.registrarGasto(usuario, motivo, cantidad, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() ->
                        Toast.makeText(GastoActivity2.this, "Error de conexión", Toast.LENGTH_SHORT).show()
                );
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String respuestaBody = response.body() != null ? response.body().string().trim() : "";

                runOnUiThread(() -> {
                    if (response.isSuccessful() && respuestaBody.equals("true")) {
                        Toast.makeText(GastoActivity2.this, "¡Gasto Registrado!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(GastoActivity2.this, GastoActivity.class);
                        intent.putExtra("Usuario", usuario);
                        startActivity(intent);
                        finish();
                    } else {
                        Log.e("GastoActivity2", "Error " + response.code() + ": " + respuestaBody);
                        Toast.makeText(GastoActivity2.this, "Error al registrar: " + response.code(), Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }

    public void regresar(View view) {
        Intent intent = new Intent(this, GastoActivity.class);
        intent.putExtra("Usuario", usuario);
        startActivity(intent);
        finish();
    }

    private void cargarMovimientosGasto() {
        if (usuario == null || usuario.isEmpty()) {
            if (movimientos != null) movimientos.setText("No se puede cargar movimientos");
            return;
        }

        if (movimientos != null) movimientos.setText("Cargando movimientos...");

        SupabaseClient.obtenerListaGastos(usuario, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    Log.e("CargarMovimientos", "Error de red: " + e.getMessage());
                    if (movimientos != null) {
                        movimientos.setText("Error de red o conexión al cargar movimientos.");
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String respuestaBody = response.body() != null ? response.body().string().trim() : "";

                runOnUiThread(() -> {
                    if (response.isSuccessful()) {
                        try {
                            JSONArray datosArray = new JSONArray(respuestaBody);
                            if (datosArray.length() > 0) {
                                StringBuilder sb = new StringBuilder();
                                for (int i = 0; i < datosArray.length(); i++) {
                                    JSONObject movimientoJson = datosArray.getJSONObject(i);
                                    String motivo = movimientoJson.optString("motivo", "Motivo desc.");
                                    double cantidad = movimientoJson.optDouble("cantidad", 0.0);
                                    sb.append(motivo)
                                            .append(": $")
                                            .append(String.format(Locale.US, "%.2f", cantidad))
                                            .append("\n\n");
                                }
                                movimientos.setText(sb.toString());
                            } else {
                                movimientos.setText("No hay movimientos de gasto registrados.");
                            }
                        } catch (JSONException e) {
                            Log.e("CargarMovimientos", "Error de parseo JSON: " + e.getMessage());
                            movimientos.setText("Error al procesar los datos de movimientos.");
                        }
                    } else {
                        Log.e("CargarMovimientos", "Error " + response.code() + ": " + respuestaBody);
                        movimientos.setText("Error al cargar: " + response.code());
                    }
                });
            }
        });
    }
}