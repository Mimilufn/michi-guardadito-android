package com.example.michiguardadito;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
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

        salir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                salirr();
            }
        });

        ingr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ingresar();
            }
        });

        reg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registrar();
            }
        });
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

        SupabaseClient.login(usuarioInput, passInput, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() ->
                        Toast.makeText(MainActivity.this, "Error de conexión: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String respuestaBody = response.body() != null ? response.body().string() : "";

                runOnUiThread(() -> {
                    if (response.isSuccessful() && !respuestaBody.equals("[]") && !respuestaBody.isEmpty()) {
                        Toast.makeText(MainActivity.this, "Bienvenido", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(MainActivity.this, MenuActivity.class);
                        intent.putExtra("Usuario", usuarioInput);
                        limpiarcajas();
                        startActivity(intent);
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
    }

    public void salirr() {
        finish();
    }
}