package com.example.data_storage.adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.data_storage.Database.AppDatabase;
import com.example.data_storage.Database.Employee;
import com.example.data_storage.R;
import com.example.data_storage.activity.AddEditEmployeeActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class EmployeeAdapter extends RecyclerView.Adapter<EmployeeAdapter.EmployeeViewHolder> implements Filterable {

    private List<Employee> employeeList;
    private List<Employee> employeeListFull;
    private final OnEmployeeDeletedListener listener;

    public interface OnEmployeeDeletedListener {
        void onEmployeeDeleted();
    }

    public EmployeeAdapter(List<Employee> employeeList, OnEmployeeDeletedListener listener) {
        this.employeeList = employeeList;
        this.employeeListFull = new ArrayList<>(employeeList);
        this.listener = listener;
    }

    @NonNull
    @Override
    public EmployeeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.activity_item_employee, parent, false);
        return new EmployeeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EmployeeViewHolder holder, int position) {
        Employee employee = employeeList.get(position);
        holder.txtName.setText(employee.getName());
        holder.txtDepartment.setText(employee.getDepartment());
        holder.txtEmail.setText(employee.getEmail());

        holder.itemView.setOnLongClickListener(v -> {
            PopupMenu popupMenu = new PopupMenu(v.getContext(), holder.itemView);
            popupMenu.inflate(R.menu.employee_menu);
            popupMenu.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.menuEdit) {
                    Intent intent = new Intent(v.getContext(), AddEditEmployeeActivity.class);
                    intent.putExtra(AddEditEmployeeActivity.EXTRA_ID, employee.getId());
                    intent.putExtra(AddEditEmployeeActivity.EXTRA_NAME, employee.getName());
                    intent.putExtra(AddEditEmployeeActivity.EXTRA_DEPARTMENT, employee.getDepartment());
                    intent.putExtra(AddEditEmployeeActivity.EXTRA_EMAIL, employee.getEmail());
                    intent.putExtra(AddEditEmployeeActivity.EXTRA_SALARY, employee.getSalary());
                    v.getContext().startActivity(intent);
                    return true;
                } else if (itemId == R.id.menuDelete) {
                    deleteEmployee(employee, v);
                    return true;
                }
                return false;
            });
            popupMenu.show();
            return true;
        });
    }

    private void deleteEmployee(Employee employee, View view) {
        Executors.newSingleThreadExecutor().execute(() -> {
            AppDatabase.getDatabase(view.getContext()).employeeDao().delete(employee);
            if (view.getContext() instanceof android.app.Activity) {
                ((android.app.Activity) view.getContext()).runOnUiThread(() -> {
                    Toast.makeText(view.getContext(), R.string.msg_deleted, Toast.LENGTH_SHORT).show();
                    if (listener != null) {
                        listener.onEmployeeDeleted();
                    }
                });
            }
        });
    }

    @Override
    public int getItemCount() {
        return employeeList == null ? 0 : employeeList.size();
    }

    public void setEmployees(List<Employee> employees) {
        this.employeeList = employees;
        this.employeeListFull = new ArrayList<>(employees);
        notifyDataSetChanged();
    }

    @Override
    public Filter getFilter() {
        return employeeFilter;
    }

    private final Filter employeeFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<Employee> filteredList = new ArrayList<>();
            if (constraint == null || constraint.length() == 0) {
                filteredList.addAll(employeeListFull);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();
                for (Employee item : employeeListFull) {
                    if (item.getName().toLowerCase().contains(filterPattern)) {
                        filteredList.add(item);
                    }
                }
            }
            FilterResults results = new FilterResults();
            results.values = filteredList;
            return results;
        }

        @Override
        @SuppressWarnings("unchecked")
        protected void publishResults(CharSequence constraint, FilterResults results) {
            employeeList.clear();
            if (results.values != null) {
                employeeList.addAll((List<Employee>) results.values);
            }
            notifyDataSetChanged();
        }
    };

    public static class EmployeeViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtDepartment, txtEmail;

        public EmployeeViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtName);
            txtDepartment = itemView.findViewById(R.id.txtDepartment);
            txtEmail = itemView.findViewById(R.id.txtEmail);
        }
    }
}