package in.whiterobe.meditation;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.provider.DocumentsContract;
import android.provider.DocumentsContract.Document;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Copies explicitly selected, user-provided SAF audio into private offline collections. */
final class OfflineCollections {
    private static final String[] CATEGORIES={"gathering","celebration","discourses"};
    private static final ExecutorService WORKER=Executors.newSingleThreadExecutor();
    private static final int MAX_TRACKS=10000;
    private static final long STALE_AGE=24L*60*60*1000;

    static final class Item {
        final Store.Track track;
        final long bytes,modified;
        Item(Store.Track track,long bytes){this(track,bytes,-1);}
        Item(Store.Track track,long bytes,long modified){this.track=track;this.bytes=bytes;this.modified=modified;}
    }
    static final class Preview {
        final List<Item> items;
        final long knownBytes,availableBytes;
        final int unknownCount;
        Preview(List<Item> items,long availableBytes){
            this.items=Collections.unmodifiableList(new ArrayList<>(items));this.availableBytes=availableBytes;
            long known=0;int unknown=0;
            for(Item item:items)if(item.bytes<0)unknown++;else known=CollectionMath.add(known,item.bytes);
            knownBytes=known;unknownCount=unknown;
        }
    }
    static final class Saved {
        final Uri treeUri;
        final String name;
        final int files;
        final long bytes;
        Saved(Uri treeUri,String name,int files,long bytes){this.treeUri=treeUri;this.name=name;this.files=files;this.bytes=bytes;}
    }
    static final class Progress {
        final long bytes,knownBytes;
        final int completed,total,unknownCount;
        final boolean paused;
        Progress(long bytes,long knownBytes,int completed,int total,int unknownCount,boolean paused){
            this.bytes=bytes;this.knownBytes=knownBytes;this.completed=completed;this.total=total;
            this.unknownCount=unknownCount;this.paused=paused;
        }
    }
    interface Listener {
        void onProgress(Progress progress);
        void onComplete(Uri treeUri,int files,int duplicates);
        void onError(String message);
        void onCancelled();
    }

    private OfflineCollections() {}
    static File root(Context c){return new File(c.getFilesDir(),"offline_audio");}
    static boolean allowed(String category){return Arrays.asList(CATEGORIES).contains(category);}
    static long availableBytes(Context c){return CollectionMath.usable(c.getFilesDir().getUsableSpace());}
    static String authority(Context c){return c.getPackageName()+".audio";}
    static Uri treeUri(Context c,String category,String id){
        return DocumentsContract.buildTreeDocumentUri(authority(c),category+":"+id);
    }

    /** Call off UI thread; lists intact, published collections, even if no source row points to them yet. */
    static List<Saved> list(Context c,String category){
        if(!allowed(category))throw new IllegalArgumentException("Invalid category");
        ArrayList<Saved> saved=new ArrayList<>();
        File[] folders=new File(root(c),category).listFiles();
        if(folders==null)return saved;
        for(File f:folders){
            if(!f.isDirectory()||!f.getName().matches("[a-f0-9]{64}"))continue;
            try{
                JSONObject manifest=readManifest(f);
                JSONArray tracks=manifest.getJSONArray("tracks");
                if(tracks.length()==0)continue;
                long total=0;
                for(int i=0;i<tracks.length();i++){
                    JSONObject track=tracks.getJSONObject(i);
                    File audio=existingTrack(f,track);
                    total=CollectionMath.add(total,audio.length());
                }
                saved.add(new Saved(treeUri(c,category,f.getName()),manifest.getString("name"),tracks.length(),total));
            }catch(Exception ignored){}
        }
        saved.sort((a,b)->a.name.compareToIgnoreCase(b.name));
        return Collections.unmodifiableList(saved);
    }

