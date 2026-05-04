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
import java.util.Locale;

/** Pie chart simplu cu legendă (label + procent), desenat pe Canvas. */
public class PieChartView extends View {

    private List<String> labels = new ArrayList<>();
    private List<Integer> values = new ArrayList<>();
    private final int[] colors = {
            Color.parseColor("#1976D2"),
            Color.parseColor("#388E3C"),
            Color.parseColor("#F57C00"),
            Color.parseColor("#C2185B"),
            Color.parseColor("#7B1FA2"),
            Color.parseColor("#0097A7"),
            Color.parseColor("#5D4037")
    };

    private final Paint slicePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint legendPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emptyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public PieChartView(Context context) { super(context); init(); }
    public PieChartView(Context context, AttributeSet attrs) { super(context, attrs); init(); }
    public PieChartView(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); init(); }

    private void init() {
        borderPaint.setColor(Color.WHITE);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(4f);

        legendPaint.setColor(Color.parseColor("#212121"));
        legendPaint.setTextSize(28f);

        emptyPaint.setColor(Color.parseColor("#9E9E9E"));
        emptyPaint.setTextSize(32f);
        emptyPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setData(List<String> labels, List<Integer> values) {
        this.labels = labels != null ? labels : new ArrayList<>();
        this.values = values != null ? values : new ArrayList<>();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();

        int total = 0;
        for (int v : values) total += v;

        if (labels.isEmpty() || total == 0) {
            canvas.drawText("Nu există date.", width / 2f, height / 2f, emptyPaint);
            return;
        }

        float diameter = Math.min(height - 32f, width * 0.45f);
        float left = 24f;
        float top = (height - diameter) / 2f;
        RectF rect = new RectF(left, top, left + diameter, top + diameter);

        float startAngle = -90f;
        for (int i = 0; i < values.size(); i++) {
            float sweep = 360f * values.get(i) / total;
            slicePaint.setColor(colors[i % colors.length]);
            canvas.drawArc(rect, startAngle, sweep, true, slicePaint);
            canvas.drawArc(rect, startAngle, sweep, true, borderPaint);
            startAngle += sweep;
        }

        float legendX = left + diameter + 28f;
        float legendY = top + 30f;
        float lineHeight = 40f;
        for (int i = 0; i < labels.size(); i++) {
            slicePaint.setColor(colors[i % colors.length]);
            canvas.drawRect(legendX, legendY - 22f, legendX + 26f, legendY + 4f, slicePaint);
            int v = values.get(i);
            float pct = 100f * v / total;
            String label = labels.get(i);
            if (label.length() > 14) label = label.substring(0, 13) + "…";
            String text = String.format(Locale.getDefault(), "%s — %d (%.0f%%)", label, v, pct);
            canvas.drawText(text, legendX + 36f, legendY, legendPaint);
            legendY += lineHeight;
        }
    }
}
