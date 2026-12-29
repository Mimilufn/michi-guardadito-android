package com.example.michiguardadito;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.io.IOException;
import java.util.Locale;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class AhorroActivity extends AppCompatActivity {
    public static final String EXTRA_MESSAGE = "Usuario";

    private EditText motivo;
    private EditText ahorro;
    private String id_usuario;
    private TextView total;
    private Button btna;
    private ImageButton imgAlcancia;
    private String textoOriginalBoton;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ahorro);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            bottomNav.setPadding(0, 0, 0, systemBars.bottom);
            return insets;
        });

        ahorro = findViewById(R.id.Cantahorro);
        motivo = findViewById(R.id.MotivoA);
        total = findViewById(R.id.tot);
        btna = findViewById(R.id.ahorro);
        imgAlcancia = findViewById(R.id.imageButton);

        if (btna != null) {
            textoOriginalBoton = btna.getText().toString();
        }

        // Micro-animación al tocar la alcancía
        if (imgAlcancia != null) {
            imgAlcancia.setOnClickListener(v -> reboteVista(v, 0.90f));
        }

        Intent intent = getIntent();
        id_usuario = intent.getStringExtra("Usuario");

        btna.setOnClickListener(v -> registrarAhorro());

        mostrarAhorro();

        bottomNav.setSelectedItemId(R.id.nav_ahorros);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_ahorros) {
                return true;
            } else if (id == R.id.nav_inicio) {
                navegarA(MenuActivity.class);
                return true;
            } else if (id == R.id.nav_gastos) {
                navegarA(GastoActivity.class);
                return true;
            } else if (id == R.id.nav_presupuesto) {
                navegarA(PresupuestoActivity.class);
                return true;
            } else if (id == R.id.nav_calendario) {
                navegarA(CalendarioActivity.class);
                return true;
            }
            return false;
        });
    }

    private void navegarA(Class<?> destino) {
        ocultarTeclado();
        Intent i = new Intent(AhorroActivity.this, destino);
        i.putExtra("Usuario", id_usuario);
        startActivity(i);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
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
        if (btna != null) {
            btna.setEnabled(true);
            btna.setText(textoOriginalBoton != null ? textoOriginalBoton : "Registrar ahorro");
        }
    }

    // Micro-animación: conteo progresivo con formato de moneda ($1,250.00)
    private void animarMonto(TextView textView, double montoFinal) {
        ValueAnimator animator = ValueAnimator.ofFloat(0f, (float) montoFinal);
        animator.setDuration(600);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(animation -> {
            float valor = (float) animation.getAnimatedValue();
            textView.setText(String.format(Locale.US, "$%,.2f", valor));
        });
        animator.start();
    }

    // Micro-animación: pequeño rebote / pop táctil
    private void reboteVista(View view, float escala) {
        view.animate()
                .scaleX(escala).scaleY(escala)
                .setDuration(100)
                .withEndAction(() -> view.animate().scaleX(1f).scaleY(1f).setDuration(140).start())
                .start();
    }

    public void limpiarcajas() {
        motivo.setText("");
        ahorro.setText("");
    }

    public void registrarAhorro() {
        ocultarTeclado();
        String motivoInput = motivo.getText().toString().trim();
        String cantidadStr = ahorro.getText().toString().trim();

        if (id_usuario == null || id_usuario.isEmpty() || motivoInput.isEmpty() || cantidadStr.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        double cantidad;
        try {
            cantidad = Double.parseDouble(cantidadStr);
            if (cantidad <= 0) {
                Toast.makeText(this, "Ingresa una cantidad mayor a 0", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Cantidad inválida", Toast.LENGTH_SHORT).show();
            return;
        }

        btna.setEnabled(false);
        btna.setText("Guardando...");

        SupabaseClient.registrarAhorro(id_usuario, motivoInput, cantidad, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    restaurarBoton();
                    Toast.makeText(AhorroActivity.this, "Error de conexión", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String respuestaBody;
                boolean exitoso;
                int codigo;
                try (Response res = response){
                    respuestaBody = response.body() != null ? response.body().string().trim() : "";
                    exitoso = res.isSuccessful();
                    codigo = res.code();
                }

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed())return;
                    restaurarBoton();
                    if (exitoso) {
                        try {
                            double totalAhorro = Double.parseDouble(respuestaBody);
                            total.setText(String.format(Locale.US, "$%,.2f", totalAhorro));
                        } catch (NumberFormatException e) {
                            total.setText("$" + respuestaBody);
                        }
                        // Feedback visual de recompensa al registrar un ahorro
                        reboteVista(total, 1.12f);
                        if (imgAlcancia != null) {
                            reboteVista(imgAlcancia, 1.08f);
                        }
                        Toast.makeText(AhorroActivity.this, "¡Ahorro registrado!", Toast.LENGTH_SHORT).show();
                        limpiarcajas();
                    } else {
                        Log.e("AhorroActivity", "Error " + codigo + ": " + respuestaBody);
                        Toast.makeText(AhorroActivity.this, "Error al registrar: " + response.code(), Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }

    public void regresar(View view) {
        navegarA(MenuActivity.class);
    }

    private void mostrarAhorro() {
        if (id_usuario == null || id_usuario.isEmpty()) return;

        SupabaseClient.obtenerTotalAhorro(id_usuario, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    Toast.makeText(AhorroActivity.this, "Error de conexión al cargar ahorros", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String respuestaBody;
                boolean exitoso;
                int codigo;
                try (Response res = response){
                    respuestaBody = response.body() != null ? response.body().string().trim() : "";
                    exitoso = res.isSuccessful();
                    codigo = res.code();
                }

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    if (exitoso) {
                        try {
                            double totalAhorro = Double.parseDouble(respuestaBody);
                            animarMonto(total, totalAhorro);
                        } catch (NumberFormatException e) {
                            total.setText("$" + respuestaBody);
                        }
                    } else {
                        Log.e("AhorroActivity", "Error " + response.code() + ": " + respuestaBody);
                    }
                });
            }
        });
    }
}