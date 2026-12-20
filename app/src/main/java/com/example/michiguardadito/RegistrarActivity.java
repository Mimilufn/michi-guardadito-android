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
        if (!us.getText().toString().isEmpty() && !con.getText().toString().isEmpty()&& !corr.getText().toString().isEmpty()) {
            String url = "http://10.1.0.178/login/registrarP.php?correo="+corr.getText().toString() +"&usuario="+ us.getText().toString() +
                    "&contraseña=" + con.getText().toString();
            JsonObjectRequest jrq = new JsonObjectRequest(Request.Method.GET, url, null, new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {
                    try {
                        JSONArray datos = response.getJSONArray("datos");
                        if (datos.length() > 0) {
                            Toast.makeText(RegistrarActivity.this, "Bienvenido", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(RegistrarActivity.this, MenuActivity.class);
                            startActivity(intent);
                        } else {
                            Toast.makeText(RegistrarActivity.this, "Error al registrar", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    error.printStackTrace();
                }
            });
            rq.add(jrq);
        }else{
            Toast.makeText(RegistrarActivity.this, "Faltan datos", Toast.LENGTH_SHORT).show();
        }

    }
}