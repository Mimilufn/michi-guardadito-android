package com.example.michiguardadito;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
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
    private EditText motivo;
    private EditText ahorro;
    private String id_usuario;
    public static final String EXTRA_MESSAGE = "Usuario";
    private TextView total;
    private Button btna;
    private ImageButton imgAlcancia;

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
                Intent i = new Intent(AhorroActivity.this, MenuActivity.class);
                i.putExtra("Usuario", id_usuario);
                startActivity(i);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (id == R.id.nav_gastos) {
                Intent i = new Intent(AhorroActivity.this, GastoActivity.class);
                i.putExtra("Usuario", id_usuario);
                startActivity(i);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (id == R.id.nav_presupuesto) {
                Intent i = new Intent(AhorroActivity.this, PresupuestoActivity.class);
                i.putExtra("Usuario", id_usuario);
                startActivity(i);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (id == R.id.nav_calendario) {
                Intent i = new Intent(AhorroActivity.this, CalendarioActivity.class);
                i.putExtra("Usuario", id_usuario);
                startActivity(i);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            }
            return false;
        });
    }

    // Micro-animación: conteo progresivo de montos
    private void animarMonto(TextView textView, double montoFinal) {
        ValueAnimator animator = ValueAnimator.ofFloat(0f, (float) montoFinal);
        animator.setDuration(600);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(animation -> {
            float valor = (float) animation.getAnimatedValue();
            textView.setText(String.format(Locale.US, "$%.2f", valor));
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
        String motivoInput = motivo.getText().toString().trim();
        String cantidadStr = ahorro.getText().toString().trim();

        if (motivoInput.isEmpty() || cantidadStr.isEmpty()) {
            Toast.makeText(this, "Faltan datos", Toast.LENGTH_SHORT).show();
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

        SupabaseClient.registrarAhorro(id_usuario, motivoInput, cantidad, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() ->
                        Toast.makeText(AhorroActivity.this, "Error de conexión", Toast.LENGTH_SHORT).show()
                );
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String respuestaBody = response.body() != null ? response.body().string().trim() : "";

                runOnUiThread(() -> {
                    if (response.isSuccessful()) {
                        try {
                            double totalAhorro = Double.parseDouble(respuestaBody);
                            total.setText(String.format(Locale.US, "$%.2f", totalAhorro));
                        } catch (NumberFormatException e) {
                            total.setText("$" + respuestaBody);
                        }
                        // Feedback visual de recompensa al registrar un ahorro
                        reboteVista(total, 1.12f);
                        if (imgAlcancia != null) {
                            reboteVista(imgAlcancia, 1.08f);
                        }
                        Toast.makeText(AhorroActivity.this, "Ahorro registrado", Toast.LENGTH_SHORT).show();
                        limpiarcajas();
                    } else {
                        Log.e("AhorroActivity", "Error " + response.code() + ": " + respuestaBody);
                        Toast.makeText(AhorroActivity.this, "Error al registrar: " + response.code(), Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }

    public void regresar(View view) {
        Intent intent = new Intent(this, MenuActivity.class);
        intent.putExtra("Usuario", id_usuario);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    private void mostrarAhorro() {
        if (id_usuario == null || id_usuario.isEmpty()) return;

        SupabaseClient.obtenerTotalAhorro(id_usuario, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() ->
                        Toast.makeText(AhorroActivity.this, "Error de conexión", Toast.LENGTH_SHORT).show()
                );
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String respuestaBody = response.body() != null ? response.body().string().trim() : "";

                runOnUiThread(() -> {
                    if (response.isSuccessful()) {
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