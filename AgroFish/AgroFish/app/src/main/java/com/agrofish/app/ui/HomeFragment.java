package com.agrofish.app.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.agrofish.app.R;
import com.agrofish.app.data.AppDatabase;
import com.agrofish.app.data.entity.HarvestRecord;
import com.agrofish.app.data.entity.Reminder;
import com.agrofish.app.util.Async;
import com.agrofish.app.util.DateUtil;
import com.agrofish.app.util.UiUtil;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

/** Dashboard: ringkasan lahan, kolam, tanaman, populasi ikan, pengingat hari ini, dan panen. */
public class HomeFragment extends Fragment {

    private static class Data {
        String name;
        int farms, ponds, crops;
        long fish;
        double agriKg, aquaKg;
        boolean hasDemo;
        List<Reminder> today = new ArrayList<>();
    }

    private View root;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        root = inflater.inflate(R.layout.fragment_home, container, false);
        setupStat(R.id.stat_farms, R.drawable.ic_leaf, false, "Lahan pertanian");
        setupStat(R.id.stat_ponds, R.drawable.ic_fish, true, "Kolam ikan");
        setupStat(R.id.stat_crops, R.drawable.ic_leaf, false, "Tanaman dikelola");
        setupStat(R.id.stat_fish, R.drawable.ic_fish, true, "Populasi ikan (ekor)");
        setupStat(R.id.stat_harvest_agri, R.drawable.ic_harvest, false, "Panen pertanian (kg)");
        setupStat(R.id.stat_harvest_aqua, R.drawable.ic_harvest, true, "Panen ikan (kg)");

        ((TextView) root.findViewById(R.id.date_text)).setText(DateUtil.displayLong(System.currentTimeMillis()));
        root.findViewById(R.id.btn_reminders).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ReminderActivity.class)));
        root.findViewById(R.id.btn_go_agri).setOnClickListener(v -> ((MainActivity) requireActivity()).navigateTo(R.id.nav_agri));
        root.findViewById(R.id.btn_go_aqua).setOnClickListener(v -> ((MainActivity) requireActivity()).navigateTo(R.id.nav_aqua));
        return root;
    }

    private void setupStat(int includeId, int icon, boolean aqua, String label) {
        View v = root.findViewById(includeId);
        int accent = ContextCompat.getColor(requireContext(), aqua ? R.color.blue_primary : R.color.green_primary);
        int light = ContextCompat.getColor(requireContext(), aqua ? R.color.blue_light : R.color.green_light);
        ImageView iv = v.findViewById(R.id.stat_icon);
        iv.setImageResource(icon);
        iv.setColorFilter(accent);
        androidx.core.view.ViewCompat.setBackgroundTintList(iv, android.content.res.ColorStateList.valueOf(light));
        ((TextView) v.findViewById(R.id.stat_label)).setText(label);
    }

    private void setStat(int includeId, String value) {
        ((TextView) root.findViewById(includeId).findViewById(R.id.stat_value)).setText(value);
    }

    @Override
    public void onResume() {
        super.onResume();
        final Context app = requireContext().getApplicationContext();
        Async.run(() -> {
            AppDatabase db = AppDatabase.get(app);
            Data d = new Data();
            d.name = db.userDao().first() == null ? null : db.userDao().first().name;
            if (d.name == null) {
                db.userId();
                d.name = db.userDao().first().name;
            }
            d.farms = db.agricultureDao().countFarms();
            d.ponds = db.aquacultureDao().countPonds();
            d.crops = db.agricultureDao().countGrowingCrops();
            d.fish = db.aquacultureDao().totalFish();
            d.agriKg = db.harvestDao().totalBySector(HarvestRecord.SECTOR_AGRI);
            d.aquaKg = db.harvestDao().totalBySector(HarvestRecord.SECTOR_AQUA);
            d.hasDemo = db.agricultureDao().countDemoFarms() + db.aquacultureDao().countDemoPonds() > 0;

            long start = DateUtil.startOfDay(System.currentTimeMillis());
            long end = start + 24L * 60 * 60 * 1000;
            for (Reminder r : db.reminderDao().getActive()) {
                if (r.repeatDaily || (r.triggerAt >= start && r.triggerAt < end)) d.today.add(r);
            }
            Collections.sort(d.today, (a, b) -> Integer.compare(DateUtil.minuteOfDay(a.triggerAt), DateUtil.minuteOfDay(b.triggerAt)));
            return d;
        }, d -> {
            if (!isAdded()) return;
            bind(d);
        });
    }

    private void bind(Data d) {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String sapa = hour < 11 ? "Selamat pagi" : hour < 15 ? "Selamat siang" : hour < 18 ? "Selamat sore" : "Selamat malam";
        ((TextView) root.findViewById(R.id.greeting)).setText(sapa + ", " + d.name + "!");
        setStat(R.id.stat_farms, String.valueOf(d.farms));
        setStat(R.id.stat_ponds, String.valueOf(d.ponds));
        setStat(R.id.stat_crops, String.valueOf(d.crops));
        setStat(R.id.stat_fish, UiUtil.fmt(d.fish));
        setStat(R.id.stat_harvest_agri, UiUtil.fmt(d.agriKg));
        setStat(R.id.stat_harvest_aqua, UiUtil.fmt(d.aquaKg));
        root.findViewById(R.id.demo_banner).setVisibility(d.hasDemo ? View.VISIBLE : View.GONE);

        LinearLayout list = root.findViewById(R.id.today_list);
        list.removeAllViews();
        for (Reminder r : d.today) {
            TextView t = new TextView(requireContext());
            t.setText(DateUtil.time(r.triggerAt) + "  •  " + r.title + (r.repeatDaily ? "  (harian)" : "")
                    + (r.isDemo ? "  [DEMO]" : ""));
            t.setTextSize(14);
            t.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
            t.setPadding(0, UiUtil.dp(requireContext(), 6), 0, UiUtil.dp(requireContext(), 6));
            list.addView(t);
        }
        root.findViewById(R.id.today_empty).setVisibility(d.today.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
