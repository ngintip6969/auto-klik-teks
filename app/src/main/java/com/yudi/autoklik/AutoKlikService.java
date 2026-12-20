package com.yudi.autoklik;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.HardwareBuffer;
import android.graphics.Path;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Display;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Toast;

import java.util.List;
import java.util.concurrent.Executors;

/**
 * Tiga mode auto klik:
 * 1. teks   - cari tulisan target di layar, klik.
 * 2. titik  - klik koordinat X,Y yang dipilih, berulang tiap jeda.
 * 3. gambar - ambil tangkapan layar, cari gambar contoh, klik tengahnya.
 */
public class AutoKlikService extends AccessibilityService {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private long terakhirKlik = 0;
    private boolean jalan = false;

    private final Runnable putaran = new Runnable() {
        @Override
        public void run() {
            if (!Pengaturan.aktif(AutoKlikService.this)) { jalan = false; return; }
            String mode = Pengaturan.mode(AutoKlikService.this);
            if ("titik".equals(mode)) {
                klikDi(Pengaturan.titikX(AutoKlikService.this),
                       Pengaturan.titikY(AutoKlikService.this));
            } else if ("gambar".equals(mode)) {
                cariGambarLaluKlik();
            }
            handler.postDelayed(this, Pengaturan.jedaDetik(AutoKlikService.this) * 1000L);
        }
    };

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (!Pengaturan.aktif(this)) return;
        String mode = Pengaturan.mode(this);

        if ("titik".equals(mode) || "gambar".equals(mode)) {
            if (!jalan) { jalan = true; handler.post(putaran); }
            return;
        }

        // Mode teks
        String target = Pengaturan.teksTarget(this);
        long jedaMs = Pengaturan.jedaDetik(this) * 1000L;
        long sekarang = System.currentTimeMillis();
        if (sekarang - terakhirKlik < jedaMs) return;

        AccessibilityNodeInfo akar = getRootInActiveWindow();
        if (akar == null) return;
        List<AccessibilityNodeInfo> hasil = akar.findAccessibilityNodeInfosByText(target);
        for (AccessibilityNodeInfo node : hasil) {
            if (node.isVisibleToUser()) {
                Rect batas = new Rect();
                node.getBoundsInScreen(batas);
                if (!batas.isEmpty()) {
                    terakhirKlik = sekarang;
                    klikDi(batas.centerX(), batas.centerY());
                    Toast.makeText(this, "Klik: " + target, Toast.LENGTH_SHORT).show();
                    break;
                }
            }
        }
        akar.recycle();
    }

    private void cariGambarLaluKlik() {
        if (Build.VERSION.SDK_INT < 30) {
            Toast.makeText(this, "Mode gambar butuh Android 11 ke atas", Toast.LENGTH_SHORT).show();
            return;
        }
        String path = Pengaturan.templatePath(this);
        if (path.isEmpty()) return;
        Bitmap template = BitmapFactory.decodeFile(path);
        if (template == null) return;

        takeScreenshot(Display.DEFAULT_DISPLAY, Executors.newSingleThreadExecutor(),
                new TakeScreenshotCallback() {
                    @Override
                    public void onSuccess(ScreenshotResult hasil) {
                        HardwareBuffer buffer = hasil.getHardwareBuffer();
                        Bitmap layar = Bitmap.wrapHardwareBuffer(buffer, hasil.getColorSpace());
                        if (layar != null) {
                            Bitmap salinan = layar.copy(Bitmap.Config.ARGB_8888, false);
                            Point titik = PencariGambar.cari(salinan, template);
                            if (titik != null) {
                                handler.post(() -> {
                                    klikDi(titik.x, titik.y);
                                    Toast.makeText(AutoKlikService.this,
                                            "Gambar ditemukan, diklik", Toast.LENGTH_SHORT).show();
                                });
                            }
                        }
                        buffer.close();
                    }
                    @Override
                    public void onFailure(int kode) {
                        // tangkapan layar gagal, coba lagi di putaran berikutnya
                    }
                });
    }

    private void klikDi(int x, int y) {
        Path jalur = new Path();
        jalur.moveTo(x, y);
        GestureDescription gestur = new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(jalur, 0, 60))
                .build();
        dispatchGesture(gestur, null, null);
    }

    @Override
    public void onInterrupt() {}

    @Override
    protected void onServiceConnected() {
        Toast.makeText(this, "Auto Klik aktif", Toast.LENGTH_SHORT).show();
    }
}
