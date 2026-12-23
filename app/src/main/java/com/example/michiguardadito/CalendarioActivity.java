package com.example.michiguardadito;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.CalendarView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class CalendarioActivity extends AppCompatActivity {
    String usu;
    public static final String EXTRA_MESSAGE = "Usuario";
    private CalendarView calendario;
    private RecyclerView recyclerView;
    private EventAdapter eventAdapter;
    private String selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_calendario);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        usu = intent.getStringExtra(MainActivity.EXTRA_MESSAGE);

        calendario = findViewById(R.id.calendarView);
        recyclerView = findViewById(R.id.recyclerViewEventos);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        eventAdapter = new EventAdapter(new ArrayList<>());
        recyclerView.setAdapter(eventAdapter);

        Calendar hoy = Calendar.getInstance();
        selectedDate = hoy.get(Calendar.YEAR) + "-" + (hoy.get(Calendar.MONTH) + 1) + "-" + hoy.get(Calendar.DAY_OF_MONTH);
        actualizarEventos();

        calendario.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            selectedDate = year + "-" + (month + 1) + "-" + dayOfMonth;
            actualizarEventos();
        });
    }

    public void IngresarRec(View view) {
        Intent ingr = new Intent(this, RecordatorioActivity.class);
        ingr.putExtra("Usuario", usu);
        ingr.putExtra("fechaSeleccionada", selectedDate);
        startActivityForResult(ingr, 1);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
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

    public void Regre(View view) {
        Intent regr = new Intent(this, MenuActivity.class);
        regr.putExtra("Usuario", usu);
        startActivity(regr);
        finish();
    }
}