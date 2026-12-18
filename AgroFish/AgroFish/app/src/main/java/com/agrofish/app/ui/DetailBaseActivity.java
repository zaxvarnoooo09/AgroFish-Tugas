package com.agrofish.app.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.agrofish.app.R;
import com.agrofish.app.data.AppDatabase;
import com.agrofish.app.util.Async;
import com.agrofish.app.util.UiUtil;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

/**
 * Kerangka halaman detail (lahan / kolam) dengan 3 tab dan satu tombol tambah yang menyesuaikan tab.
 */
public abstract class DetailBaseActivity extends AppCompatActivity {
    public static final String EXTRA_ID = "id";

    protected long parentId;
    protected int tab = 0;

    private RowAdapter adapter;
    private TextView empty, info;
    private MaterialToolbar toolbar;
    private ExtendedFloatingActionButton fab;

    protected abstract boolean aqua();
    protected abstract String[] tabTitles();
    protected abstract String[] addTexts();
    protected abstract String[] emptyTexts();
    /** @return {judul, info} atau null bila data induk sudah tidak ada. */
    protected abstract String[] loadHeader(AppDatabase db);
    protected abstract List<RowAdapter.Row> loadRows(AppDatabase db, int tab);
    protected abstract void onAdd(int tab);
    protected abstract String[] menuItems(int tab);
    protected abstract void onMenuSelected(int tab, RowAdapter.Row row, int index);

    private static class Loaded {
        String[] header;
        List<RowAdapter.Row> rows;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        parentId = getIntent().getLongExtra(EXTRA_ID, -1);
        if (parentId < 0) {
            finish();
            return;
        }
        setContentView(R.layout.activity_detail);

        int color = ContextCompat.getColor(this, aqua() ? R.color.blue_primary : R.color.green_primary);
        int dark = ContextCompat.getColor(this, aqua() ? R.color.blue_dark : R.color.green_dark);
        findViewById(R.id.header).setBackgroundColor(color);
        getWindow().setStatusBarColor(dark);

        toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        info = findViewById(R.id.info);
        empty = findViewById(R.id.empty);
        fab = findViewById(R.id.fab);
        fab.setBackgroundTintList(ColorStateList.valueOf(color));
        fab.setTextColor(Color.WHITE);
        fab.setOnClickListener(v -> onAdd(tab));

        TabLayout tabs = findViewById(R.id.tabs);
        for (String t : tabTitles()) tabs.addTab(tabs.newTab().setText(t));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab t) {
                tab = t.getPosition();
                updateFab();
                reload();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab t) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab t) {
            }
        });

        adapter = new RowAdapter(new RowAdapter.Listener() {
            @Override
            public void onClick(RowAdapter.Row row) {
            }

            @Override
            public void onMenu(RowAdapter.Row row, View anchor) {
                final int currentTab = tab;
                UiUtil.popup(anchor, menuItems(currentTab), i -> onMenuSelected(currentTab, row, i));
            }
        });
        RecyclerView list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);
        updateFab();
    }

    private void updateFab() {
        fab.setText(addTexts()[tab]);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (parentId >= 0) reload();
    }

    protected void reload() {
        final Context app = getApplicationContext();
        final int requestedTab = tab;
        Async.run(() -> {
            AppDatabase db = AppDatabase.get(app);
            Loaded l = new Loaded();
            l.header = loadHeader(db);
            l.rows = l.header == null ? null : loadRows(db, requestedTab);
            return l;
        }, l -> {
            if (isFinishing() || isDestroyed()) return;
            if (l.header == null) {
                UiUtil.toast(this, "Data tidak ditemukan");
                finish();
                return;
            }
            if (requestedTab != tab) return; // tab sudah berganti, hasil ini usang
            toolbar.setTitle(l.header[0]);
            info.setText(l.header[1]);
            adapter.submit(l.rows);
            empty.setText(emptyTexts()[tab]);
            empty.setVisibility(l.rows.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }
}
