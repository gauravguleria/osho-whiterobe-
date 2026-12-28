package in.whiterobe.meditation;

import android.app.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ImageSpan;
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
    private int BG,CARD,CARD2,SURFACE_LOW,SELECTED,ON_SECONDARY,HIGHLIGHT,ON_HIGHLIGHT,WARNING,ERROR,GOLD,WHITE,MUTED,GREEN,ON_PRIMARY,OUTLINE,AMBER;
    private Typeface bodyFont,boldFont,headlineFont,monoFont;
    private TextView nowTotal,nowMeta,homeHeading,homeMode;private LinearLayout timeRow;
    private boolean dark; private String appearance="system";
    private static final int TODAY=0,LIBRARY=1,HISTORY=2,SETTINGS=3,SESSION=4;
    private static final int FOLDER=11,FILE=12,PORTRAIT=13,EXPORT=14,COPY_FOLDER=15,DISCOURSE_PLAYER=16,BATCH_FOLDERS=17;
    private Store store;private Updater updater;private OfflineCollections.Job copyJob;private CancellationSignal offlineScan;
    private JSONObject config,manualConfig,manualDraft;private String draftDate="";private boolean manual=false,editingManual=false,busy=false;
    private int tab=0,pickStage,pickIndex,stageDetail=-1,wizardStep=-1;private boolean pickClosing,pickManual,planReady=false;
    private String language="en";
    private static final int[] PORTRAITS={R.drawable.osho_portrait,R.drawable.osho_portrait2,R.drawable.osho_portrait3};
    private static final String[] STAGE_ICONS={"headphones","music","book","lotus"};
    private View wallpaper;
    private String cachedPortraitUri;
    private android.graphics.Bitmap cachedPortrait;
    private LinearLayout root,body,playerBox,previewBox,startDock,modeActions,queueBox; private TextView stageCounter; private long renderedQueue=-1; private String renderedStatus="";  private TextView nowTitle,nowStatus,nowTime;private SeekBar progress;
    private FrameLayout pauseButton,rewindButton;private Button startButton;private boolean draggingSeek,wasRunning;private long dragToken,dragDuration;private final Handler handler=new Handler(Looper.getMainLooper());
    private int renderId=0,previewGeneration=0,previewFailureStage=-1;private String previewPlan="",previewDate="";private long startingAt=0;
    private final Runnable refresh=new Runnable(){@Override public void run(){refreshPlayer();handler.postDelayed(this,500);}};
    @Override public void onCreate(Bundle state){
        store=new Store(this);appearance=store.prefs.getString("appearance","system");
        dark=Appearance.dark(appearance,(getResources().getConfiguration().uiMode&android.content.res.Configuration.UI_MODE_NIGHT_MASK)==android.content.res.Configuration.UI_MODE_NIGHT_YES);
        setTheme(dark?R.style.DarkAppTheme:R.style.AppTheme);super.onCreate(state);
        Appearance p=new Appearance(dark);BG=p.background;CARD=p.surface;CARD2=p.secondary;GOLD=p.primary;WHITE=p.text;MUTED=p.muted;GREEN=p.success;ON_PRIMARY=p.onPrimary;OUTLINE=p.outline;AMBER=p.accent;
        SURFACE_LOW=p.surfaceLow;SELECTED=p.surfaceSelected;ON_SECONDARY=p.onSecondary;HIGHLIGHT=p.highlight;ON_HIGHLIGHT=p.onHighlight;WARNING=p.warning;ERROR=p.error;
        bodyFont=getResources().getFont(R.font.pt_sans);boldFont=getResources().getFont(R.font.pt_sans_bold);
        headlineFont=getResources().getFont(R.font.noto_serif);monoFont=getResources().getFont(R.font.source_code_pro);
        config=store.config();updater=new Updater(this,store);language=UiText.supported(store.prefs.getString("language","en"));
        String date=new SimpleDateFormat("yyyy-MM-dd",Locale.ROOT).format(new Date());
        if(date.equals(store.prefs.getString("manualDate",""))&&store.prefs.contains("manualConfig")){
            manualConfig=Store.obj(store.prefs.getString("manualConfig","{}"));manual=store.prefs.getBoolean("manual",false);
        }else manualConfig=Store.obj(config.toString());
        if(state!=null){tab=state.getInt("tab");editingManual=state.getBoolean("editing");pickStage=state.getInt("pickStage");pickIndex=state.getInt("pickIndex");pickClosing=state.getBoolean("pickClosing");pickManual=state.getBoolean("pickManual");stageDetail=state.getInt("stageDetail",-1);wizardStep=state.getInt("wizardStep",-1);
            draftDate=state.getString("draftDate","");String draft=state.getString("manualDraft","");
            if(editingManual&&date.equals(draftDate)&&!draft.isEmpty())manualDraft=Store.obj(draft);
            else if(editingManual){editingManual=false;stageDetail=-1;tab=TODAY;}
        }
        else if(PlaybackService.active){tab=PlaybackService.standalone?TODAY:SESSION;}
        else if(!store.prefs.getBoolean("guidedSetupComplete",false)){
            wizardStep=Math.max(0,Math.min(4,store.prefs.getInt("wizardStep",0)));
            if(!store.prefs.getBoolean("wizardOrderV2",false))wizardStep=new int[]{0,2,3,4,1}[wizardStep];tab=TODAY;
        }
        store.prefs.edit().putBoolean("wizardOrderV2",true).apply();
        getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
        // The window decor must exist before querying its insets controller.
        render();applySystemBarAppearance();handler.post(refresh);
        long day=System.currentTimeMillis()/86400000L;
        if(config.optBoolean("autoCheck",true)&&store.prefs.getLong("lastCheckDay",-1)!=day&&!PlaybackService.active){
            store.prefs.edit().putLong("lastCheckDay",day).apply();updater.check(true);
        }
    }
    private void applySystemBarAppearance(){
        // getDecorView initializes the decor safely. View.getWindowInsetsController
        // may return null until attachment; the legacy flags cover that interval.
        View decor=getWindow().getDecorView();
        int legacyMask=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        decor.setSystemUiVisibility((decor.getSystemUiVisibility()&~legacyMask)|(dark?0:legacyMask));
        if(Build.VERSION.SDK_INT>=30){
            android.view.WindowInsetsController controller=decor.getWindowInsetsController();
            if(controller!=null){int mask=android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;controller.setSystemBarsAppearance(dark?0:mask,mask);}
        }
    }
    @Override public void onWindowFocusChanged(boolean focused){super.onWindowFocusChanged(focused);if(focused)applySystemBarAppearance();}
    @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putInt("tab",tab);out.putBoolean("editing",editingManual);if(editingManual&&manualDraft!=null){out.putString("manualDraft",manualDraft.toString());out.putString("draftDate",draftDate);}out.putInt("pickStage",pickStage);out.putInt("pickIndex",pickIndex);out.putBoolean("pickClosing",pickClosing);out.putBoolean("pickManual",pickManual);out.putInt("stageDetail",stageDetail);out.putInt("wizardStep",wizardStep);}
    @Override protected void onResume(){super.onResume();if(store!=null&&expireManual())render();}
    @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);if(copyJob!=null){copyJob.cancel();if(isChangingConfigurations())toast("Import cancelled. Select the folder again.");}super.onDestroy();}
    @Override public void onBackPressed(){if(wizardStep>=0){if(wizardStep>0)wizardGo(wizardStep-1);else finishWizard();}else if(stageDetail>=0){stageDetail=-1;render();}else if(editingManual){navigate(TODAY);}else if(tab!=0){tab=0;render();}else super.onBackPressed();}
    private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private GradientDrawable border(int color,int radius,int stroke){GradientDrawable d=bg(color,radius);d.setStroke(dp(1),stroke);return d;}
    private RippleDrawable ripple(GradientDrawable shape,int radius){
        return new RippleDrawable(ColorStateList.valueOf(dark?0x22ffffff:0x18264227),shape,bg(Color.WHITE,radius));
    }
    private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private String tr(String value){return UiText.tr(language,value);}
    private TextView text(String value,float size,int color){
        TextView t=new TextView(this);t.setText(tr(value));t.setTextSize(size);t.setTextColor(color);t.setTypeface(bodyFont);t.setIncludeFontPadding("hi".equals(language));t.setLineSpacing(dp(2),1);return t;
    }
    private TextView bold(String value,float size,int color){TextView t=text(value,size,color);t.setTypeface(boldFont);return t;}
    private TextView heading(String value,float size){TextView t=text(value,size,WHITE);t.setTypeface(headlineFont);t.setFontVariationSettings("'wght' 500");return t;}
    private TextView mono(String value,int color){TextView t=text(value,13,color);t.setTypeface(monoFont);t.setFontVariationSettings("'wght' 500");return t;}
    private void add(LinearLayout parent,View child,int top){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(top);parent.addView(child,p);}
    private void weight(LinearLayout parent,View child,int left){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1f);p.leftMargin=dp(left);parent.addView(child,p);}
    private LinearLayout card(LinearLayout parent){LinearLayout c=vertical();c.setBackground(bg(SURFACE_LOW,12));c.setClipToOutline(true);c.setPadding(dp(16),dp(12),dp(16),dp(12));add(parent,c,12);return c;}
    private LinearLayout grouped(LinearLayout parent,int margin){LinearLayout c=vertical();c.setBackground(bg(SURFACE_LOW,12));c.setClipToOutline(true);add(parent,c,margin);return c;}
    private void divider(LinearLayout parent){View line=new View(this);line.setBackgroundColor(OUTLINE);parent.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));}
    private Button button(String value,boolean primary,Runnable r){
        Button b=new Button(this);b.setText(tr(value));b.setAllCaps(false);b.setTypeface(boldFont);b.setTextSize(15);b.setTextColor(primary?ON_PRIMARY:WHITE);b.setLetterSpacing(0);b.setIncludeFontPadding("hi".equals(language));b.setGravity(Gravity.CENTER);
        b.setStateListAnimator(null);b.setElevation(0);b.setBackgroundTintList(null);b.setBackground(ripple(primary?bg(GOLD,8):border(CARD,8,OUTLINE),8));
        b.setMinHeight(dp(48));b.setMinimumHeight(dp(48));b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(dp(12),dp(9),dp(12),dp(9));b.setOnClickListener(v->r.run());return b;
    }
    private Button textButton(String value,Runnable r){
        Button b=button(value,false,r);b.setTextColor(GOLD);b.setBackground(ripple(bg(Color.TRANSPARENT,8),8));return b;
    }
    private Button secondaryButton(String value,Runnable r){Button b=button(value,false,r);b.setBackground(ripple(bg(CARD2,8),8));b.setTextColor(ON_SECONDARY);return b;}
    private void buttonIcon(Button b,String label,int res,int color){
        String translated=tr(label);SpannableString value=new SpannableString("  "+translated);Drawable d=getDrawable(res).mutate();d.setTint(color);d.setBounds(0,0,dp(20),dp(20));value.setSpan(new ImageSpan(d,ImageSpan.ALIGN_BOTTOM),0,1,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);b.setText(value);b.setContentDescription(translated);
    }
    private FrameLayout iconButton(String name,String description,boolean primary,Runnable action){
        return styledIconButton(name,description,primary?GOLD:Color.TRANSPARENT,primary?ON_PRIMARY:MUTED,action);
    }
    private FrameLayout styledIconButton(String name,String description,int surface,int color,Runnable action){
        FrameLayout b=new FrameLayout(this);b.setBackground(ripple(bg(surface,99),99));
        LineIcon image=icon(name,color);b.addView(image,new FrameLayout.LayoutParams(dp(24),dp(24),Gravity.CENTER));
        b.setMinimumWidth(dp(48));b.setMinimumHeight(dp(48));tap(b,action,tr(description));
        b.setAccessibilityDelegate(new View.AccessibilityDelegate(){
            @Override public void onInitializeAccessibilityNodeInfo(View host,android.view.accessibility.AccessibilityNodeInfo info){super.onInitializeAccessibilityNodeInfo(host,info);info.setClassName(Button.class.getName());}
        });return b;
    }
    private void putIconButton(LinearLayout row,FrameLayout b,int margin){
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(48),dp(48));lp.leftMargin=dp(margin);row.addView(b,lp);
    }
    private void controlCell(LinearLayout row,FrameLayout b,int size){
        FrameLayout cell=new FrameLayout(this);cell.addView(b,new FrameLayout.LayoutParams(dp(size),dp(size),Gravity.CENTER));
        row.addView(cell,new LinearLayout.LayoutParams(0,dp(56),1));
    }
    private void setIcon(FrameLayout b,String name,String description){
        ((LineIcon)b.getChildAt(0)).setName(name);b.setContentDescription(tr(description));
    }
    private GradientDrawable sizedShape(int color,int width,int height){GradientDrawable d=bg(color,99);d.setSize(dp(width),dp(height));return d;}
    private Switch stageSwitch(JSONObject stage,String title){
        Switch control=new Switch(this);control.setChecked(stage.optBoolean("enabled"));
        control.setMinHeight(dp(48));control.setMinWidth(dp(48));control.setSwitchMinWidth(dp(48));control.setPadding(0,0,0,0);control.setSplitTrack(false);
        control.setContentDescription(tr(title)+" · "+tr("Include this stage"));
        StateListDrawable track=new StateListDrawable();track.addState(new int[]{android.R.attr.state_checked},sizedShape(GOLD,48,28));track.addState(new int[]{},sizedShape(OUTLINE,48,28));
        StateListDrawable thumb=new StateListDrawable();thumb.addState(new int[]{android.R.attr.state_checked},new InsetDrawable(sizedShape(ON_PRIMARY,20,20),dp(2),dp(4),dp(2),dp(4)));thumb.addState(new int[]{},new InsetDrawable(sizedShape(dark?MUTED:SELECTED,20,20),dp(2),dp(4),dp(2),dp(4)));
        control.setTrackDrawable(track);control.setThumbDrawable(thumb);control.setTrackTintList(null);control.setThumbTintList(null);
        control.setOnCheckedChangeListener((v,on)->{Store.put(stage,"enabled",on);saveEdit();render();});return control;
    }
    private LineIcon icon(String name,int color){return new LineIcon(this,name,color);}
    private void addIcon(LinearLayout row,String name,int color,int size){
        LineIcon i=icon(name,color);row.addView(i,new LinearLayout.LayoutParams(dp(size),dp(size)));
    }
    private void labelText(LinearLayout parent,String title,String detail){
        TextView titleText=bold(title,16,WHITE);add(parent,titleText,0);if(detail!=null&&!detail.isEmpty())add(parent,text(detail,12,MUTED),4);
    }
    private void tap(View view,Runnable action,String description){
        view.setClickable(true);view.setFocusable(true);view.setContentDescription(description);view.setOnClickListener(v->action.run());
    }
    private LinearLayout item(LinearLayout parent,String glyph,String title,String detail,Runnable action){
        LinearLayout row=horizontal();row.setBackground(ripple(bg(SURFACE_LOW,12),12));row.setPadding(dp(12),dp(8),dp(12),dp(8));row.setMinimumHeight(dp(60));
        LinearLayout iconBox=vertical();iconBox.setGravity(Gravity.CENTER);iconBox.setBackground(bg(Color.TRANSPARENT,12));
        LineIcon i=icon(glyph,GOLD);iconBox.addView(i,new LinearLayout.LayoutParams(dp(24),dp(24)));row.addView(iconBox,new LinearLayout.LayoutParams(dp(44),dp(44)));
        LinearLayout labels=vertical();labelText(labels,title,detail);weight(row,labels,12);addIcon(row,"chevron",MUTED,20);
        tap(row,action,tr(title)+(detail==null?"":" · "+detail));add(parent,row,8);return row;
    }
    private void render(){
        renderId++;previewPlan="";previewDate="";playerBox=null;startButton=null;startDock=null;previewBox=null;modeActions=null;queueBox=null;draggingSeek=false;planReady=false;previewFailureStage=-1;renderedQueue=-1;renderedStatus="";
        wasRunning=PlaybackService.active;root=vertical();wallpaper=null;
        if(Build.VERSION.SDK_INT>=35)root.setOnApplyWindowInsetsListener((v,insets)->{
            android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;
        });
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setClipToPadding(false);
        body=vertical();body.setPadding(dp(20),dp(16),dp(20),dp(16));scroll.addView(body);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1f));
        if(wizardStep>=0){mountRoot();wizard();return;}
        if(tab==TODAY||tab==LIBRARY&&!editingManual&&stageDetail<0)mainHeader();
        switch(tab){case TODAY:home();break;case LIBRARY:library();break;case HISTORY:history();break;case SESSION:session();break;default:settings();}
        if(tab==TODAY){
            startDock=vertical();startDock.setBackgroundColor(BG);startDock.setPadding(dp(20),dp(8),dp(20),dp(16));
            startButton=button(PlaybackService.active?(PlaybackService.standalone?"Return to player":"Return to session"):"Preparing…",true,()->{
                if(PlaybackService.active){if(PlaybackService.standalone)openDiscourses();else{tab=SESSION;render();}}
                else if(planReady)startMeditation();else continueSetup();
            });
            startButton.setTextSize(15);add(startDock,startButton,0);
            if(!PlaybackService.active){modeActions=horizontal();modeActions.setVisibility(View.GONE);weight(modeActions,button("Customize today",false,this::customizeToday),0);
                if(manual)weight(modeActions,button("Use Auto",false,()->{manual=false;saveManual();render();}),8);add(startDock,modeActions,8);}
            root.addView(startDock);
        }
        mountRoot();
        if(tab==TODAY){if(!PlaybackService.active)preview();refreshPlayer();}
        else if(tab==SESSION)refreshPlayer();
    }
    // The image is a non-interactive decorative layer, behind the actual controls.
    // The player has its own focused portrait rather than a second background image.
    private void mountRoot(){
        FrameLayout surface=new FrameLayout(this);surface.setBackgroundColor(BG);
        if(wizardStep>=0||tab!=SESSION){
            FrameLayout backdrop=new FrameLayout(this);
            int h=Math.max(240,Math.min(400,getResources().getConfiguration().screenWidthDp));
            FrameLayout.LayoutParams area=new FrameLayout.LayoutParams(-1,dp(h),Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
            area.bottomMargin=dp(40);
            ImageView faded=new ImageView(this);setPortrait(faded,0);
            android.graphics.ColorMatrix gray=new android.graphics.ColorMatrix();gray.setSaturation(0);
            faded.setColorFilter(new android.graphics.ColorMatrixColorFilter(gray));faded.setAlpha(dark?.12f:.085f);
            faded.setScaleType(ImageView.ScaleType.FIT_CENTER);
            backdrop.addView(faded,new FrameLayout.LayoutParams(-1,-1));
            View blend=new View(this);blend.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{BG,Color.TRANSPARENT,Color.TRANSPARENT,BG}));
            backdrop.addView(blend,new FrameLayout.LayoutParams(-1,-1));
            backdrop.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            backdrop.setClickable(false);backdrop.setFocusable(false);
            wallpaper=backdrop;wallpaper.setVisibility(store.prefs.getBoolean("showBackgroundPortrait",true)?View.VISIBLE:View.GONE);
            surface.addView(backdrop,area);
        }
        surface.addView(root,new FrameLayout.LayoutParams(-1,-1));setContentView(surface);
    }
    private void navigate(int target){discardDraft();stageDetail=-1;tab=target;render();}
    private void mainHeader(){
        LinearLayout line=horizontal();addIcon(line,"meditation",GOLD,24);TextView brand=bold("White Robe",16,WHITE);weight(line,brand,8);
        putIconButton(line,iconButton(dark?"sun":"moon","Toggle theme",false,this::toggleTheme),0);
        putIconButton(line,iconButton("settings","Settings",false,()->navigate(SETTINGS)),4);add(body,line,0);
        LinearLayout nav=horizontal();nav.setBackground(bg(CARD,12));nav.setPadding(dp(4),dp(4),dp(4),dp(4));
        for(int i=0;i<3;i++){final int target=i;Button b=button(i==0?"Today":i==1?"Library":"Discourses",false,()->{if(target==2)openDiscourses();else navigate(target);});b.setPadding(dp(4),dp(9),dp(4),dp(9));b.setTextColor(tab==target?WHITE:MUTED);b.setBackground(ripple(bg(tab==target?SELECTED:Color.TRANSPARENT,8),8));b.setSelected(tab==target);weight(nav,b,0);}
        add(body,nav,16);
    }
    private void openDiscourses(){startActivityForResult(new Intent(this,DiscourseLibraryActivity.class),DISCOURSE_PLAYER);}
    private void pageHeader(String title){
        LinearLayout row=horizontal();putIconButton(row,iconButton("back","Back",false,()->navigate(tab==HISTORY?SETTINGS:TODAY)),0);
        weight(row,heading(title,20),8);row.addView(portrait(2),new LinearLayout.LayoutParams(dp(36),dp(36)));add(body,row,0);
    }
    private ImageView portrait(int offset){
        ImageView image=new ImageView(this);setPortrait(image,offset);
        image.setBackground(border(CARD,12,OUTLINE));image.setClipToOutline(true);image.setContentDescription(tr("Portrait of Osho"));return image;
    }
    private void setPortrait(ImageView image,int offset){
        int choice=Math.max(0,Math.min(PORTRAITS.length-1,store.prefs.getInt("builtInPortrait",0)));
        int index=(choice+offset)%PORTRAITS.length;
        image.setImageResource(PORTRAITS[index]);
        image.setScaleType(index==2?ImageView.ScaleType.FIT_CENTER:ImageView.ScaleType.CENTER_CROP);
        String custom=store.prefs.getString("portrait","");
        if(!custom.equals(cachedPortraitUri)){
            cachedPortraitUri=custom;cachedPortrait=null;
            if(!custom.isEmpty())try{
                Uri uri=Uri.parse(custom);
                // Decode at display resolution once, not once per thumbnail/background.
                if(Build.VERSION.SDK_INT>=28){
                    cachedPortrait=android.graphics.ImageDecoder.decodeBitmap(android.graphics.ImageDecoder.createSource(getContentResolver(),uri),(decoder,info,source)->{
                        android.util.Size size=info.getSize();
                        float scale=Math.min(1f,768f/Math.max(size.getWidth(),size.getHeight()));
                        decoder.setTargetSize(Math.max(1,Math.round(size.getWidth()*scale)),Math.max(1,Math.round(size.getHeight()*scale)));
                    });
                }else{
                    android.graphics.BitmapFactory.Options options=new android.graphics.BitmapFactory.Options();options.inJustDecodeBounds=true;
                    try(InputStream in=getContentResolver().openInputStream(uri)){android.graphics.BitmapFactory.decodeStream(in,null,options);}
                    options.inJustDecodeBounds=false;options.inSampleSize=1;
                    while(Math.max(options.outWidth,options.outHeight)/options.inSampleSize>1024)options.inSampleSize*=2;
                    try(InputStream in=getContentResolver().openInputStream(uri)){cachedPortrait=android.graphics.BitmapFactory.decodeStream(in,null,options);}
                }
            }catch(Exception ignored){cachedPortrait=null;}
        }
        if(cachedPortrait!=null){image.setImageBitmap(cachedPortrait);image.setScaleType(ImageView.ScaleType.CENTER_CROP);}
    }
    private void toggleTheme(){selectAppearance(dark?"light":"dark");}
    private void selectAppearance(String mode){if(mode.equals(appearance))return;store.prefs.edit().putString("appearance",mode).apply();recreate();}
    private void chooseAppearance(){new AlertDialog.Builder(this).setTitle(tr("Appearance")).setSingleChoiceItems(Arrays.stream(Appearance.LABELS).map(this::tr).toArray(String[]::new),Appearance.index(appearance),(d,w)->{d.dismiss();selectAppearance(Appearance.MODES[w]);}).setNegativeButton(tr("Cancel"),null).show();}
    private String sessionTime(){return sessionTime(manual?manualConfig:config);}
    private String sessionTime(JSONObject cfg){String raw=cfg.optString("startTime","18:40");try{String[] p=raw.split(":");int h=Integer.parseInt(p[0]);return (h%12==0?12:h%12)+":"+p[1]+(h>=12?" PM":" AM");}catch(Exception e){return raw;}}
    private TextView readiness;private boolean wizardFolderReady;private Button wizardNext;
    private void statusPill(TextView t,boolean ready){t.setTextColor(ready?ON_HIGHLIGHT:AMBER);t.setBackground(bg(ready?HIGHLIGHT:WARNING,99));t.setPadding(dp(8),dp(4),dp(8),dp(4));}
    private void home(){
        LinearLayout hero=horizontal();hero.addView(portrait(0),new LinearLayout.LayoutParams(dp(64),dp(80)));
        LinearLayout labels=vertical();
        boolean stackMeta=PlaybackService.active||!"en".equals(language)||getResources().getConfiguration().screenWidthDp<360||getResources().getConfiguration().fontScale>1.15f;
        LinearLayout meta=stackMeta?vertical():horizontal();readiness=bold(PlaybackService.active?(PlaybackService.standalone?"Listening to discourses":"Meditation in progress"):"Preparing…",12,AMBER);statusPill(readiness,PlaybackService.active);
        meta.addView(readiness,new LinearLayout.LayoutParams(-2,-2));
        TextView time=text(sessionTime()+" "+tr("Celebration"),12,MUTED);
        if(stackMeta)add(meta,time,4);else weight(meta,time,8);add(labels,meta,0);
        homeHeading=heading("Evening White Robe",24);add(labels,homeHeading,4);
        homeMode=text(manual?"Today only":"Auto mode · Cycles closing by day & continues discourse",12,MUTED);add(labels,homeMode,4);weight(hero,labels,16);add(body,hero,16);
        previewBox=vertical();add(body,previewBox,16);
        if(PlaybackService.active){LinearLayout c=card(previewBox);add(c,bold(tr(PlaybackService.stage)+" · "+tr(PlaybackService.status),13,GREEN),0);add(c,heading(PlaybackService.title,19),6);}
    }
    private void customizeToday(){openTodayDraft(-1);}
    private void openTodayDraft(int detail){
        expireManual();manualDraft=Store.obj((manual?manualConfig:config).toString());draftDate=Store.today();editingManual=true;
        stageDetail=detail;tab=LIBRARY;render();
    }
    private void discardDraft(){manualDraft=null;draftDate="";editingManual=false;}
    private boolean expireManual(){
        boolean changed=false;String date=Store.today();
        if(manual&&!date.equals(store.prefs.getString("manualDate",""))){manual=false;manualConfig=Store.obj(config.toString());saveManual();changed=true;}
        if(editingManual&&!date.equals(draftDate)){discardDraft();stageDetail=-1;tab=TODAY;changed=true;}
        return changed;
    }
    private void applyTodayDraft(){
        if(expireManual()){render();return;}
        if(manualDraft==null){navigate(TODAY);return;}
        // Editing and canceling never mutate the applied settings or course cursor.
        if(!manualDraft.toString().equals((manual?manualConfig:config).toString())){
            manualConfig=Store.obj(manualDraft.toString());manual=true;saveManual();
        }
        navigate(TODAY);
    }
    private void continueSetup(){
        JSONObject cfg=manual?manualConfig:config;
        stageDetail=previewFailureStage;
        if(stageDetail<0)for(int stage=0;stage<4;stage++){
            if(store.stage(cfg,stage).optBoolean("enabled")&&!configuredStage(cfg,stage)){stageDetail=stage;break;}
        }
        if(manual){openTodayDraft(stageDetail);return;}
        discardDraft();tab=LIBRARY;render();
    }
    private void session(){
        LinearLayout top=horizontal();putIconButton(top,iconButton("back","Back",false,()->navigate(TODAY)),0);stageCounter=bold("Today's session",13,MUTED);weight(top,stageCounter,4);putIconButton(top,iconButton(dark?"sun":"moon","Toggle theme",false,this::toggleTheme),0);add(body,top,0);
        LinearLayout center=vertical();center.setGravity(Gravity.CENTER_HORIZONTAL);
        // Reserve breathing room on tall screens but allow the queue to scroll on compact phones.
        int screenHeight=getResources().getConfiguration().screenHeightDp;
        int photoHeight=Math.max(100,Math.min(160,(screenHeight-380)/2));
        int photoWidth=Math.min((int)(photoHeight*1.35f),getResources().getConfiguration().screenWidthDp-48);
        ImageView photo=portrait(0);LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(dp(photoWidth),dp(photoHeight));pp.gravity=Gravity.CENTER_HORIZONTAL;pp.topMargin=dp(Math.max(10,Math.min(28,(screenHeight-600)/5)));center.addView(photo,pp);
        playerBox=vertical();playerBox.setGravity(Gravity.CENTER_HORIZONTAL);
        nowStatus=bold("Preparing…",12,ON_HIGHLIGHT);statusPill(nowStatus,true);nowStatus.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams pill=new LinearLayout.LayoutParams(-2,-2);pill.topMargin=dp(8);playerBox.addView(nowStatus,pill);
        nowTitle=heading("Meditation",24);nowTitle.setGravity(Gravity.CENTER);add(playerBox,nowTitle,4);
        nowMeta=text("",12,MUTED);nowMeta.setGravity(Gravity.CENTER);add(playerBox,nowMeta,4);
        progress=new SeekBar(this);progress.setMax(10000);progress.setProgressTintList(ColorStateList.valueOf(GOLD));progress.setProgressBackgroundTintList(ColorStateList.valueOf(OUTLINE));progress.setThumbTintList(ColorStateList.valueOf(GOLD));progress.setContentDescription(tr("Audio position"));progress.setMinimumHeight(dp(32));add(playerBox,progress,12);
        timeRow=horizontal();nowTime=mono("",WHITE);nowTotal=mono("",MUTED);weight(timeRow,nowTime,0);nowTotal.setGravity(Gravity.END);timeRow.addView(nowTotal);add(playerBox,timeRow,0);
        progress.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            @Override public void onStartTrackingTouch(SeekBar bar){draggingSeek=true;dragToken=PlaybackService.trackToken;dragDuration=PlaybackService.trackDuration;}
            @Override public void onProgressChanged(SeekBar bar,int value,boolean fromUser){if(!fromUser)return;if(draggingSeek){nowTime.setText(Rotation.clock(dragDuration*value/10000));nowTotal.setText(Rotation.clock(dragDuration));}else if(PlaybackService.seekable)seek(PlaybackService.trackDuration*value/10000,PlaybackService.trackToken);}
            @Override public void onStopTrackingTouch(SeekBar bar){draggingSeek=false;if(PlaybackService.seekable&&dragToken==PlaybackService.trackToken)seek(dragDuration*bar.getProgress()/10000,dragToken);}
        });
        add(center,playerBox,0);add(body,center,0);queueBox=vertical();add(body,queueBox,16);
        LinearLayout dock=vertical();dock.setPadding(dp(20),0,dp(20),dp(16));
        LinearLayout controls=horizontal();controls.setPadding(0,dp(8),0,dp(8));controls.setGravity(Gravity.CENTER);
        // Divider lives with controls so a completed session has no redundant footer border.
        controls.setBackground(border(BG,0,Color.TRANSPARENT));
        rewindButton=styledIconButton("rewind","Back 10 seconds",CARD,WHITE,()->seek(Math.max(0,PlaybackService.trackPosition-10000),PlaybackService.trackToken));controlCell(controls,rewindButton,48);
        pauseButton=styledIconButton("pause","Pause",GOLD,ON_PRIMARY,()->control(PlaybackService.PAUSE));controlCell(controls,pauseButton,56);
        controlCell(controls,styledIconButton("next","Next",CARD,WHITE,()->new AlertDialog.Builder(this).setTitle(tr("Skip this playlist entry?")).setMessage(tr("Discourse progress will be saved.")).setNegativeButton(tr("Cancel"),null).setPositiveButton(tr("Skip entry"),(d,w)->control(PlaybackService.NEXT)).show()),48);
        controlCell(controls,styledIconButton("stop","Stop",CARD,ERROR,()->new AlertDialog.Builder(this).setTitle(tr("Stop meditation?")).setMessage(tr("Discourse progress will be saved.")).setNegativeButton(tr("Cancel"),null).setPositiveButton(tr("Stop"),(d,w)->control(PlaybackService.STOP)).show()),48);
        LinearLayout controlGroup=vertical();divider(controlGroup);add(controlGroup,controls,0);add(dock,controlGroup,0);
        startButton=button("Back to Today",true,()->navigate(TODAY));add(dock,startButton,0);root.addView(dock);
    }
    private View playerControls(){return (View)((View)pauseButton.getParent()).getParent().getParent();}
    private void redrawQueue(){
        if(queueBox==null)return;queueBox.removeAllViews();LinearLayout title=horizontal();weight(title,bold("Today's session",13,MUTED),0);title.addView(text("Auto transitions",12,MUTED));add(queueBox,title,0);
        Plan plan=PlaybackService.visiblePlan;int current=PlaybackService.visibleEntry;
        if(plan==null){add(queueBox,text("Preparing…",13,MUTED),6);return;}
        LinearLayout list=grouped(queueBox,4);
        for(int i=0;i<plan.entries.size();i++){
            Plan.Entry e=plan.entries.get(i);boolean playing=PlaybackService.active&&i==current;String outcome=PlaybackService.queueOutcome(i);boolean done="Completed".equals(outcome);boolean skip="Skipped".equals(outcome);
            LinearLayout row=horizontal();row.setPadding(dp(12),dp(8),dp(12),dp(8));row.setMinimumHeight(dp(52));if(playing)row.setBackgroundColor(HIGHLIGHT);
            addIcon(row,playing?"playing":done?"completed":skip?"next":"circle",playing?ON_HIGHLIGHT:done?GREEN:MUTED,20);
            int track=playing?PlaybackService.visibleTrack:e.index;String trackName=e.silence?tr("Silence"):e.tracks.isEmpty()?tr("No audio selected"):e.tracks.get(Math.max(0,Math.min(track,e.tracks.size()-1))).name;
            LinearLayout labels=vertical();String stageLabel=tr(e.stage);if(playing)stageLabel+=" · "+tr(PlaybackService.status);else if(!outcome.isEmpty())stageLabel+=" · "+tr(outcome);
            add(labels,bold((i+1)+". "+stageLabel,13,WHITE),0);add(labels,text(trackName+(e.resume&&e.position>0&&!playing?" · "+tr("Resume")+" "+Rotation.clock(e.position):""),12,e.resume&&e.position>0&&!playing?AMBER:MUTED),2);weight(row,labels,8);
            String duration=e.budget>0?compactDuration(e.budget):playing&&PlaybackService.trackDuration>0?compactDuration(PlaybackService.trackDuration):e.selectedDuration>0?compactDuration(e.selectedDuration):tr("Full file");TextView dur=mono(duration,MUTED);dur.setGravity(Gravity.END);row.addView(dur);add(list,row,0);
            if(e.resume&&!e.silence&&track+1<e.tracks.size()&&e.budget>0&&((playing&&PlaybackService.trackDuration>0&&PlaybackService.duration-PlaybackService.elapsed>PlaybackService.trackDuration-PlaybackService.trackPosition)||(!playing&&e.selectedDuration>0&&e.budget>e.selectedDuration-e.position))){
                TextView next=text(tr("Up next")+": "+e.tracks.get(track+1).name,12,MUTED);next.setPadding(dp(37),dp(0),dp(10),dp(8));add(list,next,0);
            }
            if(i<plan.entries.size()-1)divider(list);
        }
    }
    private void refreshPlayer(){
        boolean running=PlaybackService.active;
        if(tab==TODAY){if(wasRunning!=running){render();return;}if(startButton!=null){startButton.setEnabled(!busy&&(running||planReady||tr("Continue setup").contentEquals(startButton.getText())));if(planReady&&!running&&!tr(busy?"Preparing…":"Start meditation").contentEquals(startButton.getContentDescription()==null?"":startButton.getContentDescription()))buttonIcon(startButton,busy?"Preparing…":"Start meditation",R.drawable.symbol_play_arrow,ON_PRIMARY);}return;}
        if(tab!=SESSION||playerBox==null)return;
        if(running&&PlaybackService.standalone){tab=TODAY;render();return;}
        if(running)startingAt=0;
        if(!running&&startingAt>0&&SystemClock.elapsedRealtime()-startingAt<1500){nowTitle.setText(tr("Preparing…"));nowStatus.setText("");progress.setVisibility(View.GONE);timeRow.setVisibility(View.GONE);nowMeta.setVisibility(View.GONE);playerControls().setVisibility(View.GONE);startButton.setVisibility(View.VISIBLE);return;}
        nowTitle.setText(running?prettyTrackTitle(PlaybackService.title):tr(PlaybackService.status));
        String state=running?tr(PlaybackService.stage)+" · "+tr(PlaybackService.status):tr("Today's session");

        if(!state.contentEquals(nowStatus.getText()))nowStatus.setText(state);
        String actual=PlaybackService.status;
        if(running&&("Playing".equals(actual)||"Silence".equals(actual)))statusPill(nowStatus,true);
        else if(running&&PlaybackService.paused)statusPill(nowStatus,false);
        else{nowStatus.setTextColor(MUTED);nowStatus.setBackground(bg(CARD,99));nowStatus.setPadding(dp(8),dp(4),dp(8),dp(4));}
        Plan q=PlaybackService.visiblePlan;
        if(running&&q!=null){LinkedHashSet<Integer> groups=new LinkedHashSet<>();int stageNumber=0;
            for(int i=0;i<q.entries.size();i++){groups.add(stageIndex(q.entries.get(i).stage));if(i==PlaybackService.visibleEntry)stageNumber=groups.size();}
            stageCounter.setText(tr("Stage")+" "+stageNumber+" "+tr("of")+" "+groups.size());
        }else stageCounter.setText(tr("Today's session"));
        progress.setVisibility(running?View.VISIBLE:View.GONE);timeRow.setVisibility(running?View.VISIBLE:View.GONE);
        nowMeta.setVisibility(running?View.VISIBLE:View.GONE);
        String meta=PlaybackService.title;int entry=PlaybackService.visibleEntry,track=PlaybackService.visibleTrack;
        if(running&&q!=null&&entry>=0&&entry<q.entries.size()){
            Plan.Entry e=q.entries.get(entry);if(!e.silence&&e.tracks.size()>1&&track>=0)meta+=" · "+tr("Track")+" "+(track+1)+" "+tr("of")+" "+e.tracks.size();
        }if(running&&PlaybackService.timedStage&&PlaybackService.duration>0&&PlaybackService.trackDuration>0)meta+="\n"+tr("Stage time")+" "+Rotation.clock(PlaybackService.elapsed)+"/"+Rotation.clock(PlaybackService.duration);nowMeta.setText(meta);
        long pos=PlaybackService.trackDuration>0?PlaybackService.trackPosition:PlaybackService.elapsed,max=PlaybackService.trackDuration>0?PlaybackService.trackDuration:PlaybackService.duration;
        if(!draggingSeek){nowTime.setText(Rotation.clock(pos));nowTotal.setText(max>0?Rotation.clock(max):"");progress.setEnabled(running&&PlaybackService.seekable);progress.setProgress(max>0?(int)Math.min(10000,pos*10000/max):0);}
        setIcon(pauseButton,PlaybackService.paused?"play":"pause",PlaybackService.paused?"Resume":"Pause");rewindButton.setEnabled(running&&PlaybackService.seekable);rewindButton.setAlpha(rewindButton.isEnabled()?1f:0.4f);
        playerControls().setVisibility(running?View.VISIBLE:View.GONE);startButton.setVisibility(running?View.GONE:View.VISIBLE);
        long generation=PlaybackService.queueVersion;String status=PlaybackService.status;
        if(renderedQueue!=generation||!renderedStatus.equals(status)){renderedQueue=generation;renderedStatus=status;redrawQueue();}
    }
    private String prettyTrackTitle(String name){
        if(name==null||name.isEmpty())return tr("Meditation");
        return name.replaceFirst("(?i)\\.(mp3|m4a|wav|ogg|flac|aac|opus|amr|wma)$","").replace('_',' ');
    }
    private void seek(long position,long token){
        if(!PlaybackService.active||!PlaybackService.seekable)return;
        try{startService(new Intent(this,PlaybackService.class).setAction(PlaybackService.SEEK).putExtra(PlaybackService.SEEK_POSITION,position).putExtra(PlaybackService.SEEK_TOKEN,token));}
        catch(Exception e){store.log("ERROR","Seek command failed: "+e.getClass().getSimpleName());}
    }
    private String stageTitle(int i){return i==2?"Discourse & jokes":Store.STAGES[i];}
    private int stageIndex(String title){if(title.startsWith("Closing"))return 3;for(int i=0;i<4;i++)if(Store.STAGES[i].equals(title))return i;return 2;}
    private String minutes(long ms){return (ms/60000)+" "+tr("min");}
    private String compactDuration(long ms){return ms>=60000&&ms%60000==0?(ms/60000)+("en".equals(language)?"m":" "+tr("min")):Rotation.clock(ms);}
    private boolean validSource(JSONObject row){return hasSource(row)&&(!row.optBoolean("silence")||row.optInt("minutes")>0);}
    private boolean configuredStage(JSONObject cfg,int i){
        JSONObject stage=store.stage(cfg,i);if(!stage.optBoolean("enabled"))return false;
        if(i==3&&"Rotate".equals(cfg.optString("closingMode"))){
            try{
                int category=Rotation.closingCategory(Plan.configuredClosingSequence(cfg),store.closingIndex(),cfg.optInt("closingOverride",-1),manual,Plan.closingAvailable(cfg));
                return validSource(cfg.optJSONArray("closing").optJSONObject(category));
            }catch(Exception e){return false;}
        }
        JSONArray rows=store.rows(cfg,i);int count=stage.optBoolean("multiple")?rows.length():Math.min(1,rows.length());
        if(count==0)return false;for(int j=0;j<count;j++)if(!validSource(rows.optJSONObject(j)))return false;return true;
    }
    private int failureStage(String message){
        if(message==null)return -1;
        if(message.startsWith("Closing")||message.startsWith("Configure Closing")||message.equals("Set a valid closing rotation."))return 3;
        for(int i=0;i<Store.STAGES.length;i++)if(message.startsWith(Store.STAGES[i]+":")||message.equals("Add an entry for "+Store.STAGES[i])||message.equals("Configure "+Store.STAGES[i]))return i;
        return -1;
    }
    private String entrySummary(Plan.Entry e){
        String value=e.silence?tr("Silence"):e.title();
        
        if(e.resume&&e.position>0)value+=" · "+tr("Resume")+" "+Rotation.clock(e.position);
        return value;
    }
    private void preview(){
        if(previewBox==null)return;
        final int rid=renderId,generation=++previewGeneration;previewBox.removeAllViews();planReady=false;previewPlan="";previewDate=Store.today();JSONObject cfg=Store.obj((manual?manualConfig:config).toString());boolean m=manual;
        add(previewBox,text("Preparing…",14,MUTED),12);if(startButton!=null)startButton.setEnabled(false);
        new Thread(()->{
            Plan plan=null;String error=null;
            try{plan=Plan.build(store,cfg,m);}catch(Exception e){error=e.getMessage();}
            final Plan result=plan;final String message=error;final String resolved=plan==null?"":plan.json().toString();
            runOnUiThread(()->{
                if(renderId!=rid||previewGeneration!=generation||previewBox==null||isFinishing()||isDestroyed())return;
                previewBox.removeAllViews();planReady=result!=null;previewPlan=resolved;previewFailureStage=failureStage(message);
                if(startButton!=null){if(planReady){buttonIcon(startButton,"Start meditation",R.drawable.symbol_play_arrow,ON_PRIMARY);startButton.setEnabled(true);}startButton.setVisibility(planReady?View.VISIBLE:View.GONE);}
                if(startDock!=null)startDock.setVisibility(planReady||manual?View.VISIBLE:View.GONE);
                readiness.setText(tr("Ready"));statusPill(readiness,true);readiness.setVisibility(planReady?View.VISIBLE:View.GONE);
                homeHeading.setText(tr(planReady?"Evening White Robe":"Setup needed"));homeMode.setVisibility(planReady?View.VISIBLE:View.GONE);
                if(modeActions!=null)modeActions.setVisibility(planReady||manual?View.VISIBLE:View.GONE);
                if(result==null){LinearLayout warning=card(previewBox);warning.setBackground(bg(WARNING,12));
                    add(warning,bold("Required audio missing",18,AMBER),0);add(warning,text("Choose audio before starting.",14,AMBER),8);
                    Button resume=button("Continue setup",true,this::continueSetup);buttonIcon(resume,"Continue setup",R.drawable.symbol_arrow_forward,ON_PRIMARY);add(warning,resume,16);
                    add(previewBox,bold("Stage checklist",13,MUTED),16);
                }
                LinearLayout list=grouped(previewBox,result==null?8:0);
                for(int j=0;j<4;j++){
                    final int i=j;if(!store.stage(cfg,i).optBoolean("enabled")&&result!=null)continue;
                    ArrayList<String> entries=new ArrayList<>();long total=0;boolean unknown=false,resuming=false;String title=tr(stageTitle(i));
                    if(result!=null)for(Plan.Entry e:result.entries)if(stageIndex(e.stage)==i){
                        entries.add(entrySummary(e));resuming|=e.resume&&e.position>0;long length=e.budget>0?e.budget:e.selectedDuration;
                        if(length==0)unknown=true;else total+=length;
                        if(i==3&&e.stage.startsWith("Closing · "))title=tr(e.stage);
                    }
                    String detail=entries.isEmpty()?stageSummary(cfg,i):String.join("\n",entries);
                    if(i==1&&result!=null){JSONObject r=store.rows(cfg,i).optJSONObject(0);if(r!=null&&!r.optString("folderName").isEmpty()&&r.optString("file").isEmpty())detail=r.optString("folderName")+" · "+detail;}
                    LinearLayout row=horizontal();row.setMinimumHeight(dp(66));row.setPadding(dp(16),dp(12),dp(16),dp(12));
                    LinearLayout labels=vertical();add(labels,bold((i+1)+". "+title,16,WHITE),0);add(labels,text(detail,12,resuming?AMBER:MUTED),4);weight(row,labels,0);
                    if(result==null){
                        boolean enabled=store.stage(cfg,i).optBoolean("enabled");boolean invalid=enabled&&(!configuredStage(cfg,i)||i==previewFailureStage);
                        boolean verified=enabled&&!invalid&&previewFailureStage>=0&&i<previewFailureStage;
                        addIcon(row,invalid?"warning":verified?"completed":"circle",invalid?AMBER:verified?GREEN:MUTED,24);
                    }
                    else if(total>0&&!unknown){TextView duration=mono(compactDuration(total),MUTED);duration.setGravity(Gravity.END);LinearLayout.LayoutParams dl=new LinearLayout.LayoutParams(-2,-2);dl.leftMargin=dp(8);row.addView(duration,dl);}
                    tap(row,()->{
                        if(!planReady&&!manual){discardDraft();stageDetail=i;tab=LIBRARY;render();return;}
                        openTodayDraft(i);
                    },tr(stageTitle(i))+" · "+detail);
                    if(list.getChildCount()>0)divider(list);
                    add(list,row,0);
                }
                if(result==null&&message!=null&&"en".equals(language))add(previewBox,text(message,12,MUTED),8);
            });
        },"playlist-preview").start();
    }
    private void startMeditation(){
        if(busy||PlaybackService.active)return;
        if(expireManual()){render();return;}
        if(!planReady||previewPlan.isEmpty()||!Store.today().equals(previewDate)){render();return;}
        final String approved=previewPlan;final String date=previewDate;final int rid=renderId;
        busy=true;refreshPlayer();
        JSONObject cfg=Store.obj((manual?manualConfig:config).toString());boolean m=manual;
        new Thread(()->{
            try{
                Plan p=Plan.build(store,cfg,m);String payload=p.json().toString();
                runOnUiThread(()->{
                    busy=false;if(isFinishing()||isDestroyed())return;
                    if(PlaybackService.active||rid!=renderId||tab!=TODAY){refreshPlayer();return;}
                    if(expireManual()||!date.equals(Store.today())||!approved.equals(payload)){
                        render();alert("Session changed","Review today's updated playlist, then start again.");return;
                    }
                    if(!store.prefs.edit().putString("pendingPlan",payload).commit()){alert("Storage error","Could not prepare session.");return;}
                    try{
                        if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},21);
                        startingAt=SystemClock.elapsedRealtime();
                        if(startForegroundService(new Intent(this,PlaybackService.class).setAction(PlaybackService.START))==null)throw new IllegalStateException("Service unavailable");
                    }catch(Exception e){
                        startingAt=0;
                        if(payload.equals(store.prefs.getString("pendingPlan","")))store.prefs.edit().remove("pendingPlan").apply();
                        store.log("ERROR","Service start failed: "+e.getClass().getSimpleName());alert("Playback could not start","Open the app and try again.");refreshPlayer();return;
                    }
                    tab=SESSION;render();refreshPlayer();
                });
            }catch(Exception e){runOnUiThread(()->{busy=false;if(rid!=renderId||isDestroyed()||isFinishing()){refreshPlayer();return;}render();alert("Check your playlist",e.getMessage());});}
        },"playlist-start").start();
    }
    private void control(String action){try{startService(new Intent(this,PlaybackService.class).setAction(action));}catch(Exception e){store.log("ERROR","Playback command failed: "+e.getClass().getSimpleName());}}
    private JSONObject editConfig(){return editingManual&&manualDraft!=null?manualDraft:config;}
    private void saveManual(){
        String day=new SimpleDateFormat("yyyy-MM-dd",Locale.ROOT).format(new Date());
        store.prefs.edit().putString("manualConfig",manualConfig.toString()).putBoolean("manual",manual).putString("manualDate",day).apply();
    }
    private void saveEdit(){if(!editingManual)store.save(config);}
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
            ArrayList<String> names=new ArrayList<>();for(int category:Plan.configuredClosingSequence(cfg)){
                JSONObject row=cfg.optJSONArray("closing").optJSONObject(category);if(hasSource(row)&&!names.contains(tr(Store.CLOSE[category])))names.add(tr(Store.CLOSE[category]));
            }
            return names.isEmpty()?tr("Not set up yet"):String.join(" · ",names);
        }
        JSONArray rows=store.rows(cfg,i);if(rows.length()==0)return tr("Not set up yet");
        JSONObject first=rows.optJSONObject(0);if(!hasSource(first))return tr("Not set up yet");
        int count=stage.optBoolean("multiple")?rows.length():1;
        return sourceName(first)+" · "+durationLabel(first)+(count>1?"  +" +(count-1):"");
    }
    private void changeLanguage(String value){
        if(language.equals(value))return;language=value;store.prefs.edit().putString("language",value).apply();render();
    }
    private void selectLanguage(){
        new AlertDialog.Builder(this).setTitle(tr("Choose language")).setSingleChoiceItems(UiText.LANGUAGE_NAMES,UiText.languageIndex(language),(d,w)->{
            d.dismiss();changeLanguage(UiText.LANGUAGE_CODES[w]);
        }).setNeutralButton(tr("More languages"),(d,w)->alert("More languages","More translations will be added in future updates.")).setNegativeButton(tr("Cancel"),null).show();
    }
    private Spinner languageDropdown(){
        Spinner spinner=new Spinner(this,Spinner.MODE_DROPDOWN);spinner.setBackgroundTintList(ColorStateList.valueOf(GOLD));
        ArrayAdapter<String> adapter=new ArrayAdapter<String>(this,android.R.layout.simple_spinner_item,UiText.LANGUAGE_NAMES){
            @Override public View getView(int position,View view,android.view.ViewGroup parent){
                TextView label=text(getItem(position),17,WHITE);label.setPadding(dp(15),dp(12),dp(4),dp(12));return label;
            }
            @Override public View getDropDownView(int position,View view,android.view.ViewGroup parent){
                TextView label=text(getItem(position),16,WHITE);label.setPadding(dp(18),dp(14),dp(18),dp(14));label.setBackgroundColor(CARD2);return label;
            }
        };
        spinner.setAdapter(adapter);spinner.setSelection(UiText.languageIndex(language));spinner.setContentDescription(tr("Choose language"));
        spinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            @Override public void onItemSelected(AdapterView<?> p,View v,int index,long id){changeLanguage(UiText.LANGUAGE_CODES[index]);}
            @Override public void onNothingSelected(AdapterView<?> p){}
        });
        return spinner;
    }
    private void wizardPhoto(int photo){
        ImageView picture=portrait(photo);boolean welcome=wizardStep==0;
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(welcome?174:64),dp(welcome?232:84));
        lp.gravity=Gravity.CENTER_HORIZONTAL;lp.topMargin=dp(welcome?24:18);body.addView(picture,lp);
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
        store.save(config);wizardStep=-1;store.prefs.edit().putBoolean("guidedSetupComplete",true).putBoolean("setupSeen",true).remove("wizardStep").apply();stageDetail=-1;discardDraft();tab=TODAY;render();
    }
    private void wizard(){
        wizardFolderReady=wizardStep==0||wizardStep==4;wizardNext=null;
        LinearLayout top=horizontal();if(wizardStep==0)addIcon(top,"meditation",GOLD,24);else top.addView(portrait(wizardStep%PORTRAITS.length),new LinearLayout.LayoutParams(dp(36),dp(36)));
        TextView step=bold(wizardStep==0?"White Robe":tr("Step")+" "+wizardStep+" "+tr("of")+" 4",14,WHITE);weight(top,step,8);
        Button skip=textButton("Skip setup",this::finishWizard);top.addView(skip);add(body,top,0);
        if(wizardStep==0){
            wizardPhoto(0);
            TextView title=heading("Evening meditation, held in stillness",28);title.setGravity(Gravity.CENTER);add(body,title,16);
            TextView desc=text("Facilitate the evening White Robe meditation at your center or at home.",15,MUTED);desc.setGravity(Gravity.CENTER);add(body,desc,8);
            add(body,text("App language",13,WHITE),22);LinearLayout c=card(body);c.setPadding(dp(6),dp(0),dp(6),dp(0));add(c,languageDropdown(),0);add(body,textButton("More languages",()->alert("More languages","More translations will be added in future updates.")),8);
            add(body,textButton("Listen to discourses",this::openDiscourses),8);
        }else{
            int stage=wizardStep-1;
            String[] explain={"Optional music for people arriving before the meditation.","Choose a folder of complete 20–30 minute celebration and silence recordings. Auto mode plays the next recording each day.","Choose a discourse series. The app remembers where you stop each day.","Choose one or more closing audio folders. You can change the rotation later."};
            
            TextView badge=bold(stage==0?"Optional stage · 10–15 min":stage==1?"Required stage · 20–30 min":stage==2?"Required stage · 50–60 min daily":"Optional · One closing activity per session.",13,stage==0?MUTED:stage==3?ON_HIGHLIGHT:AMBER);
            badge.setBackground(bg(stage==0?CARD:stage==3?HIGHLIGHT:WARNING,99));badge.setPadding(dp(8),dp(4),dp(8),dp(4));LinearLayout.LayoutParams badgeLayout=new LinearLayout.LayoutParams(-2,-2);badgeLayout.topMargin=dp(Math.max(24,Math.min(160,(getResources().getConfiguration().screenHeightDp-470)/2)));body.addView(badge,badgeLayout);
            add(body,heading(stageTitle(stage),24),6);add(body,text(explain[stage],15,MUTED),8);
            if(stage==3){
                if(!"Rotate".equals(config.optString("closingMode","Rotate"))){
                    add(body,text("Your custom closing playlist is active. Keep it, or switch to daily rotation.",14,MUTED),12);
                    add(body,button("Switch to daily rotation",false,()->{Store.put(config,"closingMode","Rotate");store.save(config);render();}),10);
                }else for(int k=0;k<3;k++){final int category=k;JSONObject row=config.optJSONArray("closing").optJSONObject(k);
                    item(body,"music",tr(Store.CLOSE[k]),sourceName(row),()->pick(3,category,true,FOLDER));}
            }else{
                JSONArray rows=store.rows(config,stage);
                if(rows.length()==0){rows.put(Store.row(stage==2,stage==0?10:stage==2?50:0));store.save(config);}
                JSONObject row=rows.optJSONObject(0);
                Button choose=secondaryButton(stage==2?"Choose discourse folder":"Choose music folder",()->pick(stage,0,false,FOLDER));buttonIcon(choose,stage==2?"Choose discourse folder":"Choose music folder",R.drawable.symbol_folder_open,ON_SECONDARY);add(body,choose,16);
                add(body,textButton("Browse catalogue",()->browseCatalogue(stage)),4);
                LinearLayout c=card(body),statusRow=horizontal(),sourceLabels=vertical();
                add(sourceLabels,text(row.optBoolean("silence")||!row.optString("file").isEmpty()?"Selected audio":"Selected folder",12,MUTED),0);add(sourceLabels,text(sourceName(row),16,WHITE),4);
                TextView count=text(stage==1?"Auto-cycles daily":durationLabel(row),12,MUTED);add(sourceLabels,count,4);weight(statusRow,sourceLabels,0);
                LineIcon folderStatus=icon("circle",MUTED);statusRow.addView(folderStatus,new LinearLayout.LayoutParams(dp(24),dp(24)));add(c,statusRow,0);
                if(hasSource(row)){
                    wizardFolderReady=false;count.setText(tr("Checking folder…"));
                    final int rid=renderId;JSONObject effective=Store.obj(row.toString());
                    new Thread(()->{
                        int n=0;String error=null;
                        try{
                            if(effective.optBoolean("silence")){if(effective.optInt("minutes")<1)error="Invalid duration";else n=1;}
                            else if(!effective.optString("file").isEmpty()){
                                try(android.os.ParcelFileDescriptor fd=getContentResolver().openFileDescriptor(Uri.parse(effective.optString("file")),"r")){
                                    if(fd==null)throw new IOException("Audio unavailable");n=1;
                                }
                            }else {n=store.tracks(effective.optString("folder")).size();if(n==0)error="No audio files found. Choose another folder.";}
                        }catch(Exception e){error="Audio unreadable. Choose it again.";}
                        final int total=n;final String problem=error;
                        runOnUiThread(()->{if(renderId==rid&&!isDestroyed()){
                            wizardFolderReady=problem==null;
                            count.setText(problem==null?total+" "+tr("Recordings")+(stage==1?" · "+tr("Auto-cycles daily"):" · "+durationLabel(row)):tr(problem));
                            count.setTextColor(problem==null?MUTED:ERROR);folderStatus.setName(problem==null?"completed":"warning");
                            if(wizardNext!=null){wizardNext.setEnabled(wizardFolderReady);wizardNext.setAlpha(wizardFolderReady?1f:.45f);}
                        }});
                    },"folder-summary").start();
                }else if(stage==0){
                    wizardFolderReady=!store.stage(config,0).optBoolean("enabled");
                }else{wizardFolderReady=false;count.setText(tr("Choose a folder to continue."));folderStatus.setName("warning");}
                if(stage==0)add(body,textButton("Leave gathering music off for now",()->{Store.put(store.stage(config,0),"enabled",false);store.save(config);wizardGo(2);}),8);
                if(stage==2)add(body,textButton("Playback duration",()->changeDuration(row)),8);
            }
        }
        LinearLayout bottom=vertical();bottom.setBackgroundColor(BG);bottom.setPadding(dp(20),dp(6),dp(20),dp(12));LinearLayout buttons=horizontal();
        if(wizardStep>0)weight(buttons,button("Back",false,()->wizardGo(wizardStep-1)),0);
        wizardNext=button(wizardStep==0?"Begin setup":wizardStep==4?"Finish setup":"Next",true,()->{
            if(!wizardFolderReady)return;
            if(wizardStep==4)finishWizard();else wizardGo(wizardStep+1);
        });
        wizardNext.setEnabled(wizardFolderReady);wizardNext.setAlpha(wizardFolderReady?1f:.45f);weight(buttons,wizardNext,wizardStep==0?0:8);
        if(wizardStep==0)buttonIcon(wizardNext,"Begin setup",R.drawable.symbol_arrow_forward,ON_PRIMARY);
        add(bottom,buttons,0);if(wizardStep==0){TextView offline=text("Local audio only · Works offline",12,MUTED);offline.setGravity(Gravity.CENTER);add(bottom,offline,8);}root.addView(bottom);
    }
    private void library(){
        JSONObject cfg=editConfig();
        if(stageDetail>=0){stageEditor(cfg,stageDetail);return;}
        if(editingManual)pageHeader("Customize today");else{LinearLayout header=horizontal();weight(header,heading("Evening stages",24),0);header.addView(portrait(2),new LinearLayout.LayoutParams(dp(36),dp(36)));add(body,header,16);}
        if(editingManual){LinearLayout notice=horizontal();notice.setPadding(dp(12),dp(12),dp(12),dp(12));notice.setBackground(bg(WARNING,12));addIcon(notice,"circle",AMBER,24);weight(notice,text("Changes apply to today's session only. Auto mode stays unchanged for tomorrow.",14,AMBER),8);add(body,notice,12);}
        else add(body,text("Choose a section to change its audio.",14,MUTED),7);
        LinearLayout stages=grouped(body,16);
        final int summaryRender=renderId;final boolean summaryManual=editingManual;
        final JSONObject summaryConfig=Store.obj(cfg.toString());final TextView[] summaries=new TextView[4];
        for(int n=0;n<4;n++){
            final int i=n;JSONObject stage=store.stage(cfg,i);
            LinearLayout row=horizontal();row.setPadding(dp(16),dp(12),dp(16),dp(12));row.setMinimumHeight(dp(74));
            LinearLayout labels=vertical();add(labels,bold((i+1)+". "+tr(stageTitle(i)),16,WHITE),0);
            summaries[i]=text(stageSummary(cfg,i),12,MUTED);add(labels,summaries[i],4);
            labels.setPadding(0,dp(4),dp(8),dp(4));tap(labels,()->{stageDetail=i;render();},tr(stageTitle(i)));weight(row,labels,0);
            row.addView(stageSwitch(stage,stageTitle(i)),new LinearLayout.LayoutParams(dp(48),dp(48)));if(n>0)divider(stages);add(stages,row,0);
        }
        new Thread(()->{
            for(int i=0;i<4;i++){
                if(!store.stage(summaryConfig,i).optBoolean("enabled"))continue;
                final int stage=i;String detail;
                try{
                    JSONObject single=Store.obj(summaryConfig.toString());
                    for(int j=0;j<4;j++)if(j!=i)Store.put(store.stage(single,j),"enabled",false);
                    Plan plan=Plan.build(store,single,summaryManual);Plan.Entry e=plan.entries.get(0);
                    detail=(e.resume&&e.position>0?tr("Resume")+" "+Rotation.clock(e.position)+" · ":tr("Next")+": ")+e.title();
                    if(i==3&&e.stage.startsWith("Closing · "))detail=tr(e.stage)+" · "+detail;
                    if(e.tracks.size()>1)detail+=" · "+e.tracks.size()+" "+tr("Recordings");
                    if(plan.entries.size()>1)detail+="  +"+(plan.entries.size()-1);
                }catch(Exception ex){detail=tr("Check audio source");}
                final String value=detail;runOnUiThread(()->{if(renderId==summaryRender&&!isDestroyed())summaries[stage].setText(value);});
            }
        },"library-summary").start();
        if(editingManual&&store.stage(cfg,3).optBoolean("enabled")&&"Rotate".equals(cfg.optString("closingMode"))){
            int override=cfg.optInt("closingOverride",-1);
            settingsRow(grouped(body,12),"Today's closing",override>=0&&override<Store.CLOSE.length?tr(Store.CLOSE[override]):tr("Follow daily rotation"),()->chooseClosingToday(cfg));
        }
        if(editingManual){
            add(body,button("Apply for today",true,this::applyTodayDraft),18);
            if(manual)add(body,textButton("Reset to Auto mode",()->{manual=false;manualConfig=Store.obj(config.toString());saveManual();navigate(TODAY);}),4);
            add(body,textButton("Cancel",()->navigate(TODAY)),4);
        }
    }
    private void stageEditor(JSONObject cfg,int stageIndex){
        JSONObject stage=store.stage(cfg,stageIndex);
        LinearLayout header=horizontal();putIconButton(header,iconButton("back","Back",false,()->{stageDetail=-1;render();}),0);
        weight(header,heading((stageIndex+1)+". "+tr(stageTitle(stageIndex)),20),4);header.addView(portrait(2),new LinearLayout.LayoutParams(dp(32),dp(38)));add(body,header,0);
        LinearLayout titleRow=horizontal();weight(titleRow,text(editingManual?"Today only":"Include this stage",13,MUTED),0);titleRow.addView(stageSwitch(stage,stageTitle(stageIndex)));add(body,titleRow,8);
        
        if(stageIndex==3){
            boolean rotate="Rotate".equals(cfg.optString("closingMode","Rotate"));
            if(rotate){
                List<Integer> sequence=Plan.configuredClosingSequence(cfg);
                int next=sequence.isEmpty()?-1:Math.floorMod(store.closingIndex(),sequence.size());
                LinearLayout cycle=card(body);LinearLayout top=horizontal();
                weight(top,heading("Daily closing rotation",19),0);putIconButton(top,iconButton("edit","Edit rotation",false,()->editRotation(cfg)),4);add(cycle,top,0);
                add(cycle,text("One closing activity per session.",13,MUTED),3);
                if(sequence.isEmpty())add(cycle,text("Add audio folders below to begin.",13,GOLD),8);
                for(int j=0;j<sequence.size();j++){
                    int category=sequence.get(j);LinearLayout day=horizontal();day.setPadding(dp(9),dp(4),dp(9),dp(4));
                    weight(day,text(tr("Day")+" "+(j+1)+"  ·  "+tr(Store.CLOSE[category]),14,WHITE),0);
                    int override=editingManual?cfg.optInt("closingOverride",-1):-1;boolean selected=override>=0?category==override:j==next;
                    day.setBackground(bg(selected?HIGHLIGHT:SURFACE_LOW,8));if(selected)addIcon(day,"check",GREEN,18);add(cycle,day,4);
                }
                int override=editingManual?cfg.optInt("closingOverride",-1):manual?manualConfig.optInt("closingOverride",-1):-1;
                item(body,"lotus","Today's closing",override>=0&&override<3?tr(Store.CLOSE[override]):tr("Follow daily rotation"),()->{if(!editingManual){openTodayDraft(-1);chooseClosingToday(manualDraft);}else chooseClosingToday(cfg);});
                add(body,heading("Closing audio folders",19),16);
                LinearLayout closingRows=grouped(body,8);
                for(int i=0;i<3;i++)rowCard(closingRows,stageIndex,i,true,cfg.optJSONArray("closing").optJSONObject(i),Store.CLOSE[i]);
            }
            item(body,"settings","Advanced closing options",rotate?"Daily closing rotation":"Custom playlist",()->{
                new AlertDialog.Builder(this).setTitle(tr("Closing order")).setSingleChoiceItems(new String[]{tr("Daily closing rotation"),tr("Custom playlist")},rotate?0:1,(d,w)->{
                    Store.put(cfg,"closingMode",w==0?"Rotate":"Playlist");
                    if(w==1&&store.rows(cfg,3).length()==0)store.rows(cfg,3).put(Store.row(false,0));
                    saveEdit();d.dismiss();render();
                }).setNegativeButton(tr("Cancel"),null).show();
            });
            if(rotate){add(body,button("Done",true,()->{stageDetail=-1;render();}),14);return;}
        }
        JSONArray rows=store.rows(cfg,stageIndex);
        if(rows.length()==0){rows.put(Store.row(stageIndex==2,stageIndex==0?10:stageIndex==2?50:0));saveEdit();}
        int count=stage.optBoolean("multiple")?rows.length():1;
        LinearLayout addSources=horizontal();
        Button folder=secondaryButton("Add folder",()->pickNewSource(stageIndex,stageIndex<3?BATCH_FOLDERS:FOLDER));buttonIcon(folder,"Add folder",R.drawable.symbol_folder_open,ON_SECONDARY);folder.setTextSize(13);
        Button file=button("Add file",false,()->pickNewSource(stageIndex,FILE));file.setTextSize(13);weight(addSources,folder,0);weight(addSources,file,8);add(body,addSources,16);
        if(stageIndex<3){
            add(body,textButton("Browse catalogue",()->browseCatalogue(stageIndex)),4);
            add(body,textButton("Saved offline collections",()->chooseSavedOffline(stageIndex,-1)),4);
            add(body,textButton("Save a local folder offline",()->pickNewSource(stageIndex,COPY_FOLDER)),4);
        }
        LinearLayout sourceHeader=horizontal();
        weight(sourceHeader,bold("Audio sources",13,MUTED),0);
        sourceHeader.addView(textButton("Add silence",()->addSilenceSource(stageIndex)));
        add(body,sourceHeader,16);
        LinearLayout sourceRows=grouped(body,4);
        for(int j=0;j<count;j++)rowCard(sourceRows,stageIndex,j,false,rows.optJSONObject(j),count==1?tr("Audio"):tr("Audio")+" "+(j+1));
        if(rows.length()>1&&!stage.optBoolean("multiple"))add(body,button("Enable saved audio entries",false,()->{Store.put(stage,"multiple",true);saveEdit();render();}),8);
        add(body,button("Done",true,()->{stageDetail=-1;render();}),16);
    }
    private void chooseClosingToday(JSONObject cfg){
        ArrayList<String> opts=new ArrayList<>();ArrayList<Integer> categories=new ArrayList<>();
        opts.add(tr("Follow daily rotation"));categories.add(-1);
        for(int i=0;i<3;i++)if(hasSource(cfg.optJSONArray("closing").optJSONObject(i))){opts.add(tr(Store.CLOSE[i]));categories.add(i);}
        new AlertDialog.Builder(this).setTitle(tr("Today's closing")).setItems(opts.toArray(new String[0]),(d,w)->{
            Store.put(cfg,"closingOverride",categories.get(w));saveEdit();render();
        }).setNegativeButton(tr("Cancel"),null).show();
    }
    private void editRotation(JSONObject cfg){
        ArrayList<Integer> selected=new ArrayList<>(Plan.configuredClosingSequence(cfg));
        LinearLayout container=vertical();container.setPadding(dp(16),dp(8),dp(16),dp(8));add(container,text("Add a category to the rotation.",14,MUTED),0);
        LinearLayout sequence=vertical();add(container,sequence,8);
        Runnable[] redraw=new Runnable[1];redraw[0]=()->{
            sequence.removeAllViews();
            for(int j=0;j<selected.size();j++){final int pos=j;LinearLayout row=horizontal();weight(row,text((j+1)+". "+tr(Store.CLOSE[selected.get(j)]),15,WHITE),0);
                FrameLayout up=iconButton("up","Move up",false,()->{Collections.swap(selected,pos,pos-1);redraw[0].run();});
                FrameLayout down=iconButton("down","Move down",false,()->{Collections.swap(selected,pos,pos+1);redraw[0].run();});
                up.setEnabled(pos>0);up.setAlpha(pos>0?1f:0.3f);down.setEnabled(pos<selected.size()-1);down.setAlpha(pos<selected.size()-1?1f:0.3f);
                putIconButton(row,up,3);putIconButton(row,down,3);putIconButton(row,iconButton("trash","Remove",false,()->{selected.remove(pos);redraw[0].run();}),3);add(sequence,row,4);}
        };redraw[0].run();
        for(int i=0;i<3;i++){final int category=i;if(hasSource(cfg.optJSONArray("closing").optJSONObject(i)))add(container,button("+ "+tr(Store.CLOSE[i]),false,()->{if(selected.size()<30){selected.add(category);redraw[0].run();}}),7);}
        ScrollView scroll=new ScrollView(this);scroll.addView(container);
        new AlertDialog.Builder(this).setTitle(tr("Edit rotation")).setView(scroll).setNegativeButton(tr("Cancel"),null).setPositiveButton(tr("Save"),(d,w)->{
            if(selected.isEmpty()){alert("Edit rotation","Select at least one category.");return;}
            ArrayList<String> names=new ArrayList<>();for(int i:selected)names.add(Store.CLOSE[i]);
            Store.put(cfg,"rotation",String.join(",",names));saveEdit();render();
        }).show();
    }
    private void rowCard(LinearLayout parent,int stage,int index,boolean closing,JSONObject r,String label){
        if(parent.getChildCount()>0)divider(parent);LinearLayout c=vertical();c.setPadding(dp(12),dp(8),dp(12),dp(8));add(parent,c,0);
        LinearLayout head=horizontal();addIcon(head,r.optBoolean("silence")?"circle":r.optString("file").isEmpty()?"folder":"music",GOLD,24);
        LinearLayout labels=vertical();add(labels,text(label,12,MUTED),0);add(labels,bold(hasSource(r)?sourceName(r):tr("Select audio"),15,WHITE),2);
        if(hasSource(r))add(labels,text(durationLabel(r)+(r.optBoolean("resume")?" · "+tr("Resume saved position"):""),12,MUTED),2);
        labels.setMinimumHeight(dp(48));tap(labels,()->{if(hasSource(r))audioOptions(stage,index,closing,r);else chooseSource(stage,index,closing,r);},tr("Playback options")+" · "+sourceName(r));weight(head,labels,8);
        boolean many=!closing&&store.rows(editConfig(),stage).length()>1&&store.stage(editConfig(),stage).optBoolean("multiple");
        boolean separate=many&&(getResources().getConfiguration().screenWidthDp<380||getResources().getConfiguration().fontScale>1.15f);
        LinearLayout actions=separate?horizontal():head;
        if(separate){actions.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);}
        if(!closing){
            JSONArray rows=store.rows(editConfig(),stage);
            FrameLayout up=iconButton("up","Move up",false,()->{swap(rows,index,index-1);saveEdit();render();});
            FrameLayout down=iconButton("down","Move down",false,()->{swap(rows,index,index+1);saveEdit();render();});
            up.setEnabled(index>0);up.setAlpha(index>0?1f:0.3f);down.setEnabled(index<rows.length()-1);down.setAlpha(index<rows.length()-1?1f:0.3f);
            if(rows.length()>1&&store.stage(editConfig(),stage).optBoolean("multiple")){putIconButton(actions,up,4);putIconButton(actions,down,4);}
            if(rows.length()>1||hasSource(r))putIconButton(actions,iconButton("trash","Remove",false,()->removeAudio(stage,index,rows)),4);
        }else if(hasSource(r))putIconButton(actions,iconButton("trash","Remove",false,()->removeClosingAudio(index)),4);
        add(c,head,0);if(separate)add(c,actions,0);
    }
    private void removeClosingAudio(int index){
        new AlertDialog.Builder(this).setTitle(tr("Remove audio from playlist?")).setMessage(tr("The original audio file or folder will not be deleted."))
            .setNegativeButton(tr("Cancel"),null).setPositiveButton(tr("Remove"),(d,w)->{
                JSONObject cfg=editConfig();try{cfg.optJSONArray("closing").put(index,Store.row(false,0));}catch(JSONException ex){throw new IllegalStateException(ex);}
                if(cfg.optInt("closingOverride",-1)==index)Store.put(cfg,"closingOverride",-1);
                boolean any=false;for(boolean configured:Plan.closingAvailable(cfg))any|=configured;
                if(!any)Store.put(store.stage(cfg,3),"enabled",false);
                saveEdit();render();
            }).show();
    }
    private void removeAudio(int stage,int index,JSONArray rows){
        new AlertDialog.Builder(this).setTitle(tr("Remove audio from playlist?")).setMessage(tr("The original audio file or folder will not be deleted."))
            .setNegativeButton(tr("Cancel"),null).setPositiveButton(tr("Remove"),(d,w)->{
                rows.remove(index);if(rows.length()==0)rows.put(Store.row(stage==2,stage==0?10:stage==2?50:0));
                Store.put(store.stage(editConfig(),stage),"multiple",rows.length()>1);saveEdit();render();
            }).show();
    }
    private void chooseSource(int stage,int index,boolean closing,JSONObject r){
        ArrayList<String> opts=new ArrayList<>(Arrays.asList("Choose a folder","Choose a single file","Add silence"));
        if(!r.optString("folder").isEmpty()&&!r.optString("file").isEmpty())opts.add("Use folder rotation");
        if(!closing&&stage<3)opts.add("Save a local folder offline");
        String[] displayed=opts.stream().map(this::tr).toArray(String[]::new);
        new AlertDialog.Builder(this).setTitle(tr("Choose audio")).setItems(displayed,(d,w)->{
            if(w==0)pick(stage,index,closing,FOLDER);
            else if(w==1)pick(stage,index,closing,FILE);
            else if(w==2){boolean newCategory=closing&&!hasSource(r);Store.put(r,"silence",true);if(r.optInt("minutes")==0)Store.put(r,"minutes",10);if(newCategory)addClosingCategory(editConfig(),index);Store.put(store.stage(editConfig(),stage),"enabled",true);saveEdit();render();}
            else if("Save a local folder offline".equals(opts.get(w)))pick(stage,index,false,COPY_FOLDER);
            else {Store.put(r,"file","");Store.put(r,"fileName","");Store.put(r,"custom",false);Store.put(r,"silence",false);saveEdit();render();}
        }).setNegativeButton(tr("Cancel"),null).show();
    }
    private void addClosingCategory(JSONObject cfg,int index){
        ArrayList<Integer> sequence=new ArrayList<>(Plan.closingSequence(cfg.optString("rotation")));if(!sequence.contains(index))sequence.add(index);
        ArrayList<String> names=new ArrayList<>();for(int category:sequence)names.add(Store.CLOSE[category]);Store.put(cfg,"rotation",String.join(",",names));
    }
    private void changeDuration(JSONObject r){
        editText("Playback duration","0 = full file. Silence requires at least 1 minute.",Integer.toString(r.optInt("minutes")),true,value->{
            try{int n=Integer.parseInt(value);if(n<0||n>600||(r.optBoolean("silence")&&n==0))throw new NumberFormatException();Store.put(r,"minutes",n);saveEdit();render();}
            catch(Exception ex){alert("Invalid duration","Enter 0–600 minutes; silence needs at least 1.");}
        });
    }
    private void audioOptions(int stage,int index,boolean closing,JSONObject r){
        ArrayList<String> labels=new ArrayList<>();ArrayList<Runnable> actions=new ArrayList<>();
        labels.add("Change audio");actions.add(()->chooseSource(stage,index,closing,r));
        labels.add("Change duration");actions.add(()->changeDuration(r));
        if(!r.optBoolean("silence")){
            labels.add(r.optBoolean("resume")?"Start from beginning":"Resume saved position");actions.add(()->{Store.put(r,"resume",!r.optBoolean("resume"));saveEdit();render();});
            if(r.optBoolean("resume")&&!editingManual){labels.add("Reset saved progress");actions.add(()->new AlertDialog.Builder(this).setTitle(tr("Reset discourse progress?")).setMessage(tr("The next play starts from the first file.")).setNegativeButton(tr("Cancel"),null).setPositiveButton(tr("Reset"),(d,w)->{store.checkpoint(Store.key(r),"",0);toast("Progress reset");}).show());}
        }
        new AlertDialog.Builder(this).setTitle(tr("Playback options")).setItems(labels.stream().map(this::tr).toArray(String[]::new),(d,w)->actions.get(w).run()).setNegativeButton(tr("Cancel"),null).show();
    }
    private void swap(JSONArray a,int i,int j){if(i<0||j<0||i>=a.length()||j>=a.length())return;try{Object old=a.get(i);a.put(i,a.get(j));a.put(j,old);}catch(JSONException e){throw new IllegalStateException(e);}}
    private void addSilenceSource(int stage){
        editText("Playback duration","Silence requires at least 1 minute.","10",true,value->{
            try{
                int n=Integer.parseInt(value.trim());if(n<1||n>600)throw new IllegalArgumentException();
                JSONObject cfg=editConfig();JSONArray rows=store.rows(cfg,stage);JSONObject r=null;
                int count=store.stage(cfg,stage).optBoolean("multiple")?rows.length():Math.min(1,rows.length());
                for(int j=0;j<count;j++)if(!hasSource(rows.optJSONObject(j))){r=rows.optJSONObject(j);break;}
                if(r==null){r=Store.row(false,n);rows.put(r);Store.put(store.stage(cfg,stage),"multiple",rows.length()>1);}
                Store.put(r,"silence",true);Store.put(r,"minutes",n);Store.put(r,"resume",false);
                Store.put(store.stage(cfg,stage),"enabled",true);saveEdit();render();
            }catch(Exception e){alert("Invalid duration","Enter 1–600 minutes.");}
        });
    }
    private void pickNewSource(int stage,int request){
        JSONObject cfg=editConfig();JSONArray rows=store.rows(cfg,stage);int count=store.stage(cfg,stage).optBoolean("multiple")?rows.length():Math.min(1,rows.length());
        for(int i=0;i<count;i++)if(!hasSource(rows.optJSONObject(i))){pick(stage,i,false,request);return;}
        pick(stage,rows.length(),false,request);
    }
    private void pick(int stage,int index,boolean closing,int request){
        pickStage=stage;pickIndex=index;pickClosing=closing;pickManual=editingManual;
        Intent i;
        if(request==FOLDER||request==COPY_FOLDER||request==BATCH_FOLDERS)i=new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        else i=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("audio/*").addCategory(Intent.CATEGORY_OPENABLE);
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try{startActivityForResult(i,request);}catch(Exception e){alert("Picker unavailable","A document provider is required.");}
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);if(request==DISCOURSE_PLAYER){if(result==RESULT_OK&&data!=null&&data.getBooleanExtra("returnMeditation",false)&&PlaybackService.active&&!PlaybackService.standalone){wizardStep=-1;tab=SESSION;render();}return;}if(result!=RESULT_OK||data==null||data.getData()==null)return;
        Uri uri=data.getData();
        try{
            if(request==EXPORT){writeLog(uri);return;}
            if(!"content".equals(uri.getScheme()))throw new SecurityException("Invalid document URI");
            if((data.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION)==0)throw new SecurityException("Read access not granted");
            // A temporary picker grant is sufficient for an offline copy; never keep
            // an external permission after a cancelled scan or successful private copy.
            if(request==COPY_FOLDER){previewOfflineCopy(uri);return;}
            if(request==BATCH_FOLDERS){selectFolders(uri);return;}
            getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);
            if(request==PORTRAIT){cachedPortraitUri=null;store.prefs.edit().putString("portrait",uri.toString()).apply();render();return;}
            if(request!=FILE&&request!=FOLDER)return;
            applyPickedSource(uri,request);
        }catch(Exception e){store.log("ERROR","Document operation failed: "+e.getClass().getSimpleName());alert("Could not access document","Choose a local file or folder with persistent read permission.");}
    }
    private void applyPickedSource(Uri uri,int request){
            if(pickManual&&(!editingManual||!Store.today().equals(draftDate))){discardDraft();navigate(TODAY);return;}
            JSONObject cfg=editConfig();JSONArray rows=pickClosing?cfg.optJSONArray("closing"):store.rows(cfg,pickStage);
            JSONObject r=rows.optJSONObject(pickIndex);boolean append=!pickClosing&&r==null&&pickIndex==rows.length();
            if(append)r=Store.row(pickStage==2,pickStage==0?10:pickStage==2?50:0);
            if(r==null)throw new IllegalStateException("Missing selected row");
            boolean hadSource=hasSource(r);
            if(request==FOLDER){
                Uri doc=AudioFolderBrowser.document(uri);
                Store.put(r,"folder",uri.toString());Store.put(r,"folderName",store.label(doc));Store.put(r,"file","");Store.put(r,"fileName","");
            }else{Store.put(r,"file",uri.toString());Store.put(r,"fileName",store.label(uri));}
            if(append){rows.put(r);Store.put(store.stage(cfg,pickStage),"multiple",rows.length()>1);}
            Store.put(r,"silence",false);Store.put(store.stage(cfg,pickStage),"enabled",true);
            if(editingManual)Store.put(r,"custom",true);
            if(pickClosing&&!hadSource){addClosingCategory(cfg,pickIndex);}
            saveEdit();store.log("INFO","Audio source selected");render();
    }
    private void browseCatalogue(int stage){
        if(stage==2)new OshoDiscourseBrowser(this,this::tr).show();
        else new AudioCatalogue(this,stage,this::tr).show();
    }
    private void selectFolders(Uri tree){
        int stage=pickStage,generation=renderId;
        boolean manualPick=pickManual;
        new AudioFolderBrowser(this,tree,this::tr,folders->{
            if(isFinishing()||isDestroyed()||generation!=renderId||editingManual!=manualPick)return;
            if(manualPick&&!Store.today().equals(draftDate)){discardDraft();navigate(TODAY);return;}
            try{
                getContentResolver().takePersistableUriPermission(tree,Intent.FLAG_GRANT_READ_URI_PERMISSION);
                JSONObject cfg=editConfig();
                JSONArray rows=store.rows(cfg,stage);
                ArrayList<JSONObject> additions=new ArrayList<>();
                HashSet<String> known=new HashSet<>();
                for(int j=0;j<rows.length();j++){
                    JSONObject row=rows.optJSONObject(j);
                    if(row!=null&&!row.optBoolean("silence")&&row.optString("file").isEmpty()
                            &&!row.optString("folder").isEmpty()){
                        known.add(AudioFolderBrowser.document(Uri.parse(row.optString("folder"))).toString());
                    }
                }
                for(Uri folder:folders){
                    Uri document=AudioFolderBrowser.document(folder);
                    if(!known.add(document.toString()))continue;
                    JSONObject row=Store.row(stage==2,stage==0?10:stage==2?50:0);
                    Store.put(row,"folder",folder.toString());
                    Store.put(row,"folderName",store.label(document));
                    if(editingManual)Store.put(row,"custom",true);
                    additions.add(row);
                }
                if(additions.isEmpty())return;
                for(JSONObject row:additions){
                    int empty=-1;
                    for(int j=0;j<rows.length();j++)if(!hasSource(rows.optJSONObject(j))){empty=j;break;}
                    if(empty<0)rows.put(row);else rows.put(empty,row);
                }
                Store.put(store.stage(cfg,stage),"multiple",rows.length()>1);
                Store.put(store.stage(cfg,stage),"enabled",true);
                saveEdit();render();
            }catch(Exception e){alert("Could not access document","Choose a local file or folder with persistent read permission.");}
        }).show();
    }
    private void chooseSavedOffline(int stage,int index){
        final int generation=renderId;final boolean manualPick=editingManual;
        new Thread(()->{
            List<OfflineCollections.Saved> saved=OfflineCollections.listAll(this);
            runOnUiThread(()->{if(isDestroyed()||isFinishing()||generation!=renderId)return;
                if(saved.isEmpty()){alert("Saved offline collections","No saved collections");return;}
                String[] labels=new String[saved.size()];for(int i=0;i<labels.length;i++){OfflineCollections.Saved c=saved.get(i);labels[i]=c.displayName()+" · "+c.files+" · "+formatBytes(c.bytes);}
                new AlertDialog.Builder(this).setTitle(tr("Saved offline collections")).setItems(labels,(d,w)->{
                    if(generation!=renderId||manualPick!=editingManual)return;
                    pickStage=stage;pickIndex=index;pickManual=manualPick;pickClosing=false;
                    if(index<0){JSONArray rows=store.rows(editConfig(),stage);pickIndex=rows.length();int n=store.stage(editConfig(),stage).optBoolean("multiple")?rows.length():Math.min(1,rows.length());for(int j=0;j<n;j++)if(!hasSource(rows.optJSONObject(j))){pickIndex=j;break;}}
                    try{applyPickedSource(saved.get(w).treeUri,FOLDER);}catch(Exception ex){alert("Could not access document","Please try again.");}
                }).setNegativeButton(tr("Cancel"),null)
                    .setNeutralButton(tr("Delete offline copy"),(d,w)->chooseOfflineDeletion(saved,labels,generation,manualPick)).show();
            });
        },"offline-collections").start();
    }
    private void chooseOfflineDeletion(List<OfflineCollections.Saved> saved,String[] labels,int generation,boolean manualPick){
        if(isFinishing()||isDestroyed()||generation!=renderId||manualPick!=editingManual)return;
        new AlertDialog.Builder(this).setTitle(tr("Delete offline copy")).setItems(labels,(d,w)->{
            OfflineCollections.Saved entry=saved.get(w);
            new AlertDialog.Builder(this).setTitle(tr("Delete this offline copy?"))
                .setMessage(entry.name+" · "+formatBytes(entry.bytes)+"\n\n"+tr("This only removes the saved copy on this device. Your original files will remain."))
                .setNegativeButton(tr("Cancel"),null).setPositiveButton(tr("Delete"),(confirm,which)->{
                    if(isFinishing()||isDestroyed()||generation!=renderId||manualPick!=editingManual)return;
                    if(busy){alert("Collection is in use","Stop playback before deleting offline audio.");return;}
                    OfflineCollections.RemovalResult result=OfflineCollections.remove(this,entry.treeUri,manualDraft,reclaimed->{
                        if(isFinishing()||isDestroyed())return;
                        if(reclaimed)toast("Offline copy deleted");
                        else alert("Could not delete offline copy","Some storage could not be reclaimed. Cleanup will be retried.");
                    });
                    if(result==OfflineCollections.RemovalResult.IN_USE)alert("Collection is in use","Remove this collection from meditation settings, saved profiles and the discourse library before deleting.");
                    else if(result==OfflineCollections.RemovalResult.PLAYBACK_ACTIVE)alert("Collection is in use","Stop playback before deleting offline audio.");
                    else if(result==OfflineCollections.RemovalResult.IMPORT_ACTIVE)alert("Collection is in use","Wait for the offline import to finish.");
                    else if(result==OfflineCollections.RemovalResult.FAILED)alert("Could not delete offline copy","Please try again.");
                }).show();
        }).setNegativeButton(tr("Cancel"),null).show();
    }
    private void previewOfflineCopy(Uri folder){
        final int generation=renderId,stage=pickStage,index=pickIndex;final boolean manualPick=pickManual;
        if(offlineScan!=null)offlineScan.cancel();
        CancellationSignal signal=new CancellationSignal();offlineScan=signal;
        ProgressDialog loading=new ProgressDialog(this);loading.setMessage(tr("Checking folder…"));
        loading.setCancelable(true);loading.setCanceledOnTouchOutside(false);
        loading.setButton(DialogInterface.BUTTON_NEGATIVE,tr("Cancel"),(dialog,which)->cancelOfflineScan(signal));
        loading.setOnCancelListener(dialog->cancelOfflineScan(signal));loading.show();
        new Thread(()->{
            try{
                String name=store.label(DocumentsContract.buildDocumentUriUsingTree(folder,DocumentsContract.getTreeDocumentId(folder)),signal);
                OfflineCollections.Preview preview=OfflineCollections.preview(this,store.tracks(folder.toString(),signal),signal);
                runOnUiThread(()->{
                    if(isDestroyed()||isFinishing())return;
                    loading.dismiss();
                    if(offlineScan!=signal||signal.isCanceled())return;offlineScan=null;
                    if(generation!=renderId||manualPick!=editingManual)return;
                    if(preview.items.isEmpty()){alert("Select audio","No audio files found. Choose another folder.");return;}
                    showOfflineSelection(preview,name,stage,index,manualPick,generation);
                });
            }catch(Exception e){runOnUiThread(()->{
                if(isDestroyed()||isFinishing())return;loading.dismiss();
                if(offlineScan!=signal||signal.isCanceled())return;offlineScan=null;
                if(generation==renderId&&manualPick==editingManual)alert("Could not access document","Folder unreadable. Choose it again.");
            });}
        },"offline-preview").start();
    }
    private void cancelOfflineScan(CancellationSignal signal){
        if(offlineScan==signal)offlineScan=null;
        signal.cancel();
    }
    private void showOfflineSelection(OfflineCollections.Preview preview,String name,int stage,int index,boolean manualPick,int generation){
        String[] labels=new String[preview.items.size()];boolean[] selected=new boolean[labels.length];Arrays.fill(selected,true);
        for(int i=0;i<labels.length;i++){OfflineCollections.Item item=preview.items.get(i);labels[i]=item.track.name+"  ·  "+(item.bytes<0?tr("Unknown size"):formatBytes(item.bytes));}
        String summary=tr("Available storage")+": "+formatBytes(preview.availableBytes);
        AlertDialog d=new AlertDialog.Builder(this).setTitle(name).setMultiChoiceItems(labels,selected,(dialog,which,checked)->{
            selected[which]=checked;updateOfflineSelection((AlertDialog)dialog,preview,selected,summary);
        }).setNegativeButton(tr("Cancel"),null).setNeutralButton(tr("Clear selection"),null).setPositiveButton(tr("Save offline"),null).create();
        d.setOnShowListener(v->{updateOfflineSelection(d,preview,selected,summary);
            d.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(w->{boolean all=true;for(boolean value:selected)all&=value;Arrays.fill(selected,!all);for(int i=0;i<selected.length;i++)d.getListView().setItemChecked(i,!all);updateOfflineSelection(d,preview,selected,summary);});
            d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(w->{
                ArrayList<OfflineCollections.Item> items=new ArrayList<>();for(int i=0;i<selected.length;i++)if(selected[i])items.add(preview.items.get(i));
                if(items.isEmpty())return;d.dismiss();startOfflineCopy(stage,index,manualPick,generation,name,items);
            });
        });d.show();
    }
    private void updateOfflineSelection(AlertDialog d,OfflineCollections.Preview preview,boolean[] selected,String summary){
        long bytes=0;int count=0,unknown=0;
        for(int i=0;i<selected.length;i++)if(selected[i]){count++;long size=preview.items.get(i).bytes;if(size<0)unknown++;else bytes=size>Long.MAX_VALUE-bytes?Long.MAX_VALUE:bytes+size;}
        d.setTitle(count+" "+tr("Selected audio")+" · "+formatBytes(bytes)+(unknown>0?" + "+unknown+" "+tr("Unknown size"):"")+"\n"+summary);
        d.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(count>0&&bytes<=preview.availableBytes);
        d.getButton(AlertDialog.BUTTON_NEUTRAL).setText(tr(count==selected.length?"Clear selection":"Select all"));
    }
    private String formatBytes(long bytes){return android.text.format.Formatter.formatFileSize(this,Math.max(0,bytes));}
    private void startOfflineCopy(int stage,int index,boolean manualPick,int generation,String name,List<OfflineCollections.Item> items){
        LinearLayout panel=vertical();panel.setPadding(dp(20),dp(12),dp(20),dp(4));
        TextView label=text("Saving offline…",14,WHITE);add(panel,label,0);
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setIndeterminate(true);add(panel,bar,12);
        AlertDialog d=new AlertDialog.Builder(this).setTitle(tr("Save offline")).setView(panel).setCancelable(false).setNegativeButton(tr("Cancel"),null).setNeutralButton(tr("Pause"),null).create();d.show();
        d.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener(v->{if(copyJob!=null)copyJob.cancel();});
        final boolean[] paused={false};
        d.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v->{if(copyJob==null)return;paused[0]=!paused[0];if(paused[0])copyJob.pause();else copyJob.resume();d.getButton(AlertDialog.BUTTON_NEUTRAL).setText(tr(paused[0]?"Resume":"Pause"));});
        String[] categories={"gathering","celebration","discourses"};
        try{
            copyJob=OfflineCollections.start(this,categories[stage],name,items,new OfflineCollections.Listener(){
                public void onProgress(OfflineCollections.Progress p){if(!isDestroyed()&&!isFinishing()){label.setText(tr(p.paused?"Paused":"Saving offline…")+" · "+p.completed+"/"+p.total+" · "+formatBytes(p.bytes));bar.setIndeterminate(p.unknownCount>0||p.knownBytes<=0);if(p.unknownCount==0&&p.knownBytes>0){bar.setMax(1000);bar.setProgress((int)Math.min(1000,1000.0*p.bytes/p.knownBytes));}}}
                public void onComplete(Uri treeUri,int files,int duplicates){
                    copyJob=null;if(isDestroyed()||isFinishing())return;d.dismiss();
                    if(generation!=renderId||manualPick!=editingManual||(manualPick&&!Store.today().equals(draftDate))){toast("Saved offline");return;}
                    new AlertDialog.Builder(MainActivity.this).setTitle(tr("Saved offline")).setMessage(files+" "+tr("Recordings")).setNegativeButton(tr("Cancel"),null).setPositiveButton(tr("Use this folder"),(dialog,w)->{try{if(generation!=renderId)return;pickStage=stage;pickIndex=index;pickClosing=false;pickManual=manualPick;applyPickedSource(treeUri,FOLDER);}catch(Exception e){alert("Could not access document","Please try again.");}}).show();
                }
                public void onError(String message){copyJob=null;if(!isDestroyed()&&!isFinishing()){d.dismiss();alert("Import failed",message);}}
                public void onCancelled(){copyJob=null;if(!isDestroyed()&&!isFinishing())d.dismiss();}
            });
        }catch(Exception e){d.dismiss();alert("Import failed","Please try again.");}
    }
    private void history(){
        pageHeader("Meditation history");add(body,text("Playback records and discourse positions are stored on this device.",14,MUTED),6);
        JSONArray logs=Store.arr(store.prefs.getString("history","[]"));
        if(logs.length()==0)add(body,text("No meditation history yet.",16,MUTED),18);
        for(int i=logs.length()-1;i>=Math.max(0,logs.length()-150);i--){
            JSONObject event=logs.optJSONObject(i);if(event==null)continue;LinearLayout c=card(body);
            add(c,text(time(event.optLong("time"))+"  ·  "+event.optString("stage"),12,GOLD),0);add(c,heading(event.optString("file"),18),5);
            add(c,text(Rotation.clock(event.optLong("from"))+" → "+Rotation.clock(event.optLong("to"))+"  ·  "+event.optString("result"),13,MUTED),6);
        }
        add(body,button("Troubleshooting logs",false,this::diagnostics),14);
    }
    private void settingsRow(LinearLayout group,String title,String detail,Runnable action){
        if(group.getChildCount()>0)divider(group);
        LinearLayout row=horizontal();row.setMinimumHeight(dp(56));row.setPadding(dp(16),dp(10),dp(12),dp(10));
        LinearLayout labels=vertical();labelText(labels,title,detail);weight(row,labels,0);addIcon(row,"chevron",MUTED,20);
        tap(row,action,tr(title));add(group,row,0);
    }
    private void settings(){
        pageHeader("History & Settings");
        add(body,bold("Saved progress",13,MUTED),16);
        LinearLayout saved=card(body);TextView savedTitle=bold("Discourse & jokes",16,WHITE);add(saved,savedTitle,0);
        TextView savedDetail=text("No saved discourse position yet.",14,AMBER);add(saved,savedDetail,4);
        final int rid=renderId;final JSONObject cfg=Store.obj(config.toString());new Thread(()->{
            JSONArray rows=store.rows(cfg,2);String title=null,detail=null;
            for(int i=0;i<rows.length();i++){JSONObject row=rows.optJSONObject(i);if(!row.optBoolean("resume"))continue;
                JSONObject cursor=store.cursor(Store.key(row));String file=cursor.optString("file");if(file.isEmpty())continue;
                String name=store.label(Uri.parse(file));long length=store.durationMs(new Store.Track(file,name));
                title=name;detail=tr("Resume")+" "+Rotation.clock(cursor.optLong("offset"))+(length>0?" / "+Rotation.clock(length):"");break;
            }final String name=title,value=detail;
            if(name!=null)runOnUiThread(()->{if(renderId==rid&&!isDestroyed()){savedTitle.setText(name);savedDetail.setText(value);}});
        },"saved-progress").start();
        add(body,bold("Recent playback",13,MUTED),16);
        LinearLayout historyGroup=grouped(body,8);JSONArray logs=Store.arr(store.prefs.getString("history","[]"));
        for(int i=logs.length()-1;i>=Math.max(0,logs.length()-2);i--){JSONObject event=logs.optJSONObject(i);if(event==null)continue;
            settingsRow(historyGroup,event.optString("file"),time(event.optLong("time"))+" · "+tr(event.optString("result"))+" · "+Rotation.clock(Math.max(0,event.optLong("to")-event.optLong("from"))),()->navigate(HISTORY));
        }
        settingsRow(historyGroup,"Meditation history",logs.length()==0?tr("No meditation history yet."):"",()->navigate(HISTORY));
        add(body,bold("Settings",13,MUTED),20);
        LinearLayout appearanceCard=grouped(body,8);LinearLayout appearanceContent=vertical();appearanceContent.setPadding(dp(16),dp(12),dp(16),dp(12));add(appearanceCard,appearanceContent,0);
        add(appearanceContent,bold("Appearance",16,WHITE),0);
        LinearLayout choices=horizontal();choices.setBackground(bg(CARD,12));choices.setPadding(dp(4),dp(4),dp(4),dp(4));
        for(int i=0;i<Appearance.MODES.length;i++){final int index=i;Button b=button(i==2?"System":Appearance.LABELS[i],false,()->selectAppearance(Appearance.MODES[index]));b.setTextSize(13);b.setBackground(ripple(bg(Appearance.index(appearance)==i?SELECTED:Color.TRANSPARENT,8),8));b.setSelected(Appearance.index(appearance)==i);weight(choices,b,0);}add(appearanceContent,choices,8);
        settingsRow(appearanceCard,"Language",UiText.LANGUAGE_NAMES[UiText.languageIndex(language)],this::selectLanguage);
        String version="";try{version=tr("Version")+" "+getPackageManager().getPackageInfo(getPackageName(),0).versionName;}catch(Exception ignored){}
        settingsRow(appearanceCard,"Check for updates",version,()->updater.check(false));
        settingsRow(appearanceCard,"Run setup again","",()->{discardDraft();stageDetail=-1;wizardGo(0);});
        add(body,bold("Meditation",13,MUTED),20);LinearLayout session=grouped(body,8);
        settingsRow(session,"Celebration time",sessionTime(config),()->{
            String[] p=config.optString("startTime","18:40").split(":");
            new TimePickerDialog(this,(v,h,m)->{Store.put(config,"startTime",String.format(Locale.ROOT,"%02d:%02d",h,m));store.save(config);render();},Integer.parseInt(p[0]),Integer.parseInt(p[1]),true).show();
        });
        TextView reference=text("Celebration time is a reference. Start meditation manually.",12,MUTED);reference.setPadding(dp(16),0,dp(16),dp(10));add(session,reference,0);
        settingsRow(session,"Manage audio & rotation","",()->navigate(LIBRARY));
        settingsRow(session,"Save current profile","",()->editText("Profile name","Save your current library and settings.", "",false,value->{
            if(value.trim().isEmpty())return;JSONObject profiles=Store.obj(store.prefs.getString("profiles","{}"));Store.put(profiles,value.trim(),config);store.prefs.edit().putString("profiles",profiles.toString()).apply();toast("Profile saved");
        }));
        settingsRow(session,"Load profile","",this::loadProfile);
        add(body,bold("Portrait of Osho",13,MUTED),20);LinearLayout look=grouped(body,8);
        settingsRow(look,"Choose Osho portrait","Use a portrait you own or have permission to use.",()->startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION),PORTRAIT));
        CheckBox background=new CheckBox(this);background.setText(tr("Show background portrait"));background.setTextColor(WHITE);background.setTypeface(bodyFont);background.setMinHeight(dp(48));background.setPadding(dp(12),dp(4),dp(12),dp(4));background.setChecked(store.prefs.getBoolean("showBackgroundPortrait",true));
        background.setOnCheckedChangeListener((v,on)->{store.prefs.edit().putBoolean("showBackgroundPortrait",on).apply();if(wallpaper!=null)wallpaper.setVisibility(on?View.VISIBLE:View.GONE);});add(look,background,0);
        settingsRow(look,"Choose built-in portrait","",this::chooseBuiltInPortrait);
        settingsRow(look,"Restore default portrait","",()->{store.prefs.edit().remove("portrait").putInt("builtInPortrait",0).apply();toast("Default portrait restored");render();});
        settingsRow(look,"Photo credit","",()->new AlertDialog.Builder(this).setTitle(tr("Photo credit")).setMessage("Osho Rajneesh 2.jpg & 3.jpg — Jayendra Lashkari, CC BY-SA 3.0.\nRajneesh and disciples at Poona in 1977.jpg — Redheylin, CC0 1.0.\nWikimedia Commons.").setNegativeButton(tr("Close"),null).setPositiveButton(tr("Photo sources"),(d,w)->open("https://github.com/"+Updater.REPO+"/blob/main/PHOTO_CREDITS.md")).show());
        add(body,bold("Application updates",13,MUTED),20);LinearLayout updates=grouped(body,8);
        CheckBox auto=new CheckBox(this);auto.setText(tr("Automatically check on app launch"));auto.setChecked(config.optBoolean("autoCheck",true));auto.setTextColor(WHITE);auto.setTypeface(bodyFont);auto.setMinHeight(dp(48));auto.setPadding(dp(12),dp(4),dp(12),dp(4));
        auto.setOnCheckedChangeListener((v,on)->{Store.put(config,"autoCheck",on);store.save(config);});add(updates,auto,0);
        settingsRow(updates,"Official GitHub releases","",()->open(Updater.RELEASE));
        add(body,bold("Troubleshooting",13,MUTED),20);LinearLayout help=grouped(body,8);
        settingsRow(help,"View / export logs","Diagnostics are local, limited to 500 events, and exclude audio filenames and file locations.",this::diagnostics);
        settingsRow(help,"Clear troubleshooting log","",()->new AlertDialog.Builder(this).setTitle(tr("Clear diagnostic log?")).setNegativeButton(tr("Cancel"),null).setPositiveButton(tr("Clear"),(d,w)->{store.prefs.edit().remove("diagnostics").apply();toast("Log cleared");}).show());
        settingsRow(help,"Report an issue","",()->open("https://github.com/"+Updater.REPO+"/issues"));
    }
    private void chooseBuiltInPortrait(){
        LinearLayout gallery=vertical();gallery.setPadding(dp(16),dp(8),dp(16),dp(8));
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(tr("Choose built-in portrait")).setView(gallery).setNegativeButton(tr("Cancel"),null).create();
        LinearLayout row=horizontal();
        for(int i=0;i<PORTRAITS.length;i++){
            final int photo=i;ImageView picture=new ImageView(this);picture.setImageResource(PORTRAITS[i]);picture.setScaleType(i==2?ImageView.ScaleType.FIT_CENTER:ImageView.ScaleType.CENTER_CROP);picture.setBackground(bg(CARD2,12));picture.setClipToOutline(true);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(112),1);lp.leftMargin=dp(i==0?0:6);row.addView(picture,lp);
            tap(picture,()->{store.prefs.edit().remove("portrait").putInt("builtInPortrait",photo).apply();dialog.dismiss();render();},tr("Portrait of Osho")+" "+(i+1));
        }
        add(gallery,row,0);dialog.show();
    }
    private void loadProfile(){
        JSONObject profiles=Store.obj(store.prefs.getString("profiles","{}"));ArrayList<String> names=new ArrayList<>();
        profiles.keys().forEachRemaining(names::add);
        if(names.isEmpty()){alert("No profiles","Save a profile first.");return;}
        new AlertDialog.Builder(this).setTitle(tr("Load profile")).setItems(names.toArray(new String[0]),(d,w)->{
            if(PlaybackService.active){alert("Meditation in progress","Load profiles after the session.");return;}
            config=Store.obj(profiles.optJSONObject(names.get(w)).toString());store.save(config);manual=false;manualConfig=Store.obj(config.toString());saveManual();render();
        }).show();
    }
    private void diagnostics(){
        String report=diagnosticText();ScrollView scroll=new ScrollView(this);TextView log=text(report,13,WHITE);log.setTypeface(Typeface.MONOSPACE);log.setPadding(dp(16),dp(12),dp(16),dp(12));scroll.addView(log);
        new AlertDialog.Builder(this).setTitle(tr("Troubleshooting logs")).setView(scroll)
            .setNeutralButton(tr("Export"),(d,w)->startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("text/plain").addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_TITLE,"white-robe-diagnostics.txt"),EXPORT))
            .setPositiveButton(tr("Close"),null).show();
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
