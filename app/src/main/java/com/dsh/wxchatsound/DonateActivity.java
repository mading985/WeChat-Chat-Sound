package com.dsh.wxchatsound;

import android.app.Activity;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.InputStream;

public class DonateActivity extends Activity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.setupWindow(this);

        FrameLayout root = new FrameLayout(this);
        root.addView(new LiquidBackgroundView(this),
                new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int side = Ui.dp(this, 22);
        content.setPadding(side, Ui.statusBarHeight(this) + Ui.dp(this, 18), side, Ui.dp(this, 30));

        // Top bar
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView back = Ui.text(this, "‹", 26, Ui.TEXT, false);
        back.setGravity(Gravity.CENTER);
        back.setBackground(Ui.circle(this, Color.argb(26, 255, 255, 255),
                Color.argb(60, 255, 255, 255)));
        int backSize = Ui.dp(this, 42);
        LinearLayout.LayoutParams backLp = new LinearLayout.LayoutParams(backSize, backSize);
        backLp.rightMargin = Ui.dp(this, 12);
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        top.addView(back, backLp);

        TextView pageTitle = Ui.text(this, "支持作者", 22, Ui.TEXT, true);
        top.addView(pageTitle, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        content.addView(top);

        TextView intro = Ui.text(this, "如果它让你的聊天更顺耳，可以请我喝一杯。", 13, Ui.MUTED, false);
        intro.setLineSpacing(0, 1.35f);
        content.addView(intro, Ui.matchWrap(this, 16));

        addQr(content, "支付宝", "alipay_reward.jpg");
        addQr(content, "微信", "wechat_reward.png");

        TextView thanks = Ui.text(this, "感谢你的支持 · 酷安 @一个马丁", 12,
                Color.argb(150, 169, 188, 218), false);
        thanks.setGravity(Gravity.CENTER_HORIZONTAL);
        content.addView(thanks, Ui.matchWrap(this, 8));

        scroll.addView(content);
        root.addView(scroll, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(root);
    }

    private void addQr(LinearLayout parent, String label, String asset) {
        LinearLayout card = Ui.glassCard(this, 26);
        TextView title = Ui.text(this, label, 15, Ui.TEXT, true);
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        card.addView(title);

        ImageView image = new ImageView(this);
        image.setAdjustViewBounds(true);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        try {
            InputStream in = getAssets().open(asset);
            try {
                image.setImageBitmap(BitmapFactory.decodeStream(in));
            } finally {
                in.close();
            }
        } catch (Throwable ignored) {
            title.setText(label + "（图片缺失）");
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 290));
        lp.topMargin = Ui.dp(this, 10);
        card.addView(image, lp);
        parent.addView(card, Ui.matchWrap(this, 16));
    }
}
