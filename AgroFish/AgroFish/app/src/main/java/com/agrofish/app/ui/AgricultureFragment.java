package com.agrofish.app.ui;

import android.content.Context;
import android.content.Intent;

import com.agrofish.app.R;
import com.agrofish.app.data.AppDatabase;
import com.agrofish.app.data.entity.Farm;
import com.agrofish.app.util.Async;
import com.agrofish.app.util.FormDialog;
import com.agrofish.app.util.UiUtil;

import java.util.ArrayList;
import java.util.List;

/** Modul Agriculture: daftar lahan (CRUD). Detail tanaman/aktivitas/panen ada di FarmDetailActivity. */
public class AgricultureFragment extends ModuleFragment {

    @Override protected boolean aqua() { return false; }
    @Override protected String moduleTitle() { return "Agriculture"; }
    @Override protected String moduleSubtitle() { return "Kelola lahan, tanaman, dan kegiatan pertanian"; }
    @Override protected String addText() { return "Tambah Lahan"; }
    @Override protected String emptyText() { return "Belum ada lahan.\nKetuk \"Tambah Lahan\" untuk memulai."; }

    @Override
    protected List<RowAdapter.Row> loadRows(AppDatabase db) {
        List<RowAdapter.Row> rows = new ArrayList<>();
        for (Farm f : db.agricultureDao().getFarms()) {
            RowAdapter.Row r = new RowAdapter.Row();
            r.id = f.id;
            r.title = f.name;
            int crops = db.agricultureDao().countCrops(f.id);
            r.subtitle = UiUtil.fmt(f.areaM2) + " m² • " + crops + " tanaman"
                    + (UiUtil.isEmpty(f.location) ? "" : " • " + f.location);
            r.demo = f.isDemo;
            r.iconRes = R.drawable.ic_leaf;
            r.clickable = true;
            r.tag = f;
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
        Intent i = new Intent(requireContext(), FarmDetailActivity.class);
        i.putExtra(DetailBaseActivity.EXTRA_ID, row.id);
        startActivity(i);
    }

    @Override
    protected void onEdit(RowAdapter.Row row) {
        showForm((Farm) row.tag);
    }

    @Override
    protected void onDelete(RowAdapter.Row row) {
        final Farm farm = (Farm) row.tag;
        final Context app = requireContext().getApplicationContext();
        UiUtil.confirm(requireContext(), "Hapus lahan?",
                "Lahan \"" + farm.name + "\" beserta tanaman, aktivitas, dan catatan panennya akan dihapus permanen.",
                () -> Async.run(() -> {
                    AppDatabase.get(app).agricultureDao().deleteFarm(farm);
                    return null;
                }, r -> {
                    if (!isAdded()) return;
                    UiUtil.toast(requireContext(), "Lahan dihapus");
                    reload();
                }));
    }

    private void showForm(final Farm existing) {
        final Context app = requireContext().getApplicationContext();
        boolean edit = existing != null;
        new FormDialog(requireContext(), edit ? "Ubah Lahan" : "Tambah Lahan")
                .text("name", "Nama lahan", true, edit ? existing.name : "")
                .decimal("area", "Luas lahan (m²)", true, edit ? UiUtil.plain(existing.areaM2) : "", 0.01, 1e9)
                .text("location", "Lokasi (opsional)", false, edit ? UiUtil.nz(existing.location) : "")
                .multiline("notes", "Catatan (opsional)", false, edit ? UiUtil.nz(existing.notes) : "")
                .show(v -> {
                    Async.run(() -> {
                        AppDatabase db = AppDatabase.get(app);
                        Farm f = edit ? existing : new Farm();
                        if (!edit) f.userId = db.userId();
                        f.name = v.get("name");
                        f.areaM2 = Double.parseDouble(v.get("area"));
                        f.location = v.get("location");
                        f.notes = v.get("notes");
                        if (edit) db.agricultureDao().updateFarm(f);
                        else db.agricultureDao().insertFarm(f);
                        return null;
                    }, r -> {
                        if (!isAdded()) return;
                        UiUtil.toast(requireContext(), edit ? "Lahan diperbarui" : "Lahan ditambahkan");
                        reload();
                    });
                    return true;
                });
    }
}
