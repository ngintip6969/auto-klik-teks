package com.yudi.autoklik;

import android.graphics.Bitmap;
import android.graphics.Point;

/**
 * Mencari gambar contoh (template) di dalam tangkapan layar.
 * Cara: kedua gambar diperkecil dan diubah jadi abu-abu, lalu
 * dibandingkan piksel demi piksel. Posisi dengan perbedaan
 * terkecil dianggap lokasi gambar, bila cukup mirip.
 */
public class PencariGambar {

    /** Kembalikan titik tengah gambar bila ditemukan, atau null. */
    public static Point cari(Bitmap layar, Bitmap template) {
        if (layar == null || template == null) return null;

        int skala = 4; // perkecil 4x supaya cepat
        Bitmap l = Bitmap.createScaledBitmap(layar,
                Math.max(1, layar.getWidth() / skala),
                Math.max(1, layar.getHeight() / skala), true);
        Bitmap t = Bitmap.createScaledBitmap(template,
                Math.max(1, template.getWidth() / skala),
                Math.max(1, template.getHeight() / skala), true);

        int lw = l.getWidth(), lh = l.getHeight();
        int tw = t.getWidth(), th = t.getHeight();
        if (tw >= lw || th >= lh) return null;

        int[] pikselLayar = new int[lw * lh];
        int[] pikselTemplate = new int[tw * th];
        l.getPixels(pikselLayar, 0, lw, 0, 0, lw, lh);
        t.getPixels(pikselTemplate, 0, tw, 0, 0, tw, th);

        // Ubah jadi abu-abu (0-255)
        int[] abuLayar = new int[pikselLayar.length];
        int[] abuTemplate = new int[pikselTemplate.length];
        for (int i = 0; i < pikselLayar.length; i++) abuLayar[i] = abu(pikselLayar[i]);
        for (int i = 0; i < pikselTemplate.length; i++) abuTemplate[i] = abu(pikselTemplate[i]);

        long terbaik = Long.MAX_VALUE;
        int terbaikX = -1, terbaikY = -1;
        int langkah = 2; // lompat 2 piksel supaya lebih cepat

        for (int y = 0; y <= lh - th; y += langkah) {
            for (int x = 0; x <= lw - tw; x += langkah) {
                long beda = 0;
                for (int ty = 0; ty < th; ty += 2) {
                    int barisLayar = (y + ty) * lw + x;
                    int barisTemplate = ty * tw;
                    for (int tx = 0; tx < tw; tx += 2) {
                        beda += Math.abs(abuLayar[barisLayar + tx] - abuTemplate[barisTemplate + tx]);
                    }
                }
                if (beda < terbaik) {
                    terbaik = beda;
                    terbaikX = x;
                    terbaikY = y;
                }
            }
        }

        if (terbaikX < 0) return null;

        // Rata-rata perbedaan per piksel contoh; di atas 40 dianggap tidak mirip
        long jumlahSampel = (long) ((tw + 1) / 2) * ((th + 1) / 2);
        long rataRata = terbaik / Math.max(1, jumlahSampel);
        if (rataRata > 40) return null;

        return new Point((terbaikX + tw / 2) * skala, (terbaikY + th / 2) * skala);
    }

    private static int abu(int warna) {
        int r = (warna >> 16) & 0xFF;
        int g = (warna >> 8) & 0xFF;
        int b = warna & 0xFF;
        return (r + g + b) / 3;
    }
}
