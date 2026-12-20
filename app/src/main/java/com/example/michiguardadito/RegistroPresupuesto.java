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
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class RegistroPresupuesto extends AppCompatActivity implements Response.Listener<JSONObject>, Response.ErrorListener {
    private EditText presupuesto;
    private TextView mostr;
    public static final String EXTRA_MESSAGE = "Usuario";
    private Button agreg;
    private  String us;
    RequestQueue rq;
    SharedPreferences sharedPreferences;


    @SuppressLint("MissingInflatedId")

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registro_presupuesto);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        us = intent.getStringExtra("Usuario");
        Log.d("DEBUG_ID", "ID Usuario recibido: " + us);

        presupuesto = (EditText) findViewById(R.id.editTextP);
        mostr = (TextView) findViewById(R.id.textViewpres);
        agreg = (Button) findViewById(R.id.btnAgregar);
        rq = Volley.newRequestQueue(this);
        sharedPreferences = getSharedPreferences("PresupuestoPrefs", MODE_PRIVATE);
        mostr.setText(sharedPreferences.getString("presupuestos_guardados", ""));


        agreg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                RegisPresupuesto();

            }
        });
    }

    public void regresarP(View view) {
        Intent regr = new Intent(this, PresupuestoActivity.class);
        regr.putExtra("Usuario",us);
        startActivity(regr);
    }

    @Override
    public void onErrorResponse(VolleyError error) {

    }

    @Override
    public void onResponse(JSONObject response) {
        presupuesto.setText("");
    }

    public void RegisPresupuesto() {

        if (!us.isEmpty() && !presupuesto.getText().toString().isEmpty()) {
            String url = "http://10.1.0.178/login/presupuesto.php?id_usuario=" + us + "&presupuesto=" + presupuesto.getText().toString();


            JsonObjectRequest jrq = new JsonObjectRequest(Request.Method.GET, url, null, new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {
                    try {
                        if (response.has("mensaje")) {
                            Toast.makeText(RegistroPresupuesto.this, response.getString("mensaje"), Toast.LENGTH_SHORT).show();
                        }

                        if (response.has("presupuesto")) {
                            JSONArray presupuestosArray = response.getJSONArray("presupuesto");
                            StringBuilder listaPresupuestos = new StringBuilder();

                            for (int i = 0; i < presupuestosArray.length(); i++) {
                                listaPresupuestos.append(" $")
                                        .append(presupuestosArray.getString(i))
                                        .append("\n");
                            }

                            mostr.setText(listaPresupuestos.toString());
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putString("presupuestos_guardados", listaPresupuestos.toString());
                            editor.apply();

                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            error.printStackTrace();
                        }
                    });

            rq.add(jrq);
        } else {
            Toast.makeText(RegistroPresupuesto.this, "Faltan datos", Toast.LENGTH_SHORT).show();
        }
    }
}