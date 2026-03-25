package com.example.smartexpensetracker;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.TextView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.appcompat.widget.SearchView;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.*;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerExpenses;
    FloatingActionButton fabAdd;
    TextView tvTotal;
    SearchView searchView;
    PieChart pieChart;
    DatabaseHelper db;
    ExpenseAdapter adapter;
    ArrayList<Expense> list, filteredList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        recyclerExpenses = findViewById(R.id.recyclerExpenses);
        fabAdd = findViewById(R.id.fabAdd);
        tvTotal = findViewById(R.id.tvTotal);
        searchView = findViewById(R.id.searchView);
        pieChart = findViewById(R.id.pieChart);

        db = new DatabaseHelper(this);
        list = new ArrayList<>();
        filteredList = new ArrayList<>();

        fabAdd.setOnClickListener(v -> startActivity(new Intent(this, AddExpenseActivity.class)));

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterExpenses(newText);
                return true;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadExpenses();
    }

    private void loadExpenses() {
        list.clear();
        Cursor cursor = db.getAllExpenses();
        double total = 0;

        while (cursor.moveToNext()) {
            Expense e = new Expense(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getDouble(2),
                    cursor.getString(3)
            );
            list.add(e);
            total += e.getAmount();
        }

        tvTotal.setText("Total Spent: ₹" + total);
        adapter = new ExpenseAdapter(this, list);
        recyclerExpenses.setLayoutManager(new LinearLayoutManager(this));
        recyclerExpenses.setAdapter(adapter);

        updatePieChart(list);
    }

    private void filterExpenses(String query) {
        filteredList.clear();
        for (Expense e : list) {
            if (e.getCategory().toLowerCase().contains(query.toLowerCase()) ||
                    e.getDate().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(e);
            }
        }
        adapter.setExpenses(filteredList);
        adapter.notifyDataSetChanged();
        updatePieChart(filteredList);
    }

    private void updatePieChart(List<Expense> data) {
        HashMap<String, Float> categoryTotals = new HashMap<>();

        for (Expense e : data) {
            float amt = (float) e.getAmount();
            categoryTotals.put(e.getCategory(),
                    categoryTotals.getOrDefault(e.getCategory(), 0f) + amt);
        }

        ArrayList<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Float> entry : categoryTotals.entrySet()) {
            entries.add(new PieEntry(entry.getValue(), entry.getKey()));
        }

        PieDataSet dataSet = new PieDataSet(entries, "Expenses by Category");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextColor(android.graphics.Color.WHITE);
        dataSet.setValueTextSize(12f);

        PieData pieData = new PieData(dataSet);
        pieChart.setData(pieData);
        pieChart.getDescription().setEnabled(false);
        pieChart.animateY(1000);
        pieChart.invalidate();
    }
}