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
    private int tab=0,pickStage,pickIndex;private boolean pickClosing;
    private LinearLayout root,body,playerBox,previewBox;private TextView nowTitle,nowStatus,nowTime;private ProgressBar progress;
    private Button pauseButton,startButton;private final Handler handler=new Handler(Looper.getMainLooper());
    private int renderId=0;
    private final Runnable refresh=new Runnable(){@Override public void run(){refreshPlayer();handler.postDelayed(this,500);}};
    @Override public void onCreate(Bundle state){
        super.onCreate(state);store=new Store(this);config=store.config();updater=new Updater(this,store);
        String date=new SimpleDateFormat("yyyy-MM-dd",Locale.ROOT).format(new Date());
        if(date.equals(store.prefs.getString("manualDate",""))&&store.prefs.contains("manualConfig")){
            manualConfig=Store.obj(store.prefs.getString("manualConfig","{}"));manual=store.prefs.getBoolean("manual",false);
        }else manualConfig=Store.obj(config.toString());
        if(state!=null){tab=state.getInt("tab");editingManual=state.getBoolean("editing");pickStage=state.getInt("pickStage");pickIndex=state.getInt("pickIndex");pickClosing=state.getBoolean("pickClosing");}
        else if(!store.prefs.getBoolean("setupSeen",false)){tab=1;store.prefs.edit().putBoolean("setupSeen",true).apply();}
        getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
        render();handler.post(refresh);
        long day=System.currentTimeMillis()/86400000L;
        if(config.optBoolean("autoCheck",true)&&store.prefs.getLong("lastCheckDay",-1)!=day&&!PlaybackService.active){
            store.prefs.edit().putLong("lastCheckDay",day).apply();updater.check(true);
        }
    }
    @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putInt("tab",tab);out.putBoolean("editing",editingManual);out.putInt("pickStage",pickStage);out.putInt("pickIndex",pickIndex);out.putBoolean("pickClosing",pickClosing);}
    @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);super.onDestroy();}
    @Override public void onBackPressed(){if(editingManual){editingManual=false;tab=0;render();}else if(tab!=0){tab=0;render();}else super.onBackPressed();}
    private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private TextView text(String value,float size,int color){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);t.setLineSpacing(dp(2),1);return t;}
    private TextView heading(String value,float size){TextView t=text(value,size,WHITE);t.setTypeface(Typeface.create("serif",Typeface.NORMAL));return t;}
    private void add(LinearLayout parent,View child,int top){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(top);parent.addView(child,p);}
    private void weight(LinearLayout parent,View child,int left){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1f);p.leftMargin=dp(left);parent.addView(child,p);}
    private LinearLayout card(LinearLayout parent){LinearLayout c=vertical();c.setBackground(bg(CARD,18));c.setPadding(dp(16),dp(15),dp(16),dp(15));add(parent,c,12);return c;}
    private Button button(String value,boolean primary,Runnable r){
        Button b=new Button(this);b.setText(value);b.setAllCaps(false);b.setTextSize(14);b.setTextColor(primary?BG:GOLD);b.setBackground(bg(primary?GOLD:CARD2,12));b.setMinHeight(dp(48));b.setMinimumHeight(dp(48));b.setPadding(dp(12),dp(10),dp(12),dp(10));
        b.setOnClickListener(v->r.run());return b;
    }
    private void render(){
        renderId++;playerBox=null;startButton=null;previewBox=null;
        root=vertical();root.setBackgroundColor(BG);
        if(Build.VERSION.SDK_INT>=35)root.setOnApplyWindowInsetsListener((v,insets)->{
            android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;
        });
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);
        body=vertical();body.setPadding(dp(18),dp(18),dp(18),dp(28));scroll.addView(body);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1f));LinearLayout nav=horizontal();nav.setBackgroundColor(CARD);nav.setPadding(dp(8),dp(8),dp(8),dp(8));
        String[] names={"Home","Library","History","Settings"};
        for(int i=0;i<names.length;i++){
            final int target=i;Button b=button(names[i],tab==i,()->{editingManual=false;tab=target;render();});b.setTextSize(12);weight(nav,b,i==0?0:4);
        }
        root.addView(nav);setContentView(root);
        switch(tab){case 0:home();break;case 1:library();break;case 2:history();break;default:settings();}
    }
    private void hero(){
        android.widget.FrameLayout hero=new android.widget.FrameLayout(this);
        GradientDrawable grad=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff695040,0xff30251f,0xff171411});grad.setCornerRadius(dp(20));hero.setBackground(grad);hero.setClipToOutline(true);
        String portrait=store.prefs.getString("portrait","");
        if(!portrait.isEmpty()){
            ImageView image=new ImageView(this);image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            try{image.setImageURI(Uri.parse(portrait));hero.addView(image,new FrameLayout.LayoutParams(-1,-1));View shade=new View(this);shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0x00000000,0xe91c1917}));hero.addView(shade,new FrameLayout.LayoutParams(-1,-1));}
            catch(Exception e){store.log("WARN","Portrait could not be opened");}
        }else{
            ImageView image=new ImageView(this);image.setImageResource(R.drawable.ic_logo);image.setAlpha(.55f);
            FrameLayout.LayoutParams ip=new FrameLayout.LayoutParams(dp(142),dp(142),Gravity.TOP|Gravity.END);ip.setMargins(0,dp(8),dp(12),0);hero.addView(image,ip);
        }
        LinearLayout captions=vertical();captions.setPadding(dp(20),dp(14),dp(20),dp(18));
        add(captions,text("EVENING MEDITATION",12,GOLD),0);add(captions,heading("Osho White Robe",29),5);
        add(captions,text("From celebration into silence",14,WHITE),4);
        hero.addView(captions,new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM));
        LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,dp(208));body.addView(hero,hp);
    }
    private void home(){
        hero();LinearLayout top=horizontal();
        LinearLayout labels=vertical();add(labels,heading("Today's meditation",23),0);add(labels,text("Celebration starts "+(manual?manualConfig:config).optString("startTime","18:40"),13,MUTED),3);
        weight(top,labels,0);Button mode=button(manual?"Manual":"Auto",false,()->{
            manual=!manual;if(manual)manualConfig=Store.obj(config.toString());saveManual();render();
        });top.addView(mode);add(body,top,18);
        playerBox=card(body);nowTitle=heading("Ready",22);add(playerBox,nowTitle,0);nowStatus=text("",14,MUTED);add(playerBox,nowStatus,5);
        progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setMax(1000);progress.setProgressTintList(ColorStateList.valueOf(GOLD));add(playerBox,progress,10);
        nowTime=text("",13,MUTED);add(playerBox,nowTime,6);
        LinearLayout controls=horizontal();pauseButton=button("Pause",true,()->control(PlaybackService.PAUSE));weight(controls,pauseButton,0);
        weight(controls,button("Next",false,()->control(PlaybackService.NEXT)),8);
        weight(controls,button("Stop",false,()->new AlertDialog.Builder(this).setTitle("Stop meditation?").setMessage("Discourse progress will be saved.").setNegativeButton("Cancel",null).setPositiveButton("Stop",(d,w)->control(PlaybackService.STOP)).show()),8);add(playerBox,controls,12);
        startButton=button("▶  Start meditation",true,this::startMeditation);add(body,startButton,12);
        add(body,button("Customize today",false,()->{if(!manual)manualConfig=Store.obj(config.toString());manual=true;saveManual();editingManual=true;tab=1;render();}),8);
        previewBox=vertical();add(body,previewBox,5);preview();refreshPlayer();
    }
    private void refreshPlayer(){
        if(playerBox==null)return;
        boolean running=PlaybackService.active;
        playerBox.setVisibility(running||!"Ready".equals(PlaybackService.status)?View.VISIBLE:View.GONE);
        nowTitle.setText(running?PlaybackService.title:PlaybackService.status);
        nowStatus.setText(running?PlaybackService.stage+" · "+PlaybackService.status:"Your next session is ready to configure.");
        nowTime.setText(running?Rotation.clock(PlaybackService.elapsed)+(PlaybackService.duration>0?" / "+Rotation.clock(PlaybackService.duration):""):"");
        progress.setVisibility(running?View.VISIBLE:View.GONE);
        progress.setProgress(PlaybackService.duration>0?(int)Math.min(1000,PlaybackService.elapsed*1000/PlaybackService.duration):0);
        pauseButton.setText(PlaybackService.paused?"Resume":"Pause");
        pauseButton.setEnabled(running);
        ((View)pauseButton.getParent()).setVisibility(running?View.VISIBLE:View.GONE);
        if(startButton!=null)startButton.setEnabled(!running&&!busy);
    }
    private void preview(){
        final int rid=renderId;JSONObject cfg=Store.obj((manual?manualConfig:config).toString());boolean m=manual;
        add(previewBox,text("Preparing today's playlist…",14,MUTED),12);
        new Thread(()->{
            Plan plan=null;String error=null;
            try{plan=Plan.build(store,cfg,m);}catch(Exception e){error=e.getMessage();}
            final Plan result=plan;final String message=error;
            runOnUiThread(()->{
                if(renderId!=rid||previewBox==null||isFinishing())return;
                previewBox.removeAllViews();
                if(result==null){
                    LinearLayout c=card(previewBox);add(c,heading("Set up your audio",20),0);add(c,text(message==null?"Choose your local files first.":message,14,MUTED),7);
                    add(c,button("Open library",false,()->{tab=1;render();}),12);return;
                }
                int index=1;
                for(Plan.Entry e:result.entries){
                    LinearLayout c=card(previewBox);add(c,text(String.format(Locale.ROOT,"%02d  %s",index++,e.stage),12,GOLD),0);
                    add(c,heading(e.title(),18),5);String desc=e.budget>0?Rotation.clock(e.budget)+" minutes:seconds":"Full audio file";
                    if(e.resume&&e.position>0)desc+="  ·  Resume "+Rotation.clock(e.position);
                    add(c,text(desc,13,MUTED),4);
                }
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
    private void library(){
        JSONObject cfg=editConfig();add(body,heading(editingManual?"Customize today":"Your audio library",29),0);
        add(body,text(editingManual?"Changes apply to today's session only.":"Select local folders once. Files stay on your device.",14,MUTED),6);
        if(editingManual)add(body,button("Done · View today's plan",true,()->{saveEdit();editingManual=false;tab=0;render();}),12);
        else{
            LinearLayout intro=card(body);add(intro,text("Use audio you have permission to download or play. Browse OshoWorld for discourse series, then choose the downloaded folder here.",14,MUTED),0);
            add(intro,button("Open OshoWorld",false,()->open("https://oshoworld.com/")),10);
        }
        for(int i=0;i<4;i++)stageCard(cfg,i);
        add(body,button(editingManual?"Save today's plan":"Done · Go home",true,()->{saveEdit();editingManual=false;tab=0;render();}),14);
    }
    private void stageCard(JSONObject cfg,int stageIndex){
        final JSONObject s=store.stage(cfg,stageIndex);
        LinearLayout c=card(body);LinearLayout header=horizontal();TextView h=heading(Store.STAGES[stageIndex],21);weight(header,h,0);
        Switch enable=new Switch(this);enable.setChecked(s.optBoolean("enabled"));enable.setContentDescription("Enable "+Store.STAGES[stageIndex]);enable.setOnCheckedChangeListener((v,on)->{Store.put(s,"enabled",on);saveEdit();render();});header.addView(enable);add(c,header,0);
        if(!s.optBoolean("enabled")){add(c,text("Disabled",13,MUTED),4);return;}
        if(stageIndex==3){
            String mode=cfg.optString("closingMode","Rotate");
            add(c,button("Closing mode: "+mode,false,()->new AlertDialog.Builder(this).setTitle("Closing mode").setItems(new String[]{"Rotate categories","Custom playlist"},(d,w)->{
                Store.put(cfg,"closingMode",w==0?"Rotate":"Playlist");
                if(w==1&&store.rows(cfg,3).length()==0)store.rows(cfg,3).put(Store.row(false,0));saveEdit();render();
            }).show()),8);
            if("Rotate".equals(mode)){
                add(c,text("Rotation: "+cfg.optString("rotation"),13,MUTED),8);
                add(c,button("Edit rotation",false,()->editText("Closing rotation","Comma-separated: Music, Kirtan, Gibberish. Repeat categories for different frequencies.",cfg.optString("rotation"),false,value->{
                    if(Plan.closingSequence(value).isEmpty()){alert("Invalid rotation","Use Music, Kirtan or Gibberish separated by commas.");return;}
                    Store.put(cfg,"rotation",value);saveEdit();render();
                })),5);
                for(int i=0;i<3;i++)rowCard(c,stageIndex,i,true,cfg.optJSONArray("closing").optJSONObject(i),Store.CLOSE[i]);
                return;
            }
        }
        CheckBox multi=new CheckBox(this);multi.setText("Allow multiple audio entries");multi.setTextColor(WHITE);multi.setChecked(s.optBoolean("multiple"));
        multi.setOnCheckedChangeListener((v,on)->{Store.put(s,"multiple",on);saveEdit();render();});add(c,multi,4);
        JSONArray rows=store.rows(cfg,stageIndex);
        if(rows.length()==0){rows.put(Store.row(stageIndex==2,stageIndex==2?50:0));saveEdit();}
        int limit=s.optBoolean("multiple")?rows.length():1;
        for(int j=0;j<limit;j++)rowCard(c,stageIndex,j,false,rows.optJSONObject(j),"Audio "+(j+1));
        if(s.optBoolean("multiple"))add(c,button("+ Add audio or silence",false,()->{rows.put(Store.row(stageIndex==2,stageIndex==2?50:0));saveEdit();render();}),10);
    }
    private void rowCard(LinearLayout parent,int stage,int index,boolean closing,JSONObject r,String label){
        LinearLayout c=vertical();c.setPadding(dp(12),dp(12),dp(12),dp(12));c.setBackground(bg(CARD2,12));add(parent,c,9);
        add(c,text(label,14,GOLD),0);
        CheckBox silence=new CheckBox(this);silence.setText("Silence instead of audio");silence.setTextColor(WHITE);silence.setChecked(r.optBoolean("silence"));silence.setOnCheckedChangeListener((v,on)->{
            Store.put(r,"silence",on);if(on&&r.optInt("minutes")==0)Store.put(r,"minutes",10);saveEdit();render();
        });add(c,silence,3);
        if(!r.optBoolean("silence")){
            String source=r.optString("fileName");if(source.isEmpty())source=r.optString("folderName");if(source.isEmpty())source="No audio selected";
            add(c,text(source,16,WHITE),6);
            LinearLayout choices=horizontal();weight(choices,button("Choose folder",false,()->pick(stage,index,closing,FOLDER)),0);
            weight(choices,button("Choose file",false,()->pick(stage,index,closing,FILE)),6);add(c,choices,7);
            if(!r.optString("folder").isEmpty()&&!r.optString("file").isEmpty())add(c,button("Use folder rotation",false,()->{Store.put(r,"file","");Store.put(r,"fileName","");Store.put(r,"custom",false);saveEdit();render();}),5);
            CheckBox resume=new CheckBox(this);resume.setText("Resume saved playback position");resume.setTextColor(WHITE);resume.setChecked(r.optBoolean("resume"));resume.setOnCheckedChangeListener((v,on)->{Store.put(r,"resume",on);saveEdit();});add(c,resume,3);
            if(r.optBoolean("resume"))add(c,button("Reset this progress",false,()->new AlertDialog.Builder(this).setTitle("Reset discourse progress?").setMessage("The next play starts from the first file.").setNegativeButton("Cancel",null).setPositiveButton("Reset",(d,w)->{store.checkpoint(Store.key(r),"",0);toast("Progress reset");}).show()),3);
        }
        int minutes=r.optInt("minutes");add(c,button("Duration: "+(minutes==0?"Full file":minutes+" min"),false,()->editText("Playback duration","0 = full file. Silence requires at least 1 minute.",Integer.toString(minutes),true,value->{
            try{int n=Integer.parseInt(value);if(n<0||n>600||(r.optBoolean("silence")&&n==0))throw new NumberFormatException();Store.put(r,"minutes",n);saveEdit();render();}
            catch(Exception ex){alert("Invalid duration","Enter 0–600 minutes; silence needs at least 1.");}
        })),6);
        if(!closing&&store.stage(editConfig(),stage).optBoolean("multiple")){
            JSONArray a=store.rows(editConfig(),stage);LinearLayout actions=horizontal();
            if(index>0)weight(actions,button("↑ Move up",false,()->{swap(a,index,index-1);saveEdit();render();}),0);
            if(index<a.length()-1)weight(actions,button("↓ Move down",false,()->{swap(a,index,index+1);saveEdit();render();}),4);
            if(a.length()>1)weight(actions,button("Remove",false,()->{a.remove(index);saveEdit();render();}),4);
            add(c,actions,8);
        }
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
            if(editingManual)Store.put(r,"custom",true);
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
        add(look,button("Remove portrait",false,()->{store.prefs.edit().remove("portrait").apply();toast("Portrait removed");}),8);
        LinearLayout updates=card(body);add(updates,heading("Application updates",21),0);
        try{add(updates,text("Version "+getPackageManager().getPackageInfo(getPackageName(),0).versionName,14,MUTED),6);}catch(Exception ignored){}
        CheckBox auto=new CheckBox(this);auto.setText("Automatically check on app launch");auto.setChecked(config.optBoolean("autoCheck",true));auto.setTextColor(WHITE);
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
        new AlertDialog.Builder(this).setTitle(title).setView(l).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->done.accept(edit.getText().toString())).show();
    }
    private void alert(String title,String message){new AlertDialog.Builder(this).setTitle(title).setMessage(message==null?"Please try again.":message).setPositiveButton("OK",null).show();}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
}
