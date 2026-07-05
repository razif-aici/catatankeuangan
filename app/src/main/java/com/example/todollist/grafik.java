package com.example.todollist;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.graphics.Color;
import android.widget.TextView;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;
import java.util.List;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import android.content.Intent;

public class grafik extends AppCompatActivity {

    private PieChart pieChart;
    private TextView tvIncomePercent, tvExpensePercent;
    private BottomNavigationView bottomNavigationView;
    private com.google.android.material.floatingactionbutton.FloatingActionButton fabAdd;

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
        setContentView(R.layout.activity_grafik);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        initViews();
        setupPieChart();
        loadRealData();
        setupBottomNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRealData();
    }

    private void loadRealData() {
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        List<Transaction> allTransactions = dbHelper.getAllTransactions();
        
        double totalIncome = 0;
        double totalExpense = 0;

        for (Transaction t : allTransactions) {
            if (t.isIncome()) {
                totalIncome += t.getAmount();
            } else {
                totalExpense += t.getAmount();
            }
        }

        double total = totalIncome + totalExpense;

        if (total > 0) {
            float incomePercent = (float) ((totalIncome / total) * 100);
            float expensePercent = (float) ((totalExpense / total) * 100);
            loadChartData(incomePercent, expensePercent);
        } else {
            loadChartData(0, 0);
        }
    }

    private void initViews() {
        pieChart = findViewById(R.id.pieChart);
        tvIncomePercent = findViewById(R.id.tvIncomePercent);
        tvExpensePercent = findViewById(R.id.tvExpensePercent);
        bottomNavigationView = findViewById(R.id.bottomNavigation);
        fabAdd = findViewById(R.id.fabAddActivity);
        
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(this, Aktifitas_ArusKas.class);
            startActivity(intent);
        });
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setSelectedItemId(R.id.nav_grafik);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(this, MainActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.nav_grafik) {
                return true;
            } else if (itemId == R.id.nav_profil) {
                startActivity(new Intent(this, profil.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }

    private void setupPieChart() {
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setExtraOffsets(5, 10, 5, 5);
        pieChart.setDragDecelerationFrictionCoef(0.95f);
        
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.WHITE);
        pieChart.setTransparentCircleRadius(61f);
        
        pieChart.setCenterText("Arus Kas");
        pieChart.setCenterTextSize(18f);
    }

    private void loadChartData(float income, float expense) {
        List<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(income, "Pemasukan"));
        entries.add(new PieEntry(expense, "Pengeluaran"));

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setSliceSpace(3f);
        dataSet.setSelectionShift(5f);

        ArrayList<Integer> colors = new ArrayList<>();
        colors.add(getResources().getColor(R.color.income_green));
        colors.add(getResources().getColor(R.color.expense_red));
        dataSet.setColors(colors);

        PieData data = new PieData(dataSet);
        data.setValueFormatter(new PercentFormatter(pieChart));
        data.setValueTextSize(12f);
        data.setValueTextColor(Color.WHITE);

        pieChart.setData(data);
        pieChart.invalidate(); // Refresh

        // Update Table labels
        tvIncomePercent.setText(String.format("%.0f%%", income));
        tvExpensePercent.setText(String.format("%.0f%%", expense));
    }
}