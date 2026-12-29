package com.example.michiguardadito;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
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
import java.util.Locale;
import java.util.Set;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class CalendarioActivity extends AppCompatActivity {
    public static final String EXTRA_MESSAGE = "Usuario";

    private String usu;
    private MaterialCalendarView calendario;
    private RecyclerView recyclerView;
    private EventAdapter eventAdapter;
    private String selectedDate;

    private ProgressBar pbCargandoEventos;
    private View layoutEstadoVacioEventos;
    private TextView tvMensajeVacioEventos;

    // Guarda las fechas que tienen al menos un recordatorio para pintar el puntito rojo
    private final Set<CalendarDay> diasConRecordatorio = new HashSet<>();
    private CalendarDay fechaSeleccionadaDay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        com.jakewharton.threetenabp.AndroidThreeTen.init(this);
        setContentView(R.layout.activity_calendario);

        // Íconos oscuros en la barra de estado (hora, batería, WiFi) sobre fondo crema
        WindowInsetsControllerCompat controller =
                new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(true);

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
        pbCargandoEventos = findViewById(R.id.pbCargandoEventos);
        layoutEstadoVacioEventos = findViewById(R.id.layoutEstadoVacioEventos);
        tvMensajeVacioEventos = findViewById(R.id.tvMensajeVacioEventos);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        eventAdapter = new EventAdapter(new ArrayList<>(), (event, diaVacio) -> {
            if (fechaSeleccionadaDay != null) {
                if (diaVacio) {
                    diasConRecordatorio.remove(fechaSeleccionadaDay);
                    recyclerView.setVisibility(View.GONE);
                    layoutEstadoVacioEventos.setVisibility(View.VISIBLE);
                    tvMensajeVacioEventos.setText("Sin recordatorios para este día");
                } else {
                    diasConRecordatorio.add(fechaSeleccionadaDay);
                }
                refrescarDecoradores();
            }
            cargarTodosLosPuntitos();
        });
        recyclerView.setAdapter(eventAdapter);
        calendario.setSelectionColor(Color.parseColor("#364E5E"));

        // Fecha inicial = hoy en formato estándar yyyy-MM-dd
        Calendar hoy = Calendar.getInstance();
        int anio = hoy.get(Calendar.YEAR);
        int mes = hoy.get(Calendar.MONTH) + 1;
        int dia = hoy.get(Calendar.DAY_OF_MONTH);

        fechaSeleccionadaDay = CalendarDay.from(anio, mes, dia);
        calendario.setSelectedDate(fechaSeleccionadaDay);
        selectedDate = String.format(Locale.US, "%04d-%02d-%02d", anio, mes, dia);

        cargarTodosLosPuntitos();
        actualizarEventos();

        // Al tocar cualquier día en el MaterialCalendarView
        calendario.setOnDateChangedListener((widget, date, selected) -> {
            fechaSeleccionadaDay = date;
            selectedDate = String.format(Locale.US, "%04d-%02d-%02d",
                    date.getYear(), date.getMonth(), date.getDay());

            recyclerView.setAlpha(0f);
            actualizarEventos();
            recyclerView.animate().alpha(1f).setDuration(220).start();
        });

        bottomNav.setSelectedItemId(R.id.nav_calendario);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_calendario) {
                return true;
            } else if (id == R.id.nav_inicio) {
                navegarA(MenuActivity.class);
                return true;
            } else if (id == R.id.nav_gastos) {
                navegarA(GastoActivity.class);
                return true;
            } else if (id == R.id.nav_presupuesto) {
                navegarA(PresupuestoActivity.class);
                return true;
            } else if (id == R.id.nav_ahorros) {
                navegarA(AhorroActivity.class);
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

    private void navegarA(Class<?> destino) {
        Intent i = new Intent(CalendarioActivity.this, destino);
        i.putExtra("Usuario", usu);
        startActivity(i);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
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

        pbCargandoEventos.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        layoutEstadoVacioEventos.setVisibility(View.GONE);

        SupabaseClient.obtenerRecordatorios(usu, selectedDate, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    Log.e("CalendarioActivity", "Error de red: " + e.getMessage());
                    pbCargandoEventos.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.GONE);
                    layoutEstadoVacioEventos.setVisibility(View.VISIBLE);
                    tvMensajeVacioEventos.setText("Error de conexión al cargar recordatorios");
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
                    pbCargandoEventos.setVisibility(View.GONE);
                    if (exitoso) {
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

                            if (!eventosDelDia.isEmpty()) {
                                recyclerView.setVisibility(View.VISIBLE);
                                layoutEstadoVacioEventos.setVisibility(View.GONE);
                            } else {
                                recyclerView.setVisibility(View.GONE);
                                layoutEstadoVacioEventos.setVisibility(View.VISIBLE);
                                tvMensajeVacioEventos.setText("Sin recordatorios para este día");
                            }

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
                            recyclerView.setVisibility(View.GONE);
                            layoutEstadoVacioEventos.setVisibility(View.VISIBLE);
                            tvMensajeVacioEventos.setText("Error al procesar los datos");
                        }
                    } else {
                        Log.e("CalendarioActivity", "Error " + codigo + ": " + respuestaBody);
                        recyclerView.setVisibility(View.GONE);
                        layoutEstadoVacioEventos.setVisibility(View.VISIBLE);
                        tvMensajeVacioEventos.setText("Error al cargar: " + codigo);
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
        navegarA(MenuActivity.class);
    }

    private void cargarTodosLosPuntitos() {
        if (usu == null || usu.isEmpty()) return;

        SupabaseClient.obtenerFechasConRecordatorios(usu, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    Log.e("CalendarioActivity", "Error al cargar fechas: " + e.getMessage());
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String respuestaBody;
                boolean exitoso;
                try (Response res = response) {
                    respuestaBody = res.body() != null ? res.body().string().trim() : "";
                    exitoso = res.isSuccessful();
                }

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    if (exitoso) {
                        try {
                            JSONArray datos = new JSONArray(respuestaBody);
                            diasConRecordatorio.clear();

                            for (int i = 0; i < datos.length(); i++) {
                                JSONObject obj = datos.getJSONObject(i);
                                String fechaStr = obj.optString("date", "").trim();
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