package com.example.data_storage.activity;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.data_storage.Database.AppDatabase;
import com.example.data_storage.Database.Employee;
import com.example.data_storage.R;
import com.example.data_storage.adapter.EmployeeAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class EmployeeActivity extends AppCompatActivity {

    private EmployeeAdapter adapter;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_employee);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        RecyclerView recyclerView = findViewById(R.id.recyclerViewEmployees);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new EmployeeAdapter(new ArrayList<>(), this::loadEmployees);
        recyclerView.setAdapter(adapter);

        db = AppDatabase.getDatabase(this);

        SearchView searchView = findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.getFilter().filter(newText);
                return false;
            }
        });

        loadEmployees();

        findViewById(R.id.fabAddEmployee).setOnClickListener(v -> {
            Intent intent = new Intent(EmployeeActivity.this, AddEditEmployeeActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEmployees();
    }

    private void loadEmployees() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<Employee> employees = db.employeeDao().getAllEmployees();
            runOnUiThread(() -> {
                adapter.setEmployees(employees);
            });
        });
    }
}