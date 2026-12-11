package com.example.androidlabs;

import android.graphics.Color;
import android.os.Bundle;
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

        MyListAdapter adapter = new MyListAdapter();
        list.setAdapter(adapter);

        add.setOnClickListener(v -> {
            String message = input.getText().toString();

            if (!message.isEmpty()) {
                todos.add(new Todo(message, urgent.isChecked()));
                input.setText("");
                adapter.notifyDataSetChanged();
            }
        });

        list.setOnItemLongClickListener((parent, view, position, id) -> {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.delete_title)
                    .setMessage(getString(R.string.selected_row, position))
                    .setPositiveButton(R.string.yes, (dialog, which) -> {
                        todos.remove(position);
                        adapter.notifyDataSetChanged();
                    })
                    .setNegativeButton(R.string.no, null)
                    .show();

            return true;
        });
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
            return position;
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
