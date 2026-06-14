package com.example.data_storage.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.data_storage.Database.AppDatabase;
import com.example.data_storage.Database.Employee;
import com.example.data_storage.R;
import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.Executors;

public class AddEditEmployeeActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "com.example.data_storage.EXTRA_ID";
    public static final String EXTRA_NAME = "com.example.data_storage.EXTRA_NAME";
    public static final String EXTRA_DEPARTMENT = "com.example.data_storage.EXTRA_DEPARTMENT";
    public static final String EXTRA_EMAIL = "com.example.data_storage.EXTRA_EMAIL";
    public static final String EXTRA_SALARY = "com.example.data_storage.EXTRA_SALARY";

    private TextInputEditText edtName, edtDepartment, edtEmail, edtSalary;
    private AppDatabase db;
    private int employeeId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_employee);

        edtName = findViewById(R.id.edtName);
        edtDepartment = findViewById(R.id.edtDepartment);
        edtEmail = findViewById(R.id.edtEmail);
        edtSalary = findViewById(R.id.edtSalary);
        Button btnSave = findViewById(R.id.btnSave);

        db = AppDatabase.getDatabase(this);

        if (getIntent().hasExtra(EXTRA_ID)) {
            setTitle(getString(R.string.title_edit_employee));
            employeeId = getIntent().getIntExtra(EXTRA_ID, -1);
            edtName.setText(getIntent().getStringExtra(EXTRA_NAME));
            edtDepartment.setText(getIntent().getStringExtra(EXTRA_DEPARTMENT));
            edtEmail.setText(getIntent().getStringExtra(EXTRA_EMAIL));
            edtSalary.setText(String.valueOf(getIntent().getDoubleExtra(EXTRA_SALARY, 0.0)));
        } else {
            setTitle(getString(R.string.title_add_employee));
        }

        btnSave.setOnClickListener(v -> saveEmployee());
    }

    private void saveEmployee() {
        if (edtName.getText() == null || edtDepartment.getText() == null || 
            edtEmail.getText() == null || edtSalary.getText() == null) {
            return;
        }

        String name = edtName.getText().toString().trim();
        String department = edtDepartment.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String salaryStr = edtSalary.getText().toString().trim();

        if (name.isEmpty() || department.isEmpty() || email.isEmpty() || salaryStr.isEmpty()) {
            Toast.makeText(this, R.string.msg_fill_all, Toast.LENGTH_SHORT).show();
            return;
        }

        double salary;
        try {
            salary = Double.parseDouble(salaryStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid salary format", Toast.LENGTH_SHORT).show();
            return;
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            Employee employee = new Employee(name, department, email, salary);
            if (employeeId != -1) {
                employee.setId(employeeId);
                db.employeeDao().update(employee);
            } else {
                db.employeeDao().insert(employee);
            }
            runOnUiThread(() -> {
                Toast.makeText(AddEditEmployeeActivity.this, R.string.msg_saved, Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}