package com.example.michiguardadito;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class GastoAdapter extends RecyclerView.Adapter<GastoAdapter.GastoViewHolder> {

    private List<Gasto> listaGastos;

    public GastoAdapter(List<Gasto> listaGastos) {
        this.listaGastos = listaGastos;
    }

    public void actualizarLista(List<Gasto> nuevaLista) {
        this.listaGastos = nuevaLista;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GastoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_gasto, parent, false);
        return new GastoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GastoViewHolder holder, int position) {
        Gasto gasto = listaGastos.get(position);
        String motivo = gasto.getMotivo();

        holder.tvMotivo.setText(motivo);
        holder.tvMonto.setText(String.format(Locale.US, "-$%.2f", gasto.getCantidad()));

        // Inicial de la categoría en el círculo
        if (motivo != null && !motivo.isEmpty()) {
            holder.tvIcono.setText(motivo.substring(0, 1).toUpperCase(Locale.ROOT));
        } else {
            holder.tvIcono.setText("$");
        }
    }

    @Override
    public int getItemCount() {
        return listaGastos != null ? listaGastos.size() : 0;
    }

    static class GastoViewHolder extends RecyclerView.ViewHolder {
        TextView tvIcono, tvMotivo, tvMonto;

        public GastoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvIcono = itemView.findViewById(R.id.tvIconoCategoria);
            tvMotivo = itemView.findViewById(R.id.tvMotivoGasto);
            tvMonto = itemView.findViewById(R.id.tvMontoGasto);
        }
    }
}