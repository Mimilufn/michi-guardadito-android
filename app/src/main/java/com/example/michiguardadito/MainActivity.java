package com.example.michiguardadito;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_MESSAGE = "Usuario";
    EditText us, con;
    Button ingr, reg, salir;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        us = findViewById(R.id.username);
        con = findViewById(R.id.password);
        ingr = findViewById(R.id.loginButton);
        reg = findViewById(R.id.registerButton);
        salir = findViewById(R.id.salir);

        // Micro-animación: entrada suave del formulario
        View[] vistas = {us, con, ingr, reg, salir};
        for (int i = 0; i < vistas.length; i++) {
            View v = vistas[i];
            if (v == null) continue;
            v.setAlpha(0f);
            v.setTranslationY(30f);
            v.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(350)
                    .setStartDelay(i * 60L)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }

        salir.setOnClickListener(v -> salirr());
        ingr.setOnClickListener(v -> ingresar());
        reg.setOnClickListener(v -> registrar());
    }

    public void limpiarcajas() {
        us.setText("");
        con.setText("");
    }

    public void ingresar() {
        String usuarioInput = us.getText().toString().trim();
        String passInput = con.getText().toString().trim();

        if (usuarioInput.isEmpty() || passInput.isEmpty()) {
            Toast.makeText(MainActivity.this, "Faltan datos", Toast.LENGTH_SHORT).show();
            return;
        }

        // Evitar dobles clics y mostrar estado de carga
        ingr.setEnabled(false);
        ingr.setText("Ingresando...");

        SupabaseClient.login(usuarioInput, passInput, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    ingr.setEnabled(true);
                    ingr.setText("Iniciar sesión");
                    Toast.makeText(MainActivity.this, "Error de conexión: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String respuestaBody = response.body() != null ? response.body().string() : "";

                runOnUiThread(() -> {
                    ingr.setEnabled(true);
                    ingr.setText("Iniciar sesión");

                    if (response.isSuccessful() && !respuestaBody.equals("[]") && !respuestaBody.isEmpty()) {
                        Toast.makeText(MainActivity.this, "Bienvenido", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(MainActivity.this, MenuActivity.class);
                        intent.putExtra("Usuario", usuarioInput);
                        limpiarcajas();
                        startActivity(intent);
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                        finish();
                    } else {
                        Toast.makeText(MainActivity.this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    public void registrar() {
        Intent intent = new Intent(MainActivity.this, RegistrarActivity.class);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    public void salirr() {
        finish();
    }
}