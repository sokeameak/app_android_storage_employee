package com.example.data_storage.Database;
import androidx.room.*;
import java.util.List;

@Dao
public interface EmployeeDao {

    @Insert
    void insert(Employee employee);

    @Update
    void update(Employee employee);

    @Delete
    void delete(Employee employee);

    @Query("SELECT * FROM employees ORDER BY id DESC")
    List<Employee> getAllEmployees();

}
