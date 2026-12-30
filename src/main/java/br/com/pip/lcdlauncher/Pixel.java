package br.com.pip.lcdlauncher;

import android.graphics.*;
import android.util.LruCache;
import java.text.Normalizer;
import java.util.Locale;

/** Original 5x7 bitmapped display alphabet; no bundled font, no antialiasing. */
final class Pixel {
    private static final long[] GLYPHS = new long[128];
    private static final java.util.regex.Pattern MARKS=java.util.regex.Pattern.compile("\\p{M}+");
    static {
        put('A',14,17,17,31,17,17,17); put('B',30,17,17,30,17,17,30); put('C',15,16,16,16,16,16,15);
        put('D',30,17,17,17,17,17,30); put('E',31,16,16,30,16,16,31); put('F',31,16,16,30,16,16,16);
        put('G',15,16,16,23,17,17,15); put('H',17,17,17,31,17,17,17); put('I',31,4,4,4,4,4,31);
        put('J',7,2,2,2,18,18,12); put('K',17,18,20,24,20,18,17); put('L',16,16,16,16,16,16,31);
        put('M',17,27,21,21,17,17,17); put('N',17,25,21,19,17,17,17); put('O',14,17,17,17,17,17,14);
        put('P',30,17,17,30,16,16,16); put('Q',14,17,17,17,21,18,13); put('R',30,17,17,30,20,18,17);
        put('S',15,16,16,14,1,1,30); put('T',31,4,4,4,4,4,4); put('U',17,17,17,17,17,17,14);
        put('V',17,17,17,17,17,10,4); put('W',17,17,17,21,21,27,17); put('X',17,17,10,4,10,17,17);
        put('Y',17,17,10,4,4,4,4); put('Z',31,1,2,4,8,16,31);
        put('0',14,17,19,21,25,17,14); put('1',4,12,4,4,4,4,14); put('2',14,17,1,2,4,8,31);
        put('3',30,1,1,14,1,1,30); put('4',2,6,10,18,31,2,2); put('5',31,16,16,30,1,1,30);
        put('6',14,16,16,30,17,17,14); put('7',31,1,2,4,8,8,8); put('8',14,17,17,14,17,17,14);
        put('9',14,17,17,15,1,1,14); put(':',0,4,4,0,4,4,0); put('.',0,0,0,0,0,4,4);
        put(',',0,0,0,0,4,4,8); put('/',1,1,2,4,8,16,16); put('-',0,0,0,31,0,0,0);
        put('_',0,0,0,0,0,0,31); put('+',0,4,4,31,4,4,0); put('=',0,0,31,0,31,0,0);
        put('%',25,25,2,4,8,19,19); put('!',4,4,4,4,4,0,4); put('?',14,17,1,2,4,0,4);
        put('(',2,4,8,8,8,4,2); put(')',8,4,2,2,2,4,8); put('[',14,8,8,8,8,8,14);
        put(']',14,2,2,2,2,2,14); put('<',1,2,4,8,4,2,1); put('>',16,8,4,2,4,8,16);
        put('*',0,21,14,31,14,21,0); put('#',10,10,31,10,31,10,10); put('&',12,18,18,12,21,18,13);
        put('@',14,17,23,21,23,16,14); put('\'',4,4,8,0,0,0,0); put('"',10,10,0,0,0,0,0);
    }
    private static void put(char c, int... rows) { long g=0; for (int i=0;i<7;i++) g |= ((long)rows[i]) << (i*5); GLYPHS[c]=g; }
    // At most 112 KiB of cached text bitmaps. A label is now a single native draw.
    private static final LruCache<String,Bitmap> TEXT = new LruCache<String,Bitmap>(112*1024) {
        @Override protected int sizeOf(String k,Bitmap value){return value.getAllocationByteCount();}
    };
    private static final LruCache<String,String> NORMAL=new LruCache<>(160);
    private static final Rect DEST=new Rect();
    private static int lastColor;
    private static PorterDuffColorFilter lastFilter;
    static String clean(String value) {
        if(value==null)return "";String s=NORMAL.get(value);if(s!=null)return s;
        s=MARKS.matcher(Normalizer.normalize(value,Normalizer.Form.NFD)).replaceAll("").toUpperCase(Locale.ROOT);NORMAL.put(value,s);return s;
    }
    static String cleanTransient(String value){return MARKS.matcher(Normalizer.normalize(value==null?"":value,Normalizer.Form.NFD)).replaceAll("").toUpperCase(Locale.ROOT);}
    static void drawTransient(Canvas c,Paint p,String text,int x,int y,int k,int maxW){String s=cleanTransient(text);int fit=Math.max(0,(maxW+k)/(6*k));if(s.length()>fit)s=s.substring(0,fit);for(int n=0;n<s.length();n++){char ch=s.charAt(n);long g=ch<128?GLYPHS[ch]:GLYPHS['?'];if(ch!=' '&&g==0)g=GLYPHS['?'];for(int row=0;row<7;row++){int bits=(int)(g>>(row*5))&31;for(int col=0;col<5;col++)if((bits&(16>>col))!=0)c.drawRect(x+(n*6+col)*k,y+row*k,x+(n*6+col+1)*k,y+(row+1)*k,p);}}}
    static int width(String s,int k) { return Math.max(0,(clean(s).length()*6-1)*k); }
    static void clear(){TEXT.evictAll();NORMAL.evictAll();}
    static void draw(Canvas c,Paint p,String text,float x,float y,int k,int maxW) {
        if(k<1||maxW<k*5)return;String s=clean(text);int fit=(maxW+k)/(6*k);
        if(s.length()>fit)s=fit>2?s.substring(0,fit-2)+"..":s.substring(0,fit);if(s.isEmpty())return;
        Bitmap bitmap=TEXT.get(s);
        if(bitmap==null){int w=s.length()*6-1;int[] pix=new int[w*7];for(int n=0;n<s.length();n++){char ch=s.charAt(n);long g=ch<128?GLYPHS[ch]:GLYPHS['?'];if(ch!=' '&&g==0)g=GLYPHS['?'];for(int row=0;row<7;row++){int bits=(int)(g>>(row*5))&31;for(int col=0;col<5;col++)if((bits&(16>>col))!=0)pix[row*w+n*6+col]=0xFFFFFFFF;}}bitmap=Bitmap.createBitmap(pix,w,7,Bitmap.Config.ARGB_8888);TEXT.put(s,bitmap);}
        blit(c,p,bitmap,(int)x,(int)y,k);
    }
    static void blit(Canvas c,Paint p,Bitmap b,int x,int y,int k){int color=p.getColor();if(lastFilter==null||lastColor!=color){lastColor=color;lastFilter=new PorterDuffColorFilter(color,PorterDuff.Mode.SRC_IN);}p.setColorFilter(lastFilter);p.setFilterBitmap(false);DEST.set(x,y,x+b.getWidth()*k,y+b.getHeight()*k);c.drawBitmap(b,null,DEST,p);p.setColorFilter(null);}
}
