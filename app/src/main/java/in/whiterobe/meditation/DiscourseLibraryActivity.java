package in.whiterobe.meditation;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.widget.*;
import java.util.List;
import java.util.ArrayList;
import org.json.*;

/** Local discourse listening independent of the scheduled meditation. */
public final class DiscourseLibraryActivity extends Activity {
    private static final int FOLDER=311,FILE=312;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private Store store;private DiscourseLibrary library;private Appearance palette;
    private Typeface body,bold,headline,mono;
    private String language,selected="";
    private LinearLayout root,content;
    private TextView currentTrack,playState,position,activeTalkStatus,activeLibraryStatus;
    private SeekBar seek;
    private Button pause,prev,next,rewind;
    private boolean dark,loading,dragging;
    private long seekToken,seekDuration,startingAt=0,seenQueue=-1;
    private static final int PAGE_SIZE=30;private int page=0;
    private boolean lastActive,lastAnyActive;
    private String lastActiveSeries="",failedSeries="";
    private final Runnable ticker=new Runnable(){@Override public void run(){refresh();handler.postDelayed(this,400);}};
    @Override public void onCreate(Bundle state){
        store=new Store(this);library=new DiscourseLibrary(store);
        language=UiText.supported(store.prefs.getString("language","en"));
        dark=Appearance.dark(store.prefs.getString("appearance","system"),
            (getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES);
        setTheme(dark?R.style.DarkAppTheme:R.style.AppTheme);super.onCreate(state);
        palette=new Appearance(dark);body=getResources().getFont(R.font.pt_sans);bold=getResources().getFont(R.font.pt_sans_bold);
        headline=getResources().getFont(R.font.noto_serif);mono=getResources().getFont(R.font.source_code_pro);
        if(state!=null){selected=state.getString("selected","");page=state.getInt("page",0);failedSeries=state.getString("failedSeries","");}
        if(PlaybackService.active&&PlaybackService.standalone){selected=PlaybackService.standaloneSeriesId;page=Math.max(0,PlaybackService.visibleTrack)/PAGE_SIZE;}
        render();
    }
    @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putString("selected",selected);out.putInt("page",page);out.putString("failedSeries",failedSeries);}
    @Override protected void onResume(){super.onResume();handler.removeCallbacks(ticker);handler.post(ticker);}
    @Override protected void onPause(){handler.removeCallbacks(ticker);super.onPause();}
    @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);super.onDestroy();}
    @Override public void onBackPressed(){if(!selected.isEmpty()){selected="";page=0;render();}else super.onBackPressed();}
    private String tr(String s){return UiText.tr(language,s);}
    private int dp(float x){return Math.round(x*getResources().getDisplayMetrics().density);}
    private android.graphics.drawable.GradientDrawable bg(int color,int radius){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;
    }
    private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setGravity(android.view.Gravity.CENTER_VERTICAL);return l;}
    private void add(LinearLayout p,View v,int margin){
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(margin);p.addView(v,lp);
    }
    private TextView text(String value,float size,int color,Typeface font){
        TextView v=new TextView(this);v.setText(value);v.setTextSize(size);v.setTextColor(color);v.setTypeface(font);v.setPadding(0,dp(2),0,dp(2));v.setLineSpacing(dp(2),1);return v;
    }
    private Button action(String label,boolean primary,Runnable fn){
        Button b=new Button(this);b.setAllCaps(false);b.setText(tr(label));b.setTypeface(bold);b.setTextSize(15);
        b.setTextColor(primary?palette.onPrimary:palette.text);b.setBackground(bg(primary?palette.primary:palette.surface,8));
        b.setPadding(dp(12),dp(9),dp(12),dp(9));b.setMinHeight(dp(48));b.setMinimumHeight(dp(48));b.setMinWidth(0);b.setMinimumWidth(0);
        b.setStateListAnimator(null);b.setOnClickListener(v->fn.run());return b;
    }
    private void rowButton(LinearLayout row,Button b){
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);if(row.getChildCount()>0)lp.leftMargin=dp(8);row.addView(b,lp);
    }
    private LinearLayout card(){
        LinearLayout c=vertical();c.setBackground(bg(palette.surfaceLow,12));c.setPadding(dp(16),dp(12),dp(16),dp(12));add(content,c,12);return c;
    }
    private boolean ownPlayback(){return PlaybackService.active&&PlaybackService.standalone;}
    private void render(){
        if(isFinishing()||isDestroyed())return;
        currentTrack=playState=position=activeTalkStatus=activeLibraryStatus=null;seek=null;pause=prev=next=rewind=null;dragging=false;
        root=vertical();root.setBackgroundColor(palette.background);
        root.setPadding(dp(20),dp(12),dp(20),0);
        // The root owns system-bar insets on edge-to-edge Android versions.
        root.setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(dp(20)+i.getSystemWindowInsetLeft(),dp(12)+i.getSystemWindowInsetTop(),
                dp(20)+i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());
            return i.consumeSystemWindowInsets();
        });
        LinearLayout top=horizontal();Button back=action("Back",false,this::onBackPressed);
        top.addView(back,new LinearLayout.LayoutParams(-2,-2));
        TextView heading=text(tr("Discourses"),24,palette.text,headline);
        LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(0,-2,1);hp.leftMargin=dp(12);top.addView(heading,hp);add(root,top,0);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        content=vertical();content.setPadding(0,0,0,dp(20));scroll.addView(content);
        setContentView(root);root.requestApplyInsets();
        if(loading||startingAt!=0)add(content,text(tr("Loading audio"),14,palette.muted,body),12);
        DiscourseLibrary.Series s=library.find(selected);
        if(s==null){selected="";showLibrary();}else showSeries(s);
        lastActive=ownPlayback();lastAnyActive=PlaybackService.active;lastActiveSeries=PlaybackService.standaloneSeriesId;seenQueue=PlaybackService.queueVersion;
    }
    private void showLibrary(){
        if(ownPlayback()){
            LinearLayout c=card();
            add(c,text(PlaybackService.stage,19,palette.text,headline),0);
            activeLibraryStatus=text(tr(PlaybackService.status)+" · "+PlaybackService.title,14,palette.primary,bold);add(c,activeLibraryStatus,4);
            add(c,action("Return to player",true,()->{selected=PlaybackService.standaloneSeriesId;page=Math.max(0,PlaybackService.visibleTrack)/PAGE_SIZE;render();}),8);
        }
        add(content,text(tr("Listen anytime. Your progress is separate from White Robe meditation."),15,palette.muted,body),8);
        addSourceActions();
        List<DiscourseLibrary.Series> series=library.list();
        if(series.isEmpty()){
            add(content,text(tr("No discourse series yet"),16,palette.muted,bold),24);
            return;
        }
        String last=ownPlayback()?PlaybackService.standaloneSeriesId:library.lastSeries();
        // Most recently listened series is a one-tap continuation target.
        if(!ownPlayback())for(DiscourseLibrary.Series s:series)if(s.id.equals(last)){seriesCard(s,true);break;}
        LinearLayout header=horizontal();
        boolean hasOther=false;
        for(DiscourseLibrary.Series s:series)if(!s.id.equals(last)){hasOther=true;break;}
        TextView saved=text(hasOther?tr("Saved series"):"",17,palette.text,bold);
        header.addView(saved,new LinearLayout.LayoutParams(0,-2,1));
        add(content,header,16);
        for(DiscourseLibrary.Series s:series)if(!s.id.equals(last))seriesCard(s,false);
    }
    private void addSourceActions(){
        if(loading)return;
        add(content,action("Add folder",true,()->pick(true)),12);
        add(content,action("Add file",false,()->pick(false)),4);
        add(content,action("Browse catalogue",false,()->new AudioCatalogue(this,2,this::tr,
                this::chooseSavedOffline,()->pick(true),null).show()),4);
        add(content,action("Saved offline series",false,this::chooseSavedOffline),4);
        if(!configuredSources().isEmpty())add(content,action("Add from meditation",false,this::chooseConfiguredSource),4);
    }
    private String ordinal(DiscourseLibrary.Series s,int index){
        return tr("Talk")+" "+(index+1)+" / "+s.tracks.size();
    }
    private String summary(DiscourseLibrary.Series s){
        int completed=library.completedCount(s);
        return completed+" / "+s.tracks.size()+" "+tr("Completed");
    }
    private boolean seriesComplete(DiscourseLibrary.Series s){
        return !s.tracks.isEmpty()&&library.completedCount(s)==s.tracks.size();
    }
    private String continueLabel(DiscourseLibrary.Series s){
        if(s.tracks.isEmpty())return "Play";
        int next=library.preferredIndex(s);long saved=library.offset(s.id,s.tracks.get(next).uri);
        if(saved>0||library.openCursor(s))return "Resume";
        if(seriesComplete(s))return "Play again";
        return library.latest(s.id).isEmpty()?"Play":"Continue listening";
    }
    private void completionProgress(LinearLayout parent,DiscourseLibrary.Series s){
        ProgressBar p=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        p.setIndeterminate(false);p.setMax(Math.max(1,s.tracks.size()));p.setProgress(library.completedCount(s));
        p.setProgressTintList(ColorStateList.valueOf(palette.primary));p.setProgressBackgroundTintList(ColorStateList.valueOf(palette.outline));
        p.setContentDescription(summary(s));p.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        add(parent,p,6);
    }
    private String continueDetails(DiscourseLibrary.Series s){
        if(s.tracks.isEmpty())return "";
        int index=library.preferredIndex(s);Store.Track t=s.tracks.get(index);long offset=library.offset(s.id,t.uri);
        if(seriesComplete(s)&&offset==0&&!library.openCursor(s))return tr("Series complete");
        return ordinal(s,index)+(offset>0?" · "+Rotation.clock(offset):"")+"\n"+t.name;
    }
    private void seriesCard(DiscourseLibrary.Series s,boolean recent){
        LinearLayout c=card();
        if(recent)add(c,text(tr(seriesComplete(s)&&"Play again".equals(continueLabel(s))?"Series complete":"Continue listening"),13,palette.primary,bold),0);
        add(c,text(s.title,19,palette.text,headline),0);
        add(c,text(summary(s),14,palette.muted,body),4);completionProgress(c,s);
        String detail=s.id.equals(failedSeries)?tr("Playback stopped. Check the audio source and try again."):continueDetails(s);
        if(!detail.isEmpty())add(c,text(detail,13,palette.accent,body),6);
        if(recent&&!PlaybackService.active&&!s.tracks.isEmpty()&&!s.id.equals(failedSeries)){
            Button go=action(continueLabel(s),true,()->{selected=s.id;page=library.preferredIndex(s)/PAGE_SIZE;start(s,library.preferredIndex(s));});
            go.setEnabled(!loading&&startingAt==0);add(c,go,8);
        }
        if(recent)add(c,action("Open series",false,()->{selected=s.id;page=library.preferredIndex(s)/PAGE_SIZE;render();}),8);
        else {add(c,text(tr("Open series")+" ›",13,palette.primary,bold),8);c.setMinimumHeight(dp(64));c.setClickable(true);c.setFocusable(true);c.setOnClickListener(v->{selected=s.id;page=library.preferredIndex(s)/PAGE_SIZE;render();});c.setContentDescription(tr("Open series")+" · "+s.title+" · "+summary(s)+(detail.isEmpty()?"":" · "+detail));}
    }
    private void showSeries(DiscourseLibrary.Series s){
        add(content,text(s.title,23,palette.text,headline),16);
        add(content,text(summary(s),15,palette.muted,body),4);completionProgress(content,s);
        boolean thisPlaying=ownPlayback()&&s.id.equals(PlaybackService.standaloneSeriesId);
        if(thisPlaying)player(s);
        else if(PlaybackService.active){
            add(content,text(tr(ownPlayback()?"Another playback is active. Stop it before starting a discourse.":"Meditation is in progress"),14,palette.accent,body),8);
            add(content,action(ownPlayback()?"Return to player":"Return to meditation",true,()->{
                if(ownPlayback()){selected=PlaybackService.standaloneSeriesId;page=Math.max(0,PlaybackService.visibleTrack)/PAGE_SIZE;render();}
                else {setResult(RESULT_OK,new Intent().putExtra("returnMeditation",true));finish();}
            }),8);
        }
        else if(!s.tracks.isEmpty()){
            if(s.id.equals(failedSeries)){
                add(content,text(tr("Playback stopped. Check the audio source and try again."),14,palette.error,body),8);
                add(content,action("Choose again",true,()->pick(s.folder)),8);
            }
            else {
                String detail=continueDetails(s);if(!detail.isEmpty())add(content,text(detail,14,palette.accent,body),8);
                Button resume=action(continueLabel(s),true,()->start(s,library.preferredIndex(s)));
                resume.setEnabled(!loading&&startingAt==0);add(content,resume,12);
            }
        }
        int pages=Math.max(1,(s.tracks.size()+PAGE_SIZE-1)/PAGE_SIZE);
        page=Math.max(0,Math.min(page,pages-1));
        if(pages>1){
            LinearLayout nav=horizontal();Button before=action("Previous",false,()->{page--;render();});before.setEnabled(page>0);rowButton(nav,before);
            TextView count=text((page+1)+" / "+pages,13,palette.muted,mono);count.setPadding(dp(8),0,dp(8),0);nav.addView(count);
            Button after=action("Next",false,()->{page++;render();});after.setEnabled(page+1<pages);rowButton(nav,after);add(content,nav,12);
        }
        LinearLayout trackGroup=vertical();trackGroup.setBackground(bg(palette.surfaceLow,12));add(content,trackGroup,12);
        for(int i=page*PAGE_SIZE;i<Math.min(s.tracks.size(),(page+1)*PAGE_SIZE);i++){
            final int index=i;Store.Track t=s.tracks.get(i);
            LinearLayout row=horizontal();row.setPadding(dp(12),dp(8),dp(12),dp(8));row.setMinimumHeight(dp(56));
            boolean complete=library.completed(s.id,t.uri);long offset=library.offset(s.id,t.uri);
            boolean current=thisPlaying&&PlaybackService.visibleTrack==i;
            LinearLayout labels=vertical();add(labels,text((i+1)+". "+t.name,15,palette.text,bold),0);
            String status=current?tr(PlaybackService.status):offset>0?tr("Resume")+" · "+Rotation.clock(offset):complete?tr("Completed"):"";
            if(!status.isEmpty()){TextView statusView=text(status,13,offset>0?palette.accent:palette.primary,body);add(labels,statusView,2);if(current)activeTalkStatus=statusView;}
            row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
            if(!PlaybackService.active&&!s.id.equals(failedSeries)){
                Button play=action(offset>0?"Resume":complete?"Play again":"Play",false,()->start(s,index));
                play.setEnabled(startingAt==0&&!loading);play.setMaxWidth(dp(136));
                LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-2,-2);bp.leftMargin=dp(8);row.addView(play,bp);
            }
            if(current)row.setBackgroundColor(palette.highlight);
            add(trackGroup,row,0);
            if(i+1<Math.min(s.tracks.size(),(page+1)*PAGE_SIZE)){
                View line=new View(this);line.setBackgroundColor(palette.outline);trackGroup.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));
            }
        }
        if(!thisPlaying&&!loading&&startingAt==0){
            Button refresh=action("Refresh series",false,()->load(Uri.parse(s.uri),s.folder));refresh.setEnabled(!loading);add(content,refresh,16);
            add(content,action("Remove",false,()->new AlertDialog.Builder(this).setMessage(tr("Remove series from library? Audio files will not be deleted."))
                .setNegativeButton(tr("Cancel"),null).setPositiveButton(tr("Remove"),(d,w)->{library.remove(s.id);selected="";render();}).show()),8);
        }
    }
    private void player(DiscourseLibrary.Series s){
        LinearLayout c=card();add(c,text(ordinal(s,Math.max(0,PlaybackService.visibleTrack)),13,palette.muted,mono),0);
        currentTrack=text(PlaybackService.title,19,palette.text,headline);add(c,currentTrack,0);
        playState=text(tr(PlaybackService.status),13,palette.primary,bold);add(c,playState,4);
        seek=new SeekBar(this);seek.setMax(10000);seek.setProgressTintList(ColorStateList.valueOf(palette.primary));seek.setThumbTintList(ColorStateList.valueOf(palette.primary));
        seek.setContentDescription(tr("Playback position"));seek.setMinimumHeight(dp(48));add(c,seek,4);
        position=text("",13,palette.muted,mono);add(c,position,4);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onStartTrackingTouch(SeekBar bar){dragging=true;seekToken=PlaybackService.trackToken;seekDuration=PlaybackService.trackDuration;}
            public void onProgressChanged(SeekBar bar,int value,boolean fromUser){if(fromUser&&dragging)position.setText(Rotation.clock(seekDuration*value/10000)+" / "+Rotation.clock(seekDuration));else if(fromUser&&PlaybackService.seekable)seekTo(PlaybackService.trackDuration*value/10000,PlaybackService.trackToken);}
            public void onStopTrackingTouch(SeekBar bar){dragging=false;if(PlaybackService.seekable&&seekToken==PlaybackService.trackToken)seekTo(seekDuration*bar.getProgress()/10000,seekToken);}
        });
        LinearLayout controls=horizontal();prev=action("Previous",false,()->command(PlaybackService.PREVIOUS));rowButton(controls,prev);
        pause=action("Pause",true,()->command(PlaybackService.PAUSE));pause.setMinimumHeight(dp(56));rowButton(controls,pause);
        next=action("Next",false,()->command(PlaybackService.NEXT));rowButton(controls,next);add(c,controls,8);
        LinearLayout extras=horizontal();rewind=action("Back 10 seconds",false,()->seekTo(Math.max(0,PlaybackService.trackPosition-10000),PlaybackService.trackToken));rowButton(extras,rewind);
        rowButton(extras,action("Stop",false,()->command(PlaybackService.STOP)));add(c,extras,8);
    }
    private void refresh(){
        if(isFinishing()||isDestroyed())return;
        boolean active=ownPlayback();
        if(!active&&lastActive&&!lastActiveSeries.isEmpty()&&playbackFailed())failedSeries=lastActiveSeries;
        if(startingAt!=0&&(PlaybackService.active||SystemClock.elapsedRealtime()-startingAt>4000)){
            startingAt=0;
            if(active){selected=PlaybackService.standaloneSeriesId;page=Math.max(0,PlaybackService.visibleTrack)/PAGE_SIZE;render();}
            else {if(!selected.isEmpty())failedSeries=selected;render();}
        }
        if(active!=lastActive||lastAnyActive!=PlaybackService.active||!lastActiveSeries.equals(PlaybackService.standaloneSeriesId)||active&&seenQueue!=PlaybackService.queueVersion){
            if(active&&startingAt!=0){selected=PlaybackService.standaloneSeriesId;startingAt=0;}
            if(active&&selected.equals(PlaybackService.standaloneSeriesId)&&seenQueue!=PlaybackService.queueVersion)page=Math.max(0,PlaybackService.visibleTrack)/PAGE_SIZE;
            render();
        }
        if(active&&activeLibraryStatus!=null)activeLibraryStatus.setText(tr(PlaybackService.status)+" · "+PlaybackService.title);
        if(active&&activeTalkStatus!=null)activeTalkStatus.setText(tr(PlaybackService.status));
        if(active&&selected.equals(PlaybackService.standaloneSeriesId)&&seek!=null){
            currentTrack.setText(PlaybackService.title);playState.setText(tr(PlaybackService.status));
            long total=PlaybackService.trackDuration,pos=PlaybackService.trackPosition;
            if(!dragging){seek.setProgress(total>0?(int)Math.min(10000,pos*10000/total):0);position.setText(Rotation.clock(pos)+" / "+Rotation.clock(total));}
            seek.setEnabled(PlaybackService.seekable);rewind.setEnabled(PlaybackService.seekable);
            pause.setText(tr(PlaybackService.paused?"Resume":"Pause"));prev.setEnabled(PlaybackService.visibleTrack>0);
            Plan plan=PlaybackService.visiblePlan;next.setEnabled(plan!=null&&!plan.entries.isEmpty()&&PlaybackService.visibleTrack+1<plan.entries.get(0).tracks.size());
        }
    }
    private boolean playbackFailed(){
        String value=PlaybackService.status;
        return value.startsWith("Could not ")||value.startsWith("Audio preparation failed")||value.startsWith("Playback error")||value.startsWith("Playback service interrupted");
    }
    private void command(String action){
        if(!ownPlayback())return;
        try{startService(new Intent(this,PlaybackService.class).setAction(action));}catch(Exception e){error("Playback could not start");}
    }
    private void seekTo(long value,long token){
        if(!ownPlayback()||!PlaybackService.seekable)return;
        try{startService(new Intent(this,PlaybackService.class).setAction(PlaybackService.SEEK).putExtra(PlaybackService.SEEK_POSITION,value).putExtra(PlaybackService.SEEK_TOKEN,token));}
        catch(Exception e){error("Playback could not start");}
    }
    private void start(DiscourseLibrary.Series s,int index){
        if(PlaybackService.active||startingAt!=0||loading)return;
        String pending=null;
        try{
            failedSeries="";
            if(!OfflineCollections.exists(this,Uri.parse(s.uri)))throw new IllegalStateException("Offline collection unavailable");
            Plan p=library.plan(s,index);pending=p.json().toString();
            if(!store.prefs.edit().putString("pendingDiscoursePlan",pending).commit())throw new IllegalStateException();
            startingAt=SystemClock.elapsedRealtime();
            startForegroundService(new Intent(this,PlaybackService.class).setAction(PlaybackService.START_DISCOURSE));
        }catch(Exception ex){
            if(pending!=null&&pending.equals(store.prefs.getString("pendingDiscoursePlan","")))store.prefs.edit().remove("pendingDiscoursePlan").apply();
            startingAt=0;failedSeries=s.id;render();error("Playback could not start");return;
        }
        render();
    }
    private void pick(boolean folder){
        if(loading)return;
        Intent i=new Intent(folder?Intent.ACTION_OPEN_DOCUMENT_TREE:Intent.ACTION_OPEN_DOCUMENT);
        if(!folder)i.setType("audio/*").addCategory(Intent.CATEGORY_OPENABLE);
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try{startActivityForResult(i,folder?FOLDER:FILE);}catch(Exception ex){error("Picker unavailable");}
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(result!=RESULT_OK||data==null||data.getData()==null||(request!=FOLDER&&request!=FILE))return;
        Uri uri=data.getData();
        if(!"content".equals(uri.getScheme())||(data.getFlags()&Intent.FLAG_GRANT_READ_URI_PERMISSION)==0)return;
        if(request==FOLDER){
            new AudioFolderBrowser(this,uri,this::tr,folders->{
                if(isFinishing()||isDestroyed())return;
                try{getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);}
                catch(Exception ex){error("Folder unreadable. Choose it again.");return;}
                loadSelectedFolders(folders);
            }).show();
            return;
        }
        try{getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);}
        catch(Exception ex){error("Could not access document");return;}
        load(uri,false);
    }
    private void loadSelectedFolders(List<Uri> folders){
        if(loading||folders.isEmpty())return;
        if(folders.size()==1){load(folders.get(0),true);return;}
        loading=true;render();
        new Thread(()->{
            List<Uri> readable=new ArrayList<>();
            List<List<Store.Track>> recordings=new ArrayList<>();
            List<String> names=new ArrayList<>();
            for(Uri folder:folders){
                try{
                    List<Store.Track> tracks=store.tracks(folder.toString());
                    if(tracks.isEmpty())continue;
                    names.add(store.label(AudioFolderBrowser.document(folder)));
                    readable.add(folder);
                    recordings.add(tracks);
                }catch(Exception ignored){}
            }
            runOnUiThread(()->{
                loading=false;if(isFinishing()||isDestroyed())return;
                int count=0;
                for(int i=0;i<readable.size();i++){
                    String uri=readable.get(i).toString();
                    DiscourseLibrary.Series old=library.findUri(uri);
                    if(old!=null&&ownPlayback()&&old.id.equals(PlaybackService.standaloneSeriesId)){count++;continue;}
                    try{library.upsert(uri,names.get(i),true,recordings.get(i));count++;}
                    catch(Exception ignored){}
                }
                render();
                if(count<folders.size())error("Some folders could not be added. Check that they contain readable audio.");
            });
        },"discourse-folders-scan").start();
    }
    private void load(Uri uri,boolean folder){
        if(loading)return;DiscourseLibrary.Series old=library.findUri(uri.toString());
        if(old!=null&&ownPlayback()&&old.id.equals(PlaybackService.standaloneSeriesId)){selected=old.id;page=Math.max(0,PlaybackService.visibleTrack)/PAGE_SIZE;render();return;}
        loading=true;render();
        new Thread(()->{
            try{
                String name;List<Store.Track> tracks;
                if(folder){
                    tracks=store.tracks(uri.toString());
                    name=store.label(AudioFolderBrowser.document(uri));
                }else{name=store.label(uri);org.json.JSONObject row=Store.row(true,0);Store.put(row,"file",uri.toString());Store.put(row,"fileName",name);tracks=store.source(row);}
                if(tracks.isEmpty())throw new IllegalArgumentException("empty");
                runOnUiThread(()->{loading=false;if(isDestroyed()||isFinishing())return;
                    try{if(!OfflineCollections.exists(this,uri))throw new IllegalStateException("Offline collection unavailable");
                        DiscourseLibrary.Series s=library.upsert(uri.toString(),name,folder,tracks);selected=s.id;page=library.preferredIndex(s)/PAGE_SIZE;failedSeries="";render();}
                    catch(Exception ex){render();error("Folder unreadable. Choose it again.");}});
            }catch(Exception ex){runOnUiThread(()->{loading=false;if(isDestroyed()||isFinishing())return;render();error("empty".equals(ex.getMessage())?"No audio files found. Choose another folder.":"Folder unreadable. Choose it again.");});}
        },"discourse-folder-scan").start();
    }
    private List<JSONObject> configuredSources(){
        List<JSONObject> result=new ArrayList<>();
        try{
            JSONArray rows=store.rows(store.config(),2);
            if(rows!=null)for(int i=0;i<rows.length();i++){
                JSONObject row=rows.optJSONObject(i);
                if(row!=null&&!row.optBoolean("silence")&&(!row.optString("file").isEmpty()||!row.optString("folder").isEmpty()))result.add(row);
            }
        }catch(Exception ignored){}
        return result;
    }
    private void chooseConfiguredSource(){
        if(loading)return;
        List<JSONObject> rows=configuredSources();if(rows.isEmpty())return;
        String[] labels=new String[rows.size()];
        for(int i=0;i<rows.size();i++){JSONObject r=rows.get(i);labels[i]=r.optString(!r.optString("file").isEmpty()?"fileName":"folderName",tr("No audio selected"));}
        new AlertDialog.Builder(this).setTitle(tr("Add from meditation")).setItems(labels,(dialog,which)->{
            JSONObject r=rows.get(which);boolean folder=r.optString("file").isEmpty();
            load(Uri.parse(r.optString(folder?"folder":"file")),folder);
        }).setNegativeButton(tr("Cancel"),null).show();
    }
    private void chooseSavedOffline(){
        if(loading)return;loading=true;render();
        new Thread(()->{
            List<OfflineCollections.Saved> saved=OfflineCollections.listAll(getApplicationContext());
            runOnUiThread(()->{
                loading=false;if(isFinishing()||isDestroyed())return;render();
                if(saved.isEmpty()){error("No saved offline series");return;}
                String[] labels=new String[saved.size()];
                for(int i=0;i<saved.size();i++){
                    OfflineCollections.Saved entry=saved.get(i);labels[i]=entry.name+" · "+entry.files+" · "+android.text.format.Formatter.formatFileSize(this,entry.bytes);
                }
                new AlertDialog.Builder(this).setTitle(tr("Saved offline series")).setItems(labels,(d,index)->load(saved.get(index).treeUri,true)).setNegativeButton(tr("Cancel"),null).show();
            });
        },"offline-discourse-list").start();
    }
    private void error(String text){if(!isFinishing()&&!isDestroyed())new AlertDialog.Builder(this).setMessage(tr(text)).setPositiveButton(tr("OK"),null).show();}
}
