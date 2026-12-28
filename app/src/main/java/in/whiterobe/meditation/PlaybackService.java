package in.whiterobe.meditation;

import android.app.*;
import android.content.*;
import android.media.*;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.*;
import android.net.Uri;
import java.util.*;

public final class PlaybackService extends Service {
    static final String START="start", START_DISCOURSE="startDiscourse", PAUSE="pause", NEXT="next", PREVIOUS="previous", STOP="stop", SEEK="seek";
    static final String SEEK_POSITION="position", SEEK_TOKEN="trackToken";
    static volatile boolean active=false,paused=false,standalone=false;
    static volatile String standaloneSeriesId="";
    static volatile String title="",stage="",status="Ready";
    static volatile long elapsed=0,duration=0,trackPosition=0,trackDuration=0,trackToken=0;
    static volatile boolean seekable=false,timedStage=false;
    // Read-only UI projection, updated on the service/UI main thread. It retains
    // the exact planned entries rather than rescanning folders during playback.
    static Plan visiblePlan;
    static int visibleEntry=-1,visibleTrack=-1;
    static long queueVersion;
    private static String[] outcomes=new String[0];
    static String queueOutcome(int index){return index>=0&&index<outcomes.length&&outcomes[index]!=null?outcomes[index]:"";}
    private void markOutcome(String value){if(entryIndex>=0&&entryIndex<outcomes.length){outcomes[entryIndex]=value;queueVersion++;}}
    private final Handler handler=new Handler(Looper.getMainLooper());
    private Store store;private DiscourseLibrary library;private Plan plan;private int entryIndex,trackIndex;
    private long startPosition,silenceElapsed,silenceStart;
    private final PlaybackTiming timing=new PlaybackTiming();
    private MediaPlayer player;private MediaSession session;
    private AudioManager audioManager;private AudioFocusRequest focus;
    private boolean focused,prepared,finishing,recorded,closingDone,receiverRegistered,seeking;
    private PowerManager.WakeLock silenceLock;
    private final Runnable ticker=new Runnable(){@Override public void run(){tick();if(active)handler.postDelayed(this,250);}};
    private final BroadcastReceiver noisy=new BroadcastReceiver(){@Override public void onReceive(Context c,Intent i){if(active&&!paused){store.log("INFO","Audio route disconnected; paused");togglePause();}}};
    @Override public void onCreate(){
        super.onCreate();store=new Store(this);library=new DiscourseLibrary(store);audioManager=(AudioManager)getSystemService(AUDIO_SERVICE);
        NotificationManager nm=getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("playback","Meditation playback",NotificationManager.IMPORTANCE_LOW));
        session=new MediaSession(this,"WhiteRobe");session.setCallback(new MediaSession.Callback(){
            @Override public void onPlay(){if(active&&paused)togglePause();}
            @Override public void onPause(){if(active&&!paused)togglePause();}
            @Override public void onSkipToNext(){skip();}
            @Override public void onSkipToPrevious(){previous();}
            @Override public void onSeekTo(long position){seek(position,trackToken);}
            @Override public void onStop(){stopSession("Stopped by user");}
        });session.setActive(true);
        if(Build.VERSION.SDK_INT>=33)registerReceiver(noisy,new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY),Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(noisy,new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY));
        receiverRegistered=true;
        focus=new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
            .setOnAudioFocusChangeListener(change->{if(change<0&&active&&!paused){store.log("INFO","Audio focus lost; paused");togglePause();}}).build();
        silenceLock=getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"WhiteRobe:silence");
    }
    @Override public int onStartCommand(Intent intent,int flags,int id){
        String action=intent==null?STOP:intent.getAction();
        if(START.equals(action)||START_DISCOURSE.equals(action)){
            if(active)return START_NOT_STICKY;
            standalone=START_DISCOURSE.equals(action);standaloneSeriesId="";
            visiblePlan=null;visibleEntry=-1;visibleTrack=-1;outcomes=new String[0];queueVersion++;
            stage="Preparing";title=standalone?"Discourses":"Meditation";status="Preparing session";
            startForeground(42,notification());
            try{
                String pending=standalone?"pendingDiscoursePlan":"pendingPlan";
                plan=Plan.from(Store.obj(store.prefs.getString(pending,"{}")));
                store.prefs.edit().remove(pending).apply();
                if(plan.entries.isEmpty())throw new IllegalArgumentException("Empty session");
                if(standalone){if(plan.entries.size()!=1||plan.entries.get(0).tracks.isEmpty())throw new IllegalArgumentException("Empty series");standaloneSeriesId=plan.entries.get(0).key;}
                visiblePlan=plan;outcomes=new String[plan.entries.size()];visibleEntry=0;visibleTrack=0;queueVersion++;
                active=true;paused=false;finishing=false;closingDone=false;entryIndex=0;
                store.log("INFO","Session started; entries="+plan.entries.size());
                beginEntry();
                handler.removeCallbacks(ticker);handler.post(ticker);
            }catch(Exception e){fail("Could not start session",e);}
        }else if(active){
            if(PAUSE.equals(action))togglePause();else if(NEXT.equals(action))skip();else if(PREVIOUS.equals(action))previous();else if(STOP.equals(action))stopSession("Stopped by user");
            else if(SEEK.equals(action))seek(intent.getLongExtra(SEEK_POSITION,0),intent.getLongExtra(SEEK_TOKEN,-1));
        }else{stopSelf();}
        return START_NOT_STICKY;
    }
    private Plan.Entry current(){return plan.entries.get(entryIndex);}
    private boolean focus(){
        if(focused)return true;
        focused=audioManager.requestAudioFocus(focus)==AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
        return focused;
    }
    private void abandon(){if(focused){audioManager.abandonAudioFocusRequest(focus);focused=false;}}
    private void beginEntry(){
        if(!active)return;
        if(entryIndex>=plan.entries.size()){
            if(plan.rotateClosing&&closingDone)store.advanceClosing();
            stopSession("Session complete");return;
        }
        Plan.Entry e=current();timing.reset();trackIndex=e.index;startPosition=e.position;recorded=false;prepared=false;
        visibleEntry=entryIndex;visibleTrack=trackIndex;queueVersion++;
        stage=e.stage;title=e.title();status="Preparing";elapsed=0;duration=e.budget;timedStage=e.budget>0;
        resetTrackState();
        store.log("INFO","Stage started: "+(standalone?"Discourse listening":stage)+"; entry "+(entryIndex+1)+"/"+plan.entries.size()+"; resume ms="+startPosition);
        if(standalone)checkpoint(e,startPosition);
        if(e.silence){
            releasePlayer();abandon();silenceElapsed=0;silenceStart=SystemClock.elapsedRealtime();
            if(!paused&&!silenceLock.isHeld())silenceLock.acquire(e.budget+60000);
            status=paused?"Paused":"Silence";publish();return;
        }
        playTrack();
    }
    private void playTrack(){
        Plan.Entry e=current();releasePlayer();recorded=false;prepared=false;
        Store.Track t=e.tracks.get(trackIndex);visibleTrack=trackIndex;queueVersion++;title=t.name;status="Loading audio";resetTrackState();trackPosition=startPosition;timing.anchor(startPosition);elapsed=timing.elapsed(startPosition);
        store.log("INFO","Loading track "+(trackIndex+1)+"/"+e.tracks.size());
        try{
            final MediaPlayer mp=new MediaPlayer();player=mp;
            mp.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(standalone?AudioAttributes.CONTENT_TYPE_SPEECH:AudioAttributes.CONTENT_TYPE_MUSIC).build());
            mp.setWakeMode(this,PowerManager.PARTIAL_WAKE_LOCK);
            mp.setDataSource(this,Uri.parse(t.uri));
            mp.setOnPreparedListener(p->{
                if(player!=p||!active)return;
                try{
                    prepared=true;long length=p.getDuration();trackDuration=Math.max(0,length);
                    if(startPosition>=length&&length>0){finishTrack(true,"Completed",length);return;}
                    duration=e.budget>0?e.budget:Math.max(0,length-startPosition);
                    if(startPosition>0&&length>0){
                        seeking=true;
                        p.setOnSeekCompleteListener(seeked->{if(player==seeked&&active){seeked.setOnSeekCompleteListener(null);seeking=false;trackPosition=safePosition();timing.anchor(trackPosition);seekable=trackDuration>0;startPrepared();}});
                        p.seekTo(startPosition,MediaPlayer.SEEK_CLOSEST);
                    }else {trackPosition=safePosition();timing.anchor(trackPosition);seekable=trackDuration>0;startPrepared();}
                }catch(Exception ex){fail("Audio preparation failed",ex);}
            });
            mp.setOnCompletionListener(p->{if(player==p&&active&&!seeking)finishTrack(true,"Completed",trackDuration>0?trackDuration:safePosition());});
            mp.setOnErrorListener((p,what,extra)->{if(player==p&&active){store.log("ERROR","MediaPlayer error "+what+"/"+extra);stopSession("Playback error. See diagnostics.");}return true;});
            mp.prepareAsync();publish();
        }catch(Exception ex){fail("Could not open audio",ex);}
    }
    private void startPrepared(){
        if(paused||seeking){status=paused?"Paused":"Seeking";publish();return;}
        try{
            if(!focus()){paused=true;status="Audio focus unavailable · tap Resume";publish();return;}
            player.start();status="Playing";publish();
        }catch(Exception ex){fail("Could not play audio",ex);}
    }
    private long safePosition(){try{return player!=null&&prepared?player.getCurrentPosition():startPosition;}catch(Exception e){return startPosition;}}
    private long silencePosition(){return silenceElapsed+(paused?0:Math.max(0,SystemClock.elapsedRealtime()-silenceStart));}
    private long lastCheckpoint=0;
    private void tick(){
        if(!active||finishing||paused||seeking)return;
        Plan.Entry e=current();
        if(e.silence){
            elapsed=Math.min(e.budget,silencePosition());duration=e.budget;
            if(elapsed>=e.budget)finishSilence("Completed");
            return;
        }
        if(player==null||!prepared||!player.isPlaying())return;
        long pos=safePosition();trackPosition=pos;elapsed=timing.elapsed(pos);
        if(e.resume&&SystemClock.elapsedRealtime()-lastCheckpoint>=2000){
            checkpoint(e,pos);lastCheckpoint=SystemClock.elapsedRealtime();
        }
        if(e.budget>0&&elapsed>=e.budget)finishTrack(false,"Duration reached",pos);
    }
    private void record(Plan.Entry e,String result,long pos){
        if(recorded)return;recorded=true;
        if(standalone)return;
        if(e.silence)store.history(e.stage,"Silence",0,pos,result);
        else store.history(e.stage,e.tracks.get(trackIndex).name,startPosition,Math.max(0,pos),result);
        store.log("INFO","Entry result: "+result);
    }
    private void finishTrack(boolean eof,String result,long pos){
        if(!active||finishing)return;finishing=true;
        Plan.Entry e=current();Store.Track t=e.tracks.get(trackIndex);
        timing.settle(pos);record(e,result,pos);
        if(standalone){
            library.checkpoint(e.key,t.uri,pos,eof);
            int next=DiscourseProgress.followingIndex(trackIndex,e.tracks.size());
            if(eof&&next>=0){advanceTalk(next,true);return;}
            releasePlayer();entryIndex=plan.entries.size();finishing=false;stopSession("Completed");return;
        }
        if(e.resume){
            if(eof){int next=(trackIndex+1)%e.tracks.size();store.checkpoint(e.key,e.tracks.get(next).uri,0);}
            else store.checkpoint(e.key,t.uri,pos);
        }else if(!e.manual)store.rotated(e.key,t.uri);
        releasePlayer();
        // Continue into the next discourse when the configured daily budget remains.
        if(e.resume&&eof&&e.budget>0&&timing.elapsed(pos)<e.budget&&trackIndex+1<e.tracks.size()){
            trackIndex++;startPosition=0;finishing=false;playTrack();return;
        }
        if(e.stage.startsWith("Closing"))closingDone=true;
        markOutcome("Completed");entryIndex++;finishing=false;beginEntry();
    }
    private void finishSilence(String result){
        if(!active||finishing)return;
        record(current(),result,Math.min(current().budget,silencePosition()));unlockSilence();
        if(current().stage.startsWith("Closing")&&"Completed".equals(result))closingDone=true;
        markOutcome("Skipped".equals(result)?"Skipped":"Completed");entryIndex++;beginEntry();
    }
    private void skip(){
        if(!active||finishing)return;
        Plan.Entry e=current();
        if(e.silence){finishSilence("Skipped");return;}
        long pos=seeking?trackPosition:safePosition();
        if(standalone){
            checkpoint(e,pos);
            int next=DiscourseProgress.followingIndex(trackIndex,e.tracks.size());
            if(next>=0)advanceTalk(next,false);else stopSession("Stopped by user");
            return;
        }
        record(e,"Skipped",pos);if(e.resume)checkpoint(e,pos);
        markOutcome("Skipped");releasePlayer();entryIndex++;beginEntry();
    }
    private void advanceTalk(int index,boolean followingCompletion){
        Plan.Entry e=current();releasePlayer();trackIndex=index;startPosition=followingCompletion?0:library.offset(e.key,e.tracks.get(index).uri);timing.reset();
        library.checkpoint(e.key,e.tracks.get(index).uri,startPosition,false);
        finishing=false;playTrack();
    }
    private void previous(){
        if(!active||!standalone||finishing||trackIndex<=0)return;
        checkpoint(current(),seeking?trackPosition:safePosition());advanceTalk(trackIndex-1,false);
    }
    private void checkpoint(Plan.Entry e,long pos){
        String uri=e.tracks.get(trackIndex).uri;
        if(standalone)library.checkpoint(e.key,uri,pos,false);else store.checkpoint(e.key,uri,pos);
    }
    private void togglePause(){
        if(!active)return;
        Plan.Entry e=current();
        if(!paused){
            if(e.silence){silenceElapsed=silencePosition();unlockSilence();}
            else if(player!=null&&prepared){
                try{if(player.isPlaying())player.pause();}catch(Exception ignored){}
                if(e.resume&&!seeking)checkpoint(e,safePosition());
            }
            paused=true;abandon();status="Paused";store.log("INFO","Session paused");
        }else{
            paused=false;
            if(e.silence){silenceStart=SystemClock.elapsedRealtime();silenceLock.acquire(Math.max(1000,e.budget-silenceElapsed+60000));status="Silence";}
            else if(prepared&&!seeking)startPrepared();else status=seeking?"Seeking":"Loading audio";
            store.log("INFO","Resume requested");
        }
        publish();
    }
    private void resetTrackState(){trackToken++;trackPosition=0;trackDuration=0;seekable=false;seeking=false;}
    private void seek(long requested,long token){
        if(!active||finishing||seeking||!prepared||!seekable||token!=trackToken||player==null||current().silence)return;
        final MediaPlayer seekingPlayer=player;
        final Plan.Entry e=current();
        long before=safePosition();
        long target=PlaybackTiming.clampSeek(requested,trackDuration);
        timing.settle(before);elapsed=timing.elapsed(before);trackPosition=before;
        seeking=true;seekable=false;
        try{
            if(seekingPlayer.isPlaying())seekingPlayer.pause();
            // On interruption, keep the last confirmed cursor until the seek completes.
            if(e.resume)checkpoint(e,before);
            status="Seeking";publish();
            seekingPlayer.setOnSeekCompleteListener(p->{
                if(player!=p||!active||trackToken!=token)return;
                p.setOnSeekCompleteListener(null);seeking=false;trackPosition=safePosition();
                timing.anchor(trackPosition);seekable=trackDuration>0;
                if(e.resume)checkpoint(e,trackPosition);
                store.log("INFO","Audio seek completed");
                startPrepared();
            });
            seekingPlayer.seekTo(target,MediaPlayer.SEEK_CLOSEST);
        }catch(Exception ex){
            seekingPlayer.setOnSeekCompleteListener(null);seeking=false;
            trackPosition=safePosition();timing.anchor(trackPosition);seekable=trackDuration>0;
            store.log("WARN","Audio seek unavailable: "+ex.getClass().getSimpleName());startPrepared();
        }
    }
    private void unlockSilence(){if(silenceLock!=null&&silenceLock.isHeld())silenceLock.release();}
    private void releasePlayer(){if(player!=null){MediaPlayer old=player;player=null;try{old.reset();old.release();}catch(Exception ignored){}}prepared=false;seekable=false;seeking=false;}
    private void fail(String message,Exception e){store.log("ERROR",message+": "+e.getClass().getSimpleName());stopSession(message+". See diagnostics.");}
    private void stopSession(String result){
        if(active&&plan!=null&&entryIndex<plan.entries.size()){
            Plan.Entry e=current();long pos=e.silence?Math.min(e.budget,silencePosition()):(seeking?trackPosition:safePosition());
            markOutcome("Interrupted");record(e,"Interrupted",pos);if(e.resume&&!e.silence)checkpoint(e,pos);
        }
        active=false;standalone=false;standaloneSeriesId="";paused=false;status=result;stage="";title="";elapsed=0;duration=0;timedStage=false;resetTrackState();
        if(store!=null)store.log("INFO",result);
        handler.removeCallbacks(ticker);releasePlayer();unlockSilence();abandon();
        stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();
    }
    private PendingIntent control(String action,int code){
        return PendingIntent.getService(this,code,new Intent(this,PlaybackService.class).setAction(action),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
    }
    private String tr(String label){return UiText.tr(store.prefs.getString("language","en"),label);}
    private Notification notification(){
        PendingIntent open=PendingIntent.getActivity(this,standalone?11:1,new Intent(this,standalone?DiscourseLibraryActivity.class:MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        return new Notification.Builder(this,"playback").setSmallIcon(in.whiterobe.meditation.R.drawable.ic_logo)
            .setContentTitle(tr(stage)).setContentText(title+" · "+tr(status)).setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true)
            .addAction(new Notification.Action.Builder(null,tr(paused?"Resume":"Pause"),control(PAUSE,2)).build())
            .addAction(new Notification.Action.Builder(null,tr("Next"),control(NEXT,3)).build())
            .addAction(new Notification.Action.Builder(null,tr("Stop"),control(STOP,4)).build())
            .setStyle(new Notification.MediaStyle().setMediaSession(session.getSessionToken()).setShowActionsInCompactView(0,1,2)).build();
    }
    private void publish(){
        if(!active)return;
        session.setPlaybackState(new PlaybackState.Builder().setActions(PlaybackState.ACTION_PLAY|PlaybackState.ACTION_PAUSE|PlaybackState.ACTION_PLAY_PAUSE|PlaybackState.ACTION_SKIP_TO_NEXT|PlaybackState.ACTION_STOP|(standalone?PlaybackState.ACTION_SKIP_TO_PREVIOUS:0)|(seekable?PlaybackState.ACTION_SEEK_TO:0))
            .setState(paused?PlaybackState.STATE_PAUSED:("Playing".equals(status)||"Silence".equals(status)?PlaybackState.STATE_PLAYING:PlaybackState.STATE_BUFFERING),trackDuration>0?trackPosition:elapsed,paused||seeking||!("Playing".equals(status)||"Silence".equals(status))?0:1).build());
        getSystemService(NotificationManager.class).notify(42,notification());
    }
    @Override public void onDestroy(){
        if(active){stopSession("Playback service interrupted");}
        handler.removeCallbacksAndMessages(null);releasePlayer();unlockSilence();abandon();
        if(receiverRegistered)unregisterReceiver(noisy);if(session!=null){session.setActive(false);session.release();}
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent i){return null;}
}
