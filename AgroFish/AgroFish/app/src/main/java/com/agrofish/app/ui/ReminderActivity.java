package com.agrofish.app.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.agrofish.app.R;
import com.agrofish.app.data.AppDatabase;
import com.agrofish.app.data.entity.Farm;
import com.agrofish.app.data.entity.Pond;
import com.agrofish.app.data.entity.Reminder;
import com.agrofish.app.reminder.ReminderScheduler;
import com.agrofish.app.util.Async;
import com.agrofish.app.util.DateUtil;
import com.agrofish.app.util.FormDialog;
import com.agrofish.app.util.UiUtil;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;
import java.util.List;

/** Smart Reminder: buat, ubah, aktif/nonaktifkan, dan hapus pengingat (notifikasi lokal). */
public class ReminderActivity extends AppCompatActivity {

    private RowAdapter adapter;
    private TextView empty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminders);
        getWindow().setStatusBarColor(getColor(R.color.green_dark));

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        empty = findViewById(R.id.empty);

        ExtendedFloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(v -> showForm(null));

        adapter = new RowAdapter(new RowAdapter.Listener() {
            @Override
            public void onClick(RowAdapter.Row row) {
                showForm((Reminder) row.tag);
            }

            @Override
            public void onMenu(RowAdapter.Row row, View anchor) {
                final Reminder r = (Reminder) row.tag;
                String toggle = r.active ? "Nonaktifkan" : "Aktifkan";
                UiUtil.popup(anchor, new String[]{"Ubah", toggle, "Hapus"}, i -> {
                    if (i == 0) showForm(r);
                    else if (i == 1) toggle(r);
                    else delete(r);
                });
            }
        });
        RecyclerView list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    private void reload() {
        final Context app = getApplicationContext();
        Async.run(() -> {
            List<RowAdapter.Row> rows = new ArrayList<>();
            long now = System.currentTimeMillis();
            for (Reminder r : AppDatabase.get(app).reminderDao().getAll()) {
                RowAdapter.Row row = new RowAdapter.Row();
                row.id = r.id;
                row.title = r.title;
                String when = r.repeatDaily ? "Setiap hari pukul " + DateUtil.time(r.triggerAt)
                        : DateUtil.dateTime(r.triggerAt);
                row.subtitle = r.category + " • " + when + (UiUtil.isEmpty(r.notes) ? "" : "\n" + r.notes);
                if (!r.active) row.trailing = "Nonaktif";
                else if (!r.repeatDaily && r.triggerAt < now) row.trailing = "Terlewat";
                else row.trailing = "Aktif";
                row.demo = r.isDemo;
                row.aqua = r.category.contains("Ikan") || r.category.contains("Kolam");
                row.iconRes = "Penyiraman".equals(r.category) ? R.drawable.ic_water
                        : row.aqua ? R.drawable.ic_fish : R.drawable.ic_leaf;
                row.clickable = true;
                row.tag = r;
                rows.add(row);
            }
            return rows;
        }, rows -> {
            if (isFinishing()) return;
            adapter.submit(rows);
            empty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void toggle(final Reminder r) {
        final Context app = getApplicationContext();
        if (!r.active && !r.repeatDaily && r.triggerAt < System.currentTimeMillis()) {
            UiUtil.toast(this, "Waktu pengingat sudah lewat. Ubah tanggal/jam terlebih dahulu.");
            return;
        }
        Async.run(() -> {
            r.active = !r.active;
            AppDatabase.get(app).reminderDao().update(r);
            ReminderScheduler.schedule(app, r);
            return null;
        }, x -> {
            if (isFinishing()) return;
            UiUtil.toast(this, r.active ? "Pengingat diaktifkan" : "Pengingat dinonaktifkan");
            reload();
        });
    }

    private void delete(final Reminder r) {
        final Context app = getApplicationContext();
        UiUtil.confirm(this, "Hapus pengingat?", "\"" + r.title + "\" akan dihapus.", () ->
                Async.run(() -> {
                    ReminderScheduler.cancel(app, r.id);
                    AppDatabase.get(app).reminderDao().delete(r);
                    return null;
                }, x -> {
                    if (isFinishing()) return;
                    UiUtil.toast(this, "Pengingat dihapus");
                    reload();
                }));
    }

    /** Memuat daftar lahan & kolam untuk pilihan "terkait", lalu menampilkan formulir. */
    private void showForm(final Reminder existing) {
        final Context app = getApplicationContext();
        Async.run(() -> {
            AppDatabase db = AppDatabase.get(app);
            return new Object[]{db.agricultureDao().getFarms(), db.aquacultureDao().getPonds()};
        }, data -> {
            if (isFinishing()) return;
            @SuppressWarnings("unchecked") final List<Farm> farms = (List<Farm>) data[0];
            @SuppressWarnings("unchecked") final List<Pond> ponds = (List<Pond>) data[1];
            buildForm(existing, farms, ponds);
        });
    }

    private void buildForm(final Reminder existing, final List<Farm> farms, final List<Pond> ponds) {
        final Context app = getApplicationContext();
        final boolean edit = existing != null;

        String[] related = new String[1 + farms.size() + ponds.size()];
        related[0] = "(Tidak terkait lahan/kolam)";
        int relIdx = 0;
        for (int i = 0; i < farms.size(); i++) {
            related[1 + i] = "Lahan: " + farms.get(i).name;
            if (edit && existing.farmId != null && existing.farmId == farms.get(i).id) relIdx = 1 + i;
        }
        for (int i = 0; i < ponds.size(); i++) {
            related[1 + farms.size() + i] = "Kolam: " + ponds.get(i).name;
            if (edit && existing.pondId != null && existing.pondId == ponds.get(i).id) relIdx = 1 + farms.size() + i;
        }
        int catIdx = 0;
        if (edit) {
            for (int i = 0; i < Reminder.CATEGORIES.length; i++) {
                if (Reminder.CATEGORIES[i].equals(existing.category)) catIdx = i;
            }
        }
        final String[] repeatOptions = {"Sekali saja", "Setiap hari"};

        new FormDialog(this, edit ? "Ubah Pengingat" : "Tambah Pengingat")
                .choice("category", "Kategori", Reminder.CATEGORIES, catIdx, true)
                .text("title", "Judul pengingat", true, edit ? existing.title : "")
                .date("date", "Tanggal", true, edit ? DateUtil.isoOf(existing.triggerAt) : DateUtil.today())
                .time("time", "Jam", true, edit ? DateUtil.time(existing.triggerAt) : "07:00")
                .choice("repeat", "Pengulangan", repeatOptions, edit && existing.repeatDaily ? 1 : 0, true)
                .choice("related", "Terkait", related, relIdx, true)
                .multiline("notes", "Catatan (opsional)", false, edit ? UiUtil.nz(existing.notes) : "")
                .show(v -> {
                    final boolean daily = "1".equals(v.get("repeat#"));
                    final long at = DateUtil.millis(v.get("date"), v.get("time"));
                    if (!daily && at <= System.currentTimeMillis()) {
                        UiUtil.toast(this, "Waktu pengingat sudah lewat. Pilih waktu yang akan datang.");
                        return false;
                    }
                    final int ri = Integer.parseInt(v.get("related#"));
                    Async.run(() -> {
                        AppDatabase db = AppDatabase.get(app);
                        Reminder r = edit ? existing : new Reminder();
                        r.category = v.get("category");
                        r.title = v.get("title");
                        r.notes = v.get("notes");
                        r.triggerAt = at;
                        r.repeatDaily = daily;
                        r.farmId = (ri >= 1 && ri <= farms.size()) ? farms.get(ri - 1).id : null;
                        r.pondId = (ri > farms.size()) ? ponds.get(ri - 1 - farms.size()).id : null;
                        if (edit) {
                            db.reminderDao().update(r);
                        } else {
                            r.active = true;
                            r.id = db.reminderDao().insert(r);
                        }
                        ReminderScheduler.schedule(app, r);
                        return null;
                    }, x -> {
                        if (isFinishing()) return;
                        UiUtil.toast(this, edit ? "Pengingat diperbarui" : "Pengingat dibuat");
                        reload();
                    });
                    return true;
                });
    }
}
