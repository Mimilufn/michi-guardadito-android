package com.example.michiguardadito;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.util.Log;
import android.view.View;
import android.view.animation.OvershootInterpolator;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;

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

public class GastoActivity extends AppCompatActivity {

    public static final String EXTRA_MESSAGE = "Usuario";
    String usuario;
    PieChart pieChart;
    View rootView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gasto);

        rootView = findViewById(R.id.main);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            bottomNav.setPadding(0, 0, 0, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        usuario = intent.getStringExtra(MainActivity.EXTRA_MESSAGE);

        configurarPieChart();

        bottomNav.setSelectedItemId(R.id.nav_gastos);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_gastos) {
                return true; // Ya estamos aquí
            } else if (id == R.id.nav_inicio) {
                Intent i = new Intent(GastoActivity.this, MenuActivity.class);
                i.putExtra("Usuario", usuario);
                startActivity(i);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (id == R.id.nav_presupuesto) {
                Intent i = new Intent(GastoActivity.this, PresupuestoActivity.class);
                i.putExtra("Usuario", usuario);
                startActivity(i);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (id == R.id.nav_calendario) {
                Intent i = new Intent(GastoActivity.this, CalendarioActivity.class);
                i.putExtra("Usuario", usuario);
                startActivity(i);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (id == R.id.nav_ahorros) {
                Intent i = new Intent(GastoActivity.this, AhorroActivity.class);
                i.putExtra("Usuario", usuario);
                startActivity(i);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            }
            return false;
        });

        // Micro-animación: rebote suave del botón flotante (+)
        View fab = findViewById(R.id.fabAgregarGasto);
        if (fab != null) {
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
    }

    private void configurarPieChart() {
        pieChart = findViewById(R.id.pieChart);
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setNoDataText("No hay datos de gastos para mostrar.");
        pieChart.setNoDataTextColor(Color.parseColor("#6B7A85"));
        pieChart.setHighlightPerTapEnabled(true);

        // Estilo dona
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleRadius(58f);
        pieChart.setTransparentCircleRadius(63f);
        pieChart.setHoleColor(Color.WHITE);
        pieChart.setDrawCenterText(true);
        pieChart.setDrawEntryLabels(false);

        Legend legend = pieChart.getLegend();
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setWordWrapEnabled(true);
        legend.setDrawInside(false);
        legend.setTextSize(13f);
        legend.setTextColor(Color.parseColor("#2C3E50"));
        legend.setForm(Legend.LegendForm.CIRCLE);
        legend.setFormSize(10f);
        legend.setXEntrySpace(14f);
        legend.setYEntrySpace(6f);
    }

    public void IngresoGast(View view) {
        Intent intent = new Intent(this, GastoActivity2.class);
        intent.putExtra("Usuario", usuario);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    public void regresar(View view) {
        Intent intent = new Intent(this, MenuActivity.class);
        intent.putExtra("Usuario", usuario);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        mostrarDatos(usuario);
    }

    public void mostrarDatos(String usuario) {
        if (usuario == null || usuario.isEmpty()) return;

        SupabaseClient.obtenerGastosPorMotivo(usuario, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    Log.e("GastoActivity", "Error de red: " + e.getMessage());
                    Snackbar.make(rootView, "Error de conexión al obtener gastos", Snackbar.LENGTH_LONG).show();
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
                            double totalGeneral = 0.0;

                            for (int i = 0; i < datos.length(); i++) {
                                JSONObject gasto = datos.getJSONObject(i);
                                String motivo = gasto.optString("motivo");
                                double totalCantidad = gasto.optDouble("total_cantidad", 0);

                                if (motivo != null && !motivo.isEmpty() && totalCantidad > 0) {
                                    entries.add(new PieEntry((float) totalCantidad, motivo));
                                    totalGeneral += totalCantidad;
                                }
                            }

                            if (!entries.isEmpty()) {
                                PieDataSet dataSet = new PieDataSet(entries, "");

                                int[] coloresMichi = new int[]{
                                        Color.parseColor("#C4746C"), // Terracota
                                        Color.parseColor("#8E79B0"), // Morado suave
                                        Color.parseColor("#D4A359"), // Mostaza / ocre
                                        Color.parseColor("#66A079"), // Verde salvia
                                        Color.parseColor("#5E9495"), // Verde azulado
                                        Color.parseColor("#364E5E")  // Azul pizarra
                                };
                                dataSet.setColors(coloresMichi);
                                dataSet.setSliceSpace(3f);

                                PieData pieData = new PieData(dataSet);
                                pieData.setValueFormatter(new PercentFormatter(pieChart));
                                pieData.setValueTextColor(Color.WHITE);
                                pieData.setValueTextSize(12f);

                                pieChart.setData(pieData);
                                pieChart.setCenterText(generarTextoCentro(totalGeneral));
                                pieChart.animateY(800, Easing.EaseInOutQuad);
                            } else {
                                pieChart.clear();
                                pieChart.setCenterText("");
                                Snackbar.make(rootView, "Aún no tienes gastos registrados", Snackbar.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            Log.e("GastoActivity", "Error de parseo JSON: " + e.getMessage());
                            Snackbar.make(rootView, "Error al procesar los datos del servidor", Snackbar.LENGTH_SHORT).show();
                        }
                    } else {
                        Log.e("GastoActivity", "Error " + response.code() + ": " + respuestaBody);
                        Snackbar.make(rootView, "Error al obtener gastos (" + response.code() + ")", Snackbar.LENGTH_LONG).show();
                    }
                    pieChart.invalidate();
                });
            }
        });
    }

    private SpannableString generarTextoCentro(double total) {
        String monto = String.format(Locale.US, "$%.2f", total);
        String textoCompleto = "Total\n" + monto;
        SpannableString s = new SpannableString(textoCompleto);

        // Estilo para la palabra "Total"
        s.setSpan(new RelativeSizeSpan(0.95f), 0, 5, 0);
        s.setSpan(new ForegroundColorSpan(Color.parseColor("#6B7A85")), 0, 5, 0);

        // Estilo para el monto
        s.setSpan(new RelativeSizeSpan(1.45f), 6, textoCompleto.length(), 0);
        s.setSpan(new StyleSpan(Typeface.BOLD), 6, textoCompleto.length(), 0);
        s.setSpan(new ForegroundColorSpan(Color.parseColor("#2C3E50")), 6, textoCompleto.length(), 0);

        return s;
    }
}