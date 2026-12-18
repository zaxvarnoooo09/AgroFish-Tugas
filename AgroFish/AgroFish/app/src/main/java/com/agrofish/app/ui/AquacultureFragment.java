package com.agrofish.app.ui;

import android.content.Context;
import android.content.Intent;

import com.agrofish.app.R;
import com.agrofish.app.data.AppDatabase;
import com.agrofish.app.data.entity.Pond;
import com.agrofish.app.util.Async;
import com.agrofish.app.util.FormDialog;
import com.agrofish.app.util.UiUtil;

import java.util.ArrayList;
import java.util.List;

/** Modul Aquaculture: daftar kolam (CRUD). Detail ada di PondDetailActivity. */
public class AquacultureFragment extends ModuleFragment {

    @Override protected boolean aqua() { return true; }
    @Override protected String moduleTitle() { return "Aquaculture"; }
    @Override protected String moduleSubtitle() { return "Kelola kolam, populasi ikan, dan pakan"; }
    @Override protected String addText() { return "Tambah Kolam"; }
    @Override protected String emptyText() { return "Belum ada kolam.\nKetuk \"Tambah Kolam\" untuk memulai."; }

    @Override
    protected List<RowAdapter.Row> loadRows(AppDatabase db) {
        List<RowAdapter.Row> rows = new ArrayList<>();
        for (Pond p : db.aquacultureDao().getPonds()) {
            RowAdapter.Row r = new RowAdapter.Row();
            r.id = p.id;
            r.title = p.name;
            long fish = db.aquacultureDao().totalFishInPond(p.id);
            r.subtitle = UiUtil.fmt(p.areaM2) + " m² • " + UiUtil.fmt(fish) + " ekor"
                    + (UiUtil.isEmpty(p.location) ? "" : " • " + p.location);
            r.demo = p.isDemo;
            r.aqua = true;
            r.iconRes = R.drawable.ic_fish;
            r.clickable = true;
            r.tag = p;
            rows.add(r);
        }
        return rows;
    }

    @Override
    protected void onAdd() {
        showForm(null);
    }

    @Override
    protected void onOpen(RowAdapter.Row row) {
        Intent i = new Intent(requireContext(), PondDetailActivity.class);
        i.putExtra(DetailBaseActivity.EXTRA_ID, row.id);
        startActivity(i);
    }

    @Override
    protected void onEdit(RowAdapter.Row row) {
        showForm((Pond) row.tag);
    }

    @Override
    protected void onDelete(RowAdapter.Row row) {
        final Pond pond = (Pond) row.tag;
        final Context app = requireContext().getApplicationContext();
        UiUtil.confirm(requireContext(), "Hapus kolam?",
                "Kolam \"" + pond.name + "\" beserta data ikan, aktivitas, dan catatan panennya akan dihapus permanen.",
                () -> Async.run(() -> {
                    AppDatabase.get(app).aquacultureDao().deletePond(pond);
                    return null;
                }, r -> {
                    if (!isAdded()) return;
                    UiUtil.toast(requireContext(), "Kolam dihapus");
                    reload();
                }));
    }

    private void showForm(final Pond existing) {
        final Context app = requireContext().getApplicationContext();
        boolean edit = existing != null;
        new FormDialog(requireContext(), edit ? "Ubah Kolam" : "Tambah Kolam")
                .text("name", "Nama kolam", true, edit ? existing.name : "")
                .decimal("area", "Luas kolam (m²)", true, edit ? UiUtil.plain(existing.areaM2) : "", 0.01, 1e9)
                .text("location", "Lokasi (opsional)", false, edit ? UiUtil.nz(existing.location) : "")
                .multiline("notes", "Catatan (opsional)", false, edit ? UiUtil.nz(existing.notes) : "")
                .show(v -> {
                    Async.run(() -> {
                        AppDatabase db = AppDatabase.get(app);
                        Pond p = edit ? existing : new Pond();
                        if (!edit) p.userId = db.userId();
                        p.name = v.get("name");
                        p.areaM2 = Double.parseDouble(v.get("area"));
                        p.location = v.get("location");
                        p.notes = v.get("notes");
                        if (edit) db.aquacultureDao().updatePond(p);
                        else db.aquacultureDao().insertPond(p);
                        return null;
                    }, r -> {
                        if (!isAdded()) return;
                        UiUtil.toast(requireContext(), edit ? "Kolam diperbarui" : "Kolam ditambahkan");
                        reload();
                    });
                    return true;
                });
    }
}
