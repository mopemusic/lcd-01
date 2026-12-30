package br.com.pip.lcdlauncher;

import android.app.*;
import android.content.*;
import android.media.AudioAttributes;
import android.os.Build;
import android.provider.Settings;

/** Single user-scheduled exact alarm. No timer, daemon, polling, or background work before fire. */
public final class AlarmReceiver extends BroadcastReceiver {
    static final String CHANNEL="lcd_alarm_v1";
    private static final String FIRE="br.com.pip.lcdlauncher.FIRE_ALARM", STOP="br.com.pip.lcdlauncher.STOP_ALARM";
    private static final int NOTIFICATION_ID=801;
    static long scheduled(Context c){return c.getSharedPreferences("lcd_alarm",Context.MODE_PRIVATE).getLong("when",0L);}
    static boolean canExact(Context c){AlarmManager m=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);return Build.VERSION.SDK_INT<31||m.canScheduleExactAlarms();}
    static boolean canNotify(Context c){NotificationManager m=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);if(!m.areNotificationsEnabled())return false;NotificationChannel ch=m.getNotificationChannel(CHANNEL);return ch==null||ch.getImportance()!=NotificationManager.IMPORTANCE_NONE;}
    static void channel(Context c){NotificationManager m=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);NotificationChannel ch=new NotificationChannel(CHANNEL,"Alarme LCD-01",NotificationManager.IMPORTANCE_HIGH);ch.setDescription("Alarmes agendados por você no LCD-01");ch.setSound(Settings.System.DEFAULT_ALARM_ALERT_URI,new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());ch.enableVibration(true);m.createNotificationChannel(ch);}
    private static PendingIntent fire(Context c,long when){return PendingIntent.getBroadcast(c,501,new Intent(c,AlarmReceiver.class).setAction(FIRE).putExtra("when",when),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
    static boolean schedule(Context c,long when){if(when<=System.currentTimeMillis()||!canExact(c)||!canNotify(c))return false;channel(c);try{AlarmManager manager=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);PendingIntent show=PendingIntent.getActivity(c,502,new Intent(c,ToolActivity.class).putExtra("tool","alarm").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);manager.setAlarmClock(new AlarmManager.AlarmClockInfo(when,show),fire(c,when));c.getSharedPreferences("lcd_alarm",Context.MODE_PRIVATE).edit().putLong("when",when).apply();return true;}catch(RuntimeException e){return false;}}
    static void stop(Context c){((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(NOTIFICATION_ID);}
    static void cancel(Context c){((AlarmManager)c.getSystemService(Context.ALARM_SERVICE)).cancel(fire(c,0));c.getSharedPreferences("lcd_alarm",Context.MODE_PRIVATE).edit().remove("when").apply();stop(c);}
    @Override public void onReceive(Context c,Intent i){if(STOP.equals(i.getAction())){stop(c);return;}if(!FIRE.equals(i.getAction()))return;long when=i.getLongExtra("when",0);if(when==0||scheduled(c)!=when)return;c.getSharedPreferences("lcd_alarm",Context.MODE_PRIVATE).edit().remove("when").apply();if(!c.getSharedPreferences("lcd",Context.MODE_PRIVATE).getBoolean("tool_alarm",false))return;channel(c);if(!canNotify(c))return;PendingIntent open=PendingIntent.getActivity(c,503,new Intent(c,ToolActivity.class).putExtra("tool","alarm").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);PendingIntent dismiss=PendingIntent.getBroadcast(c,504,new Intent(c,AlarmReceiver.class).setAction(STOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);Notification n=new Notification.Builder(c,CHANNEL).setSmallIcon(R.drawable.ic_launcher).setContentTitle("Alarme LCD-01").setContentText("Seu alarme tocou. Toque em Parar.").setCategory(Notification.CATEGORY_ALARM).setContentIntent(open).setOngoing(true).setVisibility(Notification.VISIBILITY_PUBLIC).addAction(new Notification.Action.Builder(null,"Parar",dismiss).build()).build();n.flags|=Notification.FLAG_INSISTENT;((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).notify(NOTIFICATION_ID,n);}
}
