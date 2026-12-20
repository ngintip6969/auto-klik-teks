package com.yudi.autoklik;

import android.content.Context;
import android.content.SharedPreferences;

/** Menyimpan pengaturan: aktif/tidak, teks target, dan jeda klik. */
public class Pengaturan {
    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("pengaturan", Context.MODE_PRIVATE);
    }
    public static boolean aktif(Context c) {
        return prefs(c).getBoolean("aktif", false);
    }
    public static void setAktif(Context c, boolean v) {
        prefs(c).edit().putBoolean("aktif", v).apply();
    }
    public static String teksTarget(Context c) {
        return prefs(c).getString("teks", "Kirim pesan");
    }
    public static void setTeksTarget(Context c, String v) {
        prefs(c).edit().putString("teks", v).apply();
    }
    public static int jedaDetik(Context c) {
        return prefs(c).getInt("jeda", 3);
    }
    public static void setJedaDetik(Context c, int v) {
        prefs(c).edit().putInt("jeda", Math.max(1, v)).apply();
    }
    // Mode: "teks", "titik", atau "gambar"
    public static String mode(Context c) {
        return prefs(c).getString("mode", "teks");
    }
    public static void setMode(Context c, String v) {
        prefs(c).edit().putString("mode", v).apply();
    }
    public static int titikX(Context c) { return prefs(c).getInt("titikX", 500); }
    public static int titikY(Context c) { return prefs(c).getInt("titikY", 1000); }
    public static void setTitik(Context c, int x, int y) {
        prefs(c).edit().putInt("titikX", x).putInt("titikY", y).apply();
    }
    public static String templatePath(Context c) {
        return prefs(c).getString("template", "");
    }
    public static void setTemplatePath(Context c, String v) {
        prefs(c).edit().putString("template", v).apply();
    }
}
