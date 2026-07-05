package com.example.todollist;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.app.DatePickerDialog;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.Toast;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import android.content.Intent;
import com.google.android.material.textfield.TextInputEditText;
import java.util.Calendar;
import java.util.Locale;

public class Aktifitas_ArusKas extends AppCompatActivity {

    private TextInputEditText etAmount, etTitle, etDate;
    private RadioGroup rgType;
    private Button btnSave;
    private Calendar calendar;
    private BottomNavigationView bottomNavigationView;
    private int transactionId = -1;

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
        setContentView(R.layout.activity_aktifitas_arus_kas);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        setupToolbar();
        initViews();
        checkEditMode();
        setupDatePicker();
        setupSaveButton();
        setupBottomNavigation();
        requestNotificationPermission();
    }

    private void requestNotificationPermission() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                androidx.core.app.ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
    }

    private void checkEditMode() {
        if (getIntent().hasExtra("transaction_id")) {
            transactionId = getIntent().getIntExtra("transaction_id", -1);
            etTitle.setText(getIntent().getStringExtra("title"));
            etAmount.setText(String.valueOf(getIntent().getDoubleExtra("amount", 0)));
            etDate.setText(getIntent().getStringExtra("date"));
            boolean isIncome = getIntent().getBooleanExtra("is_income", false);
            rgType.check(isIncome ? R.id.rbIncome : R.id.rbExpense);
            
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Edit Catatan");
            }
            btnSave.setText("Update");
        }
    }

    private void setupToolbar() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Tambah Catatan");
        }
        // If using Toolbar from XML
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void initViews() {
        etAmount = findViewById(R.id.etAmount);
        etTitle = findViewById(R.id.etTitle);
        etDate = findViewById(R.id.etDate);
        rgType = findViewById(R.id.rgType);
        btnSave = findViewById(R.id.btnSave);
        calendar = Calendar.getInstance();
    }

    private void setupBottomNavigation() {
        // Navbar has been removed from layout
    }

    private void setupDatePicker() {
        etDate.setOnClickListener(v -> {
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                
                String format = "dd MMM yyyy";
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(format, Locale.getDefault());
                etDate.setText(sdf.format(calendar.getTime()));
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });
    }

    private void setupSaveButton() {
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        btnSave.setOnClickListener(v -> {
            String amountStr = etAmount.getText().toString();
            String title = etTitle.getText().toString();
            String date = etDate.getText().toString();
            int selectedId = rgType.getCheckedRadioButtonId();

            if (amountStr.isEmpty() || title.isEmpty() || date.isEmpty() || selectedId == -1) {
                Toast.makeText(this, "Mohon lengkapi semua data", Toast.LENGTH_SHORT).show();
            } else {
                double amount = Double.parseDouble(amountStr);
                boolean isIncome = (selectedId == R.id.rbIncome);

                if (transactionId == -1) {
                    Transaction transaction = new Transaction(title, date, amount, isIncome);
                    dbHelper.addTransaction(transaction);
                    
                    // Cek batas jajan jika ini adalah pengeluaran
                    if (!isIncome) {
                        checkDailyLimit(amount, date);
                    }
                    
                    Toast.makeText(this, "Catatan berhasil disimpan", Toast.LENGTH_SHORT).show();
                } else {
                    Transaction transaction = new Transaction(transactionId, title, date, amount, isIncome);
                    dbHelper.updateTransaction(transaction);
                    
                    // Juga cek batas jajan saat update
                    if (!isIncome) {
                        checkDailyLimit(amount, date);
                    }

                    Toast.makeText(this, "Catatan berhasil diperbarui", Toast.LENGTH_SHORT).show();
                }
                finish();
            }
        });
    }

    private void checkDailyLimit(double currentAmount, String date) {
        android.content.SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE);
        long limit = sharedPreferences.getLong("dailyLimit", 0);
        
        if (limit > 0) {
            DatabaseHelper dbHelper = new DatabaseHelper(this);
            double todayExpense = dbHelper.getTodayExpense(date);
            
            if (todayExpense > limit) {
                showBorosNotification(todayExpense, limit);
            }
        }
    }

    private void showBorosNotification(double total, long limit) {
        String channelId = "finance_notif";
        android.app.NotificationManager notificationManager = (android.app.NotificationManager) getSystemService(android.content.Context.NOTIFICATION_SERVICE);

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            android.app.NotificationChannel channel = new android.app.NotificationChannel(
                    channelId, "Notifikasi Keuangan",
                    android.app.NotificationManager.IMPORTANCE_HIGH);
            notificationManager.createNotificationChannel(channel);
        }

        androidx.core.app.NotificationCompat.Builder builder = new androidx.core.app.NotificationCompat.Builder(this, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle("Peringatan Boros!")
                .setContentText("Pengeluaran hari ini (Rp" + (long)total + ") melebihi batas (Rp" + limit + ")")
                .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        notificationManager.notify(1, builder.build());
        
        // Juga tampilkan Toast agar langsung terlihat
        Toast.makeText(this, "Peringatan: Anda sudah BOROS hari ini!", Toast.LENGTH_LONG).show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}