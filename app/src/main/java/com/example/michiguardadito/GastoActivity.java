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

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class GastoActivity extends AppCompatActivity {

    public static final String EXTRA_MESSAGE = "Usuario";
    String usuario;
    PieChart pieChart;
    RequestQueue requestQueue;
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

        Intent intent=getIntent();
        String Usuario=MainActivity.EXTRA_MESSAGE;
        usuario=intent.getStringExtra(Usuario);

        requestQueue = Volley.newRequestQueue(this);

        // Inicialización y configuración del PieChart
        pieChart = findViewById(R.id.pieChart);

        // Opcional: Configuración adicional del PieChart
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false); // Quita la descripción por defecto
        pieChart.setEntryLabelColor(android.graphics.Color.BLACK);
        pieChart.setNoDataText("No hay datos de gastos para mostrar."); // Texto si no hay datos

        pieChart.setHighlightPerTapEnabled(true); // Permite resaltar secciones al tocar

        // Llama a mostrarDatos para cargar la información
        mostrarDatos(usuario);
        }


    public void IngresoGast(View view) {
        Intent intent = new Intent(this, GastoActivity2.class);
        intent.putExtra("Usuario",usuario);
        startActivity(intent);
    }
    public void regresar(View view) {
        Intent intent = new Intent(this, MenuActivity.class);
        intent.putExtra("Usuario",usuario);
        startActivity(intent);
    }
    @Override
    protected void onResume() {
        super.onResume();
        // Llama a mostrarDatos para cargar la información cada vez que la actividad se vuelve visible
        Log.d("GastoActivity", "onResume called, refreshing data.");
        mostrarDatos(usuario);
    }
    public void mostrarDatos(String usuario){
        String url="http://10.1.0.178/login/consultaGastos.php?id_usuario=" + usuario;
        Log.d("VolleyRequest", "Obteniendo gastos desde URL: " + url);
        pieChart.clear(); // Limpiar gráfico antes de nueva petición
        pieChart.invalidate();
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> { // Lambda para Response.Listener
                    Log.d("VolleyResponse", "Respuesta: " + response.toString());
                    try {
                        String estado = response.optString("estado", "error");

                        if ("exito".equals(estado)) {
                            JSONArray datos = response.optJSONArray("datos");
                            List<PieEntry> entries = new ArrayList<>();

                            if (datos != null) {
                                for (int i = 0; i < datos.length(); i++) {
                                    JSONObject gasto = datos.getJSONObject(i);
                                    String motivo = gasto.optString("motivo");
                                    double totalCantidad = gasto.optDouble("total_cantidad");

                                    if (motivo != null && !motivo.isEmpty() && totalCantidad > 0) {
                                        entries.add(new PieEntry((float) totalCantidad, motivo));
                                    }
                                }
                            }

                            if (!entries.isEmpty()) {
                                PieDataSet dataSet = new PieDataSet(entries, "Gastos");
                                dataSet.setColors(ColorTemplate.COLORFUL_COLORS); // Colores simples
                                dataSet.setValueTextSize(12f); // Tamaño del texto de los valores

                                PieData pieData = new PieData(dataSet);
                                // Mostrar valores como porcentajes en el gráfico
                                pieData.setValueFormatter(new PercentFormatter(pieChart));
                                pieData.setValueTextColor(android.graphics.Color.BLACK);
                                pieData.setValueTextSize(12f);


                                pieChart.setData(pieData);
                            } else {
                                // No hay entradas válidas o el array 'datos' estaba vacío
                                Toast.makeText(GastoActivity.this, "No se encontraron gastos para mostrar.", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            // El estado no fue "exito"
                            String mensajeServidor = response.optString("mensaje", "Error desconocido del servidor.");
                            Toast.makeText(GastoActivity.this, mensajeServidor, Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        Log.e("VolleyResponse", "Error de parseo JSON: " + e.getMessage());
                        Toast.makeText(GastoActivity.this, "Error al procesar los datos del servidor.", Toast.LENGTH_SHORT).show();
                    }
                    pieChart.invalidate(); // Refrescar el gráfico en todos los casos (mostrará datos o NoDataText)
                },
                error -> { // Lambda para Response.ErrorListener
                    Log.e("VolleyError", "Error en Volley: " + error.toString());
                    Toast.makeText(GastoActivity.this, "Error de red o conexión. Intente más tarde.", Toast.LENGTH_LONG).show();
                    pieChart.invalidate(); // Asegurarse que muestre NoDataText si hay error de red
                });

        requestQueue.add(jsonObjectRequest);
    }
}