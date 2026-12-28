package in.whiterobe.meditation;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.net.Uri;
import android.text.format.Formatter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Function;

final class OshoDiscourseBrowser {
    private static final class Selection {
        final String title;
        final LinkedHashMap<String,OshoWorldDiscourse.Episode> episodes = new LinkedHashMap<>();

        Selection(String title) { this.title = title; }
    }

    private final Activity activity;
    private final Function<String,String> translate;
    private final OshoWorldDiscourse source = new OshoWorldDiscourse();
    private final LinkedHashMap<String,Selection> selected = new LinkedHashMap<>();

    OshoDiscourseBrowser(Activity activity, Function<String,String> translate) {
        this.activity = activity;
        this.translate = translate;
    }

    void show() {
        String[] labels = {tr("English"),tr("Hindi")};
        AlertDialog dialog = new AlertDialog.Builder(activity).setTitle(tr("OshoWorld spoken discourses"))
                .setItems(labels, (ignored, which) -> language(which == 0 ? "english" : "hindi",1,0))
                .setNegativeButton(tr("Close"), null)
                .setPositiveButton(tr("Review downloads"), (ignored, which) -> review(this::show))
                .create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(count() > 0);
    }

    private void language(String language,int page,int before) {
        String title = tr("english".equals(language) ? "English" : "Hindi");
        fetch(() -> source.series(language,page), this::show,
                data -> seriesList(title,data,page,before,this::show,
                        (morePage,moreBefore) -> language(language,morePage,moreBefore)));
    }

    private interface Navigate {
        void open(int page,int before);
    }

    private void seriesList(String title,OshoWorldDiscourse.Page<OshoWorldDiscourse.Series> data,
                            int page,int before,Runnable back,Navigate navigate) {
        List<String> labels = new ArrayList<>();
        for(OshoWorldDiscourse.Series series:data.items) labels.add(series.title);
        int size = labels.size();
        if(data.hasMore(before+size)) labels.add(tr("Next page"));
        Runnable previous = page > 1 ? () -> navigate.open(page-1,Math.max(0,before-before/(page-1))) : back;
        AlertDialog dialog = new AlertDialog.Builder(activity).setTitle(title+" · "+page)
                .setItems(labels.toArray(new String[0]), (ignored, which) -> {
                    if(which==size) navigate.open(page+1,before+size);
                    else openSeries(data.items.get(which), () -> seriesList(title,data,page,before,back,navigate));
                })
                .setNegativeButton(tr("Close"),null)
                .setNeutralButton(tr("Back"),(ignored,which)->previous.run())
                .setPositiveButton(tr("Review downloads"),(ignored,which) ->
                        review(() -> seriesList(title,data,page,before,back,navigate)))
                .create();
        dialog.setOnCancelListener(ignored -> previous.run());
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(count() > 0);
    }

    private void openSeries(OshoWorldDiscourse.Series series,Runnable back) {
        fetch(() -> source.detail(series),back,detail -> {
            if(detail.container) subseries(series,detail,1,0,back);
            else episodeList(series,detail,detail.first,1,0,back);
        });
    }

    private void subseries(OshoWorldDiscourse.Series series,OshoWorldDiscourse.Detail detail,
                           int page,int before,Runnable back) {
        fetch(() -> source.subseries(series,detail,page),back,
                data -> seriesList(series.title,data,page,before,back,
                        (morePage,moreBefore) -> subseries(series,detail,morePage,moreBefore,back)));
    }

    private void episodes(OshoWorldDiscourse.Series series,OshoWorldDiscourse.Detail detail,
                          int page,int before,Runnable back) {
        fetch(() -> source.episodes(detail,page),back,
                data -> episodeList(series,detail,data,page,before,back));
    }

    private void episodeList(OshoWorldDiscourse.Series series,OshoWorldDiscourse.Detail detail,
                             OshoWorldDiscourse.Page<OshoWorldDiscourse.Episode> data,
                             int page,int before,Runnable back) {
        Selection selection=selected.computeIfAbsent(series.slug,key->new Selection(series.title));
        Runnable current=()->episodeList(series,detail,data,page,before,back);
        List<String> labels=new ArrayList<>();
        for(OshoWorldDiscourse.Episode episode:data.items)
            labels.add((selection.episodes.containsKey(episode.path)?"✓  ":"")+episode.title
                    +(episode.duration.isEmpty()?"":" · "+episode.duration));
        int size=labels.size();
        labels.add(tr("Select entire series"));
        if(data.hasMore(before+size))labels.add(tr("Next page"));
        Runnable previous=page>1?()->episodes(series,detail,page-1,Math.max(0,before-before/(page-1)),back):back;
        AlertDialog dialog=new AlertDialog.Builder(activity).setTitle(series.title+" · "+page)
                .setItems(labels.toArray(new String[0]),(ignored,which)->{
                    if(which<size){
                        OshoWorldDiscourse.Episode episode=data.items.get(which);
                        if(selection.episodes.remove(episode.path)==null)selection.episodes.put(episode.path,episode);
                        current.run();
                    }else if(which==size){
                        fetch(()->wholeSeries(detail),current,items->{
                            for(OshoWorldDiscourse.Episode episode:items)selection.episodes.put(episode.path,episode);
                            current.run();
                        });
                    }else episodes(series,detail,page+1,before+size,back);
                })
                .setNegativeButton(tr("Close"),null)
                .setNeutralButton(tr("Back"),(ignored,which)->previous.run())
                .setPositiveButton(tr("Review downloads"),(ignored,which)->review(current))
                .create();
        dialog.setOnCancelListener(ignored->previous.run());
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(count()>0);
    }

