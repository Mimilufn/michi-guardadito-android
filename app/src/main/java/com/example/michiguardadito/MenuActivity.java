package com.example.michiguardadito;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MenuActivity extends AppCompatActivity {
    String usu;
    public static final String EXTRA_MESSAGE = "Usuario";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        Intent intent=getIntent();
        String Usuario=MainActivity.EXTRA_MESSAGE;
        usu=intent.getStringExtra(Usuario);
    }

    public void regresar(View view) {
        Intent regr= new Intent(this, MainActivity.class);
        startActivity(regr);
    }
    public void presupuesto(View view) {
        Intent siguiente = new Intent(this, PresupuestoActivity.class);
        siguiente.putExtra("Usuario",usu);
        startActivity(siguiente);
    }

    public void calendario(View view) {
        Intent sigC = new Intent(this, CalendarioActivity.class);
        sigC.putExtra("Usuario",usu);
        startActivity(sigC);
    }

    public void gasto(View view) {
        Intent siguiente = new Intent(this, GastoActivity.class);
        siguiente.putExtra("Usuario",usu);
        startActivity(siguiente);
    }

    public void ahorro(View view) {
        Intent siguiente = new Intent(MenuActivity.this, AhorroActivity.class);
        siguiente.putExtra("Usuario",usu);
        startActivity(siguiente);
    }
}