package com.example.michiguardadito;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class PresupuestoAdapter extends RecyclerView.Adapter<PresupuestoAdapter.ViewHolder> {

    private List<Double> listaPresupuestos;

    public PresupuestoAdapter(List<Double> listaPresupuestos) {
        this.listaPresupuestos = listaPresupuestos;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_presupuesto, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        double cantidad = listaPresupuestos.get(position);
        holder.tvNumero.setText("Registro #" + (position + 1));
        holder.tvMonto.setText(String.format(Locale.US, "$%,.2f", cantidad));
    }

    @Override
    public int getItemCount() {
        return listaPresupuestos.size();
    }

    public void actualizarLista(List<Double> nuevaLista) {
        this.listaPresupuestos = nuevaLista;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNumero, tvMonto;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNumero = itemView.findViewById(R.id.tvNumeroPresupuesto);
            tvMonto = itemView.findViewById(R.id.tvMontoPresupuesto);
        }
    }
}