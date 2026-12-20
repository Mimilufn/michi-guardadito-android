package com.example.michiguardadito;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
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
import com.android.volley.toolbox.JsonRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class GastoActivity2 extends AppCompatActivity {
    Spinner sp;
    public static final String EXTRA_MESSAGE = "Usuario";
    RequestQueue rq;
    JsonRequest jrq;
    TextView movimientos;
    EditText cantAho;
    String usuario;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gasto2);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        rq = Volley.newRequestQueue(this);

        Intent intent=getIntent();
        String Usuario=MainActivity.EXTRA_MESSAGE;
        usuario=intent.getStringExtra(Usuario);

        movimientos=(TextView) findViewById(R.id.movimientos);
        movimientos.setMovementMethod(new ScrollingMovementMethod());

        cantAho=(EditText) findViewById(R.id.Cantahorro);
        sp=(Spinner) findViewById(R.id.spinner);
        String [] opcGasto={"","Renta","Reparaciones","Transporte","Alimentación","Deudas","Servicios","Salud",
                "Cuidado Personal","Entretenimiento","Educación","Extras"};
        ArrayAdapter<String> lista=new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item,opcGasto);
        sp.setAdapter(lista);

        cargarMovimientosGasto();
    }

    public void IngresoGast(View view) {
        if (!cantAho.getText().toString().isEmpty() && !sp.getSelectedItem().equals("")){
            String url = "http://10.1.0.178/login/registrarGasto.php?id_usuario="+ usuario +"&cantidad="+
                    cantAho.getText().toString() + "&motivo=" + sp.getSelectedItem().toString();
            Log.d("DEBUG_URL", "Llamando a URL: " + url);
            JsonObjectRequest jrq = new JsonObjectRequest(Request.Method.GET, url, null, new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {
                    try {
                        JSONArray datos = response.getJSONArray("datos");
                        if (datos.length() > 0) {
                            Toast.makeText(GastoActivity2.this, "¡Gasto Registrado!", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(GastoActivity2.this, GastoActivity.class);
                            intent.putExtra("Usuario",usuario);
                            startActivity(intent);
                        } else {
                            Toast.makeText(GastoActivity2.this, "Error al registrar", Toast.LENGTH_SHORT).show();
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
            Toast.makeText(GastoActivity2.this, "Faltan datos", Toast.LENGTH_SHORT).show();
        }
    }
    public void regresar(View view) {
        Intent intent = new Intent(this, GastoActivity.class);
        intent.putExtra("Usuario",usuario);
        startActivity(intent);
    }

    private void cargarMovimientosGasto() {
        if (usuario == null || usuario.isEmpty()) {
            if (movimientos != null) movimientos.setText("No se puede cargar movimientos");
            return;
        }
        String url = "http://10.1.0.178/login/listaGastos.php?id_usuario=" + usuario;
        Log.d("CargarMovimientos", "URL: " + url);

        if (movimientos != null) movimientos.setText("Cargando movimientos...");

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d("CargarMovimientos", "Respuesta: " + response.toString());
                    try {
                        String estado = response.optString("estado", "error");
                        String mensajeServidor = response.optString("mensaje", "");

                        if ("exito".equals(estado)) {
                            JSONArray datosArray = response.getJSONArray("datos");
                            StringBuilder sb = new StringBuilder();
                            if (datosArray.length() > 0) {
                                for (int i = 0; i < datosArray.length(); i++) {
                                    JSONObject movimientoJson = datosArray.getJSONObject(i);
                                    String motivo = movimientoJson.optString("motivo", "Motivo desc.");
                                    String cantidad = movimientoJson.optString("cantidad", "0.00");
                                    sb.append(motivo).append(": $").append(cantidad).append("\n\n");
                                }
                                movimientos.setText(sb.toString());
                            } else {
                                movimientos.setText("No hay movimientos de gasto registrados.");
                            }
                        } else if ("exito_sin_datos".equals(estado)) {
                            movimientos.setText(mensajeServidor.isEmpty() ? "No hay movimientos." : mensajeServidor);
                        } else {
                            movimientos.setText("Error al cargar: " + mensajeServidor);
                            Log.e("CargarMovimientos", "Error del servidor: " + mensajeServidor);
                        }
                    } catch (JSONException e) {
                        Log.e("CargarMovimientos", "Error de parseo JSON: " + e.getMessage());
                        movimientos.setText("Error al procesar los datos de movimientos.");
                    }
                },
                error -> {
                    Log.e("CargarMovimientos", "Error en Volley: " + error.toString());
                    if (movimientos != null) movimientos.setText("Error de red o conexión al cargar movimientos.");
                });
        rq.add(jsonObjectRequest);
    }

}