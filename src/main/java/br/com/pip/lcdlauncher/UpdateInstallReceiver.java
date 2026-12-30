package br.com.pip.lcdlauncher;

import android.content.*;
import android.content.pm.PackageInstaller;
import android.os.Build;
import java.lang.ref.WeakReference;

/** Explicit, app-private callback for the user's PackageInstaller session. */
public final class UpdateInstallReceiver extends BroadcastReceiver {
    static final String ACTION="br.com.pip.lcdlauncher.UPDATE_INSTALL_RESULT";
    private static WeakReference<UpdateActivity> activity=new WeakReference<>(null);
    static void attach(UpdateActivity a){activity=new WeakReference<>(a);}
    static void detach(UpdateActivity a){if(activity.get()==a)activity.clear();}
    static SharedPreferences state(Context c){return c.getSharedPreferences("lcd_update_install",Context.MODE_PRIVATE);}
    @Override public void onReceive(Context c,Intent i){
        if(!ACTION.equals(i.getAction()))return;
        int session=i.getIntExtra("lcd_session",-1),expected=state(c).getInt("session",-1);
        if(session<0||session!=expected)return;
        int status=i.getIntExtra(PackageInstaller.EXTRA_STATUS,PackageInstaller.STATUS_FAILURE);
        String result=i.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);
        Intent confirm=null;
        if(status==PackageInstaller.STATUS_PENDING_USER_ACTION){
            if(Build.VERSION.SDK_INT>=33)confirm=i.getParcelableExtra(Intent.EXTRA_INTENT,Intent.class);else confirm=(Intent)i.getParcelableExtra(Intent.EXTRA_INTENT);
        }else state(c).edit().remove("session").putInt("last_status",status).apply();
        UpdateActivity a=activity.get();if(a!=null)a.installStatus(session,status,result,confirm);
        // If the activity is gone, do not launch a dialog unexpectedly in the background.
        // A subsequent explicit retry will abandon only the previous app-owned session.
    }
}
