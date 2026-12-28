package in.whiterobe.meditation;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.CancellationSignal;
import android.os.OperationCanceledException;
import android.provider.DocumentsContract;
import org.json.*;
import java.util.*;

final class Store {
    static final String[] STAGES={"Gathering music","Celebration & silence","Discourse & jokes","Closing meditation"};
    static final String[] CLOSE={"Music","Kirtan","Gibberish"};
    final Context context;
    final SharedPreferences prefs;
    Store(Context c){context=c.getApplicationContext();prefs=context.getSharedPreferences("white_robe",Context.MODE_PRIVATE);}
    static JSONObject obj(String s){try{return new JSONObject(s);}catch(Exception e){return new JSONObject();}}
    static JSONArray arr(String s){try{return new JSONArray(s);}catch(Exception e){return new JSONArray();}}
    static JSONObject put(JSONObject o,String k,Object v){try{o.put(k,v);return o;}catch(JSONException e){throw new IllegalStateException(e);}}
    static JSONObject row(boolean discourse, int minutes){
        JSONObject r=new JSONObject();
        put(r,"id",UUID.randomUUID().toString());put(r,"folder","");put(r,"folderName","");
        put(r,"file","");put(r,"fileName","");put(r,"minutes",minutes);put(r,"resume",discourse);put(r,"silence",false);
        return r;
    }
    static JSONObject defaults(){
        JSONObject cfg=new JSONObject();JSONArray stages=new JSONArray();
        for(int i=0;i<4;i++){
            JSONObject s=new JSONObject();put(s,"enabled",i!=0);put(s,"multiple",false);
            JSONArray rows=new JSONArray();if(i!=3)rows.put(row(i==2,i==0?10:i==2?50:0));
            put(s,"rows",rows);stages.put(s);
        }
        put(cfg,"stages",stages);
        JSONArray closing=new JSONArray();for(int i=0;i<3;i++)closing.put(row(false,0));
        put(cfg,"closing",closing);put(cfg,"rotation","Music,Kirtan,Gibberish");
        put(cfg,"closingMode","Rotate");put(cfg,"startTime","18:40");put(cfg,"autoCheck",true);
        return cfg;
    }
    JSONObject config(){
        if(!prefs.contains("config"))save(defaults());
        return obj(prefs.getString("config","{}"));
    }
    void save(JSONObject config){if(!prefs.edit().putString("config",config.toString()).commit())throw new IllegalStateException("Settings could not be saved");}
    JSONObject stage(JSONObject cfg,int i){return cfg.optJSONArray("stages").optJSONObject(i);}
    JSONArray rows(JSONObject cfg,int i){return stage(cfg,i).optJSONArray("rows");}
    static class Track {
        final String uri,name;
        Track(String uri,String name){this.uri=uri;this.name=name;}
        JSONObject json(){JSONObject o=new JSONObject();put(o,"uri",uri);put(o,"name",name);return o;}
        static Track from(JSONObject o){return new Track(o.optString("uri"),o.optString("name"));}
    }
    String label(Uri file){return label(file,null);}
    String label(Uri file,CancellationSignal cancel){
        if(cancel!=null)cancel.throwIfCanceled();
        try(Cursor c=context.getContentResolver().query(file,new String[]{DocumentsContract.Document.COLUMN_DISPLAY_NAME},null,null,null,cancel)){
            if(cancel!=null)cancel.throwIfCanceled();
            if(c!=null&&c.moveToFirst()&&c.getString(0)!=null)return c.getString(0);
        }catch(OperationCanceledException e){throw e;}
        catch(Exception e){if(cancel!=null)cancel.throwIfCanceled();log("WARN","Library label unavailable: "+e.getClass().getSimpleName());}
        return "Selected audio";
    }
    List<Track> tracks(String folder) throws Exception {return tracks(folder,null);}
    List<Track> tracks(String folder,CancellationSignal cancel) throws Exception {
        if(cancel!=null)cancel.throwIfCanceled();
        List<Track> result=new ArrayList<>();
        Uri uri=Uri.parse(folder);if(!"content".equals(uri.getScheme()))throw new IllegalArgumentException("Invalid folder");
        scan(uri,DocumentsContract.getTreeDocumentId(uri),"",result,0,new HashSet<>(),cancel);
        if(cancel!=null)cancel.throwIfCanceled();
        result.sort((a,b)->{int cmp=Rotation.compareNames(a.name,b.name);return cmp==0?a.uri.compareTo(b.uri):cmp;});
        if(cancel!=null)cancel.throwIfCanceled();
        return result;
    }
    private void scan(Uri tree,String doc,String prefix,List<Track> out,int depth,Set<String> visited,CancellationSignal cancel)throws Exception{
        if(cancel!=null)cancel.throwIfCanceled();
        if(depth>12||!visited.add(doc))return;
        Uri children=DocumentsContract.buildChildDocumentsUriUsingTree(tree,doc);
        try(Cursor c=context.getContentResolver().query(children,new String[]{
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,DocumentsContract.Document.COLUMN_DISPLAY_NAME,DocumentsContract.Document.COLUMN_MIME_TYPE},null,null,null,cancel)){
            if(c==null)throw new java.io.IOException("Folder unavailable");
            while(true){
                if(cancel!=null)cancel.throwIfCanceled();
                if(!c.moveToNext())break;
                if(out.size()>=10000)throw new java.io.IOException("Select a smaller audio folder");
                String id=c.getString(0),name=c.getString(1),mime=c.getString(2);if(name==null)continue;
                if(DocumentsContract.Document.MIME_TYPE_DIR.equals(mime))scan(tree,id,prefix+name+"/",out,depth+1,visited,cancel);
                else if((mime!=null&&mime.startsWith("audio/"))||name.toLowerCase(Locale.ROOT).matches(".*\\.(mp3|m4a|aac|wav|flac|ogg|opus|mp4|amr|3gp|wma)$"))
                    out.add(new Track(DocumentsContract.buildDocumentUriUsingTree(tree,id).toString(),prefix+name));
            }
        }
    }
    List<Track> source(JSONObject row)throws Exception{
        if(!row.optString("file").isEmpty()){
            Uri file=Uri.parse(row.optString("file"));
            if(!"content".equals(file.getScheme()))throw new IllegalArgumentException("Invalid file");
            try(android.os.ParcelFileDescriptor fd=context.getContentResolver().openFileDescriptor(file,"r")){
                if(fd==null)throw new java.io.IOException("File unavailable");
            }
            return Collections.singletonList(new Track(row.optString("file"),row.optString("fileName")));
        }
        if(row.optString("folder").isEmpty())throw new IllegalArgumentException("Choose a folder or audio file");
        return tracks(row.optString("folder"));
    }
    // Best-effort duration of the selected local recording, without loading
    // the audio stream into memory or fetching anything from the internet.
    long durationMs(Track track){
        android.media.MediaMetadataRetriever meta=null;
        try{meta=new android.media.MediaMetadataRetriever();
            meta.setDataSource(context,Uri.parse(track.uri));
            String value=meta.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION);
            return value==null?0:Math.max(0,Long.parseLong(value));
        }catch(Exception e){return 0;}finally{if(meta!=null)try{meta.release();}catch(Exception ignored){}}
    }
    JSONObject cursor(String key){return obj(prefs.getString("cursor:"+key,"{}"));}
    void checkpoint(String key,String file,long offset){
        JSONObject p=new JSONObject();put(p,"file",file);put(p,"offset",Math.max(0,offset));
        prefs.edit().putString("cursor:"+key,p.toString()).apply();
    }
    static String today(){return new java.text.SimpleDateFormat("yyyy-MM-dd",Locale.ROOT).format(new Date());}
    void rotated(String key,String file){prefs.edit().putString("last:"+key,file).putString("lastDay:"+key,today()).apply();}
    String last(String key){return prefs.getString("last:"+key,"");}
    boolean rotatedToday(String key){return today().equals(prefs.getString("lastDay:"+key,""));}
    static String key(JSONObject row){
        return row.optString("id")+"|"+row.optString("folder")+"|"+row.optString("file");
    }
    int closingIndex(){
        int next=prefs.getInt("closingIndex",0);
        return today().equals(prefs.getString("closingDay",""))?Math.max(0,next-1):next;
    }
    void advanceClosing(){
        if(!today().equals(prefs.getString("closingDay","")))
            prefs.edit().putInt("closingIndex",prefs.getInt("closingIndex",0)+1).putString("closingDay",today()).apply();
    }
    synchronized void log(String level,String detail){
        // No raw file paths, filenames, URLs, exception messages, or user-entered text.
        synchronized(Store.class){
            JSONArray old=arr(prefs.getString("diagnostics","[]"));JSONArray next=new JSONArray();
            for(int i=Math.max(0,old.length()-499);i<old.length();i++)next.put(old.optJSONObject(i));
            JSONObject event=new JSONObject();put(event,"time",System.currentTimeMillis());put(event,"level",level);put(event,"message",detail);
            next.put(event);prefs.edit().putString("diagnostics",next.toString()).commit();
        }
    }
    void history(String stage,String file,long from,long to,String result){
        synchronized(Store.class){
            JSONArray old=arr(prefs.getString("history","[]"));JSONArray next=new JSONArray();
            for(int i=Math.max(0,old.length()-999);i<old.length();i++)next.put(old.optJSONObject(i));
            JSONObject event=new JSONObject();put(event,"time",System.currentTimeMillis());put(event,"stage",stage);
            put(event,"file",file);put(event,"from",from);put(event,"to",to);put(event,"result",result);
            next.put(event);prefs.edit().putString("history",next.toString()).apply();
        }
    }
}