    /** Call off UI thread; SAF metadata providers may be slow. */
    static Preview preview(Context c,List<Store.Track> tracks){
        Map<String,Item> unique=new LinkedHashMap<>();
        for(Store.Track track:tracks){
            if(track==null||track.uri==null||unique.containsKey(track.uri))continue;
            Uri uri=Uri.parse(track.uri);
            if(!"content".equals(uri.getScheme()))continue;
            if(unique.size()>=MAX_TRACKS)throw new IllegalArgumentException("Select a smaller collection");
            long bytes=-1,modified=-1;
            try(Cursor cursor=c.getContentResolver().query(uri,new String[]{OpenableColumns.SIZE,Document.COLUMN_LAST_MODIFIED},null,null,null)){
                if(cursor!=null&&cursor.moveToFirst()){
                    int size=cursor.getColumnIndex(OpenableColumns.SIZE),date=cursor.getColumnIndex(Document.COLUMN_LAST_MODIFIED);
                    if(size>=0&&!cursor.isNull(size))bytes=Math.max(-1,cursor.getLong(size));
                    if(date>=0&&!cursor.isNull(date))modified=Math.max(-1,cursor.getLong(date));
                }
            }catch(Exception ignored){
                // Older/non-document SAF providers may not recognize last_modified.
                try(Cursor cursor=c.getContentResolver().query(uri,new String[]{OpenableColumns.SIZE},null,null,null)){
                    if(cursor!=null&&cursor.moveToFirst()&&!cursor.isNull(0))bytes=Math.max(-1,cursor.getLong(0));
                }catch(Exception ignoredSize){}
            }
            unique.put(track.uri,new Item(track,bytes,modified));
        }
        return new Preview(new ArrayList<>(unique.values()),availableBytes(c));
    }

    static Job start(Context c,String category,String name,List<Item> selected,Listener listener){
        if(!allowed(category)||selected==null||listener==null)throw new IllegalArgumentException("Invalid offline collection");
        LinkedHashMap<String,Item> unique=new LinkedHashMap<>();
        for(Item item:selected){
            if(item==null||item.track==null||item.track.uri==null||
                    !"content".equals(Uri.parse(item.track.uri).getScheme()))throw new IllegalArgumentException("Invalid audio source");
            unique.putIfAbsent(item.track.uri,item);
        }
        if(unique.isEmpty()||unique.size()>MAX_TRACKS)throw new IllegalArgumentException("Select audio files");
        Job job=new Job(c.getApplicationContext(),category,name,new ArrayList<>(unique.values()),listener,selected.size()-unique.size());
        WORKER.execute(job);
        return job;
    }

    static final class Job implements Runnable {
        private final Context context;
        private final String category,name;
        private final List<Item> items;
        private final Listener listener;
        private final Handler main=new Handler(Looper.getMainLooper());
        private final Object control=new Object();
        private final int selectionDuplicates,unknown;
        private final long known;
        private volatile boolean paused,cancelled,finished;
        private volatile long bytes=0;
        private volatile int completed=0;
        private long lastPosted=0;

