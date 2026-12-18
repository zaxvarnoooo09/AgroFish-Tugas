package com.agrofish.app.util;

import android.content.Context;
import android.text.InputType;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Dialog formulir generik dengan validasi input.
 * Nilai hasil: map key -> teks. Khusus kolom pilihan, indeks pilihan tersedia pada key + "#".
 */
public class FormDialog {

    public interface Callback {
        /** @return true untuk menutup dialog, false untuk tetap terbuka (mis. validasi gagal). */
        boolean onSubmit(Map<String, String> values);
    }

    private static final int TEXT = 0, MULTI = 1, INT = 2, DEC = 3, DATE = 4, TIME = 5, CHOICE = 6;

    private static class Field {
        String key, label, initial = "";
        int type;
        boolean required;
        double min, max;
        String[] options;
        int choiceIndex = -1;
        TextInputLayout layout;
        TextInputEditText edit;
    }

    private final Context ctx;
    private final String title;
    private final List<Field> fields = new ArrayList<>();

    public FormDialog(Context ctx, String title) {
        this.ctx = ctx;
        this.title = title;
    }

    private Field add(int type, String key, String label, boolean required, String initial) {
        Field f = new Field();
        f.type = type;
        f.key = key;
        f.label = label;
        f.required = required;
        f.initial = initial == null ? "" : initial;
        fields.add(f);
        return f;
    }

    public FormDialog text(String key, String label, boolean required, String initial) {
        add(TEXT, key, label, required, initial);
        return this;
    }

    public FormDialog multiline(String key, String label, boolean required, String initial) {
        add(MULTI, key, label, required, initial);
        return this;
    }

    public FormDialog integer(String key, String label, boolean required, String initial, long min, long max) {
        Field f = add(INT, key, label, required, initial);
        f.min = min;
        f.max = max;
        return this;
    }

    public FormDialog decimal(String key, String label, boolean required, String initial, double min, double max) {
        Field f = add(DEC, key, label, required, initial);
        f.min = min;
        f.max = max;
        return this;
    }

    public FormDialog date(String key, String label, boolean required, String initialIso) {
        add(DATE, key, label, required, initialIso);
        return this;
    }

    public FormDialog time(String key, String label, boolean required, String initialHhmm) {
        add(TIME, key, label, required, initialHhmm);
        return this;
    }

    public FormDialog choice(String key, String label, String[] options, int selectedIndex, boolean required) {
        Field f = add(CHOICE, key, label, required, "");
        f.options = options;
        f.choiceIndex = selectedIndex;
        return this;
    }

    public void show(Callback callback) {
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = UiUtil.dp(ctx, 20);
        root.setPadding(pad, UiUtil.dp(ctx, 8), pad, 0);

        for (Field f : fields) {
            TextInputLayout til = new TextInputLayout(ctx);
            til.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE);
            til.setHint(f.label + (f.required ? " *" : ""));
            TextInputEditText et = new TextInputEditText(til.getContext());
            switch (f.type) {
                case MULTI:
                    et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                            | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
                    et.setMinLines(2);
                    et.setGravity(android.view.Gravity.TOP);
                    break;
                case INT:
                    et.setInputType(InputType.TYPE_CLASS_NUMBER);
                    break;
                case DEC:
                    et.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
                    break;
                case TEXT:
                    et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
                    break;
                default:
                    et.setFocusable(false);
                    et.setClickable(true);
                    break;
            }
            if (f.type == CHOICE) {
                if (f.choiceIndex >= 0 && f.choiceIndex < f.options.length) et.setText(f.options[f.choiceIndex]);
                et.setOnClickListener(v -> new MaterialAlertDialogBuilder(ctx)
                        .setTitle(f.label)
                        .setSingleChoiceItems(f.options, f.choiceIndex, (d, which) -> {
                            f.choiceIndex = which;
                            et.setText(f.options[which]);
                            f.layout.setError(null);
                            d.dismiss();
                        }).show());
            } else if (f.type == DATE) {
                et.setText(f.initial);
                et.setOnClickListener(v -> DateUtil.pickDate(ctx, et.getText() == null ? "" : et.getText().toString(), iso -> {
                    et.setText(iso);
                    f.layout.setError(null);
                }));
            } else if (f.type == TIME) {
                et.setText(f.initial);
                et.setOnClickListener(v -> DateUtil.pickTime(ctx, et.getText() == null ? "" : et.getText().toString(), t -> {
                    et.setText(t);
                    f.layout.setError(null);
                }));
            } else {
                et.setText(f.initial);
            }
            til.addView(et, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = UiUtil.dp(ctx, 8);
            root.addView(til, lp);
            f.layout = til;
            f.edit = et;
        }

        ScrollView scroll = new ScrollView(ctx);
        scroll.addView(root);

        AlertDialog dialog = new MaterialAlertDialogBuilder(ctx)
                .setTitle(title)
                .setView(scroll)
                .setPositiveButton("Simpan", null)
                .setNegativeButton("Batal", null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (validate()) {
                if (callback.onSubmit(values())) dialog.dismiss();
            }
        }));
        dialog.show();
    }

    private String valueOf(Field f) {
        String s = f.edit.getText() == null ? "" : f.edit.getText().toString().trim();
        if (f.type == DEC) s = s.replace(',', '.');
        return s;
    }

    private boolean validate() {
        boolean ok = true;
        for (Field f : fields) {
            f.layout.setError(null);
            String s = valueOf(f);
            if (s.isEmpty()) {
                if (f.required) {
                    f.layout.setError("Wajib diisi");
                    ok = false;
                }
                continue;
            }
            try {
                if (f.type == INT) {
                    long v = Long.parseLong(s);
                    if (v < f.min || v > f.max) {
                        f.layout.setError(rangeMessage(f));
                        ok = false;
                    }
                } else if (f.type == DEC) {
                    double v = Double.parseDouble(s);
                    if (Double.isNaN(v) || Double.isInfinite(v) || v < f.min || v > f.max) {
                        f.layout.setError(rangeMessage(f));
                        ok = false;
                    }
                }
            } catch (NumberFormatException e) {
                f.layout.setError("Harus berupa angka yang valid");
                ok = false;
            }
        }
        return ok;
    }

    private String rangeMessage(Field f) {
        if (f.max >= 1e8) return "Nilai minimal " + UiUtil.fmt(f.min);
        return "Nilai harus antara " + UiUtil.fmt(f.min) + " dan " + UiUtil.fmt(f.max);
    }

    private Map<String, String> values() {
        Map<String, String> m = new HashMap<>();
        for (Field f : fields) {
            m.put(f.key, valueOf(f));
            if (f.type == CHOICE) m.put(f.key + "#", String.valueOf(f.choiceIndex));
        }
        return m;
    }
}
