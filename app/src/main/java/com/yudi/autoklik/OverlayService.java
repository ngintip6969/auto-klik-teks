package com.yudi.autoklik;

import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

/**
 * Panel mengambang di atas aplikasi lain.
 * Tombolnya: ON/OFF auto klik, dan buka pengaturan teks target.
 * Panel bisa digeser dengan menyentuh dan menahan area tombol ON/OFF.
 */
public class OverlayService extends Service {

    private WindowManager wm;
    private View panel;
    private WindowManager.LayoutParams params;

    @Override
    public IBinder onBind(Intent intent) { return null; }

    @Override
    public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(0xCC111827);
        layout.setPadding(16, 16, 16, 16);

        Button onOff = new Button(this);
        onOff.setText(Pengaturan.aktif(this) ? "Auto Klik: ON" : "Auto Klik: OFF");
        onOff.setOnClickListener(v -> {
            boolean baru = !Pengaturan.aktif(this);
            Pengaturan.setAktif(this, baru);
            onOff.setText(baru ? "Auto Klik: ON" : "Auto Klik: OFF");
            Toast.makeText(this,
                    baru ? "Mencari tulisan: " + Pengaturan.teksTarget(this) : "Auto klik berhenti",
                    Toast.LENGTH_SHORT).show();
        });
        layout.addView(onOff);

        Button atur = new Button(this);
        atur.setText("Atur Teks");
        atur.setOnClickListener(v -> {
            Intent i = new Intent(this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        });
        layout.addView(atur);

        Button tutup = new Button(this);
        tutup.setText("Tutup Panel");
        tutup.setOnClickListener(v -> stopSelf());
        layout.addView(tutup);

        params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 24;
        params.y = 240;

        // Geser panel dengan menyentuh area kosongnya
        layout.setOnTouchListener(new View.OnTouchListener() {
            private int awalX, awalY;
            private float sentuhX, sentuhY;
            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        awalX = params.x; awalY = params.y;
                        sentuhX = e.getRawX(); sentuhY = e.getRawY();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        params.x = awalX + (int) (e.getRawX() - sentuhX);
                        params.y = awalY + (int) (e.getRawY() - sentuhY);
                        wm.updateViewLayout(panel, params);
                        return true;
                }
                return false;
            }
        });

        panel = layout;
        wm.addView(panel, params);
    }

    @Override
    public void onDestroy() {
        if (panel != null) wm.removeView(panel);
        super.onDestroy();
    }
}