    private List<OshoWorldDiscourse.Episode> wholeSeries(OshoWorldDiscourse.Detail detail)throws Exception{
        List<OshoWorldDiscourse.Episode> all=new ArrayList<>();
        OshoWorldDiscourse.Page<OshoWorldDiscourse.Episode> page=detail.first;
        for(int number=1;number<=100;number++){
            all.addAll(page.items);
            if(all.size()>=page.total)return all;
            if(page.items.isEmpty())break;
            page=source.episodes(detail,number+1);
        }
        throw new java.io.IOException("Incomplete discourse catalogue");
    }

    private int count() {
        int count=0;
        for(Selection selection:selected.values())count+=selection.episodes.size();
        return count;
    }

    private void review(Runnable back) {
        List<Selection> batch=new ArrayList<>();
        StringBuilder summary=new StringBuilder(tr(OshoWorldDiscourse.ATTRIBUTION)).append("\n")
                .append(tr("Download size is unknown.")).append("\n")
                .append(tr("Available storage")).append(": ").append(Formatter.formatFileSize(activity,OfflineCollections.availableBytes(activity)));
        for(Selection selection:selected.values())if(!selection.episodes.isEmpty()){
            summary.append("\n\n").append(selection.title).append(" · ").append(selection.episodes.size())
                    .append(" ").append(tr("Recordings"));
            batch.add(selection);
        }
        if(batch.isEmpty()){back.run();return;}
        new AlertDialog.Builder(activity).setTitle(tr("Review downloads")).setMessage(summary.toString())
                .setNegativeButton(tr("Back"),(ignored,which)->back.run())
                .setNeutralButton(tr("Clear selection"),(ignored,which)->{selected.clear();show();})
                .setPositiveButton(tr("Download"),(ignored,which)->new Download(batch).next())
                .setOnCancelListener(ignored->back.run()).show();
    }

    private final class Download implements OfflineCollections.Listener {
        final List<Selection> batch;
        int index,complete;
        OfflineCollections.Job job;
        ProgressDialog progress;

        Download(List<Selection> batch){this.batch=batch;}

        void next(){
            if(!active())return;
            if(index==batch.size()){
                finish(tr("Saved offline")+" · "+complete);
                return;
            }
            Selection selection=batch.get(index);
            if(progress==null){
                progress=new ProgressDialog(activity);
                progress.setCancelable(false);
                progress.setButton(AlertDialog.BUTTON_NEGATIVE,tr("Cancel"),(dialog,which)->{});
                progress.show();
                progress.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener(view->{
                    view.setEnabled(false);
                    if(job!=null)job.cancel();
                });
            }
            progress.setMessage(selection.title+" · "+tr("Downloading…"));
            try{job=OfflineCollections.startDiscourse(activity,selection.title,new ArrayList<>(selection.episodes.values()),this);}
            catch(Exception e){onError("Discourse download could not start");}
        }

        @Override public void onProgress(OfflineCollections.Progress state){
            if(active()&&progress!=null)
                progress.setMessage(batch.get(index).title+" · "+state.completed+"/"+state.total+" · "+Formatter.formatFileSize(activity,state.bytes));
        }
        @Override public void onComplete(Uri uri,int files,int duplicates){index++;complete+=files;next();}
        @Override public void onError(String message){finish(tr(message)+"\n"+tr("Saved offline")+" · "+complete);}
        @Override public void onCancelled(){finish(tr("Download cancelled")+"\n"+tr("Saved offline")+" · "+complete);}
        private void finish(String message){
            if(!active())return;
            if(progress!=null)progress.dismiss();
            new AlertDialog.Builder(activity).setMessage(message).setPositiveButton(tr("OK"),null).show();
        }
    }

    private <T> void fetch(Callable<T> action,Runnable back,Consumer<T> displayed){
        ProgressDialog loading=new ProgressDialog(activity);
        loading.setMessage(tr("Loading discourse catalogue…"));
        loading.setCanceledOnTouchOutside(false);
        loading.setOnCancelListener(ignored->back.run());
        loading.show();
        new Thread(()->{
            try{
                T value=action.call();
                activity.runOnUiThread(()->{
                    if(!active()||!loading.isShowing())return;
                    loading.dismiss();displayed.accept(value);
                });
            }catch(Exception e){
                activity.runOnUiThread(()->{
                    if(!active()||!loading.isShowing())return;
                    loading.dismiss();
                    new AlertDialog.Builder(activity).setMessage(tr("Could not open the OshoWorld catalogue. Try again later."))
                            .setPositiveButton(tr("Back"),(dialog,which)->back.run())
                            .setNegativeButton(tr("Close"),null).show();
                });
            }
        },"oshoworld-metadata").start();
    }

    private boolean active(){return !activity.isDestroyed()&&!activity.isFinishing();}
    private String tr(String value){return translate.apply(value);}
}
