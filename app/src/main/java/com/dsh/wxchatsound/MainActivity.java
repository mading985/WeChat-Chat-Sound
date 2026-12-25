package com.dsh.wxchatsound;

import android.app.Activity;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.InputStream;

public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(64, 100, 64, 64);

        TextView tv = new TextView(this);
        tv.setTextSize(15f);
        tv.setGravity(Gravity.TOP | Gravity.START);
        tv.setText("微信聊天提示音（iOS）\n"
            + "作者：酷安 @一个马丁\n\n"
            + "作用：正在微信聊天界面时，对方发来消息播放 ReceivedMessage，自己发出消息播放 SentMessage。\n\n"
            + "声音走媒体音量（不是通知音量），先把媒体音量调大。\n\n"
            + "启用：\n"
            + "1. 安装 LSPosed/Vector（libxposed API 101）\n"
            + "2. 在框架里启用本模块，作用域勾选 微信（com.tencent.mm）\n"
            + "3. 强制停止微信后重新打开\n\n"
            + "只在聊天界面且微信在前台时生效；后台通知仍用系统通知音。\n"
            + "排查日志看 LSPosed 里 tag Hos4WxChat。\n");

        Button b1 = new Button(this);
        b1.setText("试听：收到消息（ReceivedMessage）");
        b1.setOnClickListener(new android.view.View.OnClickListener() {
            @Override public void onClick(android.view.View v) { SoundPlayer.playReceived(MainActivity.this); }
        });

        Button b2 = new Button(this);
        b2.setText("试听：发出消息（SentMessage）");
        b2.setOnClickListener(new android.view.View.OnClickListener() {
            @Override public void onClick(android.view.View v) { SoundPlayer.playSent(MainActivity.this); }
        });

        ll.addView(tv);
        ll.addView(b1);
        ll.addView(b2);

        TextView thanks = new TextView(this);
        thanks.setTextSize(15f);
        thanks.setPadding(0, 48, 0, 8);
        thanks.setText("赞赏支持（感谢支持）");
        ll.addView(thanks);

        addQr(ll, "支付宝赞赏码", "alipay_reward.jpg");
        addQr(ll, "微信赞赏码", "wechat_reward.png");

        scroll.addView(ll);
        setContentView(scroll);
    }

    private void addQr(LinearLayout parent, String label, String asset) {
        TextView title = new TextView(this);
        title.setTextSize(14f);
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        title.setPadding(0, 20, 0, 4);
        title.setText(label);
        parent.addView(title);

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
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = 24;
        parent.addView(image, lp);
    }
}
