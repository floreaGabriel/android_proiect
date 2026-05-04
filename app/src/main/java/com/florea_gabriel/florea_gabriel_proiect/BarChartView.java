package com.florea_gabriel.florea_gabriel_proiect;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

public class BarChartView extends View {

    private List<String> labels = new ArrayList<>();
    private List<Integer> values = new ArrayList<>();
    private int[] colors = {
            Color.parseColor("#2196F3"),
            Color.parseColor("#4CAF50"),
            Color.parseColor("#FF9800"),
            Color.parseColor("#E91E63"),
            Color.parseColor("#9C27B0")
    };

    private Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public BarChartView(Context context) {
        super(context);
        init();
    }

    public BarChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public BarChartView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        textPaint.setColor(Color.DKGRAY);
        textPaint.setTextSize(32f);
        textPaint.setTextAlign(Paint.Align.CENTER);

        valuePaint.setColor(Color.WHITE);
        valuePaint.setTextSize(28f);
        valuePaint.setTextAlign(Paint.Align.CENTER);
        valuePaint.setFakeBoldText(true);

        titlePaint.setColor(Color.BLACK);
        titlePaint.setTextSize(40f);
        titlePaint.setTextAlign(Paint.Align.CENTER);
        titlePaint.setFakeBoldText(true);
    }

    public void setData(List<String> labels, List<Integer> values) {
        this.labels = labels;
        this.values = values;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (labels == null || labels.isEmpty()) return;

        int width = getWidth();
        int height = getHeight();
        int padding = 80;
        int topPadding = 100;
        int bottomPadding = 100;

        canvas.drawText("Locații pe Categorii", width / 2f, 60f, titlePaint);

        int maxValue = 1;
        for (int v : values) if (v > maxValue) maxValue = v;

        int chartHeight = height - topPadding - bottomPadding;
        int barCount = labels.size();
        float totalWidth = width - 2 * padding;
        float barWidth = totalWidth / barCount * 0.6f;
        float gap = totalWidth / barCount * 0.4f;

        for (int i = 0; i < barCount; i++) {
            float barHeight = (float) values.get(i) / maxValue * chartHeight;
            float left = padding + i * (barWidth + gap) + gap / 2;
            float top = topPadding + (chartHeight - barHeight);
            float right = left + barWidth;
            float bottom = topPadding + chartHeight;

            barPaint.setColor(colors[i % colors.length]);
            canvas.drawRoundRect(new RectF(left, top, right, bottom), 12, 12, barPaint);

            canvas.drawText(String.valueOf(values.get(i)), left + barWidth / 2, top + 35, valuePaint);

            // Label sub bara
            String label = labels.get(i);
            if (label.length() > 8) label = label.substring(0, 7) + "..";
            canvas.drawText(label, left + barWidth / 2, bottom + 50, textPaint);
        }
    }
}
