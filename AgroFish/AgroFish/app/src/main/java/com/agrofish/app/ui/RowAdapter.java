package com.agrofish.app.ui;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.agrofish.app.R;

import java.util.ArrayList;
import java.util.List;

/** Adapter generik untuk semua daftar bergaya kartu di aplikasi. */
public class RowAdapter extends RecyclerView.Adapter<RowAdapter.VH> {

    public static class Row {
        public long id;
        public String title = "";
        public String subtitle = "";
        public String trailing = "";
        public boolean demo;
        public boolean aqua;
        public boolean clickable;
        public boolean showMenu = true;
        public int iconRes = R.drawable.ic_leaf;
        public Object tag;
    }

    public interface Listener {
        void onClick(Row row);

        void onMenu(Row row, View anchor);
    }

    private final List<Row> rows = new ArrayList<>();
    private final Listener listener;

    public RowAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<Row> newRows) {
        rows.clear();
        rows.addAll(newRows);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_row, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final Row row = rows.get(position);
        int accent = ContextCompat.getColor(h.itemView.getContext(), row.aqua ? R.color.blue_primary : R.color.green_primary);
        int light = ContextCompat.getColor(h.itemView.getContext(), row.aqua ? R.color.blue_light : R.color.green_light);

        h.title.setText(row.title);
        h.subtitle.setText(row.subtitle);
        h.subtitle.setVisibility(row.subtitle.isEmpty() ? View.GONE : View.VISIBLE);
        h.trailing.setText(row.trailing);
        h.trailing.setTextColor(accent);
        h.trailing.setVisibility(row.trailing.isEmpty() ? View.GONE : View.VISIBLE);
        h.demo.setVisibility(row.demo ? View.VISIBLE : View.GONE);
        h.icon.setImageResource(row.iconRes);
        h.icon.setColorFilter(accent);
        ViewCompat.setBackgroundTintList(h.icon, ColorStateList.valueOf(light));

        h.menu.setVisibility(row.showMenu ? View.VISIBLE : View.GONE);
        h.menu.setOnClickListener(v -> {
            if (listener != null) listener.onMenu(row, v);
        });

        h.itemView.setClickable(row.clickable);
        h.itemView.setOnClickListener(row.clickable ? v -> {
            if (listener != null) listener.onClick(row);
        } : null);
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView title, subtitle, trailing, demo;
        final ImageButton menu;

        VH(@NonNull View v) {
            super(v);
            icon = v.findViewById(R.id.row_icon);
            title = v.findViewById(R.id.row_title);
            subtitle = v.findViewById(R.id.row_subtitle);
            trailing = v.findViewById(R.id.row_trailing);
            demo = v.findViewById(R.id.row_demo);
            menu = v.findViewById(R.id.row_menu);
        }
    }
}
