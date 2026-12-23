package com.example.michiguardadito;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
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
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class GastoActivity extends AppCompatActivity {

    public static final String EXTRA_MESSAGE = "Usuario";
    String usuario;
    PieChart pieChart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gasto);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        usuario = intent.getStringExtra(MainActivity.EXTRA_MESSAGE);


        pieChart = findViewById(R.id.pieChart);
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setNoDataText("No hay datos de gastos para mostrar.");
        pieChart.setHighlightPerTapEnabled(true);

        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleRadius(52f);
        pieChart.setTransparentCircleRadius(57f);
        pieChart.setHoleColor(android.graphics.Color.WHITE);


        pieChart.setDrawEntryLabels(false);

        com.github.mikephil.charting.components.Legend legend = pieChart.getLegend();
        legend.setVerticalAlignment(com.github.mikephil.charting.components.Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(com.github.mikephil.charting.components.Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(com.github.mikephil.charting.components.Legend.LegendOrientation.HORIZONTAL);
        legend.setWordWrapEnabled(true);
        legend.setDrawInside(false);
        legend.setTextSize(13f);
        legend.setTextColor(android.graphics.Color.parseColor("#2C3E50"));
        legend.setForm(com.github.mikephil.charting.components.Legend.LegendForm.CIRCLE);
        legend.setFormSize(10f);
        legend.setXEntrySpace(14f);

        mostrarDatos(usuario);
    }

    public void IngresoGast(View view) {
        Intent intent = new Intent(this, GastoActivity2.class);
        intent.putExtra("Usuario", usuario);
        startActivity(intent);
    }

    public void regresar(View view) {
        Intent intent = new Intent(this, MenuActivity.class);
        intent.putExtra("Usuario", usuario);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d("GastoActivity", "onResume called, refreshing data.");
        mostrarDatos(usuario);
    }

    public void mostrarDatos(String usuario) {
        if (usuario == null || usuario.isEmpty()) return;

        pieChart.clear();
        pieChart.invalidate();

        SupabaseClient.obtenerGastosPorMotivo(usuario, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    Log.e("GastoActivity", "Error de red: " + e.getMessage());
                    Toast.makeText(GastoActivity.this, "Error de conexión: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    pieChart.invalidate();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String respuestaBody = response.body() != null ? response.body().string().trim() : "";

                runOnUiThread(() -> {
                    if (response.isSuccessful()) {
                        try {
                            JSONArray datos = new JSONArray(respuestaBody);
                            List<PieEntry> entries = new ArrayList<>();

                            for (int i = 0; i < datos.length(); i++) {
                                JSONObject gasto = datos.getJSONObject(i);
                                String motivo = gasto.optString("motivo");
                                double totalCantidad = gasto.optDouble("total_cantidad", 0);

                                if (motivo != null && !motivo.isEmpty() && totalCantidad > 0) {
                                    entries.add(new PieEntry((float) totalCantidad, motivo));
                                }
                            }

                            if (!entries.isEmpty()) {
                                PieDataSet dataSet = new PieDataSet(entries, "");

                                // Paleta de colores suaves acorde a MichiGuardadito
                                int[] coloresMichi = new int[]{
                                        android.graphics.Color.parseColor("#C4746C"), // Terracota
                                        android.graphics.Color.parseColor("#8E79B0"), // Morado suave
                                        android.graphics.Color.parseColor("#D4A359"), // Mostaza / ocre
                                        android.graphics.Color.parseColor("#66A079"), // Verde salvia
                                        android.graphics.Color.parseColor("#5E9495"), // Verde azulado
                                        android.graphics.Color.parseColor("#364E5E")  // Azul pizarra
                                };
                                dataSet.setColors(coloresMichi);
                                dataSet.setSliceSpace(3f); // Pequeña separación blanca entre rebanadas

                                PieData pieData = new PieData(dataSet);
                                pieData.setValueFormatter(new PercentFormatter(pieChart));
                                pieData.setValueTextColor(android.graphics.Color.WHITE);
                                pieData.setValueTextSize(12f);

                                pieChart.setData(pieData);
                            } else {
                                Toast.makeText(GastoActivity.this, "No se encontraron gastos para mostrar.", Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            Log.e("GastoActivity", "Error de parseo JSON: " + e.getMessage());
                            Toast.makeText(GastoActivity.this, "Error al procesar los datos del servidor.", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Log.e("GastoActivity", "Error " + response.code() + ": " + respuestaBody);
                        Toast.makeText(GastoActivity.this, "Error al obtener gastos: " + response.code(), Toast.LENGTH_LONG).show();
                    }
                    pieChart.invalidate();
                });
            }
        });
    }
}