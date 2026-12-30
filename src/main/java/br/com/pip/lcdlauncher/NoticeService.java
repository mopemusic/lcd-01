package br.com.pip.lcdlauncher;

import android.app.Notification;
import android.app.PendingIntent;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.lang.ref.WeakReference;

/** No storage or network. Only ephemeral grouped counts and optional user-enabled titles. */
public final class NoticeService extends NotificationListenerService {
    static final class Item {
        final String pkg;
        int count;
        String title = "";
        PendingIntent intent;
        long time;
        Item(String p) { pkg = p; }
    }
    static volatile Item[] items = new Item[0];
    private static volatile WeakReference<MainActivity> screen = new WeakReference<>(null);
    static volatile WeakReference<NoticeService> instance = new WeakReference<>(null);
    static void attach(MainActivity a) { screen = new WeakReference<>(a); }
    static void detach(MainActivity a) { if (screen.get() == a) screen.clear(); }
    static void refresh() { NoticeService s = instance.get(); if (s != null) s.update(); }
    @Override public void onListenerConnected() { instance = new WeakReference<>(this); update(); }
    @Override public void onListenerDisconnected() { instance.clear(); items = new Item[0]; notifyScreen(); }
    @Override public void onNotificationPosted(StatusBarNotification sbn) { update(); }
    @Override public void onNotificationRemoved(StatusBarNotification sbn) { update(); }
    private static void notifyScreen() { MainActivity a = screen.get(); if (a != null) a.runOnUiThread(a::noticeChanged); }
    private void update() {
        try {
            final boolean previews = getSharedPreferences("lcd", MODE_PRIVATE).getBoolean("previews", false);
            final LinkedHashMap<String, Item> grouped = new LinkedHashMap<>();
            StatusBarNotification[] active = getActiveNotifications();
            if (active != null) for (StatusBarNotification n : active) {
                if (getPackageName().equals(n.getPackageName())) continue;
                Notification note = n.getNotification();
                if (note == null || (note.flags & Notification.FLAG_GROUP_SUMMARY) != 0) continue;
                Item item = grouped.get(n.getPackageName());
                if (item == null) { item = new Item(n.getPackageName()); grouped.put(item.pkg, item); }
                item.count++;
                if (n.getPostTime() >= item.time) {
                    item.time = n.getPostTime();
                    item.intent = note.contentIntent;
                    if (previews && note.extras != null && note.visibility != Notification.VISIBILITY_SECRET) {
                        CharSequence value = note.extras.getCharSequence(Notification.EXTRA_TITLE);
                        if (value != null) { String s = value.toString(); item.title = s.substring(0, Math.min(s.length(), 100)); }
                    } else item.title = "";
                }
            }
            ArrayList<Item> list = new ArrayList<>(grouped.values());
            list.sort((a,b)->Long.compare(b.time,a.time));
            items = list.toArray(new Item[0]);
        } catch (RuntimeException e) { items = new Item[0]; }
        notifyScreen();
    }
}
