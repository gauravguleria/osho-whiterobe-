package in.whiterobe.meditation;

import android.content.SharedPreferences;
import org.json.*;
import java.util.*;

/** Standalone discourse sources and bookmarks never mutate meditation configuration or cursors. */
final class DiscourseLibrary {
    private static final String SERIES="listen:series", LAST="listen:lastSeries";
    private final SharedPreferences prefs;
    DiscourseLibrary(Store store){prefs=store.prefs;}
    static final class Series {
        final String id,title,uri;
        final boolean folder;
        final List<Store.Track> tracks;
        Series(String id,String title,String uri,boolean folder,List<Store.Track> tracks){
            this.id=id;this.title=title;this.uri=uri;this.folder=folder;this.tracks=Collections.unmodifiableList(new ArrayList<>(tracks));
        }
        JSONObject json(){
            JSONObject value=new JSONObject();Store.put(value,"id",id);Store.put(value,"title",title);
            Store.put(value,"uri",uri);Store.put(value,"folder",folder);
            JSONArray array=new JSONArray();for(Store.Track t:tracks)array.put(t.json());Store.put(value,"tracks",array);return value;
        }
        static Series from(JSONObject value){
            List<Store.Track> tracks=new ArrayList<>();JSONArray a=value.optJSONArray("tracks");
            if(a!=null)for(int i=0;i<a.length();i++){JSONObject item=a.optJSONObject(i);if(item!=null)tracks.add(Store.Track.from(item));}
            return new Series(value.optString("id"),value.optString("title"),value.optString("uri"),value.optBoolean("folder"),tracks);
        }
    }
    List<Series> list(){
        List<Series> result=new ArrayList<>();JSONArray saved=Store.arr(prefs.getString(SERIES,"[]"));
        for(int i=0;i<saved.length();i++){JSONObject o=saved.optJSONObject(i);if(o!=null){Series s=Series.from(o);if(!s.id.isEmpty())result.add(s);}}
        return result;
    }
    Series find(String id){for(Series s:list())if(s.id.equals(id))return s;return null;}
    Series findUri(String uri){for(Series s:list())if(s.uri.equals(uri))return s;return null;}
    Series upsert(String uri,String title,boolean folder,List<Store.Track> tracks){
        if(tracks.isEmpty())throw new IllegalArgumentException("No audio selected");
        List<Series> saved=list();Series prev=findUri(uri);
        Series next=new Series(prev==null?UUID.nameUUIDFromBytes(uri.getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString():prev.id,title,uri,folder,tracks);
        boolean found=false;
        for(int i=0;i<saved.size();i++)if(saved.get(i).id.equals(next.id)){saved.set(i,next);found=true;break;}
        if(!found)saved.add(next);save(saved);return next;
    }
    void remove(String id){
        List<Series> saved=list();saved.removeIf(s->s.id.equals(id));save(saved);
        // Stable ID preserves bookmarks if the same source is imported again.
        // Removing a library row never deletes the original audio.
    }
    private void save(List<Series> series){
        JSONArray a=new JSONArray();for(Series s:series)a.put(s.json());
        if(!prefs.edit().putString(SERIES,a.toString()).commit())throw new IllegalStateException("Could not save series");
    }
    private static String trackKey(String id,String uri){return "listen:track:"+id+"|"+uri;}
    long offset(String id,String uri){return Math.max(0,prefs.getLong(trackKey(id,uri)+":position",0L));}
    boolean completed(String id,String uri){return prefs.getBoolean(trackKey(id,uri)+":complete",false);}
    String latest(String id){return prefs.getString("listen:cursor:"+id,"");}
    String lastSeries(){return prefs.getString(LAST,"");}
    boolean cursorFinished(String id){String cursor=latest(id);return prefs.getBoolean("listen:cursorFinished:"+id,completed(id,cursor)&&offset(id,cursor)==0);}
    boolean openCursor(Series s){return !cursorFinished(s.id)&&s.tracks.stream().anyMatch(t->t.uri.equals(latest(s.id)));}
    void checkpoint(String id,String uri,long position,boolean finished){
        if(id.isEmpty()||uri.isEmpty())return;
        SharedPreferences.Editor e=prefs.edit().putString(LAST,id).putString("listen:cursor:"+id,uri)
            .putLong(trackKey(id,uri)+":position",finished?0L:Math.max(0,position))
            .putBoolean("listen:cursorFinished:"+id,finished);
        if(finished)e.putBoolean(trackKey(id,uri)+":complete",true);
        e.apply();
    }
    int completedCount(Series s){int n=0;for(Store.Track track:s.tracks)if(completed(s.id,track.uri))n++;return n;}
    int preferredIndex(Series s){
        List<String> ids=new ArrayList<>();for(Store.Track track:s.tracks)ids.add(track.uri);
        return DiscourseProgress.preferredIndex(ids,latest(s.id),cursorFinished(s.id),uri->completed(s.id,uri),uri->offset(s.id,uri));
    }
    Plan plan(Series s,int index){
        if(index<0||index>=s.tracks.size())throw new IllegalArgumentException("Select a talk");
        Plan.Entry e=new Plan.Entry();e.stage=s.title;e.key=s.id;e.tracks=s.tracks;e.index=index;
        e.position=offset(s.id,s.tracks.get(index).uri);e.resume=true;e.manual=true;
        Plan p=new Plan();p.entries.add(e);return p;
    }
}
