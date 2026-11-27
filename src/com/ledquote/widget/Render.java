package com.ledquote.widget;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;

/** Draws the quote as glowing LED dots into a picture the widget can show. */
final class Render {
    private static final float MAX_PIXELS = 1400000f;
    private static Typeface font;

    private Render() {
    }

    private static Typeface font(Context c) {
        if (font == null) {
            try {
                font = Typeface.createFromAsset(c.getAssets(), "led.ttf");
            } catch (RuntimeException e) {
                font = Typeface.MONOSPACE;
            }
        }
        return font;
    }

    private static StaticLayout layout(CharSequence t, TextPaint tp, int w) {
        return StaticLayout.Builder.obtain(t, 0, t.length(), tp, w)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(0f, 1.12f)
                .setIncludePad(false)
                .build();
    }

    /** Largest text size (in pixels) at which the whole quote fits the box without splitting a word. */
    private static float fit(String text, TextPaint tp, int w, int h) {
        String[] words = text.split("\\s+");
        float lo = 4f;
        float hi = Math.max(8f, h);
        for (int i = 0; i < 18; i++) {
            float mid = (lo + hi) / 2f;
            tp.setTextSize(mid);
            boolean ok = true;
            for (String s : words) {
                if (tp.measureText(s) > w) {
                    ok = false;
                    break;
                }
            }
            if (ok) {
                ok = layout(text, tp, w).getHeight() <= h;
            }
            if (ok) {
                lo = mid;
            } else {
                hi = mid;
            }
        }
        return lo;
    }

    static Bitmap render(Context c, Cfg cfg, int wPx, int hPx) {
        wPx = Math.max(wPx, 60);
        hPx = Math.max(hPx, 40);
        float area = (float) wPx * (float) hPx;
        if (area > MAX_PIXELS) {
            float s = (float) Math.sqrt(MAX_PIXELS / area);
            wPx = Math.max(60, Math.round(wPx * s));
            hPx = Math.max(40, Math.round(hPx * s));
        }
        float d = c.getResources().getDisplayMetrics().density;

        Bitmap bmp = Bitmap.createBitmap(wPx, hPx, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(bmp);

        if (cfg.bg) {
            Paint bp = new Paint(Paint.ANTI_ALIAS_FLAG);
            bp.setColor(0xFF050505);
            float r = Math.min(22f * d, Math.min(wPx, hPx) / 2f);
            cv.drawRoundRect(new RectF(0f, 0f, wPx, hPx), r, r, bp);
        }

        float pad = Math.min(wPx, hPx) * 0.10f;
        int availW = Math.max(10, Math.round(wPx - 2f * pad));
        int availH = Math.max(10, Math.round(hPx - 2f * pad));

        String text = cfg.text == null ? "" : cfg.text.trim();
        if (text.length() == 0) {
            text = " ";
        }

        TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        tp.setTypeface(font(c));
        tp.setColor(cfg.color);

        float size;
        if (cfg.auto) {
            size = fit(text, tp, availW, availH);
        } else {
            size = (10f + cfg.size * 1.1f) * d;
        }
        tp.setTextSize(size);

        StaticLayout crisp = layout(text, tp, availW);
        float top = pad + Math.max(0f, (availH - crisp.getHeight()) / 2f);

        cv.save();
        cv.clipRect(0f, 0f, wPx, hPx);
        cv.translate(pad, top);
        if (cfg.glow) {
            TextPaint gp = new TextPaint(tp);
            gp.setMaskFilter(new BlurMaskFilter(Math.max(1f, size * 0.16f), BlurMaskFilter.Blur.NORMAL));
            gp.setAlpha(175);
            layout(text, gp, availW).draw(cv);
        }
        crisp.draw(cv);
        cv.restore();
        return bmp;
    }
}
