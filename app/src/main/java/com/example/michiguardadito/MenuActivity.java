package com.example.michiguardadito;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MenuActivity extends AppCompatActivity {
    String usu;
    public static final String EXTRA_MESSAGE = "Usuario";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu);

        Intent intent = getIntent();
        String Usuario = MainActivity.EXTRA_MESSAGE;
        usu = intent.getStringExtra(Usuario);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            bottomNav.setPadding(0, 0, 0, systemBars.bottom);
            return insets;
        });

        bottomNav.setSelectedItemId(R.id.nav_inicio);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_inicio) {
                return true; // Ya estamos aquí
            } else if (id == R.id.nav_gastos) {
                Intent i = new Intent(MenuActivity.this, GastoActivity.class);
                i.putExtra("Usuario", usu);
                startActivity(i);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (id == R.id.nav_presupuesto) {
                Intent i = new Intent(MenuActivity.this, PresupuestoActivity.class);
                i.putExtra("Usuario", usu);
                startActivity(i);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (id == R.id.nav_calendario) {
                Intent i = new Intent(MenuActivity.this, CalendarioActivity.class);
                i.putExtra("Usuario", usu);
                startActivity(i);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (id == R.id.nav_ahorros) {
                Intent i = new Intent(MenuActivity.this, AhorroActivity.class);
                i.putExtra("Usuario", usu);
                startActivity(i);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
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

    public void regresar(View view) {
        Intent regr = new Intent(this, MainActivity.class);
        startActivity(regr);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    public void presupuesto(View view) {
        Intent siguiente = new Intent(this, PresupuestoActivity.class);
        siguiente.putExtra("Usuario", usu);
        startActivity(siguiente);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    public void calendario(View view) {
        Intent sigC = new Intent(this, CalendarioActivity.class);
        sigC.putExtra("Usuario", usu);
        startActivity(sigC);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    public void gasto(View view) {
        Intent siguiente = new Intent(this, GastoActivity.class);
        siguiente.putExtra("Usuario", usu);
        startActivity(siguiente);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    public void ahorro(View view) {
        Intent siguiente = new Intent(MenuActivity.this, AhorroActivity.class);
        siguiente.putExtra("Usuario", usu);
        startActivity(siguiente);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}