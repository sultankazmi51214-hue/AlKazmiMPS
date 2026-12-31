package com.alkazmi.mps;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class SplashActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable next = () -> {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    };

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        float d = getResources().getDisplayMetrics().density;
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setBackgroundColor(getColor(R.color.green));
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_logo);
        box.addView(logo, new LinearLayout.LayoutParams((int) (180 * d), (int) (180 * d)));
        box.addView(text("Al-Kazmi MPS", 28));
        box.addView(text("الکاظمی معشوق اللہ پوترہ سادات", 18));
        box.setAlpha(0f);
        setContentView(box);
        box.animate().alpha(1f).setDuration(700);
        handler.postDelayed(next, 1600);
    }

    private TextView text(String s, int size) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(getColor(R.color.gold));
        t.setGravity(Gravity.CENTER);
        t.setPadding(24, 12, 24, 12);
        return t;
    }

    @Override protected void onDestroy() {
        handler.removeCallbacks(next);
        super.onDestroy();
    }
}
