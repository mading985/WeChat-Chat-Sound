package com.dsh.wxchatsound;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;

public class LiquidBackgroundView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public LiquidBackgroundView(Context c) {
        super(c);
        setBackgroundColor(Color.TRANSPARENT);
    }

    @Override protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        paint.setShader(new LinearGradient(0, 0, w, h,
                new int[]{0xFF061326, 0xFF0A2038, 0xFF111B3D, 0xFF1D1E4B},
                new float[]{0f, 0.34f, 0.7f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);

        glow(canvas, w * 0.08f, h * 0.11f, w * 0.78f, Color.argb(86, 54, 205, 255));
        glow(canvas, w * 0.98f, h * 0.14f, w * 0.52f, Color.argb(80, 112, 92, 255));
        glow(canvas, w * 0.90f, h * 0.83f, w * 0.72f, Color.argb(66, 36, 214, 196));
        glow(canvas, w * 0.02f, h * 0.78f, w * 0.55f, Color.argb(50, 84, 78, 255));

        Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(Ui.dp(getContext(), 1));
        ring.setColor(Color.argb(24, 255, 255, 255));
        canvas.drawCircle(w * 0.88f, h * 0.12f, w * 0.46f, ring);
        ring.setColor(Color.argb(16, 255, 255, 255));
        canvas.drawCircle(w * 0.08f, h * 0.62f, w * 0.34f, ring);
    }

    private void glow(Canvas canvas, float cx, float cy, float radius, int color) {
        int r = Color.red(color);
        int g = Color.green(color);
        int b = Color.blue(color);
        paint.setShader(new RadialGradient(cx, cy, radius,
                new int[]{Color.argb(Color.alpha(color), r, g, b), Color.argb(0, r, g, b)},
                null, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, radius, paint);
    }
}
