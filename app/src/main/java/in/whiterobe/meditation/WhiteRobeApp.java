package in.whiterobe.meditation;

import android.app.Application;

public final class WhiteRobeApp extends Application {
    @Override public void onCreate(){
        super.onCreate();
        Thread.UncaughtExceptionHandler previous=Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread,error)->{
            try{
                // Exception messages can contain paths; include only class and our code location.
                StringBuilder detail=new StringBuilder("Uncaught ").append(error.getClass().getSimpleName());
                int frames=0;
                for(StackTraceElement frame:error.getStackTrace()){
                    if(frame.getClassName().startsWith("in.whiterobe.meditation.")&&frames++<6)
                        detail.append(" | ").append(frame.getClassName()).append('.').append(frame.getMethodName()).append(':').append(frame.getLineNumber());
                }
                new Store(this).log("ERROR",detail.toString());
            }catch(Throwable ignored){}
            if(previous!=null)previous.uncaughtException(thread,error);
            else android.os.Process.killProcess(android.os.Process.myPid());
        });
    }
}
