package com.mmu.expensetracker.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom donut / pie chart view drawn with Android's Canvas API.
 * No third-party libraries required.
 */
public class PieChartView extends View {

    public static class Slice {
        public String label;
        public double value;
        public int color;

        public Slice(String label, double value, int color) {
            this.label = label;
            this.value = value;
            this.color = color;
        }
    }

    private List<Slice> slices = new ArrayList<>();
    private final Paint slicePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint holePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private String centerText = "";

    public PieChartView(Context context) {
        super(context);
        init();
    }

    public PieChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        holePaint.setColor(Color.parseColor("#1A2D3E")); // matches card bg
        labelPaint.setColor(Color.WHITE);
        labelPaint.setTextSize(30f);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setFakeBoldText(true);
    }

    public void setSlices(List<Slice> slices, String centerText) {
        this.slices = slices;
        this.centerText = centerText;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (slices == null || slices.isEmpty()) return;

        int width = getWidth();
        int height = getHeight();
        float cx = width / 2f;
        float cy = height / 2f;
        float radius = Math.min(cx, cy) - 10f;
        float holeRadius = radius * 0.55f;

        RectF oval = new RectF(cx - radius, cy - radius, cx + radius, cy + radius);

        // Total
        double total = 0;
        for (Slice s : slices) total += s.value;
        if (total == 0) return;

        float startAngle = -90f;
        for (Slice s : slices) {
            float sweep = (float) (s.value / total * 360f);
            slicePaint.setColor(s.color);
            canvas.drawArc(oval, startAngle, sweep, true, slicePaint);
            startAngle += sweep;
        }

        // Draw hole to make donut
        canvas.drawCircle(cx, cy, holeRadius, holePaint);

        // Center text
        if (centerText != null && !centerText.isEmpty()) {
            Paint.FontMetrics fm = labelPaint.getFontMetrics();
            float textY = cy - (fm.ascent + fm.descent) / 2;
            canvas.drawText(centerText, cx, textY, labelPaint);
        }
    }
}