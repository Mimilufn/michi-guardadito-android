package com.example.michiguardadito;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Calendar;
import java.util.Random;

public class MenuActivity extends AppCompatActivity {
    public static final String EXTRA_MESSAGE = "Usuario";
    private String usu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu);

        Intent intent = getIntent();
        usu = intent.getStringExtra(MainActivity.EXTRA_MESSAGE);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            bottomNav.setPadding(0, 0, 0, systemBars.bottom);
            return insets;
        });

        configurarSaludoYConsejo();

        bottomNav.setSelectedItemId(R.id.nav_inicio);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_inicio) {
                return true;
            } else if (id == R.id.nav_gastos) {
                navegarA(GastoActivity.class, true);
                return true;
            } else if (id == R.id.nav_presupuesto) {
                navegarA(PresupuestoActivity.class, true);
                return true;
            } else if (id == R.id.nav_calendario) {
                navegarA(CalendarioActivity.class, true);
                return true;
            } else if (id == R.id.nav_ahorros) {
                navegarA(AhorroActivity.class, true);
                return true;
            }
            return false;
        });

        // Micro-animación: entrada escalonada de las 4 tarjetas
        View[] tarjetas = {
                findViewById(R.id.cardGasto),
                findViewById(R.id.cardAhorro),
                findViewById(R.id.cardPresupuesto),
                findViewById(R.id.cardCalendario)
        };

        for (int i = 0; i < tarjetas.length; i++) {
            View t = tarjetas[i];
            if (t == null) continue;
            t.setAlpha(0f);
            t.setTranslationY(40f);
            t.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(350)
                    .setStartDelay(i * 70L)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    private void configurarSaludoYConsejo() {
        TextView tvSaludo = findViewById(R.id.mens);
        if (tvSaludo != null) {
            int hora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
            String saludo;
            if (hora >= 5 && hora < 12) {
                saludo = "¡Buenos días";
            } else if (hora >= 12 && hora < 19) {
                saludo = "¡Buenas tardes";
            } else {
                saludo = "¡Buenas noches";
            }

            if (usu != null && !usu.trim().isEmpty()) {
                tvSaludo.setText(saludo + ", " + usu.trim() + "!");
            } else {
                tvSaludo.setText(saludo + "!");
            }
        }

        TextView tvConsejo = findViewById(R.id.tvConsejoMichi);
        View cardConsejo = findViewById(R.id.cardConsejoMichi);
        if (tvConsejo != null) {
            String[] consejos = {
                    "Registra hasta los gastos hormiga, tu Michi lo nota.",
                    "Aparta tu ahorro apenas recibas dinero, no al final.",
                    "Si no lo planeaste en tu presupuesto, piénsalo dos veces.",
                    "Un café menos a la semana suma más de lo que parece.",
                    "Revisa tus recordatorios de pago para evitar recargos.",
                    "Ahorrar poquito pero constante vence a no ahorrar nada."
            };
            Random random = new Random();
            tvConsejo.setText(consejos[random.nextInt(consejos.length)]);

            if (cardConsejo != null) {
                cardConsejo.setAlpha(0f);
                cardConsejo.setTranslationY(24f);
                cardConsejo.animate()
                        .alpha(1f)
                        .translationY(0f)
                        .setDuration(320)
                        .setStartDelay(280L)
                        .setInterpolator(new DecelerateInterpolator())
                        .start();

                cardConsejo.setOnClickListener(v -> {
                    int nuevo = random.nextInt(consejos.length);
                    tvConsejo.animate().alpha(0f).setDuration(120).withEndAction(() -> {
                        tvConsejo.setText(consejos[nuevo]);
                        tvConsejo.animate().alpha(1f).setDuration(180).start();
                    }).start();
                });
            }
        }
    }

    private void navegarA(Class<?> destino, boolean cerrarActual) {
        Intent i = new Intent(MenuActivity.this, destino);
        i.putExtra(EXTRA_MESSAGE, usu);
        startActivity(i);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        if (cerrarActual) {
            finish();
        }
    }

    public void regresar(View view) {
        new AlertDialog.Builder(this)
                .setTitle("Cerrar sesión")
                .setMessage("¿Seguro que quieres volver a la pantalla de inicio de sesión?")
                .setPositiveButton("Salir", (dialog, which) -> {
                    Intent regr = new Intent(this, MainActivity.class);
                    startActivity(regr);
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    finish();
                })
                .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                .show();
    }

    public void presupuesto(View view) {
        navegarA(PresupuestoActivity.class, false);
    }

    public void calendario(View view) {
        navegarA(CalendarioActivity.class, false);
    }

    public void gasto(View view) {
        navegarA(GastoActivity.class, false);
    }

    public void ahorro(View view) {
        navegarA(AhorroActivity.class, false);
    }
}