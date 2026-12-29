package com.example.michiguardadito;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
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
import okhttp3.ResponseBody;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_MESSAGE = "Usuario";
    private EditText us, con;
    private Button ingr, reg, salir;
    private String textoOriginalBoton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        us = findViewById(R.id.username);
        con = findViewById(R.id.password);
        ingr = findViewById(R.id.loginButton);
        reg = findViewById(R.id.registerButton);
        salir = findViewById(R.id.salir);

        if (ingr != null) {
            textoOriginalBoton = ingr.getText().toString();
        }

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
        if (ingr != null) {
            ingr.setEnabled(true);
            ingr.setText(textoOriginalBoton != null ? textoOriginalBoton : "Iniciar sesión");
        }
    }

    public void limpiarcajas() {
        us.setText("");
        con.setText("");
    }

    public void ingresar() {
        ocultarTeclado();
        String usuarioInput = us.getText().toString().trim();
        String passInput = con.getText().toString().trim();

        if (usuarioInput.isEmpty()) {
            us.setError("Ingresa tu usuario");
            us.requestFocus();
            return;
        }
        if (passInput.isEmpty()) {
            con.setError("Ingresa tu contraseña");
            con.requestFocus();
            return;
        }

        // Evitar dobles clics y mostrar estado de carga
        ingr.setEnabled(false);
        ingr.setText("Ingresando...");

        SupabaseClient.login(usuarioInput, passInput, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    restaurarBoton();
                    Toast.makeText(MainActivity.this, "Error de conexión. Intenta de nuevo.", Toast.LENGTH_LONG).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String respuestaBody;
                try (Response res = response){
                respuestaBody = res.body() != null ? res.body().string().trim() : "";
                boolean exito = res.isSuccessful() && !respuestaBody.equals("[]") && !respuestaBody.isEmpty();

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    restaurarBoton();

                    if (exito) {
                        Toast.makeText(MainActivity.this, "!Bienvenido!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(MainActivity.this, MenuActivity.class);
                        intent.putExtra(EXTRA_MESSAGE, usuarioInput);
                        limpiarcajas();
                        startActivity(intent);
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                        finish();
                    }else{
                        Toast.makeText(MainActivity.this, "Usuario o contrasena incorrecto", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }
    });}

    public void registrar() {
        ocultarTeclado();
        Intent intent = new Intent(MainActivity.this, RegistrarActivity.class);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    public void salirr() {
        finish();
    }
}