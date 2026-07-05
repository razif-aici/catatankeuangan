package com.example.todollist;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.switchmaterial.SwitchMaterial;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import android.content.Intent;

public class profil extends AppCompatActivity {

    private TextView tvUserNameDisplay, tvDailyLimitDisplay, tvUsernameCardDisplay;
    private EditText etEditUserName, etDailyLimit;
    private Button btnUpdateProfile, btnSaveLimit, btnEditLimit, btnDeleteLimit, btnEditUsername, btnDeleteUsername;
    private android.view.View layoutLimitInput, layoutLimitDisplay, layoutUsernameInput, layoutUsernameDisplay;
    private BottomNavigationView bottomNavigationView;
    private com.google.android.material.floatingactionbutton.FloatingActionButton fabAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profil);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        initViews();
        setupListeners();
        setupBottomNavigation();
    }

    private void initViews() {
        tvUserNameDisplay = findViewById(R.id.tvUserNameDisplay);
        tvDailyLimitDisplay = findViewById(R.id.tvDailyLimitDisplay);
        etEditUserName = findViewById(R.id.etEditUserName);
        etDailyLimit = findViewById(R.id.etDailyLimit);
        btnUpdateProfile = findViewById(R.id.btnUpdateProfile);
        btnEditUsername = findViewById(R.id.btnEditUsername);
        btnDeleteUsername = findViewById(R.id.btnDeleteUsername);
        layoutUsernameInput = findViewById(R.id.layoutUsernameInput);
        layoutUsernameDisplay = findViewById(R.id.layoutUsernameDisplay);
        tvUsernameCardDisplay = findViewById(R.id.tvUsernameCardDisplay);
        
        btnSaveLimit = findViewById(R.id.btnSaveLimit);
        btnEditLimit = findViewById(R.id.btnEditLimit);
        btnDeleteLimit = findViewById(R.id.btnDeleteLimit);
        layoutLimitInput = findViewById(R.id.layoutLimitInput);
        layoutLimitDisplay = findViewById(R.id.layoutLimitDisplay);
        bottomNavigationView = findViewById(R.id.bottomNavigation);
        fabAdd = findViewById(R.id.fabAddActivity);

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(this, Aktifitas_ArusKas.class);
            startActivity(intent);
        });

        // Ambil data dari SharedPreferences
        android.content.SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE);
        String username = sharedPreferences.getString("username", "Pengguna");
        tvUserNameDisplay.setText(username);
        
        updateUsernameUI();
        updateLimitUI();
    }

    private void updateUsernameUI() {
        android.content.SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE);
        String username = sharedPreferences.getString("username", "");

        if (!username.isEmpty()) {
            layoutUsernameInput.setVisibility(android.view.View.GONE);
            layoutUsernameDisplay.setVisibility(android.view.View.VISIBLE);
            tvUsernameCardDisplay.setText(username);
            tvUserNameDisplay.setText(username); // Update header username too
        } else {
            layoutUsernameInput.setVisibility(android.view.View.VISIBLE);
            layoutUsernameDisplay.setVisibility(android.view.View.GONE);
            etEditUserName.setText("");
            tvUserNameDisplay.setText("Pengguna");
        }
    }

    private void updateLimitUI() {
        android.content.SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE);
        long dailyLimit = sharedPreferences.getLong("dailyLimit", 0);
        
        if (dailyLimit > 0) {
            layoutLimitInput.setVisibility(android.view.View.GONE);
            layoutLimitDisplay.setVisibility(android.view.View.VISIBLE);
            tvDailyLimitDisplay.setText("Rp " + String.format("%,d", dailyLimit).replace(',', '.'));
        } else {
            layoutLimitInput.setVisibility(android.view.View.VISIBLE);
            layoutLimitDisplay.setVisibility(android.view.View.GONE);
            etDailyLimit.setText("");
        }
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setSelectedItemId(R.id.nav_profil);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(this, MainActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.nav_grafik) {
                startActivity(new Intent(this, grafik.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.nav_profil) {
                return true;
            }
            return false;
        });
    }

    private void setupListeners() {
        btnUpdateProfile.setOnClickListener(v -> {
            String newName = etEditUserName.getText().toString().trim();
            if (!newName.isEmpty()) {
                // Simpan nama baru ke SharedPreferences
                android.content.SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE);
                android.content.SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("username", newName);
                editor.apply();

                Toast.makeText(this, "Nama pengguna diperbarui!", Toast.LENGTH_SHORT).show();
                updateUsernameUI();
            } else {
                Toast.makeText(this, "Nama tidak boleh kosong", Toast.LENGTH_SHORT).show();
            }
        });

        btnEditUsername.setOnClickListener(v -> {
            android.content.SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE);
            String username = sharedPreferences.getString("username", "");
            etEditUserName.setText(username);
            layoutUsernameInput.setVisibility(android.view.View.VISIBLE);
            layoutUsernameDisplay.setVisibility(android.view.View.GONE);
        });

        btnDeleteUsername.setOnClickListener(v -> {
            android.content.SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE);
            android.content.SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.remove("username");
            editor.apply();
            updateUsernameUI();
            Toast.makeText(this, "Nama pengguna dihapus", Toast.LENGTH_SHORT).show();
        });

        btnSaveLimit.setOnClickListener(v -> {
            String limitStr = etDailyLimit.getText().toString().trim();
            if (!limitStr.isEmpty()) {
                long limit = Long.parseLong(limitStr);
                android.content.SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE);
                android.content.SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putLong("dailyLimit", limit);
                editor.apply();
                Toast.makeText(this, "Batas jajan harian disimpan!", Toast.LENGTH_SHORT).show();
                updateLimitUI();
            } else {
                Toast.makeText(this, "Masukkan batas jajan", Toast.LENGTH_SHORT).show();
            }
        });

        btnEditLimit.setOnClickListener(v -> {
            android.content.SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE);
            long dailyLimit = sharedPreferences.getLong("dailyLimit", 0);
            etDailyLimit.setText(String.valueOf(dailyLimit));
            layoutLimitInput.setVisibility(android.view.View.VISIBLE);
            layoutLimitDisplay.setVisibility(android.view.View.GONE);
        });

        btnDeleteLimit.setOnClickListener(v -> {
            android.content.SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE);
            android.content.SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.remove("dailyLimit");
            editor.apply();
            updateLimitUI();
            Toast.makeText(this, "Batas jajan harian dihapus", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.layoutLogout).setOnClickListener(v -> {
            // Hapus status pendaftaran saat logout
            android.content.SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE);
            android.content.SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("isRegistered", false);
            editor.apply();

            Intent intent = new Intent(this, Ganti_akun.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}