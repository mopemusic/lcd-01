package br.com.pip.lcdlauncher;

import android.content.*;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.*;

/** Exposes only a checked update APK in private cache, and only to the installer. */
public final class UpdateFileProvider extends ContentProvider {
    static final String MIME="application/vnd.android.package-archive";
    static final String NAME="LCD-01-update.apk";
    static File file(Context c){return new File(new File(c.getCacheDir(),"lcd-update"),NAME);}
    static Uri uri(Context c){return Uri.parse("content://"+c.getPackageName()+".update/"+NAME);}
    private File checked(Uri uri)throws FileNotFoundException{if(getContext()==null||!uri(getContext()).equals(uri))throw new FileNotFoundException("Unknown file");File f=file(getContext());if(!f.isFile())throw new FileNotFoundException("Update missing");return f;}
    @Override public boolean onCreate(){return true;}
    @Override public String getType(Uri uri){return MIME;}
    @Override public ParcelFileDescriptor openFile(Uri uri,String mode)throws FileNotFoundException{if(!"r".equals(mode))throw new FileNotFoundException("Read only");return ParcelFileDescriptor.open(checked(uri),ParcelFileDescriptor.MODE_READ_ONLY);}
    @Override public Cursor query(Uri uri,String[] projection,String selection,String[] args,String sort){String[] cols=projection==null?new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE}:projection;MatrixCursor c=new MatrixCursor(cols);try{File f=checked(uri);Object[] row=new Object[cols.length];for(int i=0;i<cols.length;i++){if(OpenableColumns.DISPLAY_NAME.equals(cols[i]))row[i]=NAME;else if(OpenableColumns.SIZE.equals(cols[i]))row[i]=f.length();}c.addRow(row);}catch(FileNotFoundException ignored){}return c;}
    @Override public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
    @Override public int update(Uri u,ContentValues v,String s,String[] a){throw new UnsupportedOperationException();}
    @Override public int delete(Uri u,String s,String[] a){throw new UnsupportedOperationException();}
}
