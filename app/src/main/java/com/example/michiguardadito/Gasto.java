package com.example.michiguardadito;

public class Gasto {
    private final String motivo;
    private final double cantidad;

    public Gasto(String motivo, double cantidad) {
        this.motivo = motivo;
        this.cantidad = cantidad;
    }

    public String getMotivo() {
        return motivo;
    }

    public double getCantidad() {
        return cantidad;
    }
}