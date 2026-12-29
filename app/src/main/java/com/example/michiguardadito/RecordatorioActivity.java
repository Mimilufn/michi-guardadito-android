package com.example.michiguardadito;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;
import java.util.Calendar;
import java.util.Locale;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class RecordatorioActivity extends AppCompatActivity {

    String usu;
    public static final String EXTRA_MESSAGE = "Usuario";
    private EditText editTextFecha, editTextHora, editTextAsunto;
    private Button btnGuardar;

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

        Intent intent = getIntent();
        usu = intent.getStringExtra(MainActivity.EXTRA_MESSAGE);

        editTextFecha = findViewById(R.id.editTextDate);
        editTextHora = findViewById(R.id.editTextText2);
        editTextAsunto = findViewById(R.id.editTextText3);
        btnGuardar = findViewById(R.id.button11);

        // Evita que se abra el teclado en Fecha y Hora para usar los pickers al primer toque
        editTextFecha.setFocusable(false);
        editTextFecha.setClickable(true);
        editTextHora.setFocusable(false);
        editTextHora.setClickable(true);

        String fechaSeleccionada = getIntent().getStringExtra("fechaSeleccionada");
        if (fechaSeleccionada != null && !fechaSeleccionada.isEmpty()) {
            editTextFecha.setText(fechaSeleccionada);
        }

        editTextFecha.setOnClickListener(v -> showDatePickerDialog());
        editTextHora.setOnClickListener(v -> showTimePickerDialog());

        // Micro-animación: entrada suave de la tarjeta y el botón
        animarEntrada(findViewById(R.id.cardFormularioRec), 0L);
        animarEntrada(btnGuardar, 90L);
    }

    private void animarEntrada(View vista, long delayMs) {
        if (vista == null) return;
        vista.setAlpha(0f);
        vista.setTranslationY(28f);
        vista.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(320)
                .setStartDelay(delayMs)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private void showDatePickerDialog() {
        ocultarTeclado();
        Calendar calendar = Calendar.getInstance();

        // Si ya hay una fecha escrita (yyyy-MM-dd), abre el picker en esa fecha
        String actual = editTextFecha.getText().toString().trim();
        String[] partes = actual.split("-");
        if (partes.length == 3) {
            try {
                int y = Integer.parseInt(partes[0]);
                int m = Integer.parseInt(partes[1]) - 1;
                int d = Integer.parseInt(partes[2]);
                calendar.set(y, m, d);
            } catch (NumberFormatException ignored) { }
        }

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, selectedYear, selectedMonth, selectedDay) -> {
            String formattedDate = String.format(Locale.US, "%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay);
            editTextFecha.setText(formattedDate);
        }, year, month, day);
        datePickerDialog.show();
    }

    private void showTimePickerDialog() {
        ocultarTeclado();
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, selectedHour, selectedMinute) -> {
            String formattedTime = String.format(Locale.US, "%02d:%02d", selectedHour, selectedMinute);
            editTextHora.setText(formattedTime);
        }, hour, minute, true);
        timePickerDialog.show();
    }

    private void ocultarTeclado() {
        View currentFocus = getCurrentFocus();
        if (currentFocus != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(currentFocus.getWindowToken(), 0);
            }
        }
    }

    public void agregarRecordatorio(View view) {
        ocultarTeclado();
        String fecha = editTextFecha.getText().toString().trim();
        String hora = editTextHora.getText().toString().trim();
        String asunto = editTextAsunto.getText().toString().trim();

        if (usu == null || usu.isEmpty() || fecha.isEmpty() || hora.isEmpty() || asunto.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (btnGuardar != null) {
            btnGuardar.setEnabled(false);
            btnGuardar.setText("Guardando...");
        }

        SupabaseClient.registrarRecordatorio(usu, fecha, hora, asunto, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    restaurarBoton();
                    Toast.makeText(RecordatorioActivity.this, "Error de conexión", Toast.LENGTH_SHORT).show();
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
                    restaurarBoton();
                    if (exitoso && respuestaBody.equals("true")) {
                        Toast.makeText(RecordatorioActivity.this, "¡Recordatorio guardado!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent();
                        intent.putExtra("fecha", fecha);
                        setResult(RESULT_OK, intent);
                        finish();
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    } else {
                        Log.e("RecordatorioActivity", "Error " + codigo + ": " + respuestaBody);
                        Toast.makeText(RecordatorioActivity.this, "Error al guardar: " + codigo, Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }

    private void restaurarBoton() {
        if (btnGuardar != null) {
            btnGuardar.setEnabled(true);
            btnGuardar.setText("Guardar recordatorio");
        }
    }

    public void regresarC(View view) {
        ocultarTeclado();
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}