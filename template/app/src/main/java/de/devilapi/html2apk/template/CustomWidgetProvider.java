package de.devilapi.html2apk.template;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.RemoteViews;

import java.io.File;

public class CustomWidgetProvider extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        File imgFile = new File(context.getFilesDir(), "widget_preview.png");
        Bitmap bmp = imgFile.exists() ? BitmapFactory.decodeFile(imgFile.getAbsolutePath()) : null;

        Intent openIntent = new Intent(context, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(context, 0, openIntent, PendingIntent.FLAG_IMMUTABLE);

        for (int id : appWidgetIds) {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_layout);
            views.setOnClickPendingIntent(R.id.widget_image, pi);
            if (bmp != null) {
                views.setImageViewBitmap(R.id.widget_image, bmp);
            }
            appWidgetManager.updateAppWidget(id, views);
        }
    }
}
