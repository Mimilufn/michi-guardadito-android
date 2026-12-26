package com.example.michiguardadito;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.prolificinteractive.materialcalendarview.CalendarDay;
import com.prolificinteractive.materialcalendarview.MaterialCalendarView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class CalendarioActivity extends AppCompatActivity {
    String usu;
    public static final String EXTRA_MESSAGE = "Usuario";
    private MaterialCalendarView calendario;
    private RecyclerView recyclerView;
    private EventAdapter eventAdapter;
    private String selectedDate;

    // Guarda las fechas que tienen al menos un recordatorio para pintar el puntito rojo
    private final Set<CalendarDay> diasConRecordatorio = new HashSet<>();
    private CalendarDay fechaSeleccionadaDay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        com.jakewharton.threetenabp.AndroidThreeTen.init(this);
        setContentView(R.layout.activity_calendario);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            bottomNav.setPadding(0, 0, 0, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        usu = intent.getStringExtra(MainActivity.EXTRA_MESSAGE);

        calendario = findViewById(R.id.calendarView);
        recyclerView = findViewById(R.id.recyclerViewEventos);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        eventAdapter = new EventAdapter(new ArrayList<>());
        recyclerView.setAdapter(eventAdapter);
        calendario.setSelectionColor(Color.parseColor("#364E5E"));

        // Fecha inicial = hoy
        Calendar hoy = Calendar.getInstance();
        int anio = hoy.get(Calendar.YEAR);
        int mes = hoy.get(Calendar.MONTH) + 1;
        int dia = hoy.get(Calendar.DAY_OF_MONTH);

        fechaSeleccionadaDay = CalendarDay.from(anio, mes, dia);
        calendario.setSelectedDate(fechaSeleccionadaDay);
        selectedDate = anio + "-" + mes + "-" + dia;

        cargarTodosLosPuntitos();
        actualizarEventos();

        // Al tocar cualquier día en el MaterialCalendarView
        calendario.setOnDateChangedListener((widget, date, selected) -> {
            fechaSeleccionadaDay = date;
            selectedDate = date.getYear() + "-" + date.getMonth() + "-" + date.getDay();

            recyclerView.setAlpha(0f);
            actualizarEventos();
            recyclerView.animate().alpha(1f).setDuration(220).start();
        });

        bottomNav.setSelectedItemId(R.id.nav_calendario);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_calendario) {
                return true; // Ya estamos aquí
            } else if (id == R.id.nav_inicio) {
                Intent i = new Intent(CalendarioActivity.this, MenuActivity.class);
                i.putExtra("Usuario", usu);
                startActivity(i);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (id == R.id.nav_gastos) {
                Intent i = new Intent(CalendarioActivity.this, GastoActivity.class);
                i.putExtra("Usuario", usu);
                startActivity(i);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (id == R.id.nav_presupuesto) {
                Intent i = new Intent(CalendarioActivity.this, PresupuestoActivity.class);
                i.putExtra("Usuario", usu);
                startActivity(i);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (id == R.id.nav_ahorros) {
                Intent i = new Intent(CalendarioActivity.this, AhorroActivity.class);
                i.putExtra("Usuario", usu);
                startActivity(i);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            }
            return false;
        });

        // Micro-animación: rebote suave del botón flotante (+)
        View fab = findViewById(R.id.fabNuevoRecordatorio);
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

    public void IngresarRec(View view) {
        Intent ingr = new Intent(this, RecordatorioActivity.class);
        ingr.putExtra("Usuario", usu);
        ingr.putExtra("fechaSeleccionada", selectedDate);
        startActivityForResult(ingr, 1);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            cargarTodosLosPuntitos();
            actualizarEventos();
        }
    }

    private void actualizarEventos() {
        if (usu == null || usu.isEmpty() || selectedDate == null) return;

        SupabaseClient.obtenerRecordatorios(usu, selectedDate, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() ->
                        Log.e("CalendarioActivity", "Error de red: " + e.getMessage())
                );
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String respuestaBody = response.body() != null ? response.body().string().trim() : "";

                runOnUiThread(() -> {
                    if (response.isSuccessful()) {
                        try {
                            JSONArray datos = new JSONArray(respuestaBody);
                            List<Event> eventosDelDia = new ArrayList<>();

                            for (int i = 0; i < datos.length(); i++) {
                                JSONObject obj = datos.getJSONObject(i);
                                eventosDelDia.add(new Event(
                                        obj.optInt("id"),
                                        obj.optString("title"),
                                        obj.optString("date"),
                                        obj.optString("hora")
                                ));
                            }
                            eventAdapter.updateEventList(eventosDelDia);

                            // Actualiza el puntito rojo para el día seleccionado
                            if (fechaSeleccionadaDay != null) {
                                if (!eventosDelDia.isEmpty()) {
                                    diasConRecordatorio.add(fechaSeleccionadaDay);
                                } else {
                                    diasConRecordatorio.remove(fechaSeleccionadaDay);
                                }
                                refrescarDecoradores();
                            }
                        } catch (JSONException e) {
                            Log.e("CalendarioActivity", "Error al parsear JSON: " + e.getMessage());
                        }
                    } else {
                        Log.e("CalendarioActivity", "Error " + response.code() + ": " + respuestaBody);
                        Toast.makeText(CalendarioActivity.this, "Error al cargar recordatorios", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private void refrescarDecoradores() {
        calendario.removeDecorators();
        if (!diasConRecordatorio.isEmpty()) {
            calendario.addDecorator(new EventDecorator(
                    Color.parseColor("#D94343"),
                    diasConRecordatorio
            ));
        }
    }

    public void Regre(View view) {
        Intent regr = new Intent(this, MenuActivity.class);
        regr.putExtra("Usuario", usu);
        startActivity(regr);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    private void cargarTodosLosPuntitos() {
        if (usu == null || usu.isEmpty()) return;

        SupabaseClient.obtenerFechasConRecordatorios(usu, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() ->
                        Log.e("CalendarioActivity", "Error al cargar fechas: " + e.getMessage())
                );
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String respuestaBody = response.body() != null ? response.body().string().trim() : "";

                runOnUiThread(() -> {
                    if (response.isSuccessful()) {
                        try {
                            JSONArray datos = new JSONArray(respuestaBody);
                            diasConRecordatorio.clear();

                            for (int i = 0; i < datos.length(); i++) {
                                JSONObject obj = datos.getJSONObject(i);
                                String fechaStr = obj.optString("date", "").trim(); // formato esperado: yyyy-MM-dd
                                if (!fechaStr.isEmpty()) {
                                    String[] partes = fechaStr.split("-");
                                    if (partes.length == 3) {
                                        int anio = Integer.parseInt(partes[0]);
                                        int mes = Integer.parseInt(partes[1]);
                                        int dia = Integer.parseInt(partes[2]);
                                        diasConRecordatorio.add(CalendarDay.from(anio, mes, dia));
                                    }
                                }
                            }
                            refrescarDecoradores();
                        } catch (Exception e) {
                            Log.e("CalendarioActivity", "Error al parsear fechas: " + e.getMessage());
                        }
                    }
                });
            }
        });
    }
}