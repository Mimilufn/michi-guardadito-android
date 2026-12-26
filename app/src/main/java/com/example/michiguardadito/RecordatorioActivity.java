package com.example.michiguardadito;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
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

        String fechaSeleccionada = getIntent().getStringExtra("fechaSeleccionada");
        if (fechaSeleccionada != null) {
            editTextFecha.setText(fechaSeleccionada);
        }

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

    private void showTimePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, selectedHour, selectedMinute) -> {
            String formattedTime = String.format(Locale.US, "%02d:%02d", selectedHour, selectedMinute);
            editTextHora.setText(formattedTime);
        }, hour, minute, true);
        timePickerDialog.show();
    }

    public void agregarRecordatorio(View view) {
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
                    restaurarBoton();
                    Toast.makeText(RecordatorioActivity.this, "Error de conexión", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String respuestaBody = response.body() != null ? response.body().string().trim() : "";

                runOnUiThread(() -> {
                    restaurarBoton();
                    if (response.isSuccessful() && respuestaBody.equals("true")) {
                        Toast.makeText(RecordatorioActivity.this, "¡Recordatorio guardado!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent();
                        intent.putExtra("fecha", fecha);
                        setResult(RESULT_OK, intent);
                        finish();
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    } else {
                        Log.e("RecordatorioActivity", "Error " + response.code() + ": " + respuestaBody);
                        Toast.makeText(RecordatorioActivity.this, "Error al guardar: " + response.code(), Toast.LENGTH_LONG).show();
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
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}