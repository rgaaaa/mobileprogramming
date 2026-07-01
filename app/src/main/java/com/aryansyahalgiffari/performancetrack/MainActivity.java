package com.aryansyahalgiffari.performancetrack;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.FrameLayout;
import android.widget.ImageView; // Import ditambahkan untuk ImageView kustom

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.aryansyahalgiffari.performancetrack.ui.add.AddFragment;
import com.aryansyahalgiffari.performancetrack.ui.history.HistoryFragment;
import com.aryansyahalgiffari.performancetrack.ui.home.HomeFragment;
import com.aryansyahalgiffari.performancetrack.ui.profile.ProfileFragment;

public class MainActivity extends AppCompatActivity {

    private FrameLayout frameLayout;

    // VARIABEL DIUBAH MENJADI IMAGEVIEW SESUAI DENGAN XML BARUMU, RYAN
    private ImageView navHome, navAdd, navHistory, navProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. Cek status login sebelum memuat layout utama
        SharedPreferences sharedPreferences = getSharedPreferences("user_pref", MODE_PRIVATE);
        boolean isLogin = sharedPreferences.getBoolean("isLogin", false);

        if (!isLogin) {
            Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        // 2. Inisialisasi layout utama jika sudah login
        setContentView(R.layout.activity_main);

        // 3. Hubungkan variabel Java dengan ID yang ada di XML kustommu
        frameLayout = findViewById(R.id.frame_layout);
        navHome = findViewById(R.id.navHome);
        navAdd = findViewById(R.id.navAdd);
        navHistory = findViewById(R.id.navHistory);
        navProfile = findViewById(R.id.navProfile);

        // Set fragment default saat pertama kali aplikasi dibuka
        loadFragment(new HomeFragment());

        // 4. Logika klik menu navigasi kustom menggunakan setOnClickListener biasa
        navHome.setOnClickListener(v -> loadFragment(new HomeFragment()));
        navAdd.setOnClickListener(v -> loadFragment(new AddFragment()));
        navHistory.setOnClickListener(v -> loadFragment(new HistoryFragment()));
        navProfile.setOnClickListener(v -> loadFragment(new ProfileFragment()));
    }

    private boolean loadFragment(Fragment fragment) {
        if (fragment == null) {
            return false;
        }

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.frame_layout, fragment)
                .commit();

        return true;
    }
}