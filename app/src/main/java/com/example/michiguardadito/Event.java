package com.example.michiguardadito;

public class Event {
    private int id;
    private String title;
    private String date;
    private String hora;

    public Event(int id, String title, String date, String hora) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.hora = hora;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDate() { return date; }
    public String getHora() { return hora; }

    public void setTitle(String title) { this.title = title; }
}
