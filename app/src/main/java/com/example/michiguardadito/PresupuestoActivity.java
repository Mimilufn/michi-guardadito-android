package com.example.michiguardadito;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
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

        Intent intent = getIntent();
        usuario = intent.getStringExtra(MenuActivity.EXTRA_MESSAGE);

        gasto = findViewById(R.id.totalGasto);
        ahorro = findViewById(R.id.totalAhorro);
        presupuesto = findViewById(R.id.totalPresp);
        pieChart = findViewById(R.id.pieChart);

        // Estilo visual consistente para la gráfica de dona
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleRadius(55f);
        pieChart.setTransparentCircleRadius(60f);
        pieChart.setHoleColor(Color.WHITE);
        pieChart.setEntryLabelColor(Color.BLACK);
        pieChart.setNoDataText("No hay datos de presupuesto para mostrar.");
        pieChart.setNoDataTextColor(Color.parseColor("#6B7A85"));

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
                return true; // Ya estamos aquí
            } else if (id == R.id.nav_inicio) {
                Intent i = new Intent(PresupuestoActivity.this, MenuActivity.class);
                i.putExtra("Usuario", usuario);
                startActivity(i);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (id == R.id.nav_gastos) {
                Intent i = new Intent(PresupuestoActivity.this, GastoActivity.class);
                i.putExtra("Usuario", usuario);
                startActivity(i);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (id == R.id.nav_calendario) {
                Intent i = new Intent(PresupuestoActivity.this, CalendarioActivity.class);
                i.putExtra("Usuario", usuario);
                startActivity(i);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (id == R.id.nav_ahorros) {
                Intent i = new Intent(PresupuestoActivity.this, AhorroActivity.class);
                i.putExtra("Usuario", usuario);
                startActivity(i);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            }
            return false;
        });

        mostrarTotales();
        // Micro-animación: rebote suave del botón flotante (+)
        View fab = findViewById(R.id.fabIngresarPresupuesto);
        fab.setScaleX(0f);
        fab.setScaleY(0f);
        fab.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setStartDelay(200)
                .setDuration(300)
                .setInterpolator(new android.view.animation.OvershootInterpolator())
                .start();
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
        Intent regresarIntent = new Intent(this, MenuActivity.class);
        regresarIntent.putExtra("Usuario", usuario);
        startActivity(regresarIntent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    // Micro-animación: conteo progresivo de montos
    private void animarMonto(TextView textView, double montoFinal) {
        ValueAnimator animator = ValueAnimator.ofFloat(0f, (float) montoFinal);
        animator.setDuration(600);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(animation -> {
            float valor = (float) animation.getAnimatedValue();
            textView.setText(String.format(Locale.US, "$%.2f", valor));
        });
        animator.start();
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

                                // Números con conteo animado
                                animarMonto(ahorro, totalAhorro);
                                animarMonto(gasto, totalGasto);
                                animarMonto(presupuesto, restante);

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
                        Log.e("PresupuestoActivity", "Error " + response.code() + ": " + respuestaBody);
                        Toast.makeText(PresupuestoActivity.this, "Error al obtener totales: " + response.code(), Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }
}