        Job(Context context,String category,String name,List<Item> items,Listener listener,int selectionDuplicates){
            this.context=context;this.category=category;this.name=name==null||name.trim().isEmpty()?"Offline collection":name;
            this.items=items;this.listener=listener;this.selectionDuplicates=selectionDuplicates;
            Preview p=new Preview(items,0);known=p.knownBytes;unknown=p.unknownCount;
        }
        boolean isPaused(){return paused&&!finished;}
        boolean isFinished(){return finished;}
        void pause(){synchronized(control){if(finished||cancelled)return;paused=true;}publish();}
        void resume(){synchronized(control){if(finished||cancelled)return;paused=false;control.notifyAll();}publish();}
        void cancel(){synchronized(control){if(finished)return;cancelled=true;paused=false;control.notifyAll();}}
        private void check()throws InterruptedIOException{
            synchronized(control){
                while(paused&&!cancelled)try{control.wait();}catch(InterruptedException e){Thread.currentThread().interrupt();throw new InterruptedIOException("Import interrupted");}
                if(cancelled||Thread.currentThread().isInterrupted())throw new InterruptedIOException("Import cancelled");
            }
        }
        private void publish(){
            Progress snapshot=new Progress(bytes,known,completed,items.size(),unknown,paused);
            main.post(()->listener.onProgress(snapshot));
        }
        private void publishOccasionally(){
            long now=android.os.SystemClock.elapsedRealtime();
            if(now-lastPosted>=250){lastPosted=now;publish();}
        }
        private void addBytes(int count){bytes=CollectionMath.add(bytes,count);publishOccasionally();}
        public void run(){
            File staging=null;
            try{
                check();
                File categoryDir=new File(root(context),category);
                if(!categoryDir.isDirectory()&&!categoryDir.mkdirs())throw new IOException("Could not create private storage");
                cleanupOldStaging(categoryDir);
                String id=selectionId(category,items);
                File destination=new File(categoryDir,id);
                if(destination.isDirectory()){
                    JSONArray already=readManifest(destination).getJSONArray("tracks");
                    if(already.length()==0)throw new IOException("Offline collection unavailable");
                    for(int i=0;i<already.length();i++){
                        existingTrack(destination,already.getJSONObject(i));
                    }
                    check();
                    synchronized(control){check();finished=true;}
                    completed=items.size();publish();
                    main.post(()->listener.onComplete(treeUri(context,category,id),already.length(),selectionDuplicates+items.size()));
                    return;
                }
                if(known>availableBytes(context))throw new IOException("Not enough available storage");
                staging=new File(categoryDir,".partial-"+UUID.randomUUID());
                if(!staging.mkdir())throw new IOException("Could not prepare private storage");
                JSONObject manifest=new JSONObject();manifest.put("name",name);
                JSONArray tracks=new JSONArray();manifest.put("tracks",tracks);
                Set<String> hashes=new HashSet<>();
                int duplicateCount=selectionDuplicates;
                byte[] buffer=new byte[128*1024];
                for(Item item:items){
                    check();
                    String trackId=UUID.randomUUID().toString();
                    File output=new File(staging,trackId+".audio");
                    MessageDigest digest=MessageDigest.getInstance("SHA-256");
                    Uri uri=Uri.parse(item.track.uri);
                    long copied=0;
                    if(item.bytes>=0&&!CollectionMath.fits(context.getFilesDir().getUsableSpace(),item.bytes))throw new IOException("Not enough available storage");
                    try(InputStream in=context.getContentResolver().openInputStream(uri);
                        FileOutputStream out=new FileOutputStream(output)){
                        if(in==null)throw new IOException("Selected audio is unavailable");
                        int n;
                        while((n=in.read(buffer))!=-1){
                            check();
                            if(n==0)continue;
                            if(!CollectionMath.fits(context.getFilesDir().getUsableSpace(),n))throw new IOException("Storage is full");
                            out.write(buffer,0,n);digest.update(buffer,0,n);
                            copied=CollectionMath.add(copied,n);addBytes(n);
                        }
                        out.getFD().sync();
                    }
                    if(copied==0)throw new IOException("An audio file is empty");
                    if(item.bytes>=0&&copied!=item.bytes)throw new IOException("An audio file changed during import; select it again");
                    String hash=hex(digest.digest());
                    if(!hashes.add(hash)){
                        duplicateCount++;
                        if(!output.delete())throw new IOException("Could not remove temporary duplicate file");
                    }else{
                        String mime="audio/*";
                        try{String type=context.getContentResolver().getType(uri);if(type!=null&&type.startsWith("audio/"))mime=type;}catch(Exception ignored){}
                        JSONObject entry=new JSONObject();entry.put("id",trackId);entry.put("name",item.track.name==null?"Audio":item.track.name);
                        entry.put("size",copied);entry.put("mime",mime);tracks.put(entry);
                    }
                    completed++;publish();
                }
                check();
                try(FileOutputStream output=new FileOutputStream(new File(staging,"manifest.json"))){
                    output.write(manifest.toString().getBytes(StandardCharsets.UTF_8));output.getFD().sync();
                }
                synchronized(control){
                    check();
                    if(!staging.renameTo(destination))throw new IOException("Could not finalize offline collection");
                    staging=null;finished=true;
                }
                final int count=tracks.length(),duplicates=duplicateCount;
                main.post(()->listener.onComplete(treeUri(context,category,id),count,duplicates));
            }catch(InterruptedIOException e){
                finished=true;
                if(staging!=null)removeOwnedTree(staging);
                main.post(listener::onCancelled);
            }catch(Exception e){
                finished=true;
                if(staging!=null)removeOwnedTree(staging);
                String message=e instanceof IOException?e.getMessage():"Offline import failed; check the source and try again";
                if(message==null||message.length()>120||!Arrays.asList("Could not create private storage","Offline collection unavailable",
                    "Not enough available storage","Could not prepare private storage","Selected audio is unavailable","Storage is full",
                    "An audio file is empty","An audio file changed during import; select it again","Could not remove temporary duplicate file",
                    "Could not finalize offline collection").contains(message))
                    message="Offline import failed; check the source and available storage";
                String error=message;
                if(cancelled)main.post(listener::onCancelled);else main.post(()->listener.onError(error));
            }
        }
    }
    private static String selectionId(String category,List<Item> items)throws Exception{
        MessageDigest digest=MessageDigest.getInstance("SHA-256");
        digest.update(category.getBytes(StandardCharsets.UTF_8));
        ArrayList<String> identifiers=new ArrayList<>();
        for(Item item:items)identifiers.add(item.track.uri+"|"+item.bytes+"|"+item.modified);
        Collections.sort(identifiers);
        for(String identifier:identifiers){
            // Delimit entries so distinct selections cannot collide by concatenation.
            digest.update((byte)0);digest.update(identifier.getBytes(StandardCharsets.UTF_8));
        }
        return hex(digest.digest());
    }
    private static String hex(byte[] bytes){
        StringBuilder value=new StringBuilder(bytes.length*2);
        for(byte b:bytes){int v=b&255;value.append(Character.forDigit(v>>>4,16)).append(Character.forDigit(v&15,16));}
        return value.toString();
    }
    private static File existingTrack(File collection,JSONObject track)throws Exception{
        String id=track.getString("id");
        if(!id.matches("[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}"))
            throw new IOException("Offline collection unavailable");
        File audio=new File(collection,id+".audio");
        if(!audio.isFile()||audio.length()!=track.getLong("size"))throw new IOException("Offline collection unavailable");
        return audio;
    }
    static JSONObject readManifest(File collection)throws Exception{
        File file=new File(collection,"manifest.json");
        if(!file.isFile()||file.length()>16L*1024*1024)throw new IOException("Offline collection unavailable");
        try(InputStream in=new FileInputStream(file); ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] buffer=new byte[8192];int n;long total=0;
            while((n=in.read(buffer))!=-1){total+=n;if(total>16L*1024*1024)throw new IOException("Offline collection unavailable");out.write(buffer,0,n);}
            return new JSONObject(new String(out.toByteArray(),StandardCharsets.UTF_8));
        }
    }
    private static void cleanupOldStaging(File categoryDir){
        File[] files=categoryDir.listFiles();if(files==null)return;
        long cutoff=System.currentTimeMillis()-STALE_AGE;
        for(File f:files)if(f.getName().startsWith(".partial-")&&f.lastModified()<cutoff)removeOwnedTree(f);
    }
    private static void removeOwnedTree(File f){
        File[] children=f.listFiles();if(children!=null)for(File child:children)removeOwnedTree(child);
        f.delete();
    }
}
