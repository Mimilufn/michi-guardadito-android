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

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class PresupuestoActivity extends AppCompatActivity {
    TextView gasto,ahorro,movimientos,presupuesto;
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
        Intent intent=getIntent();
        String Usuario=MenuActivity.EXTRA_MESSAGE;
        usuario=intent.getStringExtra(Usuario);

        gasto=(TextView) findViewById(R.id.totalGasto);
        ahorro=(TextView) findViewById(R.id.totalAhorro);
        presupuesto=(TextView) findViewById(R.id.totalPresp);

        mostrarTotales();
        pieChart = findViewById(R.id.pieChart);
    }
    @Override
    protected void onResume() {
        super.onResume();
        mostrarTotales();
    }

    public void ingresar(View view) {
        Intent siguiente = new Intent(this, RegistroPresupuesto.class);
        siguiente.putExtra("Usuario",usuario);
        startActivity(siguiente);
    }

    public void regresar(View view) {
        Intent Regresar=new Intent(this, MenuActivity.class);
        Regresar.putExtra("Usuario",usuario);
        startActivity(Regresar);
    }
    private void mostrarTotales() {
        String url = "http://10.1.0.178/login/totalesAhoyGas.php?id_usuario=" + usuario;
        Log.e("URL:", url);
        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject jsonResponse = new JSONObject(response);
                            String estado = jsonResponse.getString("estado");

                            if (estado.equals("exito")) {
                                String totalAhorro = jsonResponse.getString("total_ahorro");
                                String totalGasto = jsonResponse.getString("total_gasto");
                                String totalPres = jsonResponse.getString("total_presupuesto");

                                ahorro.setText("$" +totalAhorro);
                                gasto.setText("$" + totalGasto);
                                presupuesto.setText("$" + (Double.parseDouble(totalPres)-Double.parseDouble(totalGasto)));

                                //PIE CHART
                                List<PieEntry> entries = new ArrayList<>();
                                entries.add(new PieEntry(Float.parseFloat(totalAhorro), "Ahorro"));
                                entries.add(new PieEntry(Float.parseFloat(totalGasto), "Gasto"));
                                entries.add(new PieEntry((float) (Double.parseDouble(totalPres)-Double.parseDouble(totalGasto)), "Presupuesto"));

                                PieDataSet dataSet = new PieDataSet(entries, "-------PRESUPUESTO");
                                dataSet.setColors(ColorTemplate.COLORFUL_COLORS);

                                PieData data = new PieData(dataSet);
                                pieChart.setData(data);
                                pieChart.invalidate(); // Refrescar el gráfico

                                // Opcional: Configuración adicional del PieChart
                                pieChart.setUsePercentValues(true);
                                pieChart.getDescription().setEnabled(false);
                                pieChart.setDrawHoleEnabled(false);
                                pieChart.setEntryLabelColor(android.graphics.Color.BLACK);

                            } else {
                                String mensaje = jsonResponse.getString("mensaje");
                                Toast.makeText(PresupuestoActivity.this, "Error: " + mensaje, Toast.LENGTH_LONG).show();
                                Log.e("PresupuestoActivity", "Error de PHP: " + mensaje);
                            }
                        } catch (JSONException e) {
                            Toast.makeText(PresupuestoActivity.this, "Error al parsear JSON: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            Log.e("PresupuestoActivity", "Error al parsear JSON: " + e.getMessage());
                        }
                    }
                }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(PresupuestoActivity.this, "Error de red o servidor: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
        queue.add(stringRequest);
    }
}