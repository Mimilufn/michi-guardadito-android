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
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.ViewHolder> {
    private List<Event> eventList;

    public EventAdapter(List<Event> eventList) {
        this.eventList = eventList;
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
        holder.date.setText(event.getDate() + " " + event.getHora());

        holder.editButton.setOnClickListener(v -> showEditDialog(context, event, holder.getAdapterPosition()));

        holder.deleteButton.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;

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
                            eventList.remove(pos);
                            notifyItemRemoved(pos);
                            notifyItemRangeChanged(pos, eventList.size());
                            Toast.makeText(context, "Recordatorio eliminado", Toast.LENGTH_SHORT).show();
                        } else {
                            Log.e("EventAdapter", "Error al eliminar: " + response.code());
                            Toast.makeText(context, "Error al eliminar: " + response.code(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            });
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
        builder.setTitle("Editar Evento");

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