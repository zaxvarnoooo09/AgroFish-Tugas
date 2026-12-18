package com.agrofish.app.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.agrofish.app.R;
import com.agrofish.app.data.AppDatabase;
import com.agrofish.app.util.Async;
import com.agrofish.app.util.UiUtil;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.List;

/** Kerangka halaman daftar (Lahan / Kolam). Subclass hanya menyediakan data dan aksi. */
public abstract class ModuleFragment extends Fragment {

    protected abstract boolean aqua();
    protected abstract String moduleTitle();
    protected abstract String moduleSubtitle();
    protected abstract String addText();
    protected abstract String emptyText();
    protected abstract List<RowAdapter.Row> loadRows(AppDatabase db);
    protected abstract void onAdd();
    protected abstract void onOpen(RowAdapter.Row row);
    protected abstract void onEdit(RowAdapter.Row row);
    protected abstract void onDelete(RowAdapter.Row row);

    private RowAdapter adapter;
    private TextView empty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        View v = inflater.inflate(R.layout.fragment_module, container, false);
        int color = ContextCompat.getColor(requireContext(), aqua() ? R.color.blue_primary : R.color.green_primary);
        v.findViewById(R.id.header).setBackgroundColor(color);
        ((TextView) v.findViewById(R.id.module_title)).setText(moduleTitle());
        ((TextView) v.findViewById(R.id.module_subtitle)).setText(moduleSubtitle());
        empty = v.findViewById(R.id.empty);
        empty.setText(emptyText());

        ExtendedFloatingActionButton fab = v.findViewById(R.id.fab);
        fab.setText(addText());
        fab.setBackgroundTintList(ColorStateList.valueOf(color));
        fab.setOnClickListener(x -> onAdd());

        adapter = new RowAdapter(new RowAdapter.Listener() {
            @Override
            public void onClick(RowAdapter.Row row) {
                onOpen(row);
            }

            @Override
            public void onMenu(RowAdapter.Row row, View anchor) {
                UiUtil.popup(anchor, new String[]{"Ubah", "Hapus"}, i -> {
                    if (i == 0) onEdit(row);
                    else onDelete(row);
                });
            }
        });
        RecyclerView list = v.findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(adapter);
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        reload();
    }

    protected void reload() {
        final Context app = requireContext().getApplicationContext();
        Async.run(() -> loadRows(AppDatabase.get(app)), rows -> {
            if (!isAdded()) return;
            adapter.submit(rows);
            empty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }
}
