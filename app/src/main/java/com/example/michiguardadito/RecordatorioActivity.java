package com.example.michiguardadito;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;

public class RecordatorioActivity extends AppCompatActivity {

    String usu;
    public static final String EXTRA_MESSAGE = "Usuario";
    private EditText editTextFecha, editTextHora, editTextAsunto;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_recordatorio);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent=getIntent();
        String Usuario=MainActivity.EXTRA_MESSAGE;
        usu=intent.getStringExtra(Usuario);

        dbHelper = new DatabaseHelper(this);
        editTextFecha = findViewById(R.id.editTextDate);
        editTextHora = findViewById(R.id.editTextText2);
        editTextAsunto = findViewById(R.id.editTextText3);

        // Recibir la fecha seleccionada desde CalendarioActivity
        String fechaSeleccionada = getIntent().getStringExtra("fechaSeleccionada");
        if (fechaSeleccionada != null) {
            editTextFecha.setText(fechaSeleccionada);
        }

        editTextHora.setOnClickListener(v -> showTimePickerDialog());
    }
    private void showTimePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, selectedHour, selectedMinute) -> {
            String formattedTime = String.format("%02d:%02d", selectedHour, selectedMinute);
            editTextHora.setText(formattedTime);
        }, hour, minute, true);
        timePickerDialog.show();
    }

    public void agregarRecordatorio(View view) {
        String fecha = editTextFecha.getText().toString();
        String hora = editTextHora.getText().toString();
        String asunto = editTextAsunto.getText().toString();

        dbHelper.insertEvent(fecha, hora, asunto);

        Intent intent = new Intent();
        intent.putExtra("fecha", fecha);
        setResult(RESULT_OK, intent);
        finish();
    }
    public void regresarC(View view) {
        Intent regrC = new Intent(this, CalendarioActivity.class);
        regrC.putExtra("Usuario",usu);
        startActivity(regrC);
    }
}