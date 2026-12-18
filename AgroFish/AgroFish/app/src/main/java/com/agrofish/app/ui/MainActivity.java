package com.agrofish.app.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.agrofish.app.R;
import com.agrofish.app.data.AppDatabase;
import com.agrofish.app.data.DemoData;
import com.agrofish.app.util.Async;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/** Activity utama: Bottom Navigation dengan 5 menu (Home, Agriculture, Aquaculture, Reports, Profile). */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView nav;

    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> { });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Siapkan pengguna lokal + data demo pada peluncuran pertama.
        // Executor berurutan, jadi pemuatan data fragment selalu menunggu proses ini selesai.
        Async.run(() -> {
            AppDatabase.get(this).userId();
            DemoData.seedIfFirstRun(this);
            return null;
        }, r -> { });

        nav = findViewById(R.id.bottom_nav);
        nav.setOnItemSelectedListener(item -> {
            Fragment f = fragmentFor(item.getItemId());
            if (f == null) return false;
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, f)
                    .commit();
            return true;
        });
        if (savedInstanceState == null) nav.setSelectedItemId(R.id.nav_home);

        requestNotificationPermission();
    }

    private Fragment fragmentFor(int id) {
        if (id == R.id.nav_home) return new HomeFragment();
        if (id == R.id.nav_agri) return new AgricultureFragment();
        if (id == R.id.nav_aqua) return new AquacultureFragment();
        if (id == R.id.nav_reports) return new ReportsFragment();
        if (id == R.id.nav_profile) return new ProfileFragment();
        return null;
    }

    public void navigateTo(int menuId) {
        nav.setSelectedItemId(menuId);
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }
}
