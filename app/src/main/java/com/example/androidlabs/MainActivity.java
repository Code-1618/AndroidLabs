package com.example.androidlabs;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private ArrayList<Todo> todos = new ArrayList<>();
    private MyDatabaseHelper helper;
    private SQLiteDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top,
                    bars.right, bars.bottom);
            return insets;
        });

        ListView list = findViewById(R.id.todoList);
        EditText input = findViewById(R.id.todoInput);
        Switch urgent = findViewById(R.id.urgentSwitch);
        Button add = findViewById(R.id.addButton);

        helper = new MyDatabaseHelper(this);
        db = helper.getWritableDatabase();

        Cursor c = helper.getTodos();

        printCursor(c);

        while (c.moveToNext()) {
            long id = c.getLong(c.getColumnIndexOrThrow(
                    MyDatabaseHelper.COL_ID));

            String message = c.getString(c.getColumnIndexOrThrow(
                    MyDatabaseHelper.COL_MESSAGE));

            boolean isUrgent = c.getInt(c.getColumnIndexOrThrow(
                    MyDatabaseHelper.COL_URGENT)) == 1;

            todos.add(new Todo(id, message, isUrgent));
        }

        c.close();

        MyListAdapter adapter = new MyListAdapter();
        list.setAdapter(adapter);

        add.setOnClickListener(v -> {
            String message = input.getText().toString();

            if (!message.isEmpty()) {
                long id = helper.insertTodo(
                        message, urgent.isChecked());

                if (id != -1) {
                    todos.add(new Todo(
                            id, message, urgent.isChecked()));

                    input.setText("");
                    adapter.notifyDataSetChanged();
                }
            }
        });

        list.setOnItemLongClickListener((parent, view, position, id) -> {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.delete_title)
                    .setMessage(getString(R.string.selected_row, position))
                    .setPositiveButton(R.string.yes, (dialog, which) -> {
                        if (helper.deleteTodo(id) > 0) {
                            todos.remove(position);
                            adapter.notifyDataSetChanged();
                        }
                    })
                    .setNegativeButton(R.string.no, null)
                    .show();

            return true;
        });
    }

    private void printCursor(Cursor c) {
        Log.d("Lab5", "Database version: " + db.getVersion());
        Log.d("Lab5", "Number of columns: " + c.getColumnCount());

        for (String name : c.getColumnNames()) {
            Log.d("Lab5", "Column: " + name);
        }

        Log.d("Lab5", "Number of results: " + c.getCount());

        c.moveToPosition(-1);

        while (c.moveToNext()) {
            String row = "";

            for (int i = 0; i < c.getColumnCount(); i++) {
                row += c.getString(i) + " ";
            }

            Log.d("Lab5", "Row: " + row);
        }

        c.moveToPosition(-1);
    }

    @Override
    protected void onDestroy() {
        if (helper != null) {
            helper.close();
        }
        super.onDestroy();
    }

    private class MyListAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return todos.size();
        }

        @Override
        public Todo getItem(int position) {
            return todos.get(position);
        }

        @Override
        public long getItemId(int position) {
            return todos.get(position).id;
        }

        @Override
        public View getView(int position, View convertView,
                            ViewGroup parent) {

            if (convertView == null) {
                convertView = getLayoutInflater().inflate(
                        R.layout.row_layout, parent, false);
            }

            TextView text = convertView.findViewById(R.id.todoText);
            Todo item = getItem(position);

            text.setText(item.message);

            if (item.urgent) {
                text.setBackgroundColor(Color.RED);
                text.setTextColor(Color.WHITE);
            } else {
                text.setBackgroundColor(Color.WHITE);
                text.setTextColor(Color.BLACK);
            }

            return convertView;
        }
    }
}
