package com.agrofish.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.util.Locale;

/** Grafik batang sederhana tanpa pustaka eksternal (digambar dengan Canvas). */
public class BarChartView extends View {
    private String[] labels = new String[0];
    private float[] values = new float[0];
    private int[] colors = new int[0];
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;

    public BarChartView(Context context) {
        this(context, null);
    }

    public BarChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        textPaint.setColor(Color.parseColor("#5F6B65"));
        textPaint.setTextSize(11 * density);
        textPaint.setTextAlign(Paint.Align.CENTER);
        valuePaint.setColor(Color.parseColor("#1F2A24"));
        valuePaint.setTextSize(12 * density);
        valuePaint.setFakeBoldText(true);
        valuePaint.setTextAlign(Paint.Align.CENTER);
        axisPaint.setColor(Color.parseColor("#D0D7D3"));
        axisPaint.setStrokeWidth(1.5f * density);
    }

    public void setData(String[] labels, float[] values, int[] colors) {
        this.labels = labels;
        this.values = values;
        this.colors = colors;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth(), h = getHeight();
        float padX = 12 * density, padTop = 28 * density, padBottom = 30 * density;
        float baseline = h - padBottom;
        canvas.drawLine(padX, baseline, w - padX, baseline, axisPaint);

        float max = 0;
        for (float v : values) max = Math.max(max, v);
        if (labels.length == 0 || max <= 0) {
            canvas.drawText("Belum ada data pada rentang ini", w / 2f, h / 2f, textPaint);
            return;
        }
        float chartH = baseline - padTop;
        float slot = (w - 2 * padX) / labels.length;
        float barW = Math.min(slot * 0.6f, 56 * density);
        RectF rect = new RectF();
        for (int i = 0; i < labels.length; i++) {
            float cx = padX + slot * i + slot / 2f;
            float top = baseline - values[i] / max * chartH;
            barPaint.setColor(colors[i % colors.length]);
            rect.set(cx - barW / 2f, values[i] > 0 ? top : baseline - 2 * density, cx + barW / 2f, baseline);
            canvas.drawRoundRect(rect, 6 * density, 6 * density, barPaint);
            String v = values[i] == (int) values[i]
                    ? String.valueOf((int) values[i]) : String.format(Locale.US, "%.1f", values[i]);
            canvas.drawText(v, cx, (values[i] > 0 ? top : baseline) - 6 * density, valuePaint);
            canvas.drawText(labels[i], cx, baseline + 18 * density, textPaint);
        }
    }
}
