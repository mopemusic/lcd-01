package br.com.pip.lcdlauncher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.os.Build;
import android.os.PowerManager;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.WindowManager;
import android.widget.Toast;

/** System brightness is changed only by explicit tap/drag release, never by polling. */
final class LCDLight {
    static final int PERMISSION_REQUEST=831;
    static final int GAMMA_MAX=1023;
    private int min,max,rawValue=-1,observedMax,calibratedMax;
    private final int resourceMin,resourceMax;
    private static final int MAX_DEVICE_RAW=8192;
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
    LCDLight(Activity a,Runnable repaint){activity=a;redraw=repaint;resourceMin=frameworkInt("config_screenBrightnessSettingMinimum",1);resourceMax=frameworkInt("config_screenBrightnessSettingMaximum",255);calibratedMax=a.getSharedPreferences("lcd",Activity.MODE_PRIVATE).getInt("brightness_calibrated_max",0);if(calibratedMax<2||calibratedMax>MAX_DEVICE_RAW)calibratedMax=0;recomputeRange();value=clamp(value);}
    private boolean documentedMiuiMax(int n){return n==1023||n==1024||n==2047||n==2048||n==4095||n==4096||n==8191||n==8192;}
    private boolean legacyXiaomi(){String maker=(Build.MANUFACTURER+" "+Build.BRAND).toLowerCase(java.util.Locale.ROOT);return Build.VERSION.SDK_INT>=28&&Build.VERSION.SDK_INT<=32&&(maker.contains("xiaomi")||maker.contains("redmi")||maker.contains("poco"));}
    private boolean batterySaver(){try{PowerManager pm=(PowerManager)activity.getSystemService(Activity.POWER_SERVICE);return pm!=null&&pm.isPowerSaveMode();}catch(RuntimeException ignored){return true;}}
    private void recomputeRange(){int standard=resourceMax>=2&&resourceMax<=255?resourceMax:255;int knownResource=documentedMiuiMax(resourceMax)&&(legacyXiaomi()||observedMax>255)?resourceMax:standard;max=calibratedMax>0?calibratedMax:Math.max(knownResource,observedMax);max=Math.max(2,Math.min(MAX_DEVICE_RAW,max));int low=resourceMin>0&&resourceMin<max?resourceMin:1;if(max>255&&low<=1)low=Math.max(1,(int)Math.ceil(max/255.0));min=Math.min(max-1,Math.max(1,low));}
    // MIUI P–S may expose 1023/2047/4095/8192 raw levels. Only an actual read
    // from the system or an explicit maximum calibration may enlarge our range.
    private void observeRaw(int raw){rawValue=raw;if(calibratedMax==0&&raw>255&&raw<=MAX_DEVICE_RAW&&raw>observedMax){observedMax=raw;recomputeRange();}}
    void calibrate(){cancelPreview();refresh();final int sample=rawValue;String details="Valor atual do Android: "+(sample>=0?sample:"indisponível")+"\nFaixa do LCD: "+min+"–"+max+"\nRecursos do aparelho: "+resourceMin+"–"+resourceMax+"\n\nPara calibrar, coloque a gaveta original no brilho máximo, com brilho automático desligado, e volte aqui. Só confirme se o brilho está realmente no máximo. A calibração apenas memoriza esse número, sem alterar o brilho."+(batterySaver()?"\nDesative a economia de bateria antes de calibrar.":"");AlertDialog.Builder dialog=new AlertDialog.Builder(activity).setTitle("Calibrar brilho").setMessage(details).setNeutralButton("Restaurar padrão",(d,n)->{activity.getSharedPreferences("lcd",Activity.MODE_PRIVATE).edit().remove("brightness_calibrated_max").apply();calibratedMax=0;observedMax=0;recomputeRange();refresh();redraw.run();}).setNegativeButton("Cancelar",null);if(mode==Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL&&!batterySaver()&&sample>=2&&sample<=MAX_DEVICE_RAW)dialog.setPositiveButton("Usar atual como máximo",(d,n)->{refresh();if(mode!=Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL||batterySaver()||rawValue!=sample){Toast.makeText(activity,"O brilho mudou. Ajuste a gaveta e tente novamente.",Toast.LENGTH_LONG).show();return;}calibratedMax=sample;activity.getSharedPreferences("lcd",Activity.MODE_PRIVATE).edit().putInt("brightness_calibrated_max",sample).apply();recomputeRange();refresh();redraw.run();Toast.makeText(activity,"Máximo calibrado: "+sample,Toast.LENGTH_SHORT).show();});dialog.show();}
    private int frameworkInt(String name,int fallback){try{android.content.res.Resources r=activity.getResources();int id=r.getIdentifier(name,"integer","android");if(id!=0)return r.getInteger(id);}catch(RuntimeException ignored){}return fallback;}
    int value(){return toGamma(value);}
    private int clamp(int n){return Math.max(min,Math.min(max,n));}
    private int toRaw(int gamma){double g=Math.max(0,Math.min(GAMMA_MAX,gamma))/(double)GAMMA_MAX;double h=g<=0.5?4*g*g:Math.exp((g-HLG_C)/HLG_A)+HLG_B;return clamp(min+(int)Math.round((max-min)*h/12.0));}
    private int toGamma(int raw){double n=12.0*(clamp(raw)-min)/(max-min);double g=n<=1?0.5*Math.sqrt(n):HLG_A*Math.log(n-HLG_B)+HLG_C;return Math.max(0,Math.min(GAMMA_MAX,(int)Math.round(g*GAMMA_MAX)));}
    private boolean canWrite(){try{return Settings.System.canWrite(activity);}catch(RuntimeException e){return false;}}
    void refresh(){int old=value,oldMode=mode,oldMax=max;try{int raw=Settings.System.getInt(activity.getContentResolver(),Settings.System.SCREEN_BRIGHTNESS,-1);if(raw>=0){observeRaw(raw);value=clamp(raw);}else rawValue=-1;mode=Settings.System.getInt(activity.getContentResolver(),Settings.System.SCREEN_BRIGHTNESS_MODE,-1);}catch(RuntimeException e){mode=-1;rawValue=-1;}if(old!=value||oldMode!=mode||oldMax!=max)redraw.run();}
    void onResume(){refresh();if(!observing)try{activity.getContentResolver().registerContentObserver(Settings.System.getUriFor(Settings.System.SCREEN_BRIGHTNESS),false,observer);activity.getContentResolver().registerContentObserver(Settings.System.getUriFor(Settings.System.SCREEN_BRIGHTNESS_MODE),false,observer);observing=true;}catch(RuntimeException e){try{activity.getContentResolver().unregisterContentObserver(observer);}catch(RuntimeException ignored){}}if(pendingValue>=min&&canWrite())completePermission();}
    void onPause(){cancelPreview();if(observing){try{activity.getContentResolver().unregisterContentObserver(observer);}catch(RuntimeException ignored){}observing=false;}}
    void preview(int target){if(mode!=Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL||(max>255&&calibratedMax==0)||(resourceMax>255&&max<=255&&calibratedMax==0))return;long now=SystemClock.uptimeMillis();if(now-lastPreview<40)return;lastPreview=now;if(!canWrite())return;try{WindowManager.LayoutParams p=activity.getWindow().getAttributes();if(!previewing){previousBrightness=p.screenBrightness;previewing=true;}p.screenBrightness=Math.min(1f,toRaw(target)/(float)(max>255?max:255));activity.getWindow().setAttributes(p);lastPreview=now;}catch(RuntimeException ignored){}}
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
