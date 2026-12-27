package in.whiterobe.meditation;

import org.json.*;
import java.util.*;

final class Plan {
    static class Entry {
        String stage,key;
        List<Store.Track> tracks;
        int index;
        long position,budget,selectedDuration;
        boolean resume,silence,manual;
        JSONObject json(){
            JSONObject o=new JSONObject();Store.put(o,"stage",stage);Store.put(o,"key",key);
            JSONArray a=new JSONArray();for(Store.Track t:tracks)a.put(t.json());Store.put(o,"tracks",a);
            Store.put(o,"index",index);Store.put(o,"position",position);Store.put(o,"budget",budget);Store.put(o,"selectedDuration",selectedDuration);
            Store.put(o,"resume",resume);Store.put(o,"silence",silence);Store.put(o,"manual",manual);return o;
        }
        static Entry from(JSONObject o){
            Entry e=new Entry();e.stage=o.optString("stage");e.key=o.optString("key");e.tracks=new ArrayList<>();
            JSONArray a=o.optJSONArray("tracks");for(int i=0;i<a.length();i++)e.tracks.add(Store.Track.from(a.optJSONObject(i)));
            e.index=o.optInt("index");e.position=o.optLong("position");e.budget=o.optLong("budget");e.selectedDuration=o.optLong("selectedDuration");
            e.resume=o.optBoolean("resume");e.silence=o.optBoolean("silence");e.manual=o.optBoolean("manual");return e;
        }
        String title(){return silence?"Silence":tracks.get(index).name;}
    }
    final List<Entry> entries=new ArrayList<>();boolean rotateClosing;
    JSONObject json(){JSONObject o=new JSONObject();JSONArray a=new JSONArray();for(Entry e:entries)a.put(e.json());Store.put(o,"entries",a);Store.put(o,"rotateClosing",rotateClosing);return o;}
    static Plan from(JSONObject o){Plan p=new Plan();JSONArray a=o.optJSONArray("entries");if(a!=null)for(int i=0;i<a.length();i++)p.entries.add(Entry.from(a.optJSONObject(i)));p.rotateClosing=o.optBoolean("rotateClosing");return p;}
    static Plan build(Store store,JSONObject config,boolean manual)throws Exception{
        Plan p=new Plan();
        for(int i=0;i<4;i++){
            JSONObject stage=store.stage(config,i);if(!stage.optBoolean("enabled"))continue;
            if(i==3&&"Rotate".equals(config.optString("closingMode"))){
                List<Integer> sequence=configuredClosingSequence(config);
                int category=Rotation.closingCategory(sequence,store.closingIndex(),config.optInt("closingOverride",-1),manual,closingAvailable(config));
                JSONObject row=config.optJSONArray("closing").optJSONObject(category);
                p.entries.add(entry(store,row,"Closing · "+Store.CLOSE[category],manual));
                p.rotateClosing=!manual;
            }else{
                JSONArray rows=store.rows(config,i);int count=stage.optBoolean("multiple")?rows.length():Math.min(rows.length(),1);
                if(count==0)throw new IllegalArgumentException("Add an entry for "+Store.STAGES[i]);
                for(int j=0;j<count;j++)p.entries.add(entry(store,rows.optJSONObject(j),Store.STAGES[i],manual));
            }
        }
        if(p.entries.isEmpty())throw new IllegalArgumentException("Enable at least one stage.");
        return p;
    }
    static boolean[] closingAvailable(JSONObject config){
        JSONArray rows=config.optJSONArray("closing");boolean[] available=new boolean[Store.CLOSE.length];
        if(rows!=null)for(int i=0;i<available.length;i++){JSONObject r=rows.optJSONObject(i);available[i]=r!=null&&(r.optBoolean("silence")||!r.optString("folder").isEmpty()||!r.optString("file").isEmpty());}
        return available;
    }
    static List<Integer> configuredClosingSequence(JSONObject config){
        return Rotation.configuredCategories(closingSequence(config.optString("rotation")),closingAvailable(config));
    }
    static List<Integer> closingSequence(String value){
        List<Integer> sequence=new ArrayList<>();
        for(String word:value.split(",")){
            int category=-1;for(int i=0;i<Store.CLOSE.length;i++)if(Store.CLOSE[i].equalsIgnoreCase(word.trim()))category=i;
            if(category<0)return Collections.emptyList();sequence.add(category);
        }
        return sequence;
    }
    static Entry entry(Store store,JSONObject r,String stage,boolean manual)throws Exception{
        if(r==null)throw new IllegalArgumentException("Configure "+stage);
        Entry e=new Entry();e.stage=stage;e.key=Store.key(r);e.manual=manual&&r.optBoolean("custom");e.budget=Math.max(0,Math.min(600,r.optInt("minutes")))*60000L;
        e.silence=r.optBoolean("silence");e.resume=r.optBoolean("resume");
        e.tracks=new ArrayList<>();
        if(e.silence){if(e.budget==0)throw new IllegalArgumentException(stage+": silence needs a duration.");return e;}
        try{e.tracks=store.source(r);}catch(Exception ex){store.log("ERROR","Source load failed: "+ex.getClass().getSimpleName());throw new IllegalArgumentException(stage+": choose an accessible local audio folder or file.");}
        if(e.tracks.isEmpty())throw new IllegalArgumentException(stage+": no audio files found.");
        if(e.resume){
            JSONObject c=store.cursor(e.key);String file=c.optString("file");
            for(int i=0;i<e.tracks.size();i++)if(e.tracks.get(i).uri.equals(file)){e.index=i;e.position=c.optLong("offset");break;}
        }else if(!e.manual){
            List<String> ids=new ArrayList<>();for(Store.Track t:e.tracks)ids.add(t.uri);
            e.index=Rotation.chooseForDay(ids,store.last(e.key),store.rotatedToday(e.key));
        }
        e.selectedDuration=store.durationMs(e.tracks.get(e.index));
        return e;
    }
}
