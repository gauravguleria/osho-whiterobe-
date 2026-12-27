package in.whiterobe.meditation;

import android.app.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.DocumentsContract;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public final class MainActivity extends Activity {
    private static final int BG=0xff1c1917,CARD=0xff302923,CARD2=0xff40362d,GOLD=0xffe0be87,WHITE=0xfff5ede0,MUTED=0xffc9b9a8;
    private static final int FOLDER=11,FILE=12,PORTRAIT=13,EXPORT=14;
    private Store store;private Updater updater;
    private JSONObject config,manualConfig;private boolean manual=false,editingManual=false,busy=false;
    private int tab=0,pickStage,pickIndex,stageDetail=-1,wizardStep=-1;private boolean pickClosing,planReady=false;
    private String language="en";
    private static final String[] STAGE_ICONS={"headphones","music","book","lotus"};
    private LinearLayout root,body,playerBox,previewBox;private TextView nowTitle,nowStatus,nowTime;private ProgressBar progress;
    private Button pauseButton,startButton;private final Handler handler=new Handler(Looper.getMainLooper());
    private int renderId=0;
    private final Runnable refresh=new Runnable(){@Override public void run(){refreshPlayer();handler.postDelayed(this,500);}};
    @Override public void onCreate(Bundle state){
        super.onCreate(state);store=new Store(this);config=store.config();updater=new Updater(this,store);language=store.prefs.getString("language","en");
        String date=new SimpleDateFormat("yyyy-MM-dd",Locale.ROOT).format(new Date());
        if(date.equals(store.prefs.getString("manualDate",""))&&store.prefs.contains("manualConfig")){
            manualConfig=Store.obj(store.prefs.getString("manualConfig","{}"));manual=store.prefs.getBoolean("manual",false);
        }else manualConfig=Store.obj(config.toString());
        if(state!=null){tab=state.getInt("tab");editingManual=state.getBoolean("editing");pickStage=state.getInt("pickStage");pickIndex=state.getInt("pickIndex");pickClosing=state.getBoolean("pickClosing");stageDetail=state.getInt("stageDetail",-1);wizardStep=state.getInt("wizardStep",-1);}
        else if(!store.prefs.getBoolean("guidedSetupComplete",false)){wizardStep=Math.max(0,Math.min(4,store.prefs.getInt("wizardStep",0)));tab=0;}
        getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
        render();handler.post(refresh);
        long day=System.currentTimeMillis()/86400000L;
        if(config.optBoolean("autoCheck",true)&&store.prefs.getLong("lastCheckDay",-1)!=day&&!PlaybackService.active){
            store.prefs.edit().putLong("lastCheckDay",day).apply();updater.check(true);
        }
    }
    @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putInt("tab",tab);out.putBoolean("editing",editingManual);out.putInt("pickStage",pickStage);out.putInt("pickIndex",pickIndex);out.putBoolean("pickClosing",pickClosing);out.putInt("stageDetail",stageDetail);out.putInt("wizardStep",wizardStep);}
    @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);super.onDestroy();}
    @Override public void onBackPressed(){if(wizardStep>=0){if(wizardStep>0)wizardGo(wizardStep-1);else finishWizard();}else if(stageDetail>=0){stageDetail=-1;render();}else if(editingManual){editingManual=false;tab=0;render();}else if(tab!=0){tab=0;render();}else super.onBackPressed();}
    private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private String tr(String value){return UiText.tr(language,value);}
    private TextView text(String value,float size,int color){TextView t=new TextView(this);t.setText(tr(value));t.setTextSize(size);t.setTextColor(color);t.setLineSpacing(dp(2),1);return t;}
    private TextView heading(String value,float size){TextView t=text(value,size,WHITE);t.setTypeface(Typeface.create("serif",Typeface.NORMAL));return t;}
    private void add(LinearLayout parent,View child,int top){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(top);parent.addView(child,p);}
    private void weight(LinearLayout parent,View child,int left){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1f);p.leftMargin=dp(left);parent.addView(child,p);}
    private LinearLayout card(LinearLayout parent){LinearLayout c=vertical();c.setBackground(bg(CARD,18));c.setPadding(dp(16),dp(15),dp(16),dp(15));add(parent,c,12);return c;}
    private Button button(String value,boolean primary,Runnable r){
        Button b=new Button(this);b.setText(tr(value));b.setAllCaps(false);b.setTextSize(14);b.setTextColor(primary?BG:GOLD);b.setBackground(bg(primary?GOLD:CARD2,12));b.setMinHeight(dp(48));b.setMinimumHeight(dp(48));b.setPadding(dp(12),dp(10),dp(12),dp(10));
        b.setOnClickListener(v->r.run());return b;
    }
    private LineIcon icon(String name,int color){return new LineIcon(this,name,color);}
    private void addIcon(LinearLayout row,String name,int color,int size){
        LineIcon i=icon(name,color);row.addView(i,new LinearLayout.LayoutParams(dp(size),dp(size)));
    }
    private void labelText(LinearLayout parent,String title,String detail){
        add(parent,text(title,17,WHITE),0);if(detail!=null&&!detail.isEmpty())add(parent,text(detail,13,MUTED),3);
    }
    private void tap(View view,Runnable action,String description){
        view.setClickable(true);view.setFocusable(true);view.setContentDescription(description);view.setOnClickListener(v->action.run());
    }
    private LinearLayout item(LinearLayout parent,String glyph,String title,String detail,Runnable action){
        LinearLayout row=horizontal();row.setBackground(bg(CARD,15));row.setPadding(dp(13),dp(12),dp(13),dp(12));row.setMinimumHeight(dp(66));
        LinearLayout iconBox=vertical();iconBox.setGravity(Gravity.CENTER);iconBox.setBackground(bg(CARD2,12));
        LineIcon i=icon(glyph,GOLD);iconBox.addView(i,new LinearLayout.LayoutParams(dp(24),dp(24)));row.addView(iconBox,new LinearLayout.LayoutParams(dp(44),dp(44)));
        LinearLayout labels=vertical();labelText(labels,title,detail);weight(row,labels,12);addIcon(row,"chevron",MUTED,20);
        tap(row,action,tr(title)+(detail==null?"":" · "+detail));add(parent,row,8);return row;
    }
    private void render(){
        renderId++;playerBox=null;startButton=null;previewBox=null;planReady=false;
        root=vertical();root.setBackgroundColor(BG);
        if(Build.VERSION.SDK_INT>=35)root.setOnApplyWindowInsetsListener((v,insets)->{
            android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;
        });
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);
        body=vertical();body.setPadding(dp(18),dp(14),dp(18),dp(18));scroll.addView(body);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1f));
        if(wizardStep>=0){setContentView(root);wizard();return;}
        switch(tab){case 0:home();break;case 1:library();break;case 2:history();break;default:settings();}
        if(tab==0){
            LinearLayout dock=vertical();dock.setPadding(dp(18),dp(6),dp(18),dp(8));
            startButton=button("Preparing…",true,()->{if(planReady)startMeditation();else{editingManual=manual;stageDetail=-1;tab=1;render();}});
            startButton.setTextSize(17);startButton.setMinHeight(dp(54));startButton.setMinimumHeight(dp(54));add(dock,startButton,0);
            root.addView(dock);
        }
        LinearLayout nav=horizontal();nav.setBackgroundColor(0xff27221e);nav.setPadding(dp(7),dp(5),dp(7),dp(7));
        String[] names={"Home","Library","History","Settings"},icons={"home","folder","history","settings"};
        for(int n=0;n<names.length;n++){
            final int target=n;LinearLayout cell=vertical();cell.setGravity(Gravity.CENTER);cell.setPadding(dp(4),dp(5),dp(4),dp(4));cell.setMinimumHeight(dp(56));
            int color=tab==n?GOLD:MUTED;if(tab==n)cell.setBackground(bg(CARD2,14));
            LineIcon image=icon(icons[n],color);cell.addView(image,new LinearLayout.LayoutParams(dp(23),dp(23)));
            TextView label=text(names[n],11,color);label.setGravity(Gravity.CENTER);add(cell,label,3);weight(nav,cell,n==0?0:4);
            tap(cell,()->{editingManual=false;stageDetail=-1;tab=target;render();},tr(names[n]));
        }
        root.addView(nav);setContentView(root);
        if(tab==0){preview();refreshPlayer();}
    }
    private void hero(){
        FrameLayout hero=new FrameLayout(this);
        GradientDrawable grad=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff695040,0xff30251f,0xff171411});grad.setCornerRadius(dp(20));hero.setBackground(grad);hero.setClipToOutline(true);
        ImageView image=new ImageView(this);image.setScaleType(ImageView.ScaleType.CENTER_CROP);image.setImageResource(R.drawable.osho_portrait);
        String portrait=store.prefs.getString("portrait","");
        if(!portrait.isEmpty()){
            try{image.setImageURI(Uri.parse(portrait));if(image.getDrawable()==null)image.setImageResource(R.drawable.osho_portrait);}
            catch(Exception e){image.setImageResource(R.drawable.osho_portrait);store.log("WARN","Portrait could not be opened");}
        }
        image.setContentDescription("Portrait of Osho");hero.addView(image,new FrameLayout.LayoutParams(-1,-1));
        View shade=new View(this);shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0x00000000,0x101c1917,0xf51c1917}));hero.addView(shade,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout captions=vertical();captions.setPadding(dp(18),dp(10),dp(18),dp(14));
        add(captions,heading("Osho White Robe",28),0);add(captions,text("Evening meditation",14,GOLD),4);
        hero.addView(captions,new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM));
        body.addView(hero,new LinearLayout.LayoutParams(-1,dp(208)));
    }
    private void home(){
        hero();LinearLayout top=horizontal();
        LinearLayout labels=vertical();add(labels,heading("Today's meditation",23),0);
        String raw=(manual?manualConfig:config).optString("startTime","18:40");String time=raw;
        try{String[] parts=raw.split(":");int h=Integer.parseInt(parts[0]);time=(h%12==0?12:h%12)+":"+parts[1]+(h>=12?" PM":" AM");}catch(Exception ignored){}
        add(labels,text(("hi".equals(language)?"उत्सव शुरू ":"Celebration starts ")+time,13,MUTED),3);
        weight(top,labels,0);
        TextView mode=text(manual?"Manual":"Auto",12,GOLD);mode.setPadding(dp(13),dp(8),dp(13),dp(8));mode.setBackground(bg(CARD2,18));top.addView(mode);add(body,top,16);
        LinearLayout actions=horizontal();
        if(manual)weight(actions,button("Use Auto",false,()->{manual=false;saveManual();render();}),0);
        weight(actions,button("Customize today",false,()->{if(!manual)manualConfig=Store.obj(config.toString());manual=true;saveManual();editingManual=true;stageDetail=-1;tab=1;render();}),manual?8:0);
        add(body,actions,8);
        playerBox=card(body);nowTitle=heading("Ready",22);add(playerBox,nowTitle,0);nowStatus=text("",14,MUTED);add(playerBox,nowStatus,5);
        progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setMax(1000);progress.setProgressTintList(ColorStateList.valueOf(GOLD));add(playerBox,progress,10);
        nowTime=text("",13,MUTED);add(playerBox,nowTime,6);
        LinearLayout controls=horizontal();pauseButton=button("Pause",true,()->control(PlaybackService.PAUSE));weight(controls,pauseButton,0);
        weight(controls,button("Next",false,()->control(PlaybackService.NEXT)),8);
        weight(controls,button("Stop",false,()->new AlertDialog.Builder(this).setTitle(tr("Stop meditation?")).setMessage(tr("Discourse progress will be saved.")).setNegativeButton(tr("Cancel"),null).setPositiveButton(tr("Stop"),(d,w)->control(PlaybackService.STOP)).show()),8);add(playerBox,controls,12);
        previewBox=vertical();add(body,previewBox,2);
    }
    private void refreshPlayer(){
        if(playerBox==null)return;
        boolean running=PlaybackService.active;
        playerBox.setVisibility(running||!"Ready".equals(PlaybackService.status)?View.VISIBLE:View.GONE);
        nowTitle.setText(running?PlaybackService.title:tr(PlaybackService.status));
        nowStatus.setText(running?PlaybackService.stage+" · "+PlaybackService.status:"Your next session is ready to configure.");
        nowTime.setText(running?Rotation.clock(PlaybackService.elapsed)+(PlaybackService.duration>0?" / "+Rotation.clock(PlaybackService.duration):""):"");
        progress.setVisibility(running?View.VISIBLE:View.GONE);
        progress.setProgress(PlaybackService.duration>0?(int)Math.min(1000,PlaybackService.elapsed*1000/PlaybackService.duration):0);
        pauseButton.setText(tr(PlaybackService.paused?"Resume":"Pause"));
        pauseButton.setEnabled(running);
        ((View)pauseButton.getParent()).setVisibility(running?View.VISIBLE:View.GONE);
        if(startButton!=null)startButton.setEnabled(!running&&!busy);
    }
    private String stageTitle(int i){return i==2?"Osho discourse":Store.STAGES[i];}
    private int stageIndex(String title){if(title.startsWith("Closing"))return 3;for(int i=0;i<4;i++)if(Store.STAGES[i].equals(title))return i;return 2;}
    private String minutes(long ms){return (ms/60000)+" "+("hi".equals(language)?"मिनट":"min");}
    private String entrySummary(Plan.Entry e){
        String value=e.title();
        if(e.budget>0)value+=" · "+minutes(e.budget);
        if(e.resume&&e.position>0)value+=" · "+tr("Resume")+" "+Rotation.clock(e.position);
        return value;
    }
    private void preview(){
        if(previewBox==null)return;
        final int rid=renderId;JSONObject cfg=Store.obj((manual?manualConfig:config).toString());boolean m=manual;
        add(previewBox,text("Preparing…",14,MUTED),12);
        new Thread(()->{
            Plan plan=null;String error=null;
            try{plan=Plan.build(store,cfg,m);}catch(Exception e){error=e.getMessage();}
            final Plan result=plan;final String message=error;
            runOnUiThread(()->{
                if(renderId!=rid||previewBox==null||isFinishing()||isDestroyed())return;
                previewBox.removeAllViews();planReady=result!=null;
                if(startButton!=null)startButton.setText(tr(planReady?"Start meditation":"Set up audio"));
                for(int j=0;j<4;j++){
                    final int i=j;if(!store.stage(cfg,i).optBoolean("enabled"))continue;
                    ArrayList<String> entries=new ArrayList<>();
                    if(result!=null)for(Plan.Entry e:result.entries)if(stageIndex(e.stage)==i)entries.add(entrySummary(e));
                    String detail=entries.isEmpty()?stageSummary(cfg,i):String.join("\n",entries);
                    item(previewBox,STAGE_ICONS[i],stageTitle(i),detail,()->{
                        if(!planReady&&!manual){editingManual=false;stageDetail=i;tab=1;render();return;}
                        if(!manual)manualConfig=Store.obj(config.toString());
                        manual=true;saveManual();editingManual=true;stageDetail=i;tab=1;render();
                    });
                }
                if(result==null){add(previewBox,text("Choose audio before starting.",13,GOLD),12);if(message!=null&&"en".equals(language))add(previewBox,text(message,12,MUTED),4);}
            });
        },"playlist-preview").start();
    }
    private void startMeditation(){
        if(busy||PlaybackService.active)return;busy=true;refreshPlayer();
        JSONObject cfg=Store.obj((manual?manualConfig:config).toString());boolean m=manual;
        new Thread(()->{
            try{
                Plan p=Plan.build(store,cfg,m);String payload=p.json().toString();
                runOnUiThread(()->{
                    busy=false;if(isFinishing()||isDestroyed())return;
                    if(PlaybackService.active)return;
                    if(!store.prefs.edit().putString("pendingPlan",payload).commit()){alert("Storage error","Could not prepare session.");return;}
                    if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},21);
                    try{startForegroundService(new Intent(this,PlaybackService.class).setAction(PlaybackService.START));}
                    catch(Exception e){store.log("ERROR","Service start failed: "+e.getClass().getSimpleName());alert("Playback could not start","Open the app and try again.");}
                    refreshPlayer();
                });
            }catch(Exception e){runOnUiThread(()->{busy=false;refreshPlayer();alert("Check your playlist",e.getMessage());});}
        },"playlist-start").start();
    }
    private void control(String action){try{startService(new Intent(this,PlaybackService.class).setAction(action));}catch(Exception e){store.log("ERROR","Playback command failed: "+e.getClass().getSimpleName());}}
    private JSONObject editConfig(){return editingManual?manualConfig:config;}
    private void saveManual(){
        String day=new SimpleDateFormat("yyyy-MM-dd",Locale.ROOT).format(new Date());
        store.prefs.edit().putString("manualConfig",manualConfig.toString()).putBoolean("manual",manual).putString("manualDate",day).apply();
    }
    private void saveEdit(){if(editingManual){manual=true;saveManual();}else store.save(config);}
    private boolean hasSource(JSONObject r){return r!=null&&(r.optBoolean("silence")||!r.optString("folder").isEmpty()||!r.optString("file").isEmpty());}
    private String sourceName(JSONObject row){
        if(row==null)return tr("No audio selected");
        if(row.optBoolean("silence"))return tr("Silence");
        String name=row.optString("fileName");if(name.isEmpty())name=row.optString("folderName");
        return name.isEmpty()?tr("No audio selected"):name;
    }
    private String durationLabel(JSONObject row){
        return row.optInt("minutes")==0?tr("Full file"):minutes(row.optInt("minutes")*60000L);
    }
    private String stageSummary(JSONObject cfg,int i){
        JSONObject stage=store.stage(cfg,i);
        if(!stage.optBoolean("enabled"))return tr(i==0?"Optional · Off":"Off");
        if(i==3&&"Rotate".equals(cfg.optString("closingMode"))){
            ArrayList<String> names=new ArrayList<>();for(int category:Plan.closingSequence(cfg.optString("rotation"))){
                JSONObject row=cfg.optJSONArray("closing").optJSONObject(category);if(hasSource(row)&&!names.contains(tr(Store.CLOSE[category])))names.add(tr(Store.CLOSE[category]));
            }
            return names.isEmpty()?tr("Not set up yet"):String.join(" · ",names);
        }
        JSONArray rows=store.rows(cfg,i);if(rows.length()==0)return tr("Not set up yet");
        JSONObject first=rows.optJSONObject(0);if(!hasSource(first))return tr("Not set up yet");
        int count=stage.optBoolean("multiple")?rows.length():1;
        return sourceName(first)+" · "+durationLabel(first)+(count>1?"  +" +(count-1):"");
    }
    private void selectLanguage(){
        String[] opts={"English","हिन्दी"};
        new AlertDialog.Builder(this).setTitle(tr("Choose language")).setSingleChoiceItems(opts,"hi".equals(language)?1:0,(d,w)->{
            language=w==1?"hi":"en";store.prefs.edit().putString("language",language).apply();d.dismiss();render();
        }).setNegativeButton(tr("Cancel"),null).show();
    }
    private void wizardGo(int step){
        wizardStep=step;store.prefs.edit().putInt("wizardStep",step).putBoolean("guidedSetupComplete",false).apply();render();
    }
    private void finishWizard(){
        // Skipping setup leaves the existing configuration untouched. Optional
        // unconfigured closing/gathering stages cannot block a first session.
        JSONObject close=store.stage(config,3);
        if("Rotate".equals(config.optString("closingMode"))){
            boolean any=false;for(int i=0;i<3;i++)any|=hasSource(config.optJSONArray("closing").optJSONObject(i));
            if(!any)Store.put(close,"enabled",false);
        }else if(store.rows(config,3).length()==0)Store.put(close,"enabled",false);
        JSONArray gather=store.rows(config,0);if(gather.length()==0||!hasSource(gather.optJSONObject(0)))Store.put(store.stage(config,0),"enabled",false);
        store.save(config);wizardStep=-1;store.prefs.edit().putBoolean("guidedSetupComplete",true).putBoolean("setupSeen",true).remove("wizardStep").apply();stageDetail=-1;editingManual=false;manual=false;saveManual();tab=0;render();
    }
    private void wizard(){
        LinearLayout top=horizontal();
        TextView step=text(tr("Step")+" "+(wizardStep+1)+" / 5",13,GOLD);weight(top,step,0);
        Button skip=button("Skip setup",false,this::finishWizard);top.addView(skip);add(body,top,0);
        LinearLayout bars=horizontal();for(int i=0;i<5;i++){View v=new View(this);v.setBackground(bg(i<=wizardStep?GOLD:CARD2,4));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(4),1);lp.leftMargin=dp(i==0?0:5);bars.addView(v,lp);}add(body,bars,12);
        if(wizardStep==0){
            hero();add(body,heading("Welcome to White Robe",27),16);add(body,text("Choose the language for your app.",16,MUTED),8);
            item(body,"globe","English","en".equals(language)?tr("Selected"):"",()->{language="en";store.prefs.edit().putString("language",language).apply();render();});
            item(body,"globe","हिन्दी","hi".equals(language)?tr("Selected"):"",()->{language="hi";store.prefs.edit().putString("language",language).apply();render();});
        }else{
            int stage=wizardStep==4?0:wizardStep;
            String[] headers={"","Celebration music","Osho discourse","Closing meditation","Gathering music"};
            String[] explain={"","Select the folder containing your music for dancing and silent meditation.","Choose a discourse series. The app remembers where you stop each day.","Choose one or more closing audio folders. You can change the rotation later.","Optional music for people arriving before the meditation."};
            LineIcon emblem=icon(STAGE_ICONS[stage],GOLD);LinearLayout.LayoutParams emblemParams=new LinearLayout.LayoutParams(dp(48),dp(48));emblemParams.topMargin=dp(26);body.addView(emblem,emblemParams);
            add(body,heading(headers[wizardStep],30),12);add(body,text(explain[wizardStep],16,MUTED),8);
            if(stage==3){
                for(int k=0;k<3;k++){
                    final int category=k;JSONObject row=config.optJSONArray("closing").optJSONObject(k);
                    item(body,"music",Store.CLOSE[k],sourceName(row),()->pick(3,category,true,FOLDER));
                }
            }else{
                JSONArray rows=store.rows(config,stage);
                if(rows.length()==0){rows.put(Store.row(stage==2,stage==0?10:stage==2?50:0));store.save(config);}
                JSONObject row=rows.optJSONObject(0);
                LinearLayout c=card(body);add(c,text(sourceName(row),17,hasSource(row)?WHITE:MUTED),0);
                add(c,button("Choose folder",true,()->pick(stage,0,false,FOLDER)),14);
                add(c,button("Choose a single file",false,()->pick(stage,0,false,FILE)),8);
                if(stage==2){
                    add(c,button(tr("Playback duration")+": "+durationLabel(row),false,()->changeDuration(row)),8);
                    add(body,button("Browse discourses on OshoWorld",false,()->open("https://oshoworld.com/")),10);
                }
            }
            add(body,text("Use audio you have permission to play.",12,MUTED),12);
        }
        LinearLayout bottom=vertical();bottom.setPadding(dp(18),dp(6),dp(18),dp(16));
        if(wizardStep>0)add(bottom,button("Skip this step",false,()->{if(wizardStep==4)finishWizard();else wizardGo(wizardStep+1);}),0);
        LinearLayout buttons=horizontal();if(wizardStep>0)weight(buttons,button("Back",false,()->wizardGo(wizardStep-1)),0);
        weight(buttons,button(wizardStep==4?"Finish":"Next",true,()->{if(wizardStep==4)finishWizard();else wizardGo(wizardStep+1);}),wizardStep==0?0:8);add(bottom,buttons,8);
        root.addView(bottom);
    }
    private void library(){
        JSONObject cfg=editConfig();
        if(stageDetail>=0){stageEditor(cfg,stageDetail);return;}
        add(body,heading(editingManual?"Customize today":"Your audio library",29),0);
        add(body,text(editingManual?"Changes apply to today's session only.":"Choose a section to change its audio.",14,MUTED),7);
        // The three core stages lead the screen; optional gathering is last.
        for(int i:new int[]{1,2,3,0})item(body,STAGE_ICONS[i],stageTitle(i),stageSummary(cfg,i),()->{stageDetail=i;render();});
        if(!editingManual){
            add(body,button("Browse discourses on OshoWorld",false,()->open("https://oshoworld.com/")),16);
            add(body,text("For authorized downloads, use the website and select the saved files here.",12,MUTED),5);
            add(body,text("Playlists are stored on this device.",12,MUTED),12);
        }
        add(body,button(editingManual?"Save today's plan":"Done",true,()->{saveEdit();editingManual=false;stageDetail=-1;tab=0;render();}),18);
    }
    private void stageEditor(JSONObject cfg,int stageIndex){
        JSONObject stage=store.stage(cfg,stageIndex);
        add(body,button("‹  "+tr("Back"),false,()->{stageDetail=-1;render();}),0);
        LinearLayout titleRow=horizontal();addIcon(titleRow,STAGE_ICONS[stageIndex],GOLD,30);
        LinearLayout labels=vertical();add(labels,heading(stageTitle(stageIndex),27),0);if(editingManual)add(labels,text("Today only",13,GOLD),4);weight(titleRow,labels,9);add(body,titleRow,17);
        LinearLayout enableRow=horizontal();enableRow.setPadding(dp(12),dp(10),dp(12),dp(10));enableRow.setBackground(bg(CARD,15));
        weight(enableRow,text("Include this stage",15,WHITE),0);Switch enable=new Switch(this);enable.setChecked(stage.optBoolean("enabled"));enable.setContentDescription(tr("Include this stage"));
        enable.setOnCheckedChangeListener((v,on)->{Store.put(stage,"enabled",on);saveEdit();render();});enableRow.addView(enable);add(body,enableRow,15);
        if(!stage.optBoolean("enabled")){
            add(body,text("Off",14,MUTED),10);add(body,button("Done",true,()->{stageDetail=-1;render();}),16);return;
        }
        if(stageIndex==3){
            boolean rotate="Rotate".equals(cfg.optString("closingMode","Rotate"));
            item(body,"lotus",rotate?"Rotate categories":"Custom playlist",rotate?rotationLabel(cfg):"",()->{
                new AlertDialog.Builder(this).setTitle(tr("Closing order")).setItems(new String[]{tr("Rotate categories"),tr("Custom playlist")},(d,w)->{
                    Store.put(cfg,"closingMode",w==0?"Rotate":"Playlist");
                    if(w==1&&store.rows(cfg,3).length()==0)store.rows(cfg,3).put(Store.row(false,0));
                    saveEdit();render();
                }).show();
            });
            if(rotate){
                add(body,button("Edit rotation",false,()->editRotation(cfg)),7);
                for(int i=0;i<3;i++)rowCard(body,stageIndex,i,true,cfg.optJSONArray("closing").optJSONObject(i),Store.CLOSE[i]);
                add(body,button("Done",true,()->{stageDetail=-1;render();}),18);return;
            }
        }
        JSONArray rows=store.rows(cfg,stageIndex);
        if(rows.length()==0){rows.put(Store.row(stageIndex==2,stageIndex==0?10:stageIndex==2?50:0));saveEdit();}
        int count=stage.optBoolean("multiple")?rows.length():1;
        for(int j=0;j<count;j++)rowCard(body,stageIndex,j,false,rows.optJSONObject(j),count==1?tr("Audio"):tr("Audio")+" "+(j+1));
        add(body,button("+  "+tr("Add another audio"),false,()->{
            Store.put(stage,"multiple",true);rows.put(Store.row(stageIndex==2,stageIndex==2?50:0));saveEdit();render();
        }),12);
        add(body,button("Done",true,()->{stageDetail=-1;render();}),16);
    }
    private String rotationLabel(JSONObject cfg){
        ArrayList<String> labels=new ArrayList<>();for(int i:Plan.closingSequence(cfg.optString("rotation")))labels.add(tr(Store.CLOSE[i]));
        return String.join(" → ",labels);
    }
    private void editRotation(JSONObject cfg){
        ArrayList<Integer> selected=new ArrayList<>(Plan.closingSequence(cfg.optString("rotation")));
        LinearLayout container=vertical();container.setPadding(dp(16),dp(8),dp(16),dp(8));add(container,text("Add a category to the rotation.",14,MUTED),0);
        LinearLayout sequence=vertical();add(container,sequence,8);
        Runnable[] redraw=new Runnable[1];redraw[0]=()->{
            sequence.removeAllViews();
            for(int j=0;j<selected.size();j++){final int pos=j;LinearLayout row=horizontal();weight(row,text((j+1)+". "+tr(Store.CLOSE[selected.get(j)]),15,WHITE),0);
                Button remove=button("×",false,()->{selected.remove(pos);redraw[0].run();});row.addView(remove);add(sequence,row,4);}
        };redraw[0].run();
        for(int i=0;i<3;i++){final int category=i;add(container,button("+ "+tr(Store.CLOSE[i]),false,()->{if(selected.size()<30){selected.add(category);redraw[0].run();}}),7);}
        ScrollView scroll=new ScrollView(this);scroll.addView(container);
        new AlertDialog.Builder(this).setTitle(tr("Edit rotation")).setView(scroll).setNegativeButton(tr("Cancel"),null).setPositiveButton(tr("Save"),(d,w)->{
            if(selected.isEmpty()){alert("Edit rotation","Select at least one category.");return;}
            ArrayList<String> names=new ArrayList<>();for(int i:selected)names.add(Store.CLOSE[i]);
            Store.put(cfg,"rotation",String.join(",",names));saveEdit();render();
        }).show();
    }
    private void rowCard(LinearLayout parent,int stage,int index,boolean closing,JSONObject r,String label){
        LinearLayout c=card(parent);add(c,text(label,12,GOLD),0);add(c,heading(sourceName(r),18),4);
        if(hasSource(r))add(c,text(durationLabel(r)+(r.optBoolean("resume")?" · "+tr("Resume saved position"):""),13,MUTED),5);
        LinearLayout row=horizontal();weight(row,button(hasSource(r)?"Change audio":"Select audio",!hasSource(r),()->chooseSource(stage,index,closing,r)),0);
        weight(row,button("Playback options",false,()->audioOptions(stage,index,closing,r)),8);add(c,row,12);
    }
    private void chooseSource(int stage,int index,boolean closing,JSONObject r){
        ArrayList<String> opts=new ArrayList<>(Arrays.asList("Choose a folder","Choose a single file","Add silence"));
        if(!r.optString("folder").isEmpty()&&!r.optString("file").isEmpty())opts.add("Use folder rotation");
        String[] displayed=opts.stream().map(this::tr).toArray(String[]::new);
        new AlertDialog.Builder(this).setTitle(tr("Choose audio")).setItems(displayed,(d,w)->{
            if(w==0)pick(stage,index,closing,FOLDER);
            else if(w==1)pick(stage,index,closing,FILE);
            else if(w==2){Store.put(r,"silence",true);if(r.optInt("minutes")==0)Store.put(r,"minutes",10);saveEdit();render();}
            else {Store.put(r,"file","");Store.put(r,"fileName","");Store.put(r,"custom",false);Store.put(r,"silence",false);saveEdit();render();}
        }).setNegativeButton(tr("Cancel"),null).show();
    }
    private void changeDuration(JSONObject r){
        editText("Playback duration","0 = full file. Silence requires at least 1 minute.",Integer.toString(r.optInt("minutes")),true,value->{
            try{int n=Integer.parseInt(value);if(n<0||n>600||(r.optBoolean("silence")&&n==0))throw new NumberFormatException();Store.put(r,"minutes",n);saveEdit();render();}
            catch(Exception ex){alert("Invalid duration","Enter 0–600 minutes; silence needs at least 1.");}
        });
    }
    private void audioOptions(int stage,int index,boolean closing,JSONObject r){
        ArrayList<String> labels=new ArrayList<>();ArrayList<Runnable> actions=new ArrayList<>();
        labels.add("Change duration");actions.add(()->changeDuration(r));
        if(!r.optBoolean("silence")){
            labels.add(r.optBoolean("resume")?"Start from beginning":"Resume saved position");actions.add(()->{Store.put(r,"resume",!r.optBoolean("resume"));saveEdit();render();});
            if(r.optBoolean("resume")){labels.add("Reset saved progress");actions.add(()->new AlertDialog.Builder(this).setTitle(tr("Reset discourse progress?")).setMessage(tr("The next play starts from the first file.")).setNegativeButton(tr("Cancel"),null).setPositiveButton(tr("Reset"),(d,w)->{store.checkpoint(Store.key(r),"",0);toast("Progress reset");}).show());}
        }
        if(!closing){
            JSONArray rows=store.rows(editConfig(),stage);
            if(index>0){labels.add("Move up");actions.add(()->{swap(rows,index,index-1);saveEdit();render();});}
            if(index<rows.length()-1){labels.add("Move down");actions.add(()->{swap(rows,index,index+1);saveEdit();render();});}
            if(rows.length()>1){labels.add("Remove");actions.add(()->{rows.remove(index);if(rows.length()==1)Store.put(store.stage(editConfig(),stage),"multiple",false);saveEdit();render();});}
        }
        new AlertDialog.Builder(this).setTitle(tr("Playback options")).setItems(labels.stream().map(this::tr).toArray(String[]::new),(d,w)->actions.get(w).run()).setNegativeButton(tr("Cancel"),null).show();
    }
    private void swap(JSONArray a,int i,int j){try{Object old=a.get(i);a.put(i,a.get(j));a.put(j,old);}catch(JSONException e){throw new IllegalStateException(e);}}
    private void pick(int stage,int index,boolean closing,int request){
        pickStage=stage;pickIndex=index;pickClosing=closing;
        Intent i;
        if(request==FOLDER)i=new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        else i=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("audio/*").addCategory(Intent.CATEGORY_OPENABLE);
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try{startActivityForResult(i,request);}catch(Exception e){alert("Picker unavailable","A document provider is required.");}
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);if(result!=RESULT_OK||data==null||data.getData()==null)return;
        Uri uri=data.getData();
        try{
            if(request==EXPORT){writeLog(uri);return;}
            if(!"content".equals(uri.getScheme()))throw new SecurityException("Invalid document URI");
            if((data.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION)==0)throw new SecurityException("Read access not granted");
            getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);
            if(request==PORTRAIT){store.prefs.edit().putString("portrait",uri.toString()).apply();render();return;}
            if(request!=FILE&&request!=FOLDER)return;
            JSONObject cfg=editConfig();JSONObject r=pickClosing?cfg.optJSONArray("closing").optJSONObject(pickIndex):store.rows(cfg,pickStage).optJSONObject(pickIndex);
            if(r==null)throw new IllegalStateException("Missing selected row");
            if(request==FOLDER){
                Uri doc=DocumentsContract.buildDocumentUriUsingTree(uri,DocumentsContract.getTreeDocumentId(uri));
                Store.put(r,"folder",uri.toString());Store.put(r,"folderName",store.label(doc));Store.put(r,"file","");Store.put(r,"fileName","");
            }else{Store.put(r,"file",uri.toString());Store.put(r,"fileName",store.label(uri));}
            Store.put(r,"silence",false);Store.put(store.stage(cfg,pickStage),"enabled",true);
            if(editingManual)Store.put(r,"custom",true);
            if(wizardStep==3&&pickClosing){ArrayList<String> selected=new ArrayList<>();for(int i=0;i<3;i++)if(hasSource(cfg.optJSONArray("closing").optJSONObject(i)))selected.add(Store.CLOSE[i]);if(!selected.isEmpty()){Store.put(cfg,"closingMode","Rotate");Store.put(cfg,"rotation",String.join(",",selected));}}
            saveEdit();store.log("INFO","Audio source selected");render();
        }catch(Exception e){store.log("ERROR","Document operation failed: "+e.getClass().getSimpleName());alert("Could not access document","Choose a local file or folder with persistent read permission.");}
    }
    private void history(){
        add(body,heading("Meditation history",29),0);add(body,text("Playback records and discourse positions are stored on this device.",14,MUTED),6);
        JSONArray logs=Store.arr(store.prefs.getString("history","[]"));
        if(logs.length()==0)add(body,text("No meditation history yet.",16,MUTED),18);
        for(int i=logs.length()-1;i>=Math.max(0,logs.length()-150);i--){
            JSONObject event=logs.optJSONObject(i);LinearLayout c=card(body);
            add(c,text(time(event.optLong("time"))+"  ·  "+event.optString("stage"),12,GOLD),0);add(c,heading(event.optString("file"),18),5);
            add(c,text(Rotation.clock(event.optLong("from"))+" → "+Rotation.clock(event.optLong("to"))+"  ·  "+event.optString("result"),13,MUTED),6);
        }
        add(body,button("Troubleshooting logs",false,this::diagnostics),14);
    }
    private void settings(){
        add(body,heading("Settings",29),0);
        item(body,"globe","Language","hi".equals(language)?"हिन्दी":"English",this::selectLanguage);
        item(body,"lotus","Run setup again","",()->{editingManual=false;stageDetail=-1;wizardGo(0);});
        LinearLayout session=card(body);add(session,heading("Meditation",21),0);
        add(session,button("Celebration time: "+config.optString("startTime"),false,()->{
            String[] p=config.optString("startTime","18:40").split(":");
            new TimePickerDialog(this,(v,h,m)->{Store.put(config,"startTime",String.format(Locale.ROOT,"%02d:%02d",h,m));store.save(config);render();},Integer.parseInt(p[0]),Integer.parseInt(p[1]),true).show();
        }),10);
        add(session,text("Displayed session time; start playback manually when ready.",12,MUTED),5);
        add(session,button("Manage audio & rotation",false,()->{tab=1;render();}),8);
        add(session,button("Save current profile",false,()->editText("Profile name","Save your current library and settings.", "",false,value->{
            if(value.trim().isEmpty())return;JSONObject profiles=Store.obj(store.prefs.getString("profiles","{}"));Store.put(profiles,value.trim(),config);store.prefs.edit().putString("profiles",profiles.toString()).apply();toast("Profile saved");
        })),8);
        add(session,button("Load profile",false,this::loadProfile),8);
        LinearLayout look=card(body);add(look,heading("Appearance",21),0);add(look,text("Use a portrait you own or have permission to use.",13,MUTED),6);
        add(look,button("Choose Osho portrait",false,()->startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION),PORTRAIT)),10);
        add(look,button("Restore default portrait",false,()->{store.prefs.edit().remove("portrait").apply();toast("Default portrait restored");render();}),8);
        add(look,button("Photo credit",false,()->new AlertDialog.Builder(this).setTitle(tr("Photo credit")).setMessage("Osho Rajneesh 3.jpg — Jayendra Lashkari. Wikimedia Commons, CC BY-SA 3.0.").setNegativeButton(tr("Close"),null).setPositiveButton("Wikimedia Commons",(d,w)->open("https://commons.wikimedia.org/wiki/File:Osho_Rajneesh_3.jpg")).show()),8);
        LinearLayout updates=card(body);add(updates,heading("Application updates",21),0);
        try{add(updates,text("Version "+getPackageManager().getPackageInfo(getPackageName(),0).versionName,14,MUTED),6);}catch(Exception ignored){}
        CheckBox auto=new CheckBox(this);auto.setText(tr("Automatically check on app launch"));auto.setChecked(config.optBoolean("autoCheck",true));auto.setTextColor(WHITE);
        auto.setOnCheckedChangeListener((v,on)->{Store.put(config,"autoCheck",on);store.save(config);});add(updates,auto,4);
        add(updates,button("Check for updates",true,()->updater.check(false)),10);
        add(updates,button("Official GitHub releases",false,()->open(Updater.RELEASE)),8);
        LinearLayout help=card(body);add(help,heading("Troubleshooting",21),0);
        add(help,text("Diagnostics are local, limited to 500 events, and exclude audio filenames and file locations.",13,MUTED),6);
        add(help,button("View / export logs",false,this::diagnostics),10);
        add(help,button("Clear troubleshooting log",false,()->new AlertDialog.Builder(this).setTitle("Clear diagnostic log?").setNegativeButton("Cancel",null).setPositiveButton("Clear",(d,w)->{store.prefs.edit().remove("diagnostics").apply();toast("Log cleared");}).show()),8);
        add(help,button("Report an issue",false,()->open("https://github.com/"+Updater.REPO+"/issues")),8);
    }
    private void loadProfile(){
        JSONObject profiles=Store.obj(store.prefs.getString("profiles","{}"));ArrayList<String> names=new ArrayList<>();
        profiles.keys().forEachRemaining(names::add);
        if(names.isEmpty()){alert("No profiles","Save a profile first.");return;}
        new AlertDialog.Builder(this).setTitle("Load profile").setItems(names.toArray(new String[0]),(d,w)->{
            if(PlaybackService.active){alert("Meditation in progress","Load profiles after the session.");return;}
            config=Store.obj(profiles.optJSONObject(names.get(w)).toString());store.save(config);manual=false;manualConfig=Store.obj(config.toString());saveManual();render();
        }).show();
    }
    private void diagnostics(){
        String report=diagnosticText();ScrollView scroll=new ScrollView(this);TextView log=text(report,13,WHITE);log.setTypeface(Typeface.MONOSPACE);log.setPadding(dp(16),dp(12),dp(16),dp(12));scroll.addView(log);
        new AlertDialog.Builder(this).setTitle("Troubleshooting logs").setView(scroll)
            .setNeutralButton("Export",(d,w)->startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("text/plain").addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_TITLE,"white-robe-diagnostics.txt"),EXPORT))
            .setPositiveButton("Close",null).show();
    }
    private String diagnosticText(){
        StringBuilder s=new StringBuilder("White Robe diagnostics\nAndroid API "+Build.VERSION.SDK_INT+"\n");
        try{s.append("App version ").append(getPackageManager().getPackageInfo(getPackageName(),0).versionName).append('\n');}catch(Exception ignored){}
        JSONArray log=Store.arr(store.prefs.getString("diagnostics","[]"));
        for(int i=0;i<log.length();i++){JSONObject e=log.optJSONObject(i);s.append(time(e.optLong("time"))).append(' ').append(e.optString("level")).append(' ').append(e.optString("message")).append('\n');}
        return s.toString();
    }
    private void writeLog(Uri uri)throws Exception{
        try(OutputStream out=getContentResolver().openOutputStream(uri,"wt")){
            if(out==null)throw new IOException("No output");out.write(diagnosticText().getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }
        toast("Diagnostics exported");
    }
    private String time(long t){return new SimpleDateFormat("dd MMM yyyy HH:mm:ss",Locale.getDefault()).format(new Date(t));}
    private void open(String address){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(address)));}catch(Exception e){alert("Unable to open link","No browser available.");}}
    interface TextResult{void accept(String value);}
    private void editText(String title,String hint,String value,boolean number,TextResult done){
        LinearLayout l=vertical();l.setPadding(dp(20),dp(8),dp(20),0);add(l,text(hint,14,MUTED),0);
        EditText edit=new EditText(this);edit.setSingleLine(true);edit.setText(value);if(number)edit.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);add(l,edit,8);
        new AlertDialog.Builder(this).setTitle(tr(title)).setView(l).setNegativeButton(tr("Cancel"),null).setPositiveButton(tr("Save"),(d,w)->done.accept(edit.getText().toString())).show();
    }
    private void alert(String title,String message){new AlertDialog.Builder(this).setTitle(tr(title)).setMessage(tr(message==null?"Please try again.":message)).setPositiveButton(tr("OK"),null).show();}
    private void toast(String s){Toast.makeText(this,tr(s),Toast.LENGTH_SHORT).show();}
}
