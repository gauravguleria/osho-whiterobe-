package in.whiterobe.meditation;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.DocumentsContract.Document;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.List;

/** Read-only, app-private offline audio provider using stable SAF-shaped URIs. */
public final class ManagedAudioProvider extends ContentProvider {
    private static final String[] DEFAULT_COLUMNS={
        Document.COLUMN_DOCUMENT_ID,Document.COLUMN_DISPLAY_NAME,Document.COLUMN_MIME_TYPE,
        Document.COLUMN_SIZE,Document.COLUMN_FLAGS,Document.COLUMN_LAST_MODIFIED
    };
    @Override public boolean onCreate(){return true;}

    static final class Path {
        final String category,collection,track;
        final boolean children;
        Path(Uri uri){
            List<String> p=uri.getPathSegments();
            // Store.tracks uses DocumentsContract.buildChildDocumentsUriUsingTree;
            // MediaPlayer receives buildDocumentUriUsingTree track URIs.
            if(p.size()!=2&&p.size()!=4&&p.size()!=5)throw new IllegalArgumentException("Invalid audio URI");
            if(!"tree".equals(p.get(0)))throw new IllegalArgumentException("Invalid audio URI");
            String[] root=p.get(1).split(":",-1);
            if(root.length!=2||!OfflineCollections.allowed(root[0])||!root[1].matches("[a-f0-9]{64}"))
                throw new IllegalArgumentException("Invalid collection");
            category=root[0];collection=root[1];children=p.size()==5;
            if(p.size()==2){track=null;return;}
            if(!"document".equals(p.get(2))||(children&&!"children".equals(p.get(4))))
                throw new IllegalArgumentException("Invalid audio URI");
            String doc=p.get(3);
            if(doc.equals(p.get(1))){track=null;return;}
            String prefix=p.get(1)+":";
            if(!doc.startsWith(prefix))throw new IllegalArgumentException("Invalid audio URI");
            String id=doc.substring(prefix.length());
            if(children||!id.matches("[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}"))throw new IllegalArgumentException("Invalid audio file");
            track=id;
        }
        String rootId(){return category+":"+collection;}
        File directory(android.content.Context c){return new File(new File(OfflineCollections.root(c),category),collection);}
    }

    @Override public Cursor query(Uri uri,String[] projection,String selection,String[] selectionArgs,String sortOrder){
        MatrixCursor cursor=new MatrixCursor(projection==null?DEFAULT_COLUMNS:projection);
        Path p=new Path(uri);
        try{
            JSONObject manifest=OfflineCollections.readManifest(p.directory(getContext()));
            JSONArray tracks=manifest.getJSONArray("tracks");
            if(p.children){
                for(int i=0;i<tracks.length();i++){
                    JSONObject track=tracks.getJSONObject(i);
                    File f=trackFile(p,track.getString("id"));
                    if(!f.isFile())continue;
                    add(cursor,p.rootId()+":"+track.getString("id"),track.getString("name"),
                        track.getString("mime"),f.length(),f.lastModified());
                }
            }else if(p.track==null){
                add(cursor,p.rootId(),manifest.getString("name"),Document.MIME_TYPE_DIR,0,p.directory(getContext()).lastModified());
            }else{
                JSONObject track=find(tracks,p.track);
                File f=trackFile(p,p.track);
                if(track!=null&&f.isFile())add(cursor,p.rootId()+":"+p.track,track.getString("name"),
                    track.getString("mime"),f.length(),f.lastModified());
            }
        }catch(Exception e){cursor.close();throw new IllegalArgumentException("Offline collection unavailable");}
        return cursor;
    }
    private void add(MatrixCursor cursor,String id,String name,String mime,long size,long modified){
        MatrixCursor.RowBuilder row=cursor.newRow();
        for(String column:cursor.getColumnNames()){
            if(Document.COLUMN_DOCUMENT_ID.equals(column))row.add(id);
            else if(Document.COLUMN_DISPLAY_NAME.equals(column))row.add(name);
            else if(Document.COLUMN_MIME_TYPE.equals(column))row.add(mime);
            else if(Document.COLUMN_SIZE.equals(column))row.add(size);
            else if(Document.COLUMN_FLAGS.equals(column))row.add(0);
            else if(Document.COLUMN_LAST_MODIFIED.equals(column))row.add(modified);
            else row.add(null);
        }
    }
    private File trackFile(Path p,String id)throws FileNotFoundException{
        if(!id.matches("[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}"))throw new FileNotFoundException("Invalid audio file");
        return new File(p.directory(getContext()),id+".audio");
    }
    private static JSONObject find(JSONArray tracks,String id){
        for(int i=0;i<tracks.length();i++){
            JSONObject item=tracks.optJSONObject(i);
            if(item!=null&&id.equals(item.optString("id")))return item;
        }
        return null;
    }
    @Override public String getType(Uri uri){
        Path p=new Path(uri);
        if(p.children||p.track==null)return Document.MIME_TYPE_DIR;
        try{
            JSONObject track=find(OfflineCollections.readManifest(p.directory(getContext())).getJSONArray("tracks"),p.track);
            return track==null?null:track.optString("mime","application/octet-stream");
        }catch(Exception e){return null;}
    }
    @Override public ParcelFileDescriptor openFile(Uri uri,String mode)throws FileNotFoundException{
        if(!"r".equals(mode))throw new FileNotFoundException("Read-only audio");
        try{
            Path p=new Path(uri);
            if(p.track==null||p.children)throw new FileNotFoundException("Audio file required");
            if(find(OfflineCollections.readManifest(p.directory(getContext())).getJSONArray("tracks"),p.track)==null)
                throw new FileNotFoundException("Audio file unavailable");
            return ParcelFileDescriptor.open(trackFile(p,p.track),ParcelFileDescriptor.MODE_READ_ONLY);
        }catch(Exception e){throw new FileNotFoundException("Audio file unavailable");}
    }
    @Override public Uri insert(Uri uri,ContentValues values){throw new UnsupportedOperationException("Read-only audio");}
    @Override public int delete(Uri uri,String selection,String[] selectionArgs){throw new UnsupportedOperationException("Read-only audio");}
    @Override public int update(Uri uri,ContentValues values,String selection,String[] selectionArgs){throw new UnsupportedOperationException("Read-only audio");}
}
