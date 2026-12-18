package com.agrofish.app.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.agrofish.app.R;
import com.agrofish.app.data.AppDatabase;
import com.agrofish.app.data.entity.AgricultureActivity;
import com.agrofish.app.data.entity.AquacultureActivity;
import com.agrofish.app.data.entity.HarvestRecord;
import com.agrofish.app.util.Async;
import com.agrofish.app.util.DateUtil;
import com.agrofish.app.util.UiUtil;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/** Laporan & analitik dengan filter rentang tanggal dan grafik batang sederhana. */
public class ReportsFragment extends Fragment {

    private static class Data {
        int agriCount, aquaCount;
        double agriKg, aquaKg;
        boolean hasDemoHarvest;
        float[] activityCounts = new float[7];
        List<RowAdapter.Row> harvestRows = new ArrayList<>();
    }

    private View root;
    private MaterialButton btnFrom, btnTo;
    private String from = DateUtil.daysFromToday(-30);
    private String to = DateUtil.today();
    private RowAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        root = inflater.inflate(R.layout.fragment_reports, container, false);
        setupStat(R.id.rep_agri, R.drawable.ic_leaf, false, "Aktivitas pertanian");
        setupStat(R.id.rep_aqua, R.drawable.ic_fish, true, "Aktivitas akuakultur");
        setupStat(R.id.rep_harvest, R.drawable.ic_harvest, false, "Total panen (kg)");

        btnFrom = root.findViewById(R.id.btn_from);
        btnTo = root.findViewById(R.id.btn_to);
        btnFrom.setOnClickListener(v -> DateUtil.pickDate(requireContext(), from, iso -> {
            if (iso.compareTo(to) > 0) {
                UiUtil.toast(requireContext(), "Tanggal awal tidak boleh setelah tanggal akhir");
                return;
            }
            from = iso;
            load();
        }));
        btnTo.setOnClickListener(v -> DateUtil.pickDate(requireContext(), to, iso -> {
            if (iso.compareTo(from) < 0) {
                UiUtil.toast(requireContext(), "Tanggal akhir tidak boleh sebelum tanggal awal");
                return;
            }
            to = iso;
            load();
        }));

        adapter = new RowAdapter(null);
        RecyclerView list = root.findViewById(R.id.harvest_list);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(adapter);
        list.setNestedScrollingEnabled(false);
        return root;
    }

    private void setupStat(int includeId, int icon, boolean aqua, String label) {
        View v = root.findViewById(includeId);
        int accent = ContextCompat.getColor(requireContext(), aqua ? R.color.blue_primary : R.color.green_primary);
        int light = ContextCompat.getColor(requireContext(), aqua ? R.color.blue_light : R.color.green_light);
        ImageView iv = v.findViewById(R.id.stat_icon);
        iv.setImageResource(icon);
        iv.setColorFilter(accent);
        ViewCompat.setBackgroundTintList(iv, android.content.res.ColorStateList.valueOf(light));
        ((TextView) v.findViewById(R.id.stat_label)).setText(label);
    }

    private void setStat(int includeId, String value) {
        ((TextView) root.findViewById(includeId).findViewById(R.id.stat_value)).setText(value);
    }

    @Override
    public void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        btnFrom.setText("Dari: " + DateUtil.display(from));
        btnTo.setText("Sampai: " + DateUtil.display(to));
        final Context app = requireContext().getApplicationContext();
        final String f = from, t = to;
        Async.run(() -> {
            AppDatabase db = AppDatabase.get(app);
            Data d = new Data();
            List<AgricultureActivity> agri = db.agricultureDao().getActivitiesBetween(f, t);
            List<AquacultureActivity> aqua = db.aquacultureDao().getActivitiesBetween(f, t);
            d.agriCount = agri.size();
            d.aquaCount = aqua.size();
            for (AgricultureActivity a : agri) {
                if ("Penyiraman".equals(a.type)) d.activityCounts[0]++;
                else if ("Pemupukan".equals(a.type)) d.activityCounts[1]++;
                else if ("Kondisi Tanaman".equals(a.type)) d.activityCounts[2]++;
            }
            for (AquacultureActivity a : aqua) {
                if (AquacultureActivity.FEED.equals(a.type)) d.activityCounts[3]++;
                else if (AquacultureActivity.CONDITION.equals(a.type)) d.activityCounts[4]++;
                else if (AquacultureActivity.DEATH.equals(a.type)) d.activityCounts[5]++;
                else if (AquacultureActivity.CHECK.equals(a.type)) d.activityCounts[6]++;
            }
            for (HarvestRecord h : db.harvestDao().getBetween(f, t)) {
                boolean isAqua = HarvestRecord.SECTOR_AQUA.equals(h.sector);
                if (isAqua) d.aquaKg += h.quantityKg;
                else d.agriKg += h.quantityKg;
                if (h.isDemo) d.hasDemoHarvest = true;
                RowAdapter.Row r = new RowAdapter.Row();
                r.id = h.id;
                r.aqua = isAqua;
                r.title = h.itemName;
                r.subtitle = DateUtil.display(h.date) + " • " + h.sector;
                r.trailing = UiUtil.fmt(h.quantityKg) + " kg";
                r.demo = h.isDemo;
                r.showMenu = false;
                r.iconRes = R.drawable.ic_harvest;
                d.harvestRows.add(r);
            }
            return d;
        }, d -> {
            if (!isAdded()) return;
            setStat(R.id.rep_agri, String.valueOf(d.agriCount));
            setStat(R.id.rep_aqua, String.valueOf(d.aquaCount));
            setStat(R.id.rep_harvest, UiUtil.fmt(d.agriKg + d.aquaKg));
            root.findViewById(R.id.demo_note).setVisibility(d.hasDemoHarvest ? View.VISIBLE : View.GONE);

            int green = ContextCompat.getColor(requireContext(), R.color.green_primary);
            int blue = ContextCompat.getColor(requireContext(), R.color.blue_primary);
            ((BarChartView) root.findViewById(R.id.chart_activity)).setData(
                    new String[]{"Siram", "Pupuk", "Kondisi", "Pakan", "Kolam", "Mati", "Periksa"},
                    d.activityCounts, new int[]{green, green, green, blue, blue, blue, blue});
            ((BarChartView) root.findViewById(R.id.chart_harvest)).setData(
                    new String[]{"Pertanian", "Akuakultur"},
                    new float[]{(float) d.agriKg, (float) d.aquaKg}, new int[]{green, blue});

            adapter.submit(d.harvestRows);
            root.findViewById(R.id.empty).setVisibility(d.harvestRows.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }
}
