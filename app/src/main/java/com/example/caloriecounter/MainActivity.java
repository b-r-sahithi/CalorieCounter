package com.example.caloriecounter;

import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private List<Food> foodList;
    private FoodAdapter adapter;
    private TextView tvTotal;
    private SharedPreferences prefs;
    private static final String PREF_KEY = "foods";

    private static final HashMap<String, Integer> CALORIE_MAP = new HashMap<String, Integer>() {{
        put("apple", 95);
        put("banana", 105);
        put("rice", 200);
        put("bread", 80);
        put("egg", 70);
        put("chicken", 250);
        put("milk", 120);
        put("orange", 62);
        put("coffee", 2);
        put("idli", 40);
    }};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        FloatingActionButton fab = findViewById(R.id.fabAdd);
        tvTotal = findViewById(R.id.tvTotal);

        prefs = getSharedPreferences("CaloriePrefs", Context.MODE_PRIVATE);
        foodList = loadData();

        adapter = new FoodAdapter(foodList, position -> {
            foodList.remove(position);
            adapter.notifyItemRemoved(position);
            saveData();
            updateTotal();
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        recyclerView.setAdapter(adapter);

        updateTotal();

        fab.setOnClickListener(v -> showAddDialog());
    }

    private void showAddDialog() {
        EditText input = new EditText(this);
        input.setHint("Enter food name");

        LinearLayout layout = new LinearLayout(this);
        layout.setPadding(50, 20, 50, 20);
        layout.addView(input);

        new AlertDialog.Builder(this)
                .setTitle("Add Food")
                .setView(layout)
                .setPositiveButton("Add", (dialog, which) -> {
                    String name = input.getText().toString().trim().toLowerCase();
                    if (!name.isEmpty()) {
                        int cal = CALORIE_MAP.containsKey(name) ? CALORIE_MAP.get(name) : 50; // default 50 kcal
                        foodList.add(0, new Food(capitalize(name), cal));
                        adapter.notifyItemInserted(0);
                        saveData();
                        updateTotal();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveData() {
        StringBuilder sb = new StringBuilder();
        for (Food f : foodList) {
            sb.append(f.getName()).append(":").append(f.getCalories()).append(",");
        }
        prefs.edit().putString(PREF_KEY, sb.toString()).apply();
    }

    private List<Food> loadData() {
        String saved = prefs.getString(PREF_KEY, "");
        List<Food> list = new ArrayList<>();
        if (!saved.isEmpty()) {
            String[] parts = saved.split(",");
            for (String p : parts) {
                if (p.contains(":")) {
                    String[] pair = p.split(":");
                    list.add(new Food(pair[0], Integer.parseInt(pair[1])));
                }
            }
        }
        return list;
    }

    private void updateTotal() {
        int total = 0;
        for (Food f : foodList) total += f.getCalories();
        tvTotal.setText("Total: " + total + " kcal");
    }

    private String capitalize(String text) {
        if (text.isEmpty()) return text;
        return text.substring(0, 1).toUpperCase() + text.substring(1);
    }
}
