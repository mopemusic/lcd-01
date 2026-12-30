package br.com.pip.lcdlauncher;

import android.app.Activity;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.view.DisplayCutout;
import android.view.RoundedCorner;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;

/** One consistent window policy for launcher and utilities. No global system setting changes. */
final class LCDWindow {
    static void apply(Activity activity,int background,boolean reverse,boolean immersive){
        Window w=activity.getWindow();View decor=w.getDecorView();
        // A theme-colored window underlies the content and any platform-reserved edge.
        w.setBackgroundDrawable(new ColorDrawable(background));decor.setBackgroundColor(background);
        w.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN|WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS|WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
        w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        w.setStatusBarColor(background);w.setNavigationBarColor(background);
        if(Build.VERSION.SDK_INT>=28){
            w.setNavigationBarDividerColor(background);
            WindowManager.LayoutParams a=w.getAttributes();int cutout=immersive?WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES:WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT;
            if(a.layoutInDisplayCutoutMode!=cutout){a.layoutInDisplayCutoutMode=cutout;w.setAttributes(a);}
        }
        if(Build.VERSION.SDK_INT>=29){w.setNavigationBarContrastEnforced(false);w.setStatusBarContrastEnforced(false);}
        int flags=reverse?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        if(immersive)flags|=View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
        if(Build.VERSION.SDK_INT>=30)w.setDecorFitsSystemWindows(!immersive);
        if(decor.getSystemUiVisibility()!=flags)decor.setSystemUiVisibility(flags);
        if(Build.VERSION.SDK_INT>=30){WindowInsetsController c=w.getInsetsController();if(c!=null){int mask=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;c.setSystemBarsAppearance(reverse?0:mask,mask);if(immersive){c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);c.hide(WindowInsets.Type.systemBars());}else c.show(WindowInsets.Type.systemBars());}}
    }
    static Rect cutout(WindowInsets insets,boolean immersive){Rect safe=new Rect();if(immersive&&insets!=null&&Build.VERSION.SDK_INT>=28){DisplayCutout d=insets.getDisplayCutout();if(d!=null)safe.set(d.getSafeInsetLeft(),d.getSafeInsetTop(),d.getSafeInsetRight(),d.getSafeInsetBottom());}return safe;}
    /** Content margins are in physical pixels; background is still painted to every edge. */
    static void fillSafe(Rect out,WindowInsets insets,boolean immersive,float density){
        out.setEmpty();if(immersive&&insets!=null&&Build.VERSION.SDK_INT>=28){DisplayCutout d=insets.getDisplayCutout();if(d!=null)out.set(d.getSafeInsetLeft(),d.getSafeInsetTop(),d.getSafeInsetRight(),d.getSafeInsetBottom());}
        int side=Math.round((immersive?10:8)*density), top=Math.round((immersive?5:2)*density), bottom=Math.round((immersive?19:4)*density);
        if(immersive&&insets!=null&&Build.VERSION.SDK_INT>=31){RoundedCorner a=insets.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_LEFT),b=insets.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_RIGHT);int radius=Math.max(a==null?0:a.getRadius(),b==null?0:b.getRadius());bottom=Math.max(bottom,Math.min(Math.round(26*density),Math.round(radius*0.58f)));}
        out.left+=side;out.right+=side;out.top+=top;out.bottom+=bottom;
    }
    static Rect contentSafe(WindowInsets insets,boolean immersive,float density){Rect safe=new Rect();fillSafe(safe,insets,immersive,density);return safe;}

}
