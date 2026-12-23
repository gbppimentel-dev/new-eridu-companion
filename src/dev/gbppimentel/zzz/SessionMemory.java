package dev.gbppimentel.zzz;

import android.app.ActivityManager;
import android.content.Context;
import android.hardware.display.DisplayManager;
import android.os.PowerManager;
import android.os.SystemClock;
import android.view.Display;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import dev.gbppimentel.zzz.MemoryJournal.Event;
import dev.gbppimentel.zzz.MemoryJournal.Surface;

/** Best-effort sampling in the ordinary app process. No service or wake lock. */
final class SessionMemory {
 private static final int MIB=1024*1024;
 private final Context app;
 private final ScheduledThreadPoolExecutor worker=new ScheduledThreadPoolExecutor(1,r->{
  Thread t=new Thread(r,"SessionMemory");t.setDaemon(true);return t;
 });
 private final MemoryJournal.Session session=new MemoryJournal.Session();
 private ScheduledFuture<?> timer;
 private boolean readSwap=true,closed,visible;

 SessionMemory(Context context){
  app=context.getApplicationContext();
  worker.setRemoveOnCancelPolicy(true);
  worker.setKeepAliveTime(10,TimeUnit.SECONDS);
  worker.allowCoreThreadTimeOut(true);
 }
 void resume(){post(Event.RESUME,Surface.COMPANION,0);}
 void gameVisible(boolean game){post(game?Event.VISIBLE:Event.HIDDEN,Surface.COMPANION,0);}
 void handoff(boolean youtube){post(Event.HANDOFF,youtube?Surface.YOUTUBE:Surface.OTHER,0);}
 void pause(){post(Event.PAUSE,Surface.COMPANION,0);}
 void trim(int level){post(level<0?Event.LOW_MEMORY:Event.TRIM,Surface.COMPANION,level);}
 void stop(){post(Event.STOP,Surface.COMPANION,0);}
 void close(){post(Event.CLOSE,Surface.COMPANION,0);}

 private synchronized void post(Event event,Surface target,int level){
  if(closed)return;
  if(event==Event.VISIBLE||event==Event.HIDDEN){
   if(visible==(event==Event.VISIBLE))return;
   visible=event==Event.VISIBLE;
  }else if(event==Event.RESUME||event==Event.STOP||event==Event.PAUSE)visible=false;
  long at=System.currentTimeMillis(),elapsed=SystemClock.elapsedRealtime();
  worker.execute(()->{
   if(!session.apply(event,target,at,elapsed))return;
   record(event,at,level);
   if(!session.sampling())cancelTimer();
   else if(timer==null)timer=worker.scheduleWithFixedDelay(this::sample,3,3,TimeUnit.SECONDS);
   if(event==Event.CLOSE)worker.shutdown();
  });
  if(event==Event.CLOSE)closed=true;
 }
 private void cancelTimer(){if(timer!=null){timer.cancel(false);timer=null;}}
 private boolean displayOn(){
  try{
   PowerManager power=app.getSystemService(PowerManager.class);
   Display display=app.getSystemService(DisplayManager.class).getDisplay(Display.DEFAULT_DISPLAY);
   return power.isInteractive()&&display!=null&&display.getState()==Display.STATE_ON;
  }catch(RuntimeException unavailable){return false;}
 }
 private void sample(){
  long elapsed=SystemClock.elapsedRealtime(),at=System.currentTimeMillis();
  Event end=session.endReason(elapsed,displayOn());
  if(end==null){record(Event.SAMPLE,at,0);return;}
  record(end,at,0);
  session.apply(end,Surface.COMPANION,at,elapsed);
  cancelTimer();
 }
 private long swapFreeMiB(){
  if(!readSwap)return -1;
  try(BufferedReader in=new BufferedReader(new FileReader("/proc/meminfo"))){
   for(String line;(line=in.readLine())!=null;){
    if(line.startsWith("SwapFree:"))return Long.parseLong(line.substring(9).trim().split("\\s+")[0])/1024;
   }
  }catch(Exception unavailable){}
  readSwap=false;return -1;
 }
 private void record(Event event,long at,int level){
  long available=-1,threshold=-1;boolean low=false;
  try{
   ActivityManager.MemoryInfo info=new ActivityManager.MemoryInfo();
   app.getSystemService(ActivityManager.class).getMemoryInfo(info);
   available=info.availMem/MIB;threshold=info.threshold/MIB;low=info.lowMemory;
  }catch(RuntimeException unavailable){}
  try{
   Runtime rt=Runtime.getRuntime();
   MemoryJournal.write(app.getFilesDir(),at,event,session,level,available,threshold,low,
    (rt.totalMemory()-rt.freeMemory())/MIB,rt.maxMemory()/MIB,swapFreeMiB());
  }catch(RuntimeException unavailable){}
 }
}
