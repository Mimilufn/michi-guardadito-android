package com.example.michiguardadito;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class RegistrarActivity extends AppCompatActivity {

    private EditText us, con, corr;
    private Button reg;
    private String textoOriginalBoton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registrar);

        corr = findViewById(R.id.email);
        us = findViewById(R.id.username);
        con = findViewById(R.id.password);
        reg = findViewById(R.id.registerButton);

        if (reg != null) {
            textoOriginalBoton = reg.getText().toString();
        }

        // Micro-animación: entrada suave del formulario
        View[] vistas = {corr, us, con, reg};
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

        reg.setOnClickListener(v -> registrar());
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

    private void restaurarBoton() {
        if (reg != null) {
            reg.setEnabled(true);
            reg.setText(textoOriginalBoton != null ? textoOriginalBoton : "Registrarse");
        }
    }

    public void limpiarcajas() {
        corr.setText("");
        us.setText("");
        con.setText("");
    }

    public void registrar() {
        ocultarTeclado();
        String correoInput = corr.getText().toString().trim();
        String usuarioInput = us.getText().toString().trim();
        String passInput = con.getText().toString().trim();

        if (correoInput.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(correoInput).matches()) {
            corr.setError("Ingresa un correo válido");
            corr.requestFocus();
            return;
        }
        if (usuarioInput.isEmpty()) {
            us.setError("Ingresa un nombre de usuario");
            us.requestFocus();
            return;
        }
        if (passInput.length() < 6) {
            con.setError("La contraseña debe tener al menos 6 caracteres");
            con.requestFocus();
            return;
        }

        reg.setEnabled(false);
        reg.setText("Creando cuenta...");

        SupabaseClient.registrar(correoInput, usuarioInput, passInput, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    restaurarBoton();
                    Toast.makeText(RegistrarActivity.this, "Error de conexión. Intenta de nuevo.", Toast.LENGTH_SHORT).show();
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
                        Toast.makeText(RegistrarActivity.this, "¡Cuenta creada! Bienvenido", Toast.LENGTH_SHORT).show();
                        limpiarcajas();
                        Intent intent = new Intent(RegistrarActivity.this, MenuActivity.class);
                        intent.putExtra(MainActivity.EXTRA_MESSAGE, usuarioInput);
                        startActivity(intent);
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                        finish();
                    } else if (exitoso && respuestaBody.equals("false")) {
                        Toast.makeText(RegistrarActivity.this, "El usuario o correo ya existe", Toast.LENGTH_SHORT).show();
                    } else {
                        Log.e("RegistrarActivity", "Error " + codigo + ": " + respuestaBody);
                        Toast.makeText(RegistrarActivity.this, "Error al registrar: " + codigo, Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }

    public void inicio(View view) {
        ocultarTeclado();
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}