package com.example.michiguardadito;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class PresupuestoActivity extends AppCompatActivity {
    TextView gasto, ahorro, presupuesto;
    public static final String EXTRA_MESSAGE = "Usuario";
    String usuario;
    PieChart pieChart;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_presupuesto);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        usuario = intent.getStringExtra(MenuActivity.EXTRA_MESSAGE);

        gasto = findViewById(R.id.totalGasto);
        ahorro = findViewById(R.id.totalAhorro);
        presupuesto = findViewById(R.id.totalPresp);
        pieChart = findViewById(R.id.pieChart);

        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(false);
        pieChart.setEntryLabelColor(android.graphics.Color.BLACK);
        pieChart.setNoDataText("No hay datos de presupuesto para mostrar.");

        mostrarTotales();
    }

    @Override
    protected void onResume() {
        super.onResume();
        mostrarTotales();
    }

    public void ingresar(View view) {
        Intent siguiente = new Intent(this, RegistroPresupuesto.class);
        siguiente.putExtra("Usuario", usuario);
        startActivity(siguiente);
    }

    public void regresar(View view) {
        Intent regresarIntent = new Intent(this, MenuActivity.class);
        regresarIntent.putExtra("Usuario", usuario);
        startActivity(regresarIntent);
        finish();
    }

    private void mostrarTotales() {
        if (usuario == null || usuario.isEmpty()) return;

        SupabaseClient.obtenerTotalesPresupuesto(usuario, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    Log.e("PresupuestoActivity", "Error de red: " + e.getMessage());
                    Toast.makeText(PresupuestoActivity.this, "Error de conexión: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String respuestaBody = response.body() != null ? response.body().string().trim() : "";

                runOnUiThread(() -> {
                    if (response.isSuccessful()) {
                        try {
                            JSONArray datos = new JSONArray(respuestaBody);
                            if (datos.length() > 0) {
                                JSONObject fila = datos.getJSONObject(0);
                                double totalAhorro = fila.optDouble("total_ahorro", 0.0);
                                double totalGasto = fila.optDouble("total_gasto", 0.0);
                                double totalPres = fila.optDouble("total_presupuesto", 0.0);
                                double restante = totalPres - totalGasto;

                                ahorro.setText(String.format(Locale.US, "$%.2f", totalAhorro));
                                gasto.setText(String.format(Locale.US, "$%.2f", totalGasto));
                                presupuesto.setText(String.format(Locale.US, "$%.2f", restante));

                                List<PieEntry> entries = new ArrayList<>();
                                if (totalAhorro > 0) entries.add(new PieEntry((float) totalAhorro, "Ahorro"));
                                if (totalGasto > 0) entries.add(new PieEntry((float) totalGasto, "Gasto"));
                                if (restante > 0) entries.add(new PieEntry((float) restante, "Presupuesto"));

                                if (!entries.isEmpty()) {
                                    PieDataSet dataSet = new PieDataSet(entries, "PRESUPUESTO");
                                    dataSet.setColors(ColorTemplate.COLORFUL_COLORS);
                                    dataSet.setValueTextSize(12f);

                                    PieData data = new PieData(dataSet);
                                    pieChart.setData(data);
                                } else {
                                    pieChart.clear();
                                }
                                pieChart.invalidate();
                            }
                        } catch (JSONException e) {
                            Log.e("PresupuestoActivity", "Error al parsear JSON: " + e.getMessage());
                            Toast.makeText(PresupuestoActivity.this, "Error al procesar los datos.", Toast.LENGTH_LONG).show();
                        }
                    } else {
                        Log.e("PresupuestoActivity", "Error " + response.code() + ": " + respuestaBody);
                        Toast.makeText(PresupuestoActivity.this, "Error al obtener totales: " + response.code(), Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }
}