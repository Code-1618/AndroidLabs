package com.example.androidlabs;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class MyDatabaseHelper extends SQLiteOpenHelper {

    static final String DATABASE_NAME = "TodosDB";
    static final int VERSION_NUM = 1;
    static final String TABLE_NAME = "Todos";
    static final String COL_ID = "_id";
    static final String COL_MESSAGE = "message";
    static final String COL_URGENT = "urgent";

    public MyDatabaseHelper(Context ctx) {
        super(ctx, DATABASE_NAME, null, VERSION_NUM);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_NAME + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MESSAGE + " TEXT, "
                + COL_URGENT + " INTEGER);");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion,
                          int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public Cursor getTodos() {
        return getReadableDatabase().query(
                TABLE_NAME, null, null, null,
                null, null, COL_ID);
    }

    public long insertTodo(String message, boolean urgent) {
        ContentValues values = new ContentValues();

        values.put(COL_MESSAGE, message);
        values.put(COL_URGENT, urgent ? 1 : 0);

        return getWritableDatabase().insert(
                TABLE_NAME, null, values);
    }

    public int deleteTodo(long id) {
        return getWritableDatabase().delete(
                TABLE_NAME, COL_ID + "=?",
                new String[]{Long.toString(id)});
    }
}
