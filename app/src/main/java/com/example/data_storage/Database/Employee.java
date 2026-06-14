package com.example.data_storage.Database;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "employees")

public class Employee {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private String name;
    private String department;
    private String email;
    private double salary;

    public Employee(String name,
                    String department,
                    String email,
                    double salary) {

        this.name = name;
        this.department = department;
        this.email = email;
        this.salary = salary;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public String getEmail() {
        return email;
    }

    public double getSalary() {
        return salary;
    }

}
