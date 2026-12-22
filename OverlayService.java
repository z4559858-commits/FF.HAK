package com.xneon.ffxmod;

import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OverlayService extends Service {
    private WindowManager wm;
    private View root;
    private FridaRunner runner;

    @Override
    public IBinder onBind(Intent i) { return null; }

    @Override
    public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        runner = new FridaRunner(this);

        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setBackgroundColor(0xCC000000);
        ll.setPadding(20, 20, 20, 20);

        TextView title = new TextView(this);
        title.setText("FF Xmod Menu");
        title.setTextColor(0xFF00FF41);
        title.setTextSize(14);
        ll.addView(title);

        addBtn(ll, "Xmod ON",   () -> runner.run("xmod", true));
        addBtn(ll, "ESP ON",    () -> runner.run("esp", true));
        addBtn(ll, "FLY ON",    () -> runner.run("fly", true));
        addBtn(ll, "WALL ON",   () -> runner.run("wallhack", true));
        addBtn(ll, "AIM ON",    () -> runner.run("aimbot", true));
        addBtn(ll, "ALL OFF",   () -> runner.run("off", false));
        addBtn(ll, "CLOSE",     () -> stopSelf());

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.x = 50; lp.y = 200;

        root = ll;
        wm.addView(root, lp);

        root.setOnTouchListener(new View.OnTouchListener() {
            int ix, iy; float tx, ty;
            @Override public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        ix = lp.x; iy = lp.y; tx = e.getRawX(); ty = e.getRawY();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        lp.x = ix + (int)(e.getRawX() - tx);
                        lp.y = iy + (int)(e.getRawY() - ty);
                        wm.updateViewLayout(v, lp);
                        return true;
                }
                return false;
            }
        });
    }

    private void addBtn(LinearLayout parent, String text, Runnable onClick) {
        Button b = new Button(this);
        b.setText(text);
        b.setOnClickListener(v -> new Thread(onClick).start());
        parent.addView(b);
    }

    @Override
    public void onDestroy() {
        if (root != null) wm.removeView(root);
        super.onDestroy();
    }
}
