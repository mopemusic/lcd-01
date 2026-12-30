package br.com.pip.lcdlauncher;

import android.app.KeyguardManager;
import android.app.Notification;
import android.app.PendingIntent;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import java.util.ArrayList;
import java.lang.ref.WeakReference;

/** Notification snapshots only in memory. Detailed content is fetched when explicitly expanded. */
public final class NoticeService extends NotificationListenerService {
    static final class Item {
        final String key,pkg,title; final int count=1;final boolean clearable,openable;final long time;
        Item(StatusBarNotification n,String title){key=n.getKey();pkg=n.getPackageName();time=n.getPostTime();clearable=n.isClearable();openable=n.getNotification().contentIntent!=null;this.title=title;}
    }
    static final int OK=0, MISSING=1, PERMANENT=2, NO_ACTION=3, UNAVAILABLE=4;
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
    private StatusBarNotification live(String key){try{StatusBarNotification[] found=getActiveNotifications(new String[]{key});if(found!=null)for(StatusBarNotification n:found)if(n!=null&&key.equals(n.getKey()))return n;}catch(RuntimeException ignored){}return null;}
    static int dismiss(String key){NoticeService s=instance.get();if(s==null)return UNAVAILABLE;StatusBarNotification n=s.live(key);if(n==null)return MISSING;if(!n.isClearable())return PERMANENT;try{s.cancelNotification(key);return OK;}catch(RuntimeException e){return UNAVAILABLE;}}
    static int open(String key){NoticeService s=instance.get();if(s==null)return UNAVAILABLE;StatusBarNotification n=s.live(key);if(n==null)return MISSING;Notification notification=n.getNotification();if(notification==null)return NO_ACTION;PendingIntent action=notification.contentIntent;if(action==null)return NO_ACTION;try{action.send();return OK;}catch(PendingIntent.CanceledException|RuntimeException e){return NO_ACTION;}}
    static String details(String key){try{NoticeService s=instance.get();if(s==null)return "Acesso às notificações indisponível.";StatusBarNotification n=s.live(key);if(n==null)return "Notificação não está mais disponível.";KeyguardManager guard=(KeyguardManager)s.getSystemService(KEYGUARD_SERVICE);if(guard!=null&&guard.isDeviceLocked())return "Desbloqueie o dispositivo para ver o texto.";Notification note=n.getNotification();Bundle e=note.extras;if(e==null)return "Sem texto disponível.";StringBuilder text=new StringBuilder();append(text,e.getCharSequence(Notification.EXTRA_TITLE));CharSequence big=e.getCharSequence(Notification.EXTRA_BIG_TEXT);if(big!=null&&big.length()>0)append(text,big);else{CharSequence[] lines=e.getCharSequenceArray(Notification.EXTRA_TEXT_LINES);if(lines!=null&&lines.length>0){for(CharSequence line:lines){append(text,line);if(text.length()>=4096)break;}}else append(text,e.getCharSequence(Notification.EXTRA_TEXT));}append(text,e.getCharSequence(Notification.EXTRA_SUB_TEXT));return text.length()==0?"Sem texto disponível.":text.toString();}catch(RuntimeException ignored){return "O Android não forneceu um texto legível para este aviso.";}}
    private static void append(StringBuilder b,CharSequence s){if(s==null||s.length()==0||b.length()>=4096)return;String x=s.toString().trim();if(x.isEmpty()||b.toString().equals(x))return;if(b.length()>0)b.append('\n');int room=4096-b.length();if(x.length()>room){b.append(x,0,Math.max(0,room-3));b.append("...");}else b.append(x);}
    private void update() {
        try {
            final boolean previews = getSharedPreferences("lcd", MODE_PRIVATE).getBoolean("previews", false);
            ArrayList<Item> list=new ArrayList<>();StatusBarNotification[] active = getActiveNotifications();
            if (active != null) for (StatusBarNotification n : active) {
                if (getPackageName().equals(n.getPackageName())) continue;
                Notification note = n.getNotification();
                if (note == null || (note.flags & Notification.FLAG_GROUP_SUMMARY) != 0) continue;
                String title="";if(previews&&note.extras!=null&&note.visibility!=Notification.VISIBILITY_SECRET){CharSequence t=note.extras.getCharSequence(Notification.EXTRA_TITLE);if(t!=null){String val=t.toString();title=val.substring(0,Math.min(val.length(),100));}}
                list.add(new Item(n,title));
            }
            list.sort((a,b)->Long.compare(b.time,a.time));items = list.toArray(new Item[0]);
        } catch (RuntimeException e) { items = new Item[0]; }
        notifyScreen();
    }
}
