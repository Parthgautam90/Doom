package com.doom.a15;

import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.app.Notification;
import android.os.Bundle;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DoomNotificationListener extends NotificationListenerService {
    @Override public void onNotificationPosted(StatusBarNotification sbn) {
        if(sbn==null || sbn.getPackageName().equals(getPackageName())) return;
        Notification n=sbn.getNotification();
        if(n==null || n.extras==null) return;
        Bundle e=n.extras;
        String title=String.valueOf(e.getCharSequence(Notification.EXTRA_TITLE,""));
        CharSequence body=e.getCharSequence(Notification.EXTRA_BIG_TEXT);
        if(body==null) body=e.getCharSequence(Notification.EXTRA_TEXT);
        String text=body==null?"":body.toString();
        if(title.trim().isEmpty() && text.trim().isEmpty()) return;
        try {
            SharedPreferences prefs=getSharedPreferences("doom_notifications",MODE_PRIVATE);
            JSONArray old=new JSONArray(prefs.getString("items","[]"));
            JSONArray next=new JSONArray();
            JSONObject item=new JSONObject();
            item.put("app",sbn.getPackageName());
            item.put("title",title);
            item.put("text",text);
            item.put("time",new SimpleDateFormat("hh:mm a",Locale.getDefault()).format(new Date(sbn.getPostTime())));
            next.put(item);
            for(int i=0;i<old.length() && next.length()<30;i++) next.put(old.getJSONObject(i));
            prefs.edit().putString("items",next.toString()).apply();
        } catch(Exception ignored) {}
    }
}