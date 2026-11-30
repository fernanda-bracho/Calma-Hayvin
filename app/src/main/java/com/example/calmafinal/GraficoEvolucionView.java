package com.example.calmafinal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import java.util.Locale;

public class GraficoEvolucionView extends View {

    private float[] valoresTension = new float[0];
    private float[] valoresAnimo = new float[0];
    private String[] etiquetasEjeX = new String[0];

    private final Paint paintGuia = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintEtiqueta = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintLineaTension = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintPuntoTension = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintLineaAnimo = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintPuntoAnimo = new Paint(Paint.ANTI_ALIAS_FLAG);

    public GraficoEvolucionView(Context context) {
        super(context);
        initPaints();
    }

    public GraficoEvolucionView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initPaints();
    }

    private void initPaints() {
        float density = getResources().getDisplayMetrics().density;

        paintGuia.setColor(ContextCompat.getColor(getContext(), R.color.calma_border_light));
        paintGuia.setStrokeWidth(1f * density);
        paintGuia.setStyle(Paint.Style.STROKE);

        paintEtiqueta.setColor(ContextCompat.getColor(getContext(), R.color.text_secondary));
        paintEtiqueta.setTextSize(10f * density);

        int colorPrimario = ContextCompat.getColor(getContext(), R.color.calma_login_link);
        paintLineaTension.setColor(colorPrimario);
        paintLineaTension.setStrokeWidth(2.2f * density);
        paintLineaTension.setStyle(Paint.Style.STROKE);
        paintLineaTension.setStrokeCap(Paint.Cap.ROUND);
        paintLineaTension.setStrokeJoin(Paint.Join.ROUND);

        paintPuntoTension.setColor(colorPrimario);
        paintPuntoTension.setStyle(Paint.Style.FILL);

        paintLineaAnimo.setColor(ContextCompat.getColor(getContext(), R.color.text_secondary));
        paintLineaAnimo.setStrokeWidth(1.8f * density);
        paintLineaAnimo.setStyle(Paint.Style.STROKE);
        paintLineaAnimo.setPathEffect(new DashPathEffect(new float[]{6f * density, 5f * density}, 0));

        paintPuntoAnimo.setColor(Color.WHITE);
        paintPuntoAnimo.setStyle(Paint.Style.FILL);
    }

    public void setDatos(float[] tension, float[] animo, String[] etiquetas) {
        this.valoresTension = (tension != null) ? tension : new float[0];
        this.valoresAnimo = (animo != null) ? animo : new float[0];
        this.etiquetasEjeX = (etiquetas != null) ? etiquetas : new String[0];
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float density = getResources().getDisplayMetrics().density;
        float leftPad = 24f * density;
        float rightPad = 14f * density;
        float topPad = 12f * density;
        float bottomPad = 24f * density;

        float anchoUtil = Math.max(1f, getWidth() - leftPad - rightPad);
        float altoUtil = Math.max(1f, getHeight() - topPad - bottomPad);

        // Líneas horizontales para escalas 1, 3 y 5
        float[] niveles = new float[]{5f, 3f, 1f};
        for (float nivel : niveles) {
            float y = yParaValor(nivel, topPad, altoUtil);
            canvas.drawLine(leftPad, y, getWidth() - rightPad, y, paintGuia);
            canvas.drawText(String.format(Locale.getDefault(), "%.0f", nivel), 4f * density, y + (3.5f * density), paintEtiqueta);
        }

        int n = Math.min(valoresTension.length, Math.min(valoresAnimo.length, etiquetasEjeX.length));
        if (n <= 0) return;

        Path pathTension = new Path();
        Path pathAnimo = new Path();

        float[] xs = new float[n];
        float[] ysTension = new float[n];
        float[] ysAnimo = new float[n];

        for (int i = 0; i < n; i++) {
            xs[i] = (n == 1) ? leftPad + (anchoUtil / 2f) : leftPad + (i * (anchoUtil / (n - 1f)));
            ysTension[i] = yParaValor(valoresTension[i], topPad, altoUtil);
            ysAnimo[i] = yParaValor(valoresAnimo[i], topPad, altoUtil);

            if (i == 0) {
                pathTension.moveTo(xs[i], ysTension[i]);
                pathAnimo.moveTo(xs[i], ysAnimo[i]);
            } else {
                pathTension.lineTo(xs[i], ysTension[i]);
                pathAnimo.lineTo(xs[i], ysAnimo[i]);
            }

            String etiqueta = etiquetasEjeX[i];
            float anchoTexto = paintEtiqueta.measureText(etiqueta);
            canvas.drawText(etiqueta, xs[i] - (anchoTexto / 2f), getHeight() - (6f * density), paintEtiqueta);
        }

        if (n >= 2) {
            canvas.drawPath(pathAnimo, paintLineaAnimo);
            canvas.drawPath(pathTension, paintLineaTension);
        }

        float radio = 4.2f * density;
        for (int i = 0; i < n; i++) {
            canvas.drawCircle(xs[i], ysAnimo[i], radio, paintPuntoAnimo);
            canvas.drawCircle(xs[i], ysAnimo[i], radio, paintLineaAnimo);

            canvas.drawCircle(xs[i], ysTension[i], radio, paintPuntoTension);
        }
    }

    private float yParaValor(float valor, float topPad, float altoUtil) {
        float clamped = Math.max(1f, Math.min(5f, valor));
        float proporcion = (clamped - 1f) / 4f;
        return topPad + altoUtil - (proporcion * altoUtil);
    }
}