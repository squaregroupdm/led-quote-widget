package com.ledquote.widget;

import android.content.Context;
import android.content.SharedPreferences;

/** The saved look of one widget. Widget id 0 holds the defaults for new widgets. */
final class Cfg {
    static final int DEFAULT_COLOR = 0xFF39FF14;

    String text;
    int color;
    boolean glow;
    boolean bg;
    boolean auto;
    int size;

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("led", Context.MODE_PRIVATE);
    }

    static Cfg load(Context c, int id) {
        SharedPreferences p = prefs(c);
        String k = "_" + id;
        if (!p.contains("text" + k)) {
            k = "_0";
        }
        Cfg f = new Cfg();
        f.text = p.getString("text" + k, c.getString(R.string.default_quote));
        f.color = p.getInt("color" + k, DEFAULT_COLOR);
        f.glow = p.getBoolean("glow" + k, true);
        f.bg = p.getBoolean("bg" + k, true);
        f.auto = p.getBoolean("auto" + k, true);
        f.size = p.getInt("size" + k, 40);
        return f;
    }

    void save(Context c, int id) {
        String k = "_" + id;
        prefs(c).edit()
                .putString("text" + k, text)
                .putInt("color" + k, color)
                .putBoolean("glow" + k, glow)
                .putBoolean("bg" + k, bg)
                .putBoolean("auto" + k, auto)
                .putInt("size" + k, size)
                .apply();
    }

    static void delete(Context c, int id) {
        String k = "_" + id;
        prefs(c).edit()
                .remove("text" + k)
                .remove("color" + k)
                .remove("glow" + k)
                .remove("bg" + k)
                .remove("auto" + k)
                .remove("size" + k)
                .apply();
    }
}
