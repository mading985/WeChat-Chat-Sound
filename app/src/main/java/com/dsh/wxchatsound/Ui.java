package com.dsh.wxchatsound;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.LinearLayout;
import android.widget.TextView;

final class Ui {
    static final int TEXT = Color.parseColor("#F4F8FF");
    static final int MUTED = Color.parseColor("#A9BCDA");
    static final int ACCENT = Color.parseColor("#7FDBFF");

    private Ui() {}

    static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    static Typeface bold() {
        return Typeface.create("sans-serif", Typeface.BOLD);
    }

    static Typeface medium() {
        return Typeface.create("sans-serif-medium", Typeface.NORMAL);
    }

    static GradientDrawable glass(Context c, float radiusDp) {
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.argb(52, 255, 255, 255), Color.argb(14, 255, 255, 255)});
        d.setCornerRadius(dp(c, radiusDp));
        d.setStroke(Math.max(1, dp(c, 1)), Color.argb(64, 255, 255, 255));
        return d;
    }

    static GradientDrawable glassSoft(Context c, float radiusDp) {
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.argb(30, 255, 255, 255), Color.argb(8, 255, 255, 255)});
        d.setCornerRadius(dp(c, radiusDp));
        d.setStroke(Math.max(1, dp(c, 1)), Color.argb(36, 255, 255, 255));
        return d;
    }

    static GradientDrawable pill(Context c, int color, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(color);
        d.setCornerRadius(dp(c, 1000));
        d.setStroke(Math.max(1, dp(c, 1)), strokeColor);
        return d;
    }

    static GradientDrawable playButton(Context c) {
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#66DEFF"), Color.parseColor("#5F73FF")});
        d.setShape(GradientDrawable.OVAL);
        d.setStroke(Math.max(1, dp(c, 1)), Color.argb(110, 255, 255, 255));
        return d;
    }

    static GradientDrawable circle(Context c, int color, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(color);
        d.setStroke(Math.max(1, dp(c, 1)), strokeColor);
        return d;
    }

    static LinearLayout glassCard(Context c, float radiusDp) {
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(glass(c, radiusDp));
        card.setElevation(dp(c, 7));
        card.setPadding(dp(c, 18), dp(c, 18), dp(c, 18), dp(c, 18));
        return card;
    }

    static TextView text(Context c, String value, float sp, int color, boolean strong) {
        TextView tv = new TextView(c);
        tv.setText(value);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        tv.setTypeface(strong ? bold() : medium());
        tv.setIncludeFontPadding(false);
        return tv;
    }

    static View spacer(Context c, float dp) {
        View v = new View(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(c, dp)));
        return v;
    }

    static LinearLayout.LayoutParams matchWrap(Context c, float topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(c, topDp);
        return lp;
    }

    static int statusBarHeight(Context c) {
        int id = c.getResources().getIdentifier("status_bar_height", "dimen", "android");
        return id > 0 ? c.getResources().getDimensionPixelSize(id) : dp(c, 24);
    }

    static void setupWindow(Activity activity) {
        Window w = activity.getWindow();
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.parseColor("#091326"));
        w.setNavigationBarDividerColor(Color.TRANSPARENT);
        w.getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController c = w.getInsetsController();
            if (c != null) {
                c.setSystemBarsAppearance(0, WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
            }
        }
    }
}
