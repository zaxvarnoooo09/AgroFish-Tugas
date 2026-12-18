package com.agrofish.app.ui;

import android.content.Context;

import com.agrofish.app.R;
import com.agrofish.app.data.AppDatabase;
import com.agrofish.app.data.entity.AgricultureActivity;
import com.agrofish.app.data.entity.Crop;
import com.agrofish.app.data.entity.Farm;
import com.agrofish.app.data.entity.HarvestRecord;
import com.agrofish.app.util.Async;
import com.agrofish.app.util.DateUtil;
import com.agrofish.app.util.FormDialog;
import com.agrofish.app.util.UiUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Detail lahan: tab Tanaman, Aktivitas (penyiraman/pemupukan/kondisi), dan Panen. */
public class FarmDetailActivity extends DetailBaseActivity {

    @Override protected boolean aqua() { return false; }
    @Override protected String[] tabTitles() { return new String[]{"Tanaman", "Aktivitas", "Panen"}; }
    @Override protected String[] addTexts() { return new String[]{"Tambah Tanaman", "Catat Aktivitas", "Catat Panen"}; }
    @Override protected String[] emptyTexts() {
        return new String[]{"Belum ada tanaman di lahan ini.",
                "Belum ada riwayat aktivitas.\nCatat penyiraman, pemupukan, atau kondisi tanaman.",
                "Belum ada catatan panen."};
    }

    @Override
    protected String[] loadHeader(AppDatabase db) {
        Farm f = db.agricultureDao().getFarm(parentId);
        if (f == null) return null;
        String info = "Luas " + UiUtil.fmt(f.areaM2) + " m²"
                + (UiUtil.isEmpty(f.location) ? "" : " • " + f.location)
                + (f.isDemo ? " • DATA DEMO" : "")
                + (UiUtil.isEmpty(f.notes) ? "" : "\n" + f.notes);
        return new String[]{f.name, info};
    }

    @Override
    protected List<RowAdapter.Row> loadRows(AppDatabase db, int tab) {
        List<RowAdapter.Row> rows = new ArrayList<>();
        if (tab == 0) {
            for (Crop c : db.agricultureDao().getCrops(parentId)) {
                RowAdapter.Row r = new RowAdapter.Row();
                r.id = c.id;
                r.title = c.name;
                long days = (System.currentTimeMillis() - DateUtil.parse(c.plantDate).getTimeInMillis()) / 86400000L;
                r.subtitle = "Ditanam " + DateUtil.display(c.plantDate) + " • umur " + Math.max(days, 0) + " hari";
                r.trailing = c.status;
                r.demo = c.isDemo;
                r.iconRes = R.drawable.ic_leaf;
                r.tag = c;
                rows.add(r);
            }
        } else if (tab == 1) {
            Map<Long, String> names = new HashMap<>();
            for (Crop c : db.agricultureDao().getCrops(parentId)) names.put(c.id, c.name);
            for (AgricultureActivity a : db.agricultureDao().getActivities(parentId)) {
                RowAdapter.Row r = new RowAdapter.Row();
                r.id = a.id;
                r.title = a.type + (a.cropId != null && names.containsKey(a.cropId) ? " • " + names.get(a.cropId) : "");
                String sub = DateUtil.display(a.date);
                if (!UiUtil.isEmpty(a.detail)) sub += " • " + a.detail;
                if (!UiUtil.isEmpty(a.notes)) sub += "\n" + a.notes;
                r.subtitle = sub;
                r.demo = a.isDemo;
                r.iconRes = "Penyiraman".equals(a.type) ? R.drawable.ic_water : R.drawable.ic_leaf;
                r.tag = a;
                rows.add(r);
            }
        } else {
            for (HarvestRecord h : db.harvestDao().getByFarm(parentId)) {
                RowAdapter.Row r = new RowAdapter.Row();
                r.id = h.id;
                r.title = h.itemName;
                r.subtitle = DateUtil.display(h.date) + (UiUtil.isEmpty(h.notes) ? "" : " • " + h.notes);
                r.trailing = UiUtil.fmt(h.quantityKg) + " kg";
                r.demo = h.isDemo;
                r.iconRes = R.drawable.ic_harvest;
                r.tag = h;
                rows.add(r);
            }
        }
        return rows;
    }

    @Override
    protected void onAdd(int tab) {
        if (tab == 0) showCropForm(null);
        else if (tab == 1) showActivityForm();
        else showHarvestForm();
    }

    @Override
    protected String[] menuItems(int tab) {
        return tab == 0 ? new String[]{"Ubah", "Hapus"} : new String[]{"Hapus"};
    }

    @Override
    protected void onMenuSelected(int tab, RowAdapter.Row row, int index) {
        final Context app = getApplicationContext();
        if (tab == 0 && index == 0) {
            showCropForm((Crop) row.tag);
            return;
        }
        final String what = tab == 0 ? "tanaman" : tab == 1 ? "catatan aktivitas" : "catatan panen";
        UiUtil.confirm(this, "Hapus " + what + "?", "Data yang dihapus tidak dapat dikembalikan.", () ->
                Async.run(() -> {
                    AppDatabase db = AppDatabase.get(app);
                    if (tab == 0) db.agricultureDao().deleteCrop((Crop) row.tag);
                    else if (tab == 1) db.agricultureDao().deleteActivity((AgricultureActivity) row.tag);
                    else db.harvestDao().delete((HarvestRecord) row.tag);
                    return null;
                }, r -> {
                    if (isFinishing()) return;
                    UiUtil.toast(this, "Data dihapus");
                    reload();
                }));
    }

    // ---------- Form ----------
    private void showCropForm(final Crop existing) {
        final Context app = getApplicationContext();
        final boolean edit = existing != null;
        final String[] statuses = {Crop.STATUS_GROWING, Crop.STATUS_HARVESTED};
        int statusIdx = edit && Crop.STATUS_HARVESTED.equals(existing.status) ? 1 : 0;
        new FormDialog(this, edit ? "Ubah Tanaman" : "Tambah Tanaman")
                .text("name", "Jenis tanaman (mis. Cabai Rawit)", true, edit ? existing.name : "")
                .date("date", "Tanggal penanaman", true, edit ? existing.plantDate : DateUtil.today())
                .choice("status", "Status", statuses, statusIdx, true)
                .multiline("notes", "Catatan (opsional)", false, edit ? UiUtil.nz(existing.notes) : "")
                .show(v -> {
                    Async.run(() -> {
                        AppDatabase db = AppDatabase.get(app);
                        Crop c = edit ? existing : new Crop();
                        c.farmId = parentId;
                        c.name = v.get("name");
                        c.plantDate = v.get("date");
                        c.status = v.get("status");
                        c.notes = v.get("notes");
                        if (edit) db.agricultureDao().updateCrop(c);
                        else db.agricultureDao().insertCrop(c);
                        return null;
                    }, r -> {
                        if (isFinishing()) return;
                        UiUtil.toast(this, edit ? "Tanaman diperbarui" : "Tanaman ditambahkan");
                        reload();
                    });
                    return true;
                });
    }

    private void showActivityForm() {
        final Context app = getApplicationContext();
        Async.run(() -> AppDatabase.get(app).agricultureDao().getCrops(parentId), crops -> {
            if (isFinishing()) return;
            String[] cropOptions = new String[crops.size() + 1];
            cropOptions[0] = "Umum (seluruh lahan)";
            for (int i = 0; i < crops.size(); i++) cropOptions[i + 1] = crops.get(i).name;

            new FormDialog(this, "Catat Aktivitas Pertanian")
                    .choice("type", "Jenis aktivitas", AgricultureActivity.TYPES, 0, true)
                    .choice("crop", "Tanaman terkait", cropOptions, 0, true)
                    .date("date", "Tanggal", true, DateUtil.today())
                    .text("detail", "Keterangan (jenis pupuk, kondisi tanaman, dll.)", false, "")
                    .multiline("notes", "Catatan (opsional)", false, "")
                    .show(v -> {
                        String type = v.get("type");
                        if ("Kondisi Tanaman".equals(type) && v.get("detail").isEmpty() && v.get("notes").isEmpty()) {
                            UiUtil.toast(this, "Isi keterangan kondisi tanaman terlebih dahulu");
                            return false;
                        }
                        int ci = Integer.parseInt(v.get("crop#"));
                        final Long cropId = ci == 0 ? null : crops.get(ci - 1).id;
                        Async.run(() -> {
                            AgricultureActivity a = new AgricultureActivity();
                            a.farmId = parentId;
                            a.cropId = cropId;
                            a.type = type;
                            a.date = v.get("date");
                            a.detail = v.get("detail");
                            a.notes = v.get("notes");
                            AppDatabase.get(app).agricultureDao().insertActivity(a);
                            return null;
                        }, r -> {
                            if (isFinishing()) return;
                            UiUtil.toast(this, "Aktivitas dicatat");
                            reload();
                        });
                        return true;
                    });
        });
    }

    private void showHarvestForm() {
        final Context app = getApplicationContext();
        Async.run(() -> AppDatabase.get(app).agricultureDao().getCrops(parentId), crops -> {
            if (isFinishing()) return;
            if (crops.isEmpty()) {
                UiUtil.toast(this, "Tambahkan tanaman terlebih dahulu di tab Tanaman");
                return;
            }
            String[] names = new String[crops.size()];
            for (int i = 0; i < names.length; i++) names[i] = crops.get(i).name;
            final String[] done = {"Belum, panen masih berlanjut", "Ya, tandai tanaman selesai dipanen"};

            new FormDialog(this, "Catat Hasil Panen")
                    .choice("crop", "Tanaman", names, 0, true)
                    .date("date", "Tanggal panen", true, DateUtil.today())
                    .decimal("qty", "Hasil panen (kg)", true, "", 0.01, 1e9)
                    .choice("done", "Status panen", done, 0, true)
                    .multiline("notes", "Catatan (opsional)", false, "")
                    .show(v -> {
                        final Crop crop = crops.get(Integer.parseInt(v.get("crop#")));
                        final boolean markDone = "1".equals(v.get("done#"));
                        Async.run(() -> {
                            AppDatabase db = AppDatabase.get(app);
                            HarvestRecord h = new HarvestRecord();
                            h.sector = HarvestRecord.SECTOR_AGRI;
                            h.farmId = parentId;
                            h.cropId = crop.id;
                            h.itemName = crop.name;
                            h.date = v.get("date");
                            h.quantityKg = Double.parseDouble(v.get("qty"));
                            h.notes = v.get("notes");
                            db.harvestDao().insert(h);
                            if (markDone) {
                                crop.status = Crop.STATUS_HARVESTED;
                                db.agricultureDao().updateCrop(crop);
                            }
                            return null;
                        }, r -> {
                            if (isFinishing()) return;
                            UiUtil.toast(this, "Panen dicatat");
                            reload();
                        });
                        return true;
                    });
        });
    }
}
