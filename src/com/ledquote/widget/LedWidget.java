package com.ledquote.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.widget.RemoteViews;

/** The home screen widget. Redraws itself whenever it is added, resized or edited. */
public class LedWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) {
            update(c, m, id);
        }
    }

    @Override
    public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle newOptions) {
        update(c, m, id);
    }

    @Override
    public void onDeleted(Context c, int[] ids) {
        for (int id : ids) {
            Cfg.delete(c, id);
        }
    }

    /** Current size of a widget in pixels. Falls back to a 4x2 shape when unknown. */
    static int[] sizePx(Context c, AppWidgetManager m, int id) {
        float d = c.getResources().getDisplayMetrics().density;
        int wDp = 320;
        int hDp = 150;
        if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
            Bundle o = m.getAppWidgetOptions(id);
            if (o != null) {
                boolean land = c.getResources().getConfiguration().orientation
                        == Configuration.ORIENTATION_LANDSCAPE;
                int w = o.getInt(land ? AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH
                        : AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
                int h = o.getInt(land ? AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT
                        : AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
                if (w > 0 && h > 0) {
                    wDp = w;
                    hDp = h;
                }
            }
        }
        return new int[] {Math.round(wDp * d), Math.round(hDp * d)};
    }

    static void update(Context c, AppWidgetManager m, int id) {
        int[] wh = sizePx(c, m, id);
        Bitmap bmp = Render.render(c, Cfg.load(c, id), wh[0], wh[1]);

        RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.widget);
        rv.setImageViewBitmap(R.id.img, bmp);

        Intent edit = new Intent(c, EditActivity.class);
        edit.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
        edit.setData(Uri.parse("ledquote://widget/" + id));
        edit.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, id, edit,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        rv.setOnClickPendingIntent(R.id.root, pi);

        m.updateAppWidget(id, rv);
    }

    static void updateAll(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, LedWidget.class));
        for (int id : ids) {
            update(c, m, id);
        }
    }
}
