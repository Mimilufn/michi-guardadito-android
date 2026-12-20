package com.example.michiguardadito;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.ViewHolder> {
    private List<Event> eventList;
    private DatabaseHelper dbHelper;

    public EventAdapter(List<Event> eventList, DatabaseHelper dbHelper) {
        this.eventList = eventList;
        this.dbHelper = dbHelper;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewtype) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.event_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Event event = eventList.get(position);
        holder.title.setText(event.getTitle());
        holder.date.setText(event.getDate() + " " + event.getHora());

        holder.editButton.setOnClickListener(v -> showEditDialog(holder.itemView.getContext(), event, position));

        holder.deleteButton.setOnClickListener(v -> {
            dbHelper.deleteEvent(event.getId());
            eventList.remove(position);
            notifyItemRemoved(position);
        });
    }

    @Override
    public int getItemCount() { return eventList.size(); }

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
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Editar Evento");

        EditText input = new EditText(context);
        input.setText(event.getTitle());
        builder.setView(input);

        builder.setPositiveButton("Guardar", (dialog, which) -> {
            String newTitle = input.getText().toString();
            dbHelper.updateEvent(event.getId(), newTitle);
            event.setTitle(newTitle);
            notifyItemChanged(position);
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
}