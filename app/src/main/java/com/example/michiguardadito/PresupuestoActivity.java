package com.example.michiguardadito;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.google.android.material.bottomnavigation.BottomNavigationView;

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
    public static final String EXTRA_MESSAGE = "Usuario";

    private TextView gasto, ahorro, presupuesto;
    private String usuario;
    private PieChart pieChart;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_presupuesto);

        Intent intent = getIntent();
        usuario = intent.getStringExtra(MenuActivity.EXTRA_MESSAGE);

        gasto = findViewById(R.id.totalGasto);
        ahorro = findViewById(R.id.totalAhorro);
        presupuesto = findViewById(R.id.totalPresp);
        pieChart = findViewById(R.id.pieChart);

        configurarPieChart();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            bottomNav.setPadding(0, 0, 0, systemBars.bottom);
            return insets;
        });

        bottomNav.setSelectedItemId(R.id.nav_presupuesto);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_presupuesto) {
                return true;
            } else if (id == R.id.nav_inicio) {
                navegarA(MenuActivity.class);
                return true;
            } else if (id == R.id.nav_gastos) {
                navegarA(GastoActivity.class);
                return true;
            } else if (id == R.id.nav_calendario) {
                navegarA(CalendarioActivity.class);
                return true;
            } else if (id == R.id.nav_ahorros) {
                navegarA(AhorroActivity.class);
                return true;
            }
            return false;
        });

        // Micro-animación: rebote suave del botón flotante (+)
        View fab = findViewById(R.id.fabIngresarPresupuesto);
        fab.setScaleX(0f);
        fab.setScaleY(0f);
        fab.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setStartDelay(200)
                .setDuration(300)
                .setInterpolator(new OvershootInterpolator())
                .start();
    }

    private void configurarPieChart() {
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleRadius(58f);
        pieChart.setTransparentCircleRadius(63f);
        pieChart.setHoleColor(Color.WHITE);
        pieChart.setCenterText("Resumen");
        pieChart.setCenterTextColor(Color.parseColor("#2C3E50"));
        pieChart.setCenterTextSize(15f);
        pieChart.setDrawEntryLabels(false); // Limpia la gráfica; los nombres van en la leyenda
        pieChart.setNoDataText("No hay datos de presupuesto para mostrar.");
        pieChart.setNoDataTextColor(Color.parseColor("#6B7A85"));

        Legend legend = pieChart.getLegend();
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);
        legend.setTextColor(Color.parseColor("#2C3E50"));
        legend.setTextSize(13f);
        legend.setXEntrySpace(16f);
    }

    private void navegarA(Class<?> destino) {
        Intent i = new Intent(PresupuestoActivity.this, destino);
        i.putExtra("Usuario", usuario);
        startActivity(i);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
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
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    public void regresar(View view) {
        navegarA(MenuActivity.class);
    }

    // Micro-animación: conteo progresivo con formato de moneda ($1,250.00)
    private void animarMonto(TextView textView, double montoFinal) {
        ValueAnimator animator = ValueAnimator.ofFloat(0f, (float) montoFinal);
        animator.setDuration(600);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(animation -> {
            float valor = (float) animation.getAnimatedValue();
            textView.setText(String.format(Locale.US, "$%,.2f", valor));
        });
        animator.start();
    }

    private void mostrarTotales() {
        if (usuario == null || usuario.isEmpty()) return;

        SupabaseClient.obtenerTotalesPresupuesto(usuario, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    Log.e("PresupuestoActivity", "Error de red: " + e.getMessage());
                    Toast.makeText(PresupuestoActivity.this, "Error de conexión al cargar totales", Toast.LENGTH_SHORT).show();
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
                    if (exitoso) {
                        try {
                            JSONArray datos = new JSONArray(respuestaBody);
                            if (datos.length() > 0) {
                                JSONObject fila = datos.getJSONObject(0);
                                double totalAhorro = fila.optDouble("total_ahorro", 0.0);
                                double totalGasto = fila.optDouble("total_gasto", 0.0);
                                double totalPres = fila.optDouble("total_presupuesto", 0.0);
                                double restante = totalPres - totalGasto;

                                animarMonto(ahorro, totalAhorro);
                                animarMonto(gasto, totalGasto);
                                animarMonto(presupuesto, restante);

                                List<PieEntry> entries = new ArrayList<>();
                                List<Integer> colores = new ArrayList<>();

                                if (totalAhorro > 0) {
                                    entries.add(new PieEntry((float) totalAhorro, "Ahorro"));
                                    colores.add(Color.parseColor("#4E7A71")); // Verde salvia
                                }
                                if (totalGasto > 0) {
                                    entries.add(new PieEntry((float) totalGasto, "Gasto"));
                                    colores.add(Color.parseColor("#C06C5D")); // Terracota
                                }
                                if (restante > 0) {
                                    entries.add(new PieEntry((float) restante, "Disponible"));
                                    colores.add(Color.parseColor("#364E5E")); // Azul pizarra
                                }

                                if (!entries.isEmpty()) {
                                    PieDataSet dataSet = new PieDataSet(entries, "");
                                    dataSet.setColors(colores);
                                    dataSet.setSliceSpace(3f);
                                    dataSet.setValueTextSize(13f);
                                    dataSet.setValueTextColor(Color.WHITE);

                                    PieData data = new PieData(dataSet);
                                    data.setValueFormatter(new PercentFormatter(pieChart));
                                    pieChart.setData(data);
                                    pieChart.animateY(700);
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
                        Log.e("PresupuestoActivity", "Error " + codigo + ": " + respuestaBody);
                        Toast.makeText(PresupuestoActivity.this, "Error al obtener totales: " + codigo, Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }
}