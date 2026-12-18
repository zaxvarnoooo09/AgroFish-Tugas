package com.agrofish.app.ui;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.agrofish.app.data.AppDatabase;
import com.agrofish.app.data.DemoData;
import com.agrofish.app.data.entity.Reminder;
import com.agrofish.app.data.entity.User;
import com.agrofish.app.R;
import com.agrofish.app.reminder.ReminderScheduler;
import com.agrofish.app.util.Async;
import com.agrofish.app.util.FormDialog;
import com.agrofish.app.util.Prefs;
import com.agrofish.app.util.UiUtil;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.switchmaterial.SwitchMaterial;

/** Profil pengguna dan pengaturan aplikasi. */
public class ProfileFragment extends Fragment {

    private View root;
    private User user;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        root = inflater.inflate(R.layout.fragment_profile, container, false);
        final Context ctx = requireContext();

        ((TextView) root.findViewById(R.id.row_version)).setText("Versi aplikasi: " + versionName());

        root.findViewById(R.id.row_edit_profile).setOnClickListener(v -> editProfile());
        root.findViewById(R.id.row_reminders).setOnClickListener(v -> startActivity(new Intent(ctx, ReminderActivity.class)));

        SwitchMaterial sw = root.findViewById(R.id.switch_notif);
        sw.setChecked(Prefs.get(ctx).getBoolean(Prefs.KEY_NOTIF, true));
        sw.setOnCheckedChangeListener((b, checked) -> Prefs.get(ctx).edit().putBoolean(Prefs.KEY_NOTIF, checked).apply());

        root.findViewById(R.id.row_reload_demo).setOnClickListener(v -> UiUtil.confirmAction(ctx,
                "Muat ulang data demo?", "Data demo lama dihapus lalu dibuat ulang. Data milik Anda tidak berubah.",
                "Ya, muat ulang", () -> runDataTask(() -> DemoData.reseed(ctx.getApplicationContext()), "Data demo dimuat ulang")));
        root.findViewById(R.id.row_delete_demo).setOnClickListener(v -> UiUtil.confirm(ctx,
                "Hapus data demo?", "Hanya data berlabel DEMO yang dihapus. Data milik Anda tetap aman.",
                () -> runDataTask(() -> DemoData.deleteDemo(ctx.getApplicationContext()), "Data demo dihapus")));
        root.findViewById(R.id.row_delete_all).setOnClickListener(v -> UiUtil.confirm(ctx,
                "Hapus SEMUA data?", "Seluruh lahan, kolam, aktivitas, panen, dan pengingat akan dihapus permanen.",
                () -> runDataTask(() -> {
                    Context app = ctx.getApplicationContext();
                    AppDatabase db = AppDatabase.get(app);
                    for (Reminder r : db.reminderDao().getAll()) ReminderScheduler.cancel(app, r.id);
                    db.clearAllTables();
                    db.userId();
                }, "Semua data dihapus")));
        root.findViewById(R.id.btn_about).setOnClickListener(v -> showAbout());
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUser();
    }

    private void loadUser() {
        final Context app = requireContext().getApplicationContext();
        Async.run(() -> {
            AppDatabase db = AppDatabase.get(app);
            db.userId();
            return db.userDao().first();
        }, u -> {
            if (!isAdded()) return;
            user = u;
            ((TextView) root.findViewById(R.id.user_name)).setText(u.name);
            ((TextView) root.findViewById(R.id.user_role)).setText(u.role);
            ((TextView) root.findViewById(R.id.avatar)).setText(u.name.isEmpty() ? "?" : u.name.substring(0, 1).toUpperCase());
        });
    }

    private void editProfile() {
        if (user == null) return;
        final Context app = requireContext().getApplicationContext();
        new FormDialog(requireContext(), "Ubah Profil")
                .text("name", "Nama pengguna", true, user.name)
                .text("role", "Peran (mis. Petani, Pembudidaya Ikan)", true, user.role)
                .show(v -> {
                    final User u = user;
                    u.name = v.get("name");
                    u.role = v.get("role");
                    Async.run(() -> {
                        AppDatabase.get(app).userDao().update(u);
                        return null;
                    }, r -> {
                        if (!isAdded()) return;
                        UiUtil.toast(requireContext(), "Profil disimpan");
                        loadUser();
                    });
                    return true;
                });
    }

    private interface DataTask {
        void run() throws Exception;
    }

    private void runDataTask(DataTask task, String successMessage) {
        Async.run(() -> {
            task.run();
            return null;
        }, r -> {
            if (!isAdded()) return;
            UiUtil.toast(requireContext(), successMessage);
            loadUser();
        });
    }

    private String versionName() {
        try {
            PackageInfo pi = requireContext().getPackageManager().getPackageInfo(requireContext().getPackageName(), 0);
            return pi.versionName;
        } catch (Exception e) {
            return "1.0.0";
        }
    }

    private void showAbout() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Tentang AgroFish")
                .setMessage("AgroFish adalah platform terintegrasi untuk mencatat dan mengelola kegiatan pertanian "
                        + "dan akuakultur (budidaya ikan) dalam satu aplikasi.\n\n"
                        + "• Seluruh data tersimpan lokal di perangkat (SQLite/Room), tanpa akun dan tanpa internet.\n"
                        + "• Suhu dan pH air dicatat manual; aplikasi tidak memakai sensor IoT otomatis.\n"
                        + "• Data berlabel DEMO hanyalah contoh untuk demonstrasi, bukan hasil produksi nyata.\n\n"
                        + "Versi " + versionName() + "\nDibuat untuk proyek akademik.")
                .setPositiveButton("Tutup", null)
                .show();
    }
}
