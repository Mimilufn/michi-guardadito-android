package com.example.michiguardadito;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.JsonRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class RegistrarActivity extends AppCompatActivity implements Response.Listener<JSONObject>, Response.ErrorListener {
    RequestQueue rq;
    JsonRequest jrq;
    EditText us,con,corr;
    Button reg;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registrar);

        corr=(EditText) findViewById(R.id.email);
        us=(EditText) findViewById(R.id.username);
        con=(EditText) findViewById(R.id.password);

        reg=(Button) findViewById(R.id.registerButton);
        rq = Volley.newRequestQueue(this);

        reg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registrar();

            }
        });
    }
    @Override
    public void onErrorResponse(VolleyError error) {}

    @Override
    public void onResponse(JSONObject response) {
        limpiarcajas();}
    public void limpiarcajas(){
        us.setText("");
        con.setText("");
    }
    public void registrar() {
        String correoInput = corr.getText().toString().trim();
        String usuarioInput = us.getText().toString().trim();
        String passInput = con.getText().toString().trim();

        if (correoInput.isEmpty() || usuarioInput.isEmpty() || passInput.isEmpty()) {
            Toast.makeText(RegistrarActivity.this, "Faltan datos", Toast.LENGTH_SHORT).show();
            return;
        }

        SupabaseClient.registrar(correoInput, usuarioInput, passInput, new okhttp3.Callback() {
            @Override
            public void onFailure(okhttp3.Call call, java.io.IOException e) {
                runOnUiThread(() ->
                        Toast.makeText(RegistrarActivity.this, "Error de conexión", Toast.LENGTH_SHORT).show()
                );
            }

            @Override
            public void onResponse(okhttp3.Call call, okhttp3.Response response) throws java.io.IOException {
                String respuestaBody = response.body() != null ? response.body().string().trim() : "";

                runOnUiThread(() -> {
                    if (response.isSuccessful() && respuestaBody.equals("true")) {
                        Toast.makeText(RegistrarActivity.this, "¡Cuenta creada! Bienvenido", Toast.LENGTH_SHORT).show();
                        limpiarcajas();
                        Intent intent = new Intent(RegistrarActivity.this, MenuActivity.class);
                        intent.putExtra("Usuario", usuarioInput);
                        startActivity(intent);
                        finish();
                    } else if (response.isSuccessful() && respuestaBody.equals("false")) {
                        Toast.makeText(RegistrarActivity.this, "El usuario o correo ya existe", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(
                                RegistrarActivity.this,
                                "Error " + response.code() + ": " + respuestaBody,
                                Toast.LENGTH_LONG
                        ).show();
                        //Toast.makeText(RegistrarActivity.this, "Error al registrar: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    public void inicio(View view) {
        finish();
    }
}