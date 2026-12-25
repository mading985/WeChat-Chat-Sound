package com.dsh.wxchatsound;

import android.app.Activity;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.InputStream;

public class MainActivity extends Activity {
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
        content.setPadding(side, Ui.statusBarHeight(this) + Ui.dp(this, 18), side, Ui.dp(this, 28));

        // Header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        ImageView icon = new ImageView(this);
        loadAsset(icon, "icon.png");
        int iconSize = Ui.dp(this, 58);
        header.addView(icon, new LinearLayout.LayoutParams(iconSize, iconSize));

        LinearLayout titleBox = new LinearLayout(this);
        titleBox.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams titleBoxLp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        titleBoxLp.leftMargin = Ui.dp(this, 13);

        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = Ui.text(this, "微信聊天提示音", 23, Ui.TEXT, true);
        titleRow.addView(title);
        TextView badge = Ui.text(this, "LSPosed", 10, Ui.ACCENT, true);
        badge.setBackground(Ui.pill(this, Color.argb(32, 127, 219, 255),
                Color.argb(70, 127, 219, 255)));
        badge.setPadding(Ui.dp(this, 9), Ui.dp(this, 4), Ui.dp(this, 9), Ui.dp(this, 4));
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        badgeLp.leftMargin = Ui.dp(this, 8);
        titleRow.addView(badge, badgeLp);
        titleBox.addView(titleRow);

        TextView subtitle = Ui.text(this, "iOS 27 · 微信 8.0.80", 12, Ui.MUTED, false);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = Ui.dp(this, 5);
        titleBox.addView(subtitle, subLp);
        header.addView(titleBox, titleBoxLp);
        content.addView(header);

        // Hero
        TextView hero = Ui.text(this, "让聊天，也有 iOS 的声音", 21, Ui.TEXT, true);
        content.addView(hero, Ui.matchWrap(this, 28));
        TextView desc = Ui.text(this,
                "在微信聊天界面收到或发出消息时，播放 iOS 的提示音。声音跟随媒体音量，通知音量为 0 也不影响。",
                13, Ui.MUTED, false);
        desc.setLineSpacing(0, 1.35f);
        content.addView(desc, Ui.matchWrap(this, 9));

        // Sound cards
        addSoundCard(content, "收到消息", "ReceivedMessage · 对方发来消息", false);
        addSoundCard(content, "发出消息", "SentMessage · 自己发出消息", true);

        // Setup
        LinearLayout setup = Ui.glassCard(this, 26);
        setup.addView(sectionTitle("启用方式"));
        addStep(setup, "1", "在 LSPosed 中启用本模块");
        addStep(setup, "2", "作用域勾选 微信（com.tencent.mm）");
        addStep(setup, "3", "强制停止微信后重新打开");
        content.addView(setup, Ui.matchWrap(this, 18));

        // Tip
        LinearLayout tip = new LinearLayout(this);
        tip.setOrientation(LinearLayout.VERTICAL);
        tip.setBackground(Ui.glassSoft(this, 22));
        tip.setPadding(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 14));
        TextView tipTitle = Ui.text(this, "小提示", 12, Ui.ACCENT, true);
        TextView tipText = Ui.text(this,
                "声音走媒体音量。把媒体音量调大即可；通知音量为 0 不会影响播放。",
                12, Ui.MUTED, false);
        tipText.setLineSpacing(0, 1.3f);
        tip.addView(tipTitle);
        LinearLayout.LayoutParams tipLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        tipLp.topMargin = Ui.dp(this, 6);
        tip.addView(tipText, tipLp);
        content.addView(tip, Ui.matchWrap(this, 12));

        // Footer
        LinearLayout footer = new LinearLayout(this);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        TextView author = Ui.text(this, "作者：酷安 @一个马丁", 12, Ui.MUTED, false);
        footer.addView(author, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView support = Ui.text(this, "支持作者 →", 12, Ui.TEXT, true);
        support.setBackground(Ui.pill(this, Color.argb(30, 127, 219, 255),
                Color.argb(76, 127, 219, 255)));
        support.setPadding(Ui.dp(this, 14), Ui.dp(this, 8), Ui.dp(this, 14), Ui.dp(this, 8));
        support.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, DonateActivity.class));
            }
        });
        footer.addView(support);
        content.addView(footer, Ui.matchWrap(this, 24));

        TextView github = Ui.text(this, "★  GitHub 点个 Star", 12, Ui.TEXT, true);
        github.setGravity(Gravity.CENTER);
        github.setBackground(Ui.pill(this, Color.argb(30, 255, 255, 255),
                Color.argb(76, 255, 255, 255)));
        github.setPadding(Ui.dp(this, 14), Ui.dp(this, 9), Ui.dp(this, 14), Ui.dp(this, 9));
        github.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://github.com/mading985/WeChat-Chat-Sound")));
                } catch (Throwable ignored) {
                }
            }
        });
        content.addView(github, Ui.matchWrap(this, 12));

        TextView version = Ui.text(this, "v1.5 · 点击卡片可试听", 10, Color.argb(130, 169, 188, 218), false);
        content.addView(version, Ui.matchWrap(this, 14));

        scroll.addView(content);
        root.addView(scroll, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(root);
    }

    private void addSoundCard(LinearLayout parent, String titleText, String subText, final boolean sent) {
        LinearLayout card = Ui.glassCard(this, 26);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(Ui.text(this, titleText, 17, Ui.TEXT, true));
        TextView sub = Ui.text(this, subText, 12, Ui.MUTED, false);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = Ui.dp(this, 5);
        texts.addView(sub, subLp);
        card.addView(texts, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        final TextView play = new TextView(this);
        play.setText("▶\uFE0E");
        play.setTextSize(17);
        play.setTextColor(Color.WHITE);
        play.setGravity(Gravity.CENTER);
        play.setTypeface(Ui.bold());
        play.setBackground(Ui.playButton(this));
        int size = Ui.dp(this, 48);
        LinearLayout.LayoutParams playLp = new LinearLayout.LayoutParams(size, size);
        playLp.leftMargin = Ui.dp(this, 8);
        card.addView(play, playLp);

        View.OnClickListener click = new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (sent) SoundPlayer.playSent(MainActivity.this);
                else SoundPlayer.playReceived(MainActivity.this);
            }
        };
        card.setOnClickListener(click);
        play.setOnClickListener(click);
        parent.addView(card, Ui.matchWrap(this, 16));
    }

    private TextView sectionTitle(String value) {
        TextView tv = Ui.text(this, value, 14, Ui.TEXT, true);
        tv.setPadding(0, 0, 0, Ui.dp(this, 4));
        return tv;
    }

    private void addStep(LinearLayout parent, String number, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = Ui.dp(this, 11);

        TextView num = Ui.text(this, number, 10, Ui.TEXT, true);
        num.setGravity(Gravity.CENTER);
        num.setBackground(Ui.circle(this, Color.argb(34, 127, 219, 255),
                Color.argb(70, 127, 219, 255)));
        int s = Ui.dp(this, 23);
        LinearLayout.LayoutParams numLp = new LinearLayout.LayoutParams(s, s);
        numLp.rightMargin = Ui.dp(this, 10);
        row.addView(num, numLp);

        TextView text = Ui.text(this, value, 13, Ui.MUTED, false);
        row.addView(text, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        parent.addView(row, rowLp);
    }

    private void loadAsset(ImageView view, String name) {
        try {
            InputStream in = getAssets().open(name);
            try {
                view.setImageBitmap(BitmapFactory.decodeStream(in));
            } finally {
                in.close();
            }
        } catch (Throwable ignored) {
        }
    }
}
