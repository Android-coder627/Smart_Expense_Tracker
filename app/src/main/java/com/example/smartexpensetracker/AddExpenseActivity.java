package com.example.smartexpensetracker;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddExpenseActivity extends AppCompatActivity {

    EditText inputAmount;
    Spinner spinnerCategory;
    Button btnSave;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_expense);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        inputAmount = findViewById(R.id.inputAmount);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSave = findViewById(R.id.btnSave);

        db = new DatabaseHelper(this);
        String[] categories = {"Food","Transport","Shopping","Bills","Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,categories);

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        btnSave.setOnClickListener(v ->{
            String category = spinnerCategory.getSelectedItem().toString();
            String amtStr = inputAmount.getText().toString();
            if(amtStr.isEmpty()){
                inputAmount.setError("Enter Amount");
                return;
            }
            double amount = Double.parseDouble(amtStr);
            String date = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
            db.addExpense(category,amount,date);
            Toast.makeText(this,"Expense Added",Toast.LENGTH_SHORT).show();
            finish();
        });

    }
}