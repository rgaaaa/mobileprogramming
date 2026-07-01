package com.aryansyahalgiffari.performancetrack.ui.profile;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

public class WaveGraphView extends View {

    private Paint paintLine;
    private Path pathLine;

    public WaveGraphView(Context context) {
        super(context);
        init();
    }

    public WaveGraphView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paintLine = new Paint();
        paintLine.setAntiAlias(true);
        paintLine.setStyle(Paint.Style.STROKE);
        paintLine.setStrokeWidth(6f);

        pathLine = new Path();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        // FIXED: Ditambahkan 0xFF di depan kode hex agar terbaca sebagai warna INT yang valid oleh Java
        Shader shader = new LinearGradient(0, 0, w, 0,
                new int[]{0xFF6A5AE0, 0xFF3494E6, 0xFF00C9FF}, null, Shader.TileMode.CLAMP);
        paintLine.setShader(shader);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();

        pathLine.reset();
        // Titik Awal Koordinat Gelombang
        pathLine.moveTo(0, height * 0.6f);

        // Menggambar kurva gelombang halus (Bezier Curve) meniru mockup profil.png
        pathLine.cubicTo(width * 0.25f, height * 0.2f, width * 0.35f, height * 0.9f, width * 0.5f, height * 0.5f);
        pathLine.cubicTo(width * 0.65f, height * 0.1f, width * 0.8f, height * 0.8f, width, height * 0.4f);

        canvas.drawPath(pathLine, paintLine);
    }
}