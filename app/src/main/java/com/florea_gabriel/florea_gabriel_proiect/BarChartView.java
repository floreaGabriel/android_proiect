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

/** Bar chart simplu desenat pe Canvas: axă X, gridlines orizontale, valoare deasupra barei, label rotit dacă e mare. */
public class BarChartView extends View {

    private List<String> labels = new ArrayList<>();
    private List<Integer> values = new ArrayList<>();
    private String chartTitle = "Distribuție";
    private final int[] colors = {
            Color.parseColor("#1976D2"),
            Color.parseColor("#388E3C"),
            Color.parseColor("#F57C00"),
            Color.parseColor("#C2185B"),
            Color.parseColor("#7B1FA2"),
            Color.parseColor("#0097A7"),
            Color.parseColor("#5D4037")
    };

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emptyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public BarChartView(Context context) { super(context); init(); }
    public BarChartView(Context context, AttributeSet attrs) { super(context, attrs); init(); }
    public BarChartView(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); init(); }

    private void init() {
        labelPaint.setColor(Color.parseColor("#424242"));
        labelPaint.setTextSize(28f);
        labelPaint.setTextAlign(Paint.Align.CENTER);

        valuePaint.setColor(Color.parseColor("#212121"));
        valuePaint.setTextSize(30f);
        valuePaint.setTextAlign(Paint.Align.CENTER);
        valuePaint.setFakeBoldText(true);

        titlePaint.setColor(Color.parseColor("#1A237E"));
        titlePaint.setTextSize(38f);
        titlePaint.setTextAlign(Paint.Align.CENTER);
        titlePaint.setFakeBoldText(true);

        axisPaint.setColor(Color.parseColor("#9E9E9E"));
        axisPaint.setStrokeWidth(2.5f);

        gridPaint.setColor(Color.parseColor("#E0E0E0"));
        gridPaint.setStrokeWidth(1f);
        gridPaint.setTextSize(22f);

        emptyPaint.setColor(Color.parseColor("#9E9E9E"));
        emptyPaint.setTextSize(32f);
        emptyPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setData(List<String> labels, List<Integer> values) {
        this.labels = labels != null ? labels : new ArrayList<>();
        this.values = values != null ? values : new ArrayList<>();
        invalidate();
    }

    public void setTitle(String title) {
        this.chartTitle = title;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();

        canvas.drawText(chartTitle, width / 2f, 50f, titlePaint);

        if (labels.isEmpty() || values.isEmpty()) {
            canvas.drawText("Nu există date.", width / 2f, height / 2f, emptyPaint);
            return;
        }

        int maxValue = 0;
        for (int v : values) if (v > maxValue) maxValue = v;
        if (maxValue == 0) maxValue = 1;
        // Rotunjire la un număr „frumos” (1, 2, 5, 10, 20, 50...)
        int step = niceStep(maxValue);
        int chartMax = ((maxValue / step) + 1) * step;

        int leftPad = 70;
        int rightPad = 24;
        int topPad = 80;
        int bottomPad = 90;

        float chartLeft = leftPad;
        float chartRight = width - rightPad;
        float chartTop = topPad;
        float chartBottom = height - bottomPad;
        float chartHeight = chartBottom - chartTop;
        float chartWidth = chartRight - chartLeft;

        int gridLines = chartMax / step;
        for (int i = 0; i <= gridLines; i++) {
            float y = chartBottom - (chartHeight * i / gridLines);
            canvas.drawLine(chartLeft, y, chartRight, y, gridPaint);
            canvas.drawText(String.valueOf(i * step), chartLeft - 12, y + 8, gridPaint);
        }

        canvas.drawLine(chartLeft, chartTop, chartLeft, chartBottom, axisPaint);
        canvas.drawLine(chartLeft, chartBottom, chartRight, chartBottom, axisPaint);

        int n = labels.size();
        float slot = chartWidth / n;
        float barWidth = Math.min(slot * 0.62f, 120f);

        for (int i = 0; i < n; i++) {
            int v = values.get(i);
            float ratio = (float) v / chartMax;
            float barHeight = chartHeight * ratio;
            float cx = chartLeft + slot * i + slot / 2f;
            float left = cx - barWidth / 2f;
            float right = cx + barWidth / 2f;
            float top = chartBottom - barHeight;

            barPaint.setColor(colors[i % colors.length]);
            if (v > 0) {
                canvas.drawRoundRect(new RectF(left, top, right, chartBottom), 14, 14, barPaint);
            } else {
                canvas.drawLine(left, chartBottom - 1, right, chartBottom - 1, axisPaint);
            }

            canvas.drawText(String.valueOf(v), cx, top - 12, valuePaint);

            String label = labels.get(i);
            String shown = label.length() > 9 ? label.substring(0, 8) + "…" : label;
            canvas.drawText(shown, cx, chartBottom + 36, labelPaint);
        }
    }

    private int niceStep(int max) {
        if (max <= 5) return 1;
        if (max <= 10) return 2;
        if (max <= 25) return 5;
        if (max <= 50) return 10;
        if (max <= 100) return 20;
        return 50;
    }
}
