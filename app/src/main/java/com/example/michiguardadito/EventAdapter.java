package com.example.michiguardadito;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.ViewHolder> {

    public interface OnEventChangeListener {
        void onEventDeleted(Event event, boolean diaVacio);
    }

    private List<Event> eventList;
    private OnEventChangeListener listener;

    private final SimpleDateFormat formatoEntrada = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    private final SimpleDateFormat formatoSalida = new SimpleDateFormat("dd MMM yyyy", new Locale("es", "MX"));

    public EventAdapter(List<Event> eventList) {
        this(eventList, null);
    }

    public EventAdapter(List<Event> eventList, OnEventChangeListener listener) {
        this.eventList = eventList;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.event_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Event event = eventList.get(position);
        Context context = holder.itemView.getContext();

        holder.title.setText(event.getTitle());
        holder.date.setText(formatearFechaLegible(event.getDate()) + " · " + event.getHora());

        holder.editButton.setOnClickListener(v ->
                showEditDialog(context, event, holder.getAdapterPosition())
        );

        holder.deleteButton.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;

            new AlertDialog.Builder(context)
                    .setTitle("Eliminar recordatorio")
                    .setMessage("¿Seguro que quieres eliminar \"" + event.getTitle() + "\"? Esta acción no se puede deshacer.")
                    .setPositiveButton("Eliminar", (dialog, which) ->
                            eliminarRecordatorio(context, event, pos)
                    )
                    .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }

    private String formatearFechaLegible(String fechaIso) {
        if (fechaIso == null || fechaIso.isEmpty()) return "";
        try {
            Date date = formatoEntrada.parse(fechaIso);
            if (date != null) {
                return formatoSalida.format(date).replace(".", "");
            }
        } catch (ParseException ignored) { }
        return fechaIso;
    }

    private void eliminarRecordatorio(Context context, Event event, int position) {
        SupabaseClient.eliminarRecordatorio(event.getId(), new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUi(context, () ->
                        Toast.makeText(context, "Error de conexión al eliminar", Toast.LENGTH_SHORT).show()
                );
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                runOnUi(context, () -> {
                    if (response.isSuccessful()) {
                        if (position >= 0 && position < eventList.size()) {
                            eventList.remove(position);
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position, eventList.size());
                        }
                        if (listener != null) {
                            listener.onEventDeleted(event, eventList.isEmpty());
                        }
                        Toast.makeText(context, "Recordatorio eliminado", Toast.LENGTH_SHORT).show();
                    } else {
                        Log.e("EventAdapter", "Error al eliminar: " + response.code());
                        Toast.makeText(context, "Error al eliminar: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    public void updateEventList(List<Event> newEventList) {
        this.eventList = newEventList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, date;
        Button editButton, deleteButton;

        public ViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.eventTitle);
            date = itemView.findViewById(R.id.eventDate);
            editButton = itemView.findViewById(R.id.editEventButton);
            deleteButton = itemView.findViewById(R.id.deleteEventButton);
        }
    }

    private void showEditDialog(Context context, Event event, int position) {
        if (position == RecyclerView.NO_POSITION) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Editar recordatorio");

        EditText input = new EditText(context);
        input.setText(event.getTitle());
        builder.setView(input);

        builder.setPositiveButton("Guardar", (dialog, which) -> {
            String newTitle = input.getText().toString().trim();
            if (newTitle.isEmpty()) {
                Toast.makeText(context, "El título no puede estar vacío", Toast.LENGTH_SHORT).show();
                return;
            }

            SupabaseClient.actualizarRecordatorio(event.getId(), newTitle, new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUi(context, () ->
                            Toast.makeText(context, "Error de conexión al actualizar", Toast.LENGTH_SHORT).show()
                    );
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    runOnUi(context, () -> {
                        if (response.isSuccessful()) {
                            event.setTitle(newTitle);
                            notifyItemChanged(position);
                            Toast.makeText(context, "Recordatorio actualizado", Toast.LENGTH_SHORT).show();
                        } else {
                            Log.e("EventAdapter", "Error al actualizar: " + response.code());
                            Toast.makeText(context, "Error al actualizar: " + response.code(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            });
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void runOnUi(Context context, Runnable action) {
        if (context instanceof Activity) {
            ((Activity) context).runOnUiThread(action);
        }
    }
}