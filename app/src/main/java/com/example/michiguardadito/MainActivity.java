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

public class MainActivity extends AppCompatActivity implements Response.Listener<JSONObject>, Response.ErrorListener {

    RequestQueue rq;
    JsonRequest jrq;
    public static final String EXTRA_MESSAGE = "Usuario";
    EditText us,con;
    Button ingr,reg,salir;

    @Override

    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        us=(EditText) findViewById(R.id.username);
        con=(EditText) findViewById(R.id.password);
        ingr=(Button) findViewById(R.id.loginButton);
        reg=(Button) findViewById(R.id.registerButton);
        salir=(Button) findViewById(R.id.salir);
        rq = Volley.newRequestQueue(this);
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
    @Override
    public void onErrorResponse(VolleyError error) {}
    @Override
    public void onResponse(JSONObject response) {
        limpiarcajas();
    }
    public void limpiarcajas(){
        us.setText("");
        con.setText("");
    }
    public void ingresar() {
        if (!us.getText().toString().isEmpty() && !con.getText().toString().isEmpty()) {
            String url = "http://10.1.0.178/login/sesionP.php?usuario=" + us.getText().toString() + "&contraseña=" + con.getText().toString();
            JsonObjectRequest jrq = new JsonObjectRequest(Request.Method.GET, url, null, new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {
                    try {
                        JSONArray datos = response.getJSONArray("datos");
                        if (datos.length() > 0) {
                            Toast.makeText(MainActivity.this, "Bienvenido", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(MainActivity.this, MenuActivity.class);
                            intent.putExtra("Usuario",us.getText().toString());
                            startActivity(intent);
                        } else {
                            Toast.makeText(MainActivity.this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show();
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
            Toast.makeText(MainActivity.this, "Faltan datos", Toast.LENGTH_SHORT).show();
        }
    }

    public void registrar() {
        Intent intent = new Intent(MainActivity.this, RegistrarActivity.class);
        startActivity(intent);
    }
    public void salirr() {
        finish();
    }
}