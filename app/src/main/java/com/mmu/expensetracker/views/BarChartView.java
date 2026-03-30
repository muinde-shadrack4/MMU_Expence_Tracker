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
 * Custom bar chart view drawn with Android's Canvas API.
 * No third-party libraries required.
 */
public class BarChartView extends View {

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private List<String> labels = new ArrayList<>();
    private List<Double> values = new ArrayList<>();
    private int barColor = Color.parseColor("#1D9E75");

    public BarChartView(Context context) {
        super(context);
        init();
    }

    public BarChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        labelPaint.setColor(Color.parseColor("#8BA0B4"));
        labelPaint.setTextSize(28f);
        labelPaint.setTextAlign(Paint.Align.CENTER);

        valuePaint.setColor(Color.WHITE);
        valuePaint.setTextSize(26f);
        valuePaint.setTextAlign(Paint.Align.CENTER);
        valuePaint.setFakeBoldText(true);

        gridPaint.setColor(Color.parseColor("#1E2F3E"));
        gridPaint.setStrokeWidth(1f);

        barPaint.setAntiAlias(true);
    }

    public void setData(List<String> labels, List<Double> values, int color) {
        this.labels = labels;
        this.values = values;
        this.barColor = color;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (values == null || values.isEmpty()) return;

        int width = getWidth();
        int height = getHeight();
        int count = values.size();

        float paddingLeft = 20f;
        float paddingRight = 20f;
        float paddingTop = 40f;
        float paddingBottom = 50f;

        float chartHeight = height - paddingTop - paddingBottom;
        float barAreaWidth = (width - paddingLeft - paddingRight) / count;
        float barWidth = barAreaWidth * 0.55f;

        // Find max value
        double maxVal = 1;
        for (double v : values) { if (v > maxVal) maxVal = v; }

        // Draw grid lines
        for (int i = 0; i <= 4; i++) {
            float y = paddingTop + (chartHeight / 4) * i;
            canvas.drawLine(paddingLeft, y, width - paddingRight, y, gridPaint);
        }

        // Draw bars
        for (int i = 0; i < count; i++) {
            float centerX = paddingLeft + barAreaWidth * i + barAreaWidth / 2;
            float barHeight = (float) (values.get(i) / maxVal * chartHeight);
            float left = centerX - barWidth / 2;
            float right = centerX + barWidth / 2;
            float top = paddingTop + chartHeight - barHeight;
            float bottom = paddingTop + chartHeight;

            barPaint.setColor(barColor);
            RectF rect = new RectF(left, top, right, bottom);
            canvas.drawRoundRect(rect, 8f, 8f, barPaint);

            // Value above bar
            if (values.get(i) > 0) {
                String valText = formatShort(values.get(i));
                canvas.drawText(valText, centerX, top - 8f, valuePaint);
            }

            // Label below bar
            if (labels != null && i < labels.size()) {
                canvas.drawText(labels.get(i), centerX, height - 10f, labelPaint);
            }
        }
    }

    private String formatShort(double val) {
        if (val >= 1000) return String.format("%.1fK", val / 1000);
        return String.format("%.0f", val);
    }
}