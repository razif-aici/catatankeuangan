package com.example.todollist;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.widget.TextView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvRecentActivities;
    private TransactionAdapter adapter;
    private List<Transaction> transactionList;
    private TextView tvBalance, tvIncome, tvExpense;
    private FloatingActionButton fabAdd;
    private BottomNavigationView bottomNavigationView;
    private android.view.View layoutEmptyState, layoutRecentActivities;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply saved theme before onCreate
        android.content.SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE);
        int savedMode = sharedPreferences.getInt("nightMode", androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        if (androidx.appcompat.app.AppCompatDelegate.getDefaultNightMode() != savedMode) {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(savedMode);
        }

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0); // Bottom padding handled by Nav
            return insets;
        });

        initViews();
        setupRecyclerView();
        loadDataFromDatabase();
        setupClickListeners();
        setupBottomNavigation();
    }

    private void initViews() {
        tvBalance = findViewById(R.id.tvTotalBalance);
        tvIncome = findViewById(R.id.tvTotalIncome);
        tvExpense = findViewById(R.id.tvTotalExpense);
        rvRecentActivities = findViewById(R.id.rvRecentActivities);
        fabAdd = findViewById(R.id.fabAddActivity);
        bottomNavigationView = findViewById(R.id.bottomNavigation);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        layoutRecentActivities = findViewById(R.id.layoutRecentActivities);
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setSelectedItemId(R.id.nav_home);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                return true;
            } else if (itemId == R.id.nav_grafik) {
                startActivity(new Intent(this, grafik.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.nav_profil) {
                startActivity(new Intent(this, profil.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }

    private void setupRecyclerView() {
        transactionList = new ArrayList<>();
        adapter = new TransactionAdapter(transactionList, new TransactionAdapter.OnTransactionClickListener() {
            @Override
            public void onTransactionLongClick(Transaction transaction) {
                showDeleteConfirmation(transaction);
            }

            @Override
            public void onTransactionClick(Transaction transaction) {
                Intent intent = new Intent(MainActivity.this, Aktifitas_ArusKas.class);
                intent.putExtra("transaction_id", transaction.getId());
                intent.putExtra("title", transaction.getTitle());
                intent.putExtra("amount", transaction.getAmount());
                intent.putExtra("date", transaction.getDate());
                intent.putExtra("is_income", transaction.isIncome());
                startActivity(intent);
            }
        });
        rvRecentActivities.setLayoutManager(new LinearLayoutManager(this));
        rvRecentActivities.setAdapter(adapter);
    }

    private void showDeleteConfirmation(Transaction transaction) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Hapus Transaksi")
                .setMessage("Apakah Anda yakin ingin menghapus transaksi ini?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    DatabaseHelper dbHelper = new DatabaseHelper(this);
                    dbHelper.deleteTransaction(transaction.getId());
                    loadDataFromDatabase();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDataFromDatabase();
    }

    private void loadDataFromDatabase() {
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        List<Transaction> allTransactions = dbHelper.getAllTransactions();
        transactionList.clear();

        double totalIncome = 0;
        double totalExpense = 0;

        for (Transaction t : allTransactions) {
            transactionList.add(t);
            if (t.isIncome()) {
                totalIncome += t.getAmount();
            } else {
                totalExpense += t.getAmount();
            }
        }

        adapter.notifyDataSetChanged();

        if (transactionList.isEmpty()) {
            layoutEmptyState.setVisibility(android.view.View.VISIBLE);
            layoutRecentActivities.setVisibility(android.view.View.VISIBLE);
            rvRecentActivities.setVisibility(android.view.View.GONE);
        } else {
            layoutEmptyState.setVisibility(android.view.View.GONE);
            layoutRecentActivities.setVisibility(android.view.View.VISIBLE);
            rvRecentActivities.setVisibility(android.view.View.VISIBLE);
        }

        double balance = totalIncome - totalExpense;

        java.text.NumberFormat format = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("id", "ID"));
        
        tvBalance.setText(format.format(balance));
        tvIncome.setText(format.format(totalIncome));
        tvExpense.setText(format.format(totalExpense));
    }

    private void setupClickListeners() {
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, Aktifitas_ArusKas.class);
            startActivity(intent);
        });
    }
}