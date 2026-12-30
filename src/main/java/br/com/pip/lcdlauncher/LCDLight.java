package br.com.pip.lcdlauncher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.WindowManager;
import android.widget.Toast;

/** System brightness is changed only by explicit tap/drag release, never by polling. */
final class LCDLight {
    static final int PERMISSION_REQUEST=831;
    static final int GAMMA_MAX=1023;
    private final int min,max;
    // Android 10 SettingsLib uses the HLG transfer curve for slider perception.
    private static final double HLG_A=0.17883277,HLG_B=0.28466892,HLG_C=0.55991073;
    private final Activity activity;
    private final Runnable redraw;
    private int value=128,mode=-1,pendingValue=-1;
    private boolean observing,pendingManual,previewing;
    private float previousBrightness=-1f;
    private long lastPreview;
    private final ContentObserver observer=new ContentObserver(new Handler(Looper.getMainLooper())){
        @Override public void onChange(boolean self){refresh();}
    };
    LCDLight(Activity a,Runnable repaint){activity=a;redraw=repaint;int low=frameworkInt("config_screenBrightnessSettingMinimum",1),high=frameworkInt("config_screenBrightnessSettingMaximum",255);if(high<2||high>255)high=255;if(low<1)low=1;if(low>=high)low=1;min=low;max=high;value=clamp(value);}
    private int frameworkInt(String name,int fallback){try{android.content.res.Resources r=activity.getResources();int id=r.getIdentifier(name,"integer","android");if(id!=0)return r.getInteger(id);}catch(RuntimeException ignored){}return fallback;}
    int value(){return toGamma(value);}
    private int clamp(int n){return Math.max(min,Math.min(max,n));}
    private int toRaw(int gamma){double g=Math.max(0,Math.min(GAMMA_MAX,gamma))/(double)GAMMA_MAX;double h=g<=0.5?4*g*g:Math.exp((g-HLG_C)/HLG_A)+HLG_B;return clamp(min+(int)Math.round((max-min)*h/12.0));}
    private int toGamma(int raw){double n=12.0*(clamp(raw)-min)/(max-min);double g=n<=1?0.5*Math.sqrt(n):HLG_A*Math.log(n-HLG_B)+HLG_C;return Math.max(0,Math.min(GAMMA_MAX,(int)Math.round(g*GAMMA_MAX)));}
    private boolean canWrite(){try{return Settings.System.canWrite(activity);}catch(RuntimeException e){return false;}}
    void refresh(){int old=value,oldMode=mode;try{value=clamp(Settings.System.getInt(activity.getContentResolver(),Settings.System.SCREEN_BRIGHTNESS,value));mode=Settings.System.getInt(activity.getContentResolver(),Settings.System.SCREEN_BRIGHTNESS_MODE,-1);}catch(RuntimeException e){mode=-1;}if(old!=value||oldMode!=mode)redraw.run();}
    void onResume(){refresh();if(!observing)try{activity.getContentResolver().registerContentObserver(Settings.System.getUriFor(Settings.System.SCREEN_BRIGHTNESS),false,observer);activity.getContentResolver().registerContentObserver(Settings.System.getUriFor(Settings.System.SCREEN_BRIGHTNESS_MODE),false,observer);observing=true;}catch(RuntimeException e){try{activity.getContentResolver().unregisterContentObserver(observer);}catch(RuntimeException ignored){}}if(pendingValue>=min&&canWrite())completePermission();}
    void onPause(){cancelPreview();if(observing){try{activity.getContentResolver().unregisterContentObserver(observer);}catch(RuntimeException ignored){}observing=false;}}
    void preview(int target){if(mode!=Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL)return;long now=SystemClock.uptimeMillis();if(now-lastPreview<40)return;lastPreview=now;if(!canWrite())return;try{WindowManager.LayoutParams p=activity.getWindow().getAttributes();if(!previewing){previousBrightness=p.screenBrightness;previewing=true;}p.screenBrightness=toRaw(target)/255f;activity.getWindow().setAttributes(p);lastPreview=now;}catch(RuntimeException ignored){}}
    void cancelPreview(){if(!previewing)return;previewing=false;try{WindowManager.LayoutParams p=activity.getWindow().getAttributes();p.screenBrightness=previousBrightness;activity.getWindow().setAttributes(p);}catch(RuntimeException ignored){}}
    void commit(int target){cancelPreview();refresh();commitRaw(toRaw(target));}
    private void commitRaw(int target){refresh();final int selected=clamp(target);
        if(mode==Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC){new AlertDialog.Builder(activity).setTitle("Brilho automático ligado").setMessage("Para ajustar o brilho geral do Android pelo LCD-01, é preciso passar para o modo manual. Deseja desligar o brilho automático e usar este nível?").setPositiveButton("Usar manual",(d,n)->{if(canWrite())apply(selected,true);else requestPermission(selected,true);}).setNegativeButton("Manter automático",null).show();return;}
        if(mode!=Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL){Toast.makeText(activity,"Não foi possível confirmar o modo de brilho. Confira os ajustes do Android.",Toast.LENGTH_LONG).show();return;}
        if(canWrite())apply(selected,false);else new AlertDialog.Builder(activity).setTitle("Permitir ajuste do brilho?").setMessage("O Android exige acesso especial para mudar o brilho geral da tela. O LCD-01 só altera o brilho quando você toca ou arrasta o controle.").setPositiveButton("Abrir ajustes",(d,n)->requestPermission(selected,false)).setNegativeButton("Cancelar",null).show();
    }
    private void requestPermission(int target,boolean manualConsent){pendingValue=clamp(target);pendingManual=manualConsent;try{activity.startActivityForResult(new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,Uri.parse("package:"+activity.getPackageName())),PERMISSION_REQUEST);}catch(RuntimeException e){pendingValue=-1;Toast.makeText(activity,"Abra Ajustes > Acesso especial > Modificar configurações do sistema e permita LCD-01.",Toast.LENGTH_LONG).show();}}
    void onPermissionResult(){if(pendingValue<min)return;if(canWrite())completePermission();else{pendingValue=-1;pendingManual=false;refresh();Toast.makeText(activity,"Permissão não concedida. O brilho não foi alterado.",Toast.LENGTH_SHORT).show();}}
    private void completePermission(){int target=pendingValue;boolean consent=pendingManual;pendingValue=-1;pendingManual=false;if(target>=min)apply(target,consent);}
    private void apply(int target,boolean manualConsent){if(!canWrite()){refresh();return;}refresh();boolean switched=false;try{
        if(mode==Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC){if(!manualConsent){commitRaw(target);return;}if(!Settings.System.putInt(activity.getContentResolver(),Settings.System.SCREEN_BRIGHTNESS_MODE,Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL))throw new IllegalStateException("Mode");switched=true;}
        else if(mode!=Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL)throw new IllegalStateException("Unknown mode");
        if(!Settings.System.putInt(activity.getContentResolver(),Settings.System.SCREEN_BRIGHTNESS,clamp(target)))throw new IllegalStateException("Brightness");
        refresh();redraw.run();
    }catch(RuntimeException e){if(switched)try{Settings.System.putInt(activity.getContentResolver(),Settings.System.SCREEN_BRIGHTNESS_MODE,Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC);}catch(RuntimeException ignored){}Toast.makeText(activity,"O Android não permitiu ajustar o brilho. Confira o acesso especial do LCD-01.",Toast.LENGTH_LONG).show();refresh();}}
}
