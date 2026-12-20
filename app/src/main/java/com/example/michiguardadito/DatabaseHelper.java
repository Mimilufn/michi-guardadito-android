package com.example.michiguardadito;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.Cursor;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    public DatabaseHelper(Context context) {
        super(context, "EventsDB", null, 2); // Asegura que la versión sea al menos 2 para actualizar la estructura
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE Events(id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, date TEXT, hora TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS Events");
        onCreate(db);
    }

    public void insertEvent(String fecha, String hora, String asunto) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("date", fecha);
        values.put("hora", hora);
        values.put("title", asunto);
        db.insert("Events", null, values);
        db.close();
    }

    public void deleteEvent(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("Events", "id = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void updateEvent(int id, String newTitle) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", newTitle);
        db.update("Events", values, "id = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public List<Event> getEventsByDate(String fecha) {
        SQLiteDatabase db = this.getReadableDatabase();
        List<Event> eventList = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT * FROM Events WHERE date=?", new String[]{fecha});

        while (cursor.moveToNext()) {
            eventList.add(new Event(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getString(3)));
        }

        cursor.close();
        db.close();
        return eventList;
    }
}