package com.example.michiguardadito;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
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
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class AhorroActivity extends AppCompatActivity implements Response.Listener<JSONObject>, Response.ErrorListener {
    private EditText motivo;
    private EditText ahorro;
    private String id_usuario;
    public static final String EXTRA_MESSAGE = "Usuario";
    private TextView total;
    private Button btna;
    RequestQueue rq;
    @SuppressLint("MissingInflatedId")

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ahorro);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        ahorro=(EditText) findViewById(R.id.Cantahorro);
        motivo=(EditText) findViewById(R.id.MotivoA);
        total=(TextView) findViewById(R.id.tot);
        rq = Volley.newRequestQueue(this);
        btna=(Button) findViewById(R.id.ahorro);

        Intent intent = getIntent();
        id_usuario = intent.getStringExtra("Usuario");

        btna.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registrarAhorro();

            }
        });
        mostrarAhorro();
    }
    @Override
    public void onErrorResponse(VolleyError error) {

    }

    @Override
    public void onResponse(JSONObject response) {
        limpiarcajas();

    }
    public void limpiarcajas(){
        if (motivo.getText().length() > 0) {
            motivo.setText("");
        }
        if (ahorro.getText().length() > 0) {
            ahorro.setText("");
        }

    }
    public void registrarAhorro() {
        if (!motivo.getText().toString().isEmpty() && !ahorro.getText().toString().isEmpty()) {
            String url = "http://10.1.0.178/login/Ahorro.php?id_usuario=" + id_usuario + "&motivo=" + motivo.getText().toString() + "&cantidad=" + ahorro.getText().toString();
            RequestQueue queue = Volley.newRequestQueue(this);
            StringRequest stringRequest = new StringRequest(Request.Method.GET, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d("REGISTRO_AHORRO_RESPONSE", "Respuesta del servidor: " + response); // Agrega este log
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        String estado = jsonResponse.getString("estado");

                        if (estado.equals("exito")) {
                            String totalAhorro = jsonResponse.getString("total_ahorro");
                            total.setText("$" + totalAhorro);
                            Toast.makeText(AhorroActivity.this, "Ahorro registrado", Toast.LENGTH_SHORT).show();
                            limpiarcajas();
                        } else {
                            String mensaje = jsonResponse.getString("mensaje");
                            Toast.makeText(AhorroActivity.this, "Error al registrar: " + mensaje, Toast.LENGTH_LONG).show();
                            Log.e("AhorroActivity", "Error de PHP (registro): " + mensaje);
                        }
                    } catch (JSONException e) {
                        Toast.makeText(AhorroActivity.this, "Error al parsear JSON (registro): " + e.getMessage(), Toast.LENGTH_LONG).show();
                        Log.e("AhorroActivity", "Error al parsear JSON (registro): " + e.getMessage());
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    Toast.makeText(AhorroActivity.this, "Error de red o servidor (registro): " + error.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
            queue.add(stringRequest);
        } else {
            Toast.makeText(AhorroActivity.this, "Faltan datos", Toast.LENGTH_SHORT).show();
        }
    }

    public void regresar(View view) {
        Intent intent = new Intent(this, MenuActivity.class);
        intent.putExtra("Usuario",id_usuario);
        startActivity(intent);
    }
    private void mostrarAhorro() {
        String url = "http:/10.1.0.178/login/totalAhorro.php?id_usuario=" + id_usuario;
        Log.e("URL:", url);
        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("API_RESPONSE", "Respuesta del servidor: " + response);
                        try {
                            JSONObject jsonResponse = new JSONObject(response);
                            String estado = jsonResponse.getString("estado");

                            if (estado.equals("exito")) {
                                String totalAhorro = jsonResponse.getString("total_ahorro");

                                total.setText("$" +totalAhorro);

                            } else {
                                String mensaje = jsonResponse.getString("mensaje");
                                Toast.makeText(AhorroActivity.this, "Error: " + mensaje, Toast.LENGTH_LONG).show();
                                Log.e("AhorroActivity", "Error de PHP: " + mensaje);
                            }
                        } catch (JSONException e) {
                            Toast.makeText(AhorroActivity.this, "Error al parsear JSON: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            Log.e("AhorroActivity", "Error al parsear JSON: " + e.getMessage());
                        }
                    }
                }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(AhorroActivity.this, "Error de red o servidor: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
        queue.add(stringRequest);
    }
}