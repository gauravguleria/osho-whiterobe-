package in.whiterobe.meditation;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.*;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import org.json.*;
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.util.*;

final class Updater {
    static final String REPO="gauravguleria/osho-whiterobe-";
    static final String RELEASE="https://github.com/"+REPO+"/releases";
    private static final long MAX_APK=100L*1024*1024;
    private final Activity activity;private final Store store;
    private boolean busy=false;
    Updater(Activity a,Store s){activity=a;store=s;}
    private String tr(String label){return UiText.tr(store.prefs.getString("language","en"),label);}
    void check(boolean automatic){
        if(busy)return;
        if(activity.getPackageName().endsWith(".debug")){
            if(!automatic)show("Update checks","This is a test build. Install a signed release to enable in-app updates.");return;
        }
        if(PlaybackService.active){if(!automatic)show("Meditation in progress","Check for updates after the session.");return;}
        busy=true;if(!automatic)android.widget.Toast.makeText(activity,tr("Checking official releases…"),android.widget.Toast.LENGTH_SHORT).show();
        new Thread(()->{
            try{
                String current=activity.getPackageManager().getPackageInfo(activity.getPackageName(),0).versionName;
                JSONObject release=new JSONObject(new String(read("https://api.github.com/repos/"+REPO+"/releases/latest",2*1024*1024),java.nio.charset.StandardCharsets.UTF_8));
                String tag=release.optString("tag_name");
                if(release.optBoolean("draft")||release.optBoolean("prerelease"))throw new IOException("Not stable");
                if(Rotation.compareVersions(tag,current)<=0){
                    post(()->{busy=false;if(!automatic)show("Up to date",tr("Installed version")+" "+current);});return;
                }
                JSONArray assets=release.optJSONArray("assets");String candidate="",digest="";
                if(assets!=null)for(int i=0;i<assets.length();i++){
                    JSONObject a=assets.optJSONObject(i);
                    if("white-robe-release.apk".equals(a.optString("name"))){
                        candidate=a.optString("browser_download_url");digest=a.optString("digest");break;
                    }
                }
                String expected=RELEASE+"/download/"+tag+"/white-robe-release.apk";
                if(!expected.equals(candidate)||!digest.matches("sha256:[0-9a-fA-F]{64}"))throw new IOException("Missing verified release asset");
                String url=candidate,hash=digest.substring(7);
                store.log("INFO","New stable release available");
                post(()->{busy=false;new AlertDialog.Builder(activity).setTitle(tr("Update available")+" · "+tag)
                    .setMessage(tr("Download the official signed APK? Your settings and discourse progress stay on this device."))
                    .setNegativeButton(tr("Later"),null).setPositiveButton(tr("Download update"),(d,w)->download(url,hash,tag)).show();});
            }catch(FileNotFoundException e){store.log("INFO","No published stable release");post(()->{busy=false;if(!automatic)show("No release yet","The next signed GitHub release will appear here.");});}
            catch(Exception e){store.log("ERROR","Update check failed: "+e.getClass().getSimpleName());post(()->{busy=false;if(!automatic)show("Update check failed","No update was installed. Check the internet and official releases. See Diagnostics for details.");});}
        },"update-check").start();
    }
    private void download(String url,String hash,String tag){
        if(busy)return;
        if(PlaybackService.active){show("Meditation in progress","Install after the session.");return;}
        busy=true;android.widget.Toast.makeText(activity,tr("Downloading and verifying update…"),android.widget.Toast.LENGTH_LONG).show();
        new Thread(()->{
            File finalFile=new File(activity.getCacheDir(),UpdateProvider.APK);
            File temp=new File(activity.getCacheDir(),"update-download.apk");
            try{
                temp.delete();finalFile.delete();
                MessageDigest sha=MessageDigest.getInstance("SHA-256");
                HttpURLConnection c=connect(url);long total=0;
                try(InputStream input=c.getInputStream();FileOutputStream out=new FileOutputStream(temp)){
                    byte[] buf=new byte[32768];int n;
                    while((n=input.read(buf))!=-1){
                        total+=n;if(total>MAX_APK)throw new IOException("APK exceeds limit");
                        out.write(buf,0,n);sha.update(buf,0,n);
                    }
                }finally{c.disconnect();}
                StringBuilder actual=new StringBuilder();for(byte b:sha.digest())actual.append(String.format(Locale.ROOT,"%02x",b&255));
                if(!actual.toString().equalsIgnoreCase(hash))throw new SecurityException("Checksum mismatch");
                verify(temp,tag);
                if(!temp.renameTo(finalFile))throw new IOException("Could not store APK");
                store.log("INFO","Update checksum, package and signer verified");
                post(()->{busy=false;installPrompt();});
            }catch(Exception e){temp.delete();finalFile.delete();store.log("ERROR","Update rejected: "+e.getClass().getSimpleName());
                post(()->{busy=false;show("Update rejected","The file could not be downloaded or verified. Nothing was installed.");});}
        },"update-download").start();
    }
    @SuppressWarnings("deprecation")
    private void verify(File f,String tag)throws Exception{
        PackageManager pm=activity.getPackageManager();int flags=Build.VERSION.SDK_INT>=28?PackageManager.GET_SIGNING_CERTIFICATES:PackageManager.GET_SIGNATURES;
        PackageInfo installed=pm.getPackageInfo(activity.getPackageName(),flags);
        PackageInfo next=pm.getPackageArchiveInfo(f.getAbsolutePath(),flags);
        if(next==null||!activity.getPackageName().equals(next.packageName))throw new SecurityException("Wrong package");
        long installedCode=Build.VERSION.SDK_INT>=28?installed.getLongVersionCode():installed.versionCode;
        long nextCode=Build.VERSION.SDK_INT>=28?next.getLongVersionCode():next.versionCode;
        if(nextCode<=installedCode||Rotation.compareVersions(next.versionName,installed.versionName)<=0||Rotation.compareVersions(next.versionName,tag)!=0)throw new SecurityException("Version mismatch");
        Signature[] a=Build.VERSION.SDK_INT>=28?installed.signingInfo.getApkContentsSigners():installed.signatures;
        Signature[] b=Build.VERSION.SDK_INT>=28?next.signingInfo.getApkContentsSigners():next.signatures;
        if(a==null||b==null||a.length==0||!new HashSet<>(Arrays.asList(a)).equals(new HashSet<>(Arrays.asList(b))))throw new SecurityException("Signer mismatch");
    }
    private void installPrompt(){
        if(PlaybackService.active){show("Update verified","Finish the meditation, then check for the update again.");return;}
        if(!activity.getPackageManager().canRequestPackageInstalls()){
            new AlertDialog.Builder(activity).setTitle(tr("Allow installation"))
                .setMessage(tr("Android requires your permission to install an update from White Robe. Enable it only if you trust this app, then return and tap Check for updates again."))
                .setNegativeButton(tr("Cancel"),null).setPositiveButton(tr("Open settings"),(d,w)->{
                    activity.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+activity.getPackageName())));
                }).show();return;
        }
        Uri uri=Uri.parse("content://"+activity.getPackageName()+".updates/"+UpdateProvider.APK);
        try{activity.startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(uri,"application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));}
        catch(Exception e){store.log("ERROR","Installer launch failed: "+e.getClass().getSimpleName());show("Install failed","Open the official GitHub release page instead.");}
    }
    private void post(Runnable r){activity.runOnUiThread(()->{if(!activity.isFinishing()&&!activity.isDestroyed())r.run();});}
    private void show(String title,String message){new AlertDialog.Builder(activity).setTitle(tr(title)).setMessage(tr(message)).setPositiveButton(tr("OK"),null).show();}
    private static byte[] read(String url,int max)throws Exception{
        HttpURLConnection c=connect(url);try(InputStream input=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] b=new byte[8192];int n;while((n=input.read(b))!=-1){if(out.size()+n>max)throw new IOException("Response too large");out.write(b,0,n);}return out.toByteArray();
        }finally{c.disconnect();}
    }
    private static HttpURLConnection connect(String address)throws Exception{
        for(int i=0;i<5;i++){
            URL url=new URL(address);String host=url.getHost().toLowerCase(Locale.ROOT);
            if(!"https".equals(url.getProtocol())||url.getUserInfo()!=null||url.getPort()!=-1||!(host.equals("api.github.com")||host.equals("github.com")||host.equals("release-assets.githubusercontent.com")||host.equals("objects.githubusercontent.com")))throw new SecurityException("Unexpected update host");
            HttpURLConnection c=(HttpURLConnection)url.openConnection();c.setInstanceFollowRedirects(false);c.setConnectTimeout(15000);c.setReadTimeout(30000);
            c.setRequestProperty("User-Agent","WhiteRobe-Android");c.setRequestProperty("Accept","application/vnd.github+json, application/octet-stream");
            int code=c.getResponseCode();
            if(code>=300&&code<400){String location=c.getHeaderField("Location");c.disconnect();if(location==null)throw new IOException("Invalid redirect");address=new URL(url,location).toString();continue;}
            if(code==404){c.disconnect();throw new FileNotFoundException();}
            if(code!=200){c.disconnect();throw new IOException("Unexpected response");}return c;
        }
        throw new IOException("Too many redirects");
    }
}
