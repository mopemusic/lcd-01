package br.com.pip.lcdlauncher;

import android.graphics.*;
import android.util.LruCache;
import java.text.Normalizer;
import java.util.Locale;

/** Original 5x7 bitmapped display alphabet; no bundled font, no antialiasing. */
final class Pixel {
    private static final long[] GLYPHS = new long[128];
    private static final java.util.HashMap<Character,Long> EXTRA = new java.util.HashMap<>();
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
        // Private display cells for emoji pictograms; never exposed to app search.
        put('\ue000',31,17,21,17,21,17,31); // generic face
        put('\ue001',4,21,14,31,14,21,4); // sun
        put('\ue002',0,6,9,17,30,0,0); // cloud
        put('\ue003',6,9,17,30,0,10,4); // rain
        put('\ue004',17,10,4,31,4,10,17); // snowflake
        put('\ue005',0,10,31,31,14,4,0); // heart
        put('\ue006',14,17,21,17,21,10,14); // smile
        put('\ue007',14,17,21,17,10,21,14); // sad
        put('\ue008',14,17,21,17,31,14,14); // laugh
        put('\ue009',0,1,2,20,8,0,0); // check
        put('\ue00a',4,10,10,21,17,21,31); // warning
        put('\ue00b',4,6,14,26,31,31,14); // flame
        put('\ue00c',4,4,31,14,14,21,0); // star
        put('\ue00d',24,24,16,16,8,7,3); // telephone
        put('\ue00e',4,10,17,17,17,10,4); // generic
        put('\ue00f',16,31,21,31,16,16,16); // flag
        put('\ue010',31,17,27,21,27,17,31); // camera
        put('\ue011',31,17,27,21,17,31,0); // envelope
        put('\ue012',14,17,4,4,4,0,4); // question emoji
        put('\ue013',4,14,14,14,31,0,4); // bell
        put('\ue014',4,14,31,4,4,4,4); // up arrow
        put('\ue015',4,4,4,4,31,14,4); // down arrow
        put('\ue016',6,12,24,24,25,14,0); // moon/ring
        // Latin uppercase with actual diacritics, compacted to keep the 5x7 cell.
        put('Á',2,4,14,17,31,17,17); put('À',8,4,14,17,31,17,17); put('Â',4,10,14,17,31,17,17);
        put('Ã',9,18,14,17,31,17,17); put('Ä',10,0,14,17,31,17,17);
        put('É',2,4,31,16,30,16,31); put('È',8,4,31,16,30,16,31); put('Ê',4,10,31,16,30,16,31); put('Ë',10,0,31,16,30,16,31);
        put('Í',2,4,14,4,4,4,14); put('Ì',8,4,14,4,4,4,14); put('Î',4,10,14,4,4,4,14); put('Ï',10,0,14,4,4,4,14);
        put('Ó',2,4,14,17,17,17,14); put('Ò',8,4,14,17,17,17,14); put('Ô',4,10,14,17,17,17,14); put('Õ',9,18,14,17,17,17,14); put('Ö',10,0,14,17,17,17,14);
        put('Ú',2,4,17,17,17,17,14); put('Ù',8,4,17,17,17,17,14); put('Û',4,10,17,17,17,17,14); put('Ü',10,0,17,17,17,17,14);
        put('Ç',15,16,16,16,15,4,8); put('Ñ',9,18,17,25,21,19,17);
        // Weather, currency, legal and common punctuation. Degree is a high ring.
        put('°',12,18,12,0,0,0,0); put('º',12,18,12,0,30,0,0); put('ª',12,2,14,14,0,30,0);
        put('$',4,15,20,14,5,30,4); put('€',7,8,30,8,30,8,7); put('£',6,9,8,28,8,8,31); put('¥',17,10,4,31,4,31,4); put('¢',4,15,20,20,15,4,0);
        put('©',14,17,21,25,21,17,14); put('®',14,17,29,21,29,17,14); put('™',31,10,10,11,0,0,0);
        put('‘',2,4,4,0,0,0,0); put('’',4,4,8,0,0,0,0); put('“',5,10,10,0,0,0,0); put('”',10,10,20,0,0,0,0);
        put('`',8,4,0,0,0,0,0); put('´',2,4,0,0,0,0,0); put('–',0,0,0,14,0,0,0); put('—',0,0,0,31,0,0,0); put('−',0,0,0,14,0,0,0); put('…',0,0,0,0,0,21,21);
        put('±',0,4,4,31,4,0,31); put('×',0,17,10,4,10,17,0); put('÷',0,4,0,31,0,4,0); put('·',0,0,0,4,0,0,0); put('•',0,0,14,14,14,0,0);
        put('←',0,4,8,31,8,4,0); put('→',0,4,2,31,2,4,0); put('↑',4,14,21,4,4,4,0); put('↓',0,4,4,4,21,14,4); put('↔',0,10,17,31,17,10,0);
        put('≤',1,2,4,8,4,2,31); put('≥',16,8,4,2,4,8,31); put('≠',1,2,31,4,31,8,16); put('✓',0,1,2,20,8,0,0);
        put('\\',16,16,8,4,2,1,1); put('|',4,4,4,4,4,4,4); put(';',0,4,4,0,4,4,8);
        put('{',3,4,4,8,4,4,3); put('}',24,4,4,2,4,4,24); put('^',4,10,17,0,0,0,0); put('~',0,0,9,18,0,0,0);
    }
    private static void put(char c, int... rows) { long g=0; for (int i=0;i<7;i++) g |= ((long)rows[i]) << (i*5); if(c<128)GLYPHS[c]=g;else EXTRA.put(c,g); }
    private static long glyph(char c){if(c==' ')return 0;long g;if(c<128)g=GLYPHS[c];else {Long e=EXTRA.get(c);g=e==null?0:e;}return g==0?GLYPHS['?']:g;}
    // At most 112 KiB of cached text bitmaps. A label is now a single native draw.
    private static final LruCache<String,Bitmap> TEXT = new LruCache<String,Bitmap>(112*1024) {
        @Override protected int sizeOf(String k,Bitmap value){return value.getAllocationByteCount();}
    };
    private static final LruCache<String,String> NORMAL=new LruCache<>(160);
    private static final LruCache<String,String> DISPLAY=new LruCache<>(160);
    private static final Rect DEST=new Rect();
    private static int lastColor;
    private static PorterDuffColorFilter lastFilter;
    static String clean(String value) {
        if(value==null)return "";String s=NORMAL.get(value);if(s!=null)return s;
        s=MARKS.matcher(Normalizer.normalize(value,Normalizer.Form.NFD)).replaceAll("").toUpperCase(Locale.ROOT);NORMAL.put(value,s);return s;
    }
    // Display keeps real accents and supported symbols; search remains accent-insensitive.
    private static boolean regional(int cp){return cp>=0x1f1e6&&cp<=0x1f1ff;}
    private static boolean emojiModifier(int cp){return cp==0xfe0e||cp==0xfe0f||cp==0x20e3||cp>=0x1f3fb&&cp<=0x1f3ff||cp>=0xe0020&&cp<=0xe007f;}
    private static boolean emoji(int cp){return cp>=0x1f000&&cp<=0x1faff||cp>=0x2600&&cp<=0x27bf||cp>=0x2300&&cp<=0x23ff||cp>=0x2b00&&cp<=0x2bff||cp==0x25aa||cp==0x25ab||cp==0x25b6||cp==0x25c0||cp>=0x25fb&&cp<=0x25fe||cp==0x3030||cp==0x303d||cp==0x3297||cp==0x3299;}
    private static char emojiCell(int cp){
        switch(cp){case 0x2600:case 0x1f31e:return '\ue001';case 0x2601:case 0x26c5:case 0x1f324:case 0x1f325:return '\ue002';
            case 0x2614:case 0x26c8:case 0x1f326:case 0x1f327:case 0x1f4a7:return '\ue003';case 0x2744:case 0x2603:case 0x1f328:return '\ue004';
            case 0x2764:case 0x1f493:case 0x1f494:case 0x1f495:case 0x1f496:case 0x1f497:case 0x1f498:case 0x1f499:case 0x1f49a:case 0x1f49b:case 0x1f49c:case 0x1f49d:case 0x1f5a4:case 0x1f90d:case 0x1f90e:case 0x1fa77:return '\ue005';
            case 0x1f600:case 0x1f603:case 0x1f604:case 0x1f60a:case 0x1f642:case 0x263a:case 0x1f60d:return '\ue006';
            case 0x1f614:case 0x1f622:case 0x1f625:case 0x1f62d:case 0x1f641:case 0x2639:return '\ue007';
            case 0x1f602:case 0x1f606:case 0x1f923:return '\ue008';case 0x2705:case 0x2714:case 0x2611:return '\ue009';
            case 0x26a0:case 0x2757:case 0x2755:return '\ue00a';case 0x1f525:return '\ue00b';case 0x2b50:case 0x1f31f:case 0x2728:return '\ue00c';
            case 0x260e:case 0x1f4de:case 0x1f4f1:return '\ue00d';case 0x1f3f3:case 0x1f3f4:case 0x1f6a9:return '\ue00f';
            case 0x1f4f7:case 0x1f4f8:return '\ue010';case 0x2709:case 0x1f4e7:return '\ue011';case 0x2753:case 0x2754:return '\ue012';case 0x1f514:case 0x1f515:return '\ue013';
            case 0x2b06:return '\ue014';case 0x2b07:return '\ue015';case 0x1f319:case 0x1f31b:case 0x1f31c:return '\ue016';
            default:return regional(cp)?'\ue00f':cp>=0x1f600&&cp<=0x1f64f?'\ue000':'\ue00e';}
    }
    static String cleanTransient(String value){
        if(value==null)return "";String normalized=Normalizer.normalize(value.toUpperCase(Locale.ROOT),Normalizer.Form.NFC);
        StringBuilder out=new StringBuilder(normalized.length());for(int i=0;i<normalized.length();){int cp=normalized.codePointAt(i);i+=Character.charCount(cp);
            // Keycap, regional pairs, skin tones, VS selectors, flag tags and joined emoji consume one visual cell.
            int firstNext=i<normalized.length()?normalized.codePointAt(i):-1;
            boolean keycap=(cp=='#'||cp=='*'||cp>='0'&&cp<='9')&&(firstNext==0x20e3||firstNext==0xfe0f&&i+1<normalized.length()&&normalized.codePointAt(i+1)==0x20e3);
            boolean markedEmoji=firstNext==0xfe0f&&(cp==0x00a9||cp==0x00ae||cp==0x2122||cp==0x2139||cp>=0x2194&&cp<=0x21ff);
            if(keycap||emoji(cp)||markedEmoji){
                if(regional(cp)&&regional(firstNext))i+=Character.charCount(firstNext);
                while(i<normalized.length()){int next=normalized.codePointAt(i);if(emojiModifier(next)){i+=Character.charCount(next);continue;}
                    if(next==0x200d){int after=i+1;if(after<normalized.length()){int joined=normalized.codePointAt(after);if(emoji(joined)||joined==0x2640||joined==0x2642){i=after+Character.charCount(joined);continue;}}}break;}
                if(keycap||markedEmoji&&EXTRA.containsKey((char)cp))out.append((char)cp);else if(cp<=Character.MAX_VALUE&&EXTRA.containsKey((char)cp))out.append((char)cp);else out.append(emojiCell(cp));
            }else if(cp=='\n'||cp=='\r')out.append((char)cp);else if(Character.isWhitespace(cp)||Character.isSpaceChar(cp))out.append(' ');
            else if(emojiModifier(cp)||cp==0x200d||Character.getType(cp)==Character.NON_SPACING_MARK)continue;
            else if(cp<128||cp<=Character.MAX_VALUE&&EXTRA.containsKey((char)cp))out.append((char)cp);else out.append('?');
        }return out.toString();
    }
    private static String display(String value){if(value==null)return "";String s=DISPLAY.get(value);if(s==null){s=cleanTransient(value);DISPLAY.put(value,s);}return s;}
    static void drawTransient(Canvas c,Paint p,String text,int x,int y,int k,int maxW){String s=cleanTransient(text);int fit=Math.max(0,(maxW+k)/(6*k));if(s.length()>fit)s=s.substring(0,fit);for(int n=0;n<s.length();n++){char ch=s.charAt(n);long g=glyph(ch);for(int row=0;row<7;row++){int bits=(int)(g>>(row*5))&31;for(int col=0;col<5;col++)if((bits&(16>>col))!=0)c.drawRect(x+(n*6+col)*k,y+row*k,x+(n*6+col+1)*k,y+(row+1)*k,p);}}}
    static int width(String s,int k) { return Math.max(0,(display(s).length()*6-1)*k); }
    static void clear(){TEXT.evictAll();NORMAL.evictAll();DISPLAY.evictAll();}
    static void draw(Canvas c,Paint p,String text,float x,float y,int k,int maxW) {
        if(k<1||maxW<k*5)return;String s=display(text);int fit=(maxW+k)/(6*k);
        if(s.length()>fit)s=fit>2?s.substring(0,fit-2)+"..":s.substring(0,fit);if(s.isEmpty())return;
        Bitmap bitmap=TEXT.get(s);
        if(bitmap==null){int w=s.length()*6-1;int[] pix=new int[w*7];for(int n=0;n<s.length();n++){char ch=s.charAt(n);long g=glyph(ch);for(int row=0;row<7;row++){int bits=(int)(g>>(row*5))&31;for(int col=0;col<5;col++)if((bits&(16>>col))!=0)pix[row*w+n*6+col]=0xFFFFFFFF;}}bitmap=Bitmap.createBitmap(pix,w,7,Bitmap.Config.ARGB_8888);TEXT.put(s,bitmap);}
        blit(c,p,bitmap,(int)x,(int)y,k);
    }
    static void blit(Canvas c,Paint p,Bitmap b,int x,int y,int k){int color=p.getColor();if(lastFilter==null||lastColor!=color){lastColor=color;lastFilter=new PorterDuffColorFilter(color,PorterDuff.Mode.SRC_IN);}p.setColorFilter(lastFilter);p.setFilterBitmap(false);DEST.set(x,y,x+b.getWidth()*k,y+b.getHeight()*k);c.drawBitmap(b,null,DEST,p);p.setColorFilter(null);}
}
