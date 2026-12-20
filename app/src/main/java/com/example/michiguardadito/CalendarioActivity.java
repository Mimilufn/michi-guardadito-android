package com.example.michiguardadito;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.CalendarView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;


public class CalendarioActivity extends AppCompatActivity {
    String usu;
    public static final String EXTRA_MESSAGE = "Usuario";
    private CalendarView calendario;
    private RecyclerView recyclerView;
    private com.example.michiguardadito.EventAdapter eventAdapter;
    private DatabaseHelper dbHelper;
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

        Intent intent=getIntent();
        String Usuario=MainActivity.EXTRA_MESSAGE;
        usu=intent.getStringExtra(Usuario);

        calendario = findViewById(R.id.calendarView);
        recyclerView = findViewById(R.id.recyclerViewEventos);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        dbHelper = new DatabaseHelper(this);
        eventAdapter = new com.example.michiguardadito.EventAdapter(new ArrayList<>(), dbHelper);
        recyclerView.setAdapter(eventAdapter);

        // Capturar fecha seleccionada
        calendario.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            selectedDate = year + "-" + (month + 1) + "-" + dayOfMonth;
            actualizarEventos();
        });
    }
    public void IngresarRec(View view) {
        Intent ingr = new Intent(this, RecordatorioActivity.class);
        ingr.putExtra("Usuario",usu);
        ingr.putExtra("fechaSeleccionada", selectedDate); // Enviar la fecha seleccionada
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
        List<Event> eventosDelDia = dbHelper.getEventsByDate(selectedDate);
        eventAdapter.updateEventList(eventosDelDia);
    }
    public void Regre(View view) {
        Intent regr= new Intent(this, MenuActivity.class);
        regr.putExtra("Usuario",usu);
        startActivity(regr);
    }
}