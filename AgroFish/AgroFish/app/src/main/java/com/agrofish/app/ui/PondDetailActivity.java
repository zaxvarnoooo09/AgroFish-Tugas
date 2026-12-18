package com.agrofish.app.ui;

import android.content.Context;

import com.agrofish.app.R;
import com.agrofish.app.data.AppDatabase;
import com.agrofish.app.data.entity.AquacultureActivity;
import com.agrofish.app.data.entity.FishStock;
import com.agrofish.app.data.entity.HarvestRecord;
import com.agrofish.app.data.entity.Pond;
import com.agrofish.app.util.Async;
import com.agrofish.app.util.DateUtil;
import com.agrofish.app.util.FormDialog;
import com.agrofish.app.util.UiUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Detail kolam: tab Populasi Ikan, Aktivitas (pakan, kondisi kolam, kematian, pemeriksaan), dan Panen.
 * Suhu dan pH dicatat MANUAL oleh pengguna.
 */
public class PondDetailActivity extends DetailBaseActivity {

    @Override protected boolean aqua() { return true; }
    @Override protected String[] tabTitles() { return new String[]{"Populasi Ikan", "Aktivitas", "Panen"}; }
    @Override protected String[] addTexts() { return new String[]{"Tambah Ikan", "Catat Aktivitas", "Catat Panen"}; }
    @Override protected String[] emptyTexts() {
        return new String[]{"Belum ada populasi ikan di kolam ini.\nTambahkan jenis ikan dan tanggal tebar benih.",
                "Belum ada riwayat aktivitas.\nCatat pakan, kondisi kolam, atau kematian ikan.",
                "Belum ada catatan panen."};
    }

    @Override
    protected String[] loadHeader(AppDatabase db) {
        Pond p = db.aquacultureDao().getPond(parentId);
        if (p == null) return null;
        long fish = db.aquacultureDao().totalFishInPond(parentId);
        String info = "Luas " + UiUtil.fmt(p.areaM2) + " m² • populasi aktif " + UiUtil.fmt(fish) + " ekor"
                + (p.isDemo ? " • DATA DEMO" : "")
                + (UiUtil.isEmpty(p.location) ? "" : "\n" + p.location);
        return new String[]{p.name, info};
    }

    @Override
    protected List<RowAdapter.Row> loadRows(AppDatabase db, int tab) {
        List<RowAdapter.Row> rows = new ArrayList<>();
        if (tab == 0) {
            for (FishStock s : db.aquacultureDao().getStocks(parentId)) {
                RowAdapter.Row r = new RowAdapter.Row();
                r.id = s.id;
                r.aqua = true;
                r.title = s.species;
                r.subtitle = "Tebar " + DateUtil.display(s.stockDate) + " • awal " + UiUtil.fmt(s.initialCount)
                        + " ekor • " + s.status;
                r.trailing = UiUtil.fmt(s.currentCount) + " ekor";
                r.demo = s.isDemo;
                r.iconRes = R.drawable.ic_fish;
                r.tag = s;
                rows.add(r);
            }
        } else if (tab == 1) {
            Map<Long, String> names = new HashMap<>();
            for (FishStock s : db.aquacultureDao().getStocks(parentId)) names.put(s.id, s.species);
            for (AquacultureActivity a : db.aquacultureDao().getActivities(parentId)) {
                RowAdapter.Row r = new RowAdapter.Row();
                r.id = a.id;
                r.aqua = true;
                r.title = a.type + (a.stockId != null && names.containsKey(a.stockId) ? " • " + names.get(a.stockId) : "");
                StringBuilder sub = new StringBuilder(DateUtil.display(a.date));
                if (AquacultureActivity.FEED.equals(a.type)) sub.append(" • ").append(UiUtil.fmt(a.amount)).append(" kg pakan");
                if (AquacultureActivity.DEATH.equals(a.type)) sub.append(" • ").append(UiUtil.fmt(a.amount)).append(" ekor mati");
                if (a.temperature != null) sub.append(" • suhu ").append(UiUtil.fmt(a.temperature)).append(" °C");
                if (a.ph != null) sub.append(" • pH ").append(UiUtil.fmt(a.ph));
                if (!UiUtil.isEmpty(a.notes)) sub.append("\n").append(a.notes);
                r.subtitle = sub.toString();
                r.demo = a.isDemo;
                r.iconRes = AquacultureActivity.CONDITION.equals(a.type) ? R.drawable.ic_water : R.drawable.ic_fish;
                r.tag = a;
                rows.add(r);
            }
        } else {
            for (HarvestRecord h : db.harvestDao().getByPond(parentId)) {
                RowAdapter.Row r = new RowAdapter.Row();
                r.id = h.id;
                r.aqua = true;
                r.title = h.itemName;
                r.subtitle = DateUtil.display(h.date)
                        + (h.fishCount > 0 ? " • " + UiUtil.fmt(h.fishCount) + " ekor" : "")
                        + (UiUtil.isEmpty(h.notes) ? "" : " • " + h.notes);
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
        if (tab == 0) showStockForm(null);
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
            showStockForm((FishStock) row.tag);
            return;
        }
        final String what = tab == 0 ? "populasi ikan" : tab == 1 ? "catatan aktivitas" : "catatan panen";
        UiUtil.confirm(this, "Hapus " + what + "?", "Data yang dihapus tidak dapat dikembalikan.", () ->
                Async.run(() -> {
                    final AppDatabase db = AppDatabase.get(app);
                    db.runInTransaction(() -> {
                        if (tab == 0) {
                            db.aquacultureDao().deleteStock((FishStock) row.tag);
                        } else if (tab == 1) {
                            AquacultureActivity a = (AquacultureActivity) row.tag;
                            // Menghapus catatan kematian mengembalikan jumlah populasi.
                            if (AquacultureActivity.DEATH.equals(a.type) && a.stockId != null) {
                                FishStock s = db.aquacultureDao().getStock(a.stockId);
                                if (s != null) {
                                    s.currentCount += (int) a.amount;
                                    db.aquacultureDao().updateStock(s);
                                }
                            }
                            db.aquacultureDao().deleteActivity(a);
                        } else {
                            HarvestRecord h = (HarvestRecord) row.tag;
                            if (h.fishCount > 0 && h.stockId != null) {
                                FishStock s = db.aquacultureDao().getStock(h.stockId);
                                if (s != null) {
                                    s.currentCount += h.fishCount;
                                    db.aquacultureDao().updateStock(s);
                                }
                            }
                            db.harvestDao().delete(h);
                        }
                    });
                    return null;
                }, r -> {
                    if (isFinishing()) return;
                    UiUtil.toast(this, "Data dihapus");
                    reload();
                }));
    }

    // ---------- Form ----------
    private void showStockForm(final FishStock existing) {
        final Context app = getApplicationContext();
        final boolean edit = existing != null;
        final String[] statuses = {FishStock.STATUS_ACTIVE, FishStock.STATUS_HARVESTED};
        FormDialog form = new FormDialog(this, edit ? "Ubah Populasi Ikan" : "Tambah Ikan")
                .text("species", "Jenis ikan (mis. Lele)", true, edit ? existing.species : "")
                .integer("initial", "Jumlah benih awal (ekor)", true, edit ? String.valueOf(existing.initialCount) : "", 1, 100000000)
                .date("date", "Tanggal penebaran benih", true, edit ? existing.stockDate : DateUtil.today());
        if (edit) {
            form.integer("current", "Populasi saat ini (ekor)", true, String.valueOf(existing.currentCount), 0, 100000000)
                    .choice("status", "Status", statuses, FishStock.STATUS_HARVESTED.equals(existing.status) ? 1 : 0, true);
        }
        form.multiline("notes", "Catatan (opsional)", false, edit ? UiUtil.nz(existing.notes) : "")
                .show(v -> {
                    Async.run(() -> {
                        AppDatabase db = AppDatabase.get(app);
                        FishStock s = edit ? existing : new FishStock();
                        s.pondId = parentId;
                        s.species = v.get("species");
                        s.initialCount = Integer.parseInt(v.get("initial"));
                        s.stockDate = v.get("date");
                        s.notes = v.get("notes");
                        if (edit) {
                            s.currentCount = Integer.parseInt(v.get("current"));
                            s.status = v.get("status");
                            db.aquacultureDao().updateStock(s);
                        } else {
                            s.currentCount = s.initialCount;
                            s.status = FishStock.STATUS_ACTIVE;
                            db.aquacultureDao().insertStock(s);
                        }
                        return null;
                    }, r -> {
                        if (isFinishing()) return;
                        UiUtil.toast(this, edit ? "Populasi diperbarui" : "Ikan ditambahkan");
                        reload();
                    });
                    return true;
                });
    }

    private void showActivityForm() {
        final Context app = getApplicationContext();
        Async.run(() -> AppDatabase.get(app).aquacultureDao().getStocks(parentId), stocks -> {
            if (isFinishing()) return;
            String[] stockOptions = new String[stocks.size() + 1];
            stockOptions[0] = "Umum (seluruh kolam)";
            for (int i = 0; i < stocks.size(); i++) {
                stockOptions[i + 1] = stocks.get(i).species + " (" + stocks.get(i).currentCount + " ekor)";
            }
            new FormDialog(this, "Catat Aktivitas Kolam")
                    .choice("type", "Jenis aktivitas", AquacultureActivity.TYPES, 0, true)
                    .choice("stock", "Populasi ikan terkait", stockOptions, stocks.isEmpty() ? 0 : 1, true)
                    .date("date", "Tanggal", true, DateUtil.today())
                    .decimal("amount", "Jumlah (kg pakan ATAU ekor ikan mati)", false, "", 0, 1e9)
                    .decimal("temp", "Suhu air °C (diukur manual, opsional)", false, "", 0, 50)
                    .decimal("ph", "pH air (diukur manual, opsional)", false, "", 0, 14)
                    .multiline("notes", "Catatan (opsional)", false, "")
                    .show(v -> {
                        final String type = v.get("type");
                        final int si = Integer.parseInt(v.get("stock#"));
                        final FishStock stock = si == 0 ? null : stocks.get(si - 1);
                        final double amount = v.get("amount").isEmpty() ? 0 : Double.parseDouble(v.get("amount"));
                        final Double temp = v.get("temp").isEmpty() ? null : Double.valueOf(v.get("temp"));
                        final Double ph = v.get("ph").isEmpty() ? null : Double.valueOf(v.get("ph"));

                        if (AquacultureActivity.FEED.equals(type) && amount <= 0) {
                            UiUtil.toast(this, "Isi jumlah pakan (kg)");
                            return false;
                        }
                        if (AquacultureActivity.DEATH.equals(type)) {
                            if (stock == null) {
                                UiUtil.toast(this, "Pilih populasi ikan yang mengalami kematian");
                                return false;
                            }
                            if (amount < 1 || amount != Math.floor(amount)) {
                                UiUtil.toast(this, "Jumlah ikan mati harus bilangan bulat minimal 1");
                                return false;
                            }
                            if (amount > stock.currentCount) {
                                UiUtil.toast(this, "Jumlah melebihi populasi saat ini (" + stock.currentCount + " ekor)");
                                return false;
                            }
                        }
                        if (AquacultureActivity.CONDITION.equals(type) && temp == null && ph == null && v.get("notes").isEmpty()) {
                            UiUtil.toast(this, "Isi suhu, pH, atau catatan kondisi kolam");
                            return false;
                        }

                        Async.run(() -> {
                            final AppDatabase db = AppDatabase.get(app);
                            db.runInTransaction(() -> {
                                AquacultureActivity a = new AquacultureActivity();
                                a.pondId = parentId;
                                a.stockId = stock == null ? null : stock.id;
                                a.type = type;
                                a.date = v.get("date");
                                a.amount = amount;
                                a.temperature = temp;
                                a.ph = ph;
                                a.notes = v.get("notes");
                                db.aquacultureDao().insertActivity(a);
                                if (AquacultureActivity.DEATH.equals(type) && stock != null) {
                                    FishStock fresh = db.aquacultureDao().getStock(stock.id);
                                    if (fresh != null) {
                                        fresh.currentCount = Math.max(0, fresh.currentCount - (int) amount);
                                        db.aquacultureDao().updateStock(fresh);
                                    }
                                }
                            });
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
        Async.run(() -> AppDatabase.get(app).aquacultureDao().getStocks(parentId), stocks -> {
            if (isFinishing()) return;
            if (stocks.isEmpty()) {
                UiUtil.toast(this, "Tambahkan populasi ikan terlebih dahulu di tab Populasi Ikan");
                return;
            }
            String[] names = new String[stocks.size()];
            for (int i = 0; i < names.length; i++) {
                names[i] = stocks.get(i).species + " (" + stocks.get(i).currentCount + " ekor)";
            }
            final String[] done = {"Belum, panen parsial", "Ya, tandai populasi selesai dipanen"};

            new FormDialog(this, "Catat Hasil Panen Ikan")
                    .choice("stock", "Populasi ikan", names, 0, true)
                    .date("date", "Tanggal panen", true, DateUtil.today())
                    .decimal("qty", "Berat hasil panen (kg)", true, "", 0.01, 1e9)
                    .integer("count", "Jumlah ikan dipanen (ekor, opsional)", false, "", 0, 100000000)
                    .choice("done", "Status panen", done, 0, true)
                    .multiline("notes", "Catatan (opsional)", false, "")
                    .show(v -> {
                        final FishStock stock = stocks.get(Integer.parseInt(v.get("stock#")));
                        final int count = v.get("count").isEmpty() ? 0 : Integer.parseInt(v.get("count"));
                        final boolean markDone = "1".equals(v.get("done#"));
                        if (count > stock.currentCount) {
                            UiUtil.toast(this, "Jumlah ikan dipanen melebihi populasi (" + stock.currentCount + " ekor)");
                            return false;
                        }
                        Async.run(() -> {
                            final AppDatabase db = AppDatabase.get(app);
                            db.runInTransaction(() -> {
                                HarvestRecord h = new HarvestRecord();
                                h.sector = HarvestRecord.SECTOR_AQUA;
                                h.pondId = parentId;
                                h.stockId = stock.id;
                                h.itemName = stock.species;
                                h.date = v.get("date");
                                h.quantityKg = Double.parseDouble(v.get("qty"));
                                h.fishCount = count;
                                h.notes = v.get("notes");
                                db.harvestDao().insert(h);
                                FishStock fresh = db.aquacultureDao().getStock(stock.id);
                                if (fresh != null) {
                                    fresh.currentCount = Math.max(0, fresh.currentCount - count);
                                    if (markDone) fresh.status = FishStock.STATUS_HARVESTED;
                                    db.aquacultureDao().updateStock(fresh);
                                }
                            });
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
