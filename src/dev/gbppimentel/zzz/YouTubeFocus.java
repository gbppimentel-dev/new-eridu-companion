package dev.gbppimentel.zzz;

import android.os.SystemClock;
import android.util.Log;
import java.io.*;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

/** Runs only during the explicit YouTube handoff. No HUD, OCR or input injection. */
public final class YouTubeFocus {
 static final String YOUTUBE="com.google.android.youtube";
 static final String SESSION="youtube-focus.session";
 private static final String TAG="EriduFocus";
 private static final File DIR=new File("/data/user/0/dev.gbppimentel.zzz/files");
 private final File token=new File(DIR,SESSION),jar=new File(DIR,"observer.jar");
 private final long stamp=jar.lastModified(),started;
 private final int display;
 private final GameCapture.Foreground tasks;
 private final Object power,window;
 private final Method interactive,locked;

 private YouTubeFocus()throws Exception{
  try(DataInputStream in=new DataInputStream(new FileInputStream(token))){
   started=in.readLong();display=in.readInt();
  }
  tasks=new GameCapture.Foreground();
  Object binder=Class.forName("android.os.ServiceManager").getMethod("getService",String.class).invoke(null,"power");
  power=Class.forName("android.os.IPowerManager$Stub").getMethod("asInterface",android.os.IBinder.class).invoke(null,binder);
  interactive=power.getClass().getMethod("isInteractive");
  window=Class.forName("android.view.WindowManagerGlobal").getMethod("getWindowManagerService").invoke(null);
  locked=window.getClass().getMethod("isKeyguardLocked");
 }
 private boolean valid()throws Exception{
  if(display<=0||!token.isFile()||jar.lastModified()!=stamp)return false;
  try(DataInputStream in=new DataInputStream(new FileInputStream(token))){
   if(in.readLong()!=started||in.readInt()!=display)return false;
  }
  return (Boolean)interactive.invoke(power)&&!(Boolean)locked.invoke(window);
 }
 // Read only the lock preference, keyboard visibility and input dispatcher
 // status. No event listener, touch coordinates, key values or stored dumps.
 private static final String STATUS=
  "settings get system screen_focus_lock; "+
  "dumpsys -t 1 input_method | grep -m 1 'mInputShown='; "+
  "dumpsys -t 1 input | sed -n '/^  FocusedDisplayId:/p;"+
  "/^  FocusedWindows:/,/^  FocusRequests:/p;"+
  "/^  TouchStates:/p;/^  RecentQueue:/,/^  InboundQueue:/p'";
 private long delay()throws Exception{
  long before=SystemClock.uptimeMillis();
  Process p=new ProcessBuilder("/system/bin/sh","-c",STATUS).redirectError(new File("/dev/null")).start();
  try{
   if(!p.waitFor(1500,TimeUnit.MILLISECONDS)||p.exitValue()!=0)return 1000;
   try(BufferedReader reader=new BufferedReader(new InputStreamReader(p.getInputStream(),StandardCharsets.UTF_8))){
    String lock=reader.readLine();
    if(!"0".equals(lock)&&!"1".equals(lock))return FocusSession.IDLE_MS;
    StringBuilder status=new StringBuilder();
    for(String line;(line=reader.readLine())!=null;){
     if(status.length()+line.length()>8192)return 1000;
     status.append(line).append('\n');
    }
    if(SystemClock.uptimeMillis()-before>800)return 1000;
    return FocusIdle.delay(status.toString(),display);
   }
  }finally{p.destroy();}
 }
 private int gameTask()throws Exception{return tasks.topTaskId(0,"com.HoYoverse.Nap");}
 private int videoTask()throws Exception{return tasks.topTaskId(display,YOUTUBE);}
 private void run()throws Exception{
  long age=SystemClock.elapsedRealtime()-started;
  if(age<0||age>10000||!valid())return;
  int game=gameTask(),video=-1;
  if(game<0)return;
  while(valid()&&SystemClock.elapsedRealtime()-started<=10000){
   if(gameTask()!=game)return;
   video=videoTask();
   if(video>=0)break;
   Thread.sleep(150);
  }
  if(video<0)return;
  FocusSession session=new FocusSession(display,game,video);
  Log.i(TAG,"YouTube handoff active");
  while(valid()&&session.matches(gameTask(),videoTask())){
   int focus=tasks.focusedDisplay();
   if(session.check(focus,SystemClock.uptimeMillis())){
    long wait=delay();
    if(!valid()||!session.matches(gameTask(),videoTask()))return;
    if(session.ready(tasks.focusedDisplay(),SystemClock.uptimeMillis(),wait)){
     tasks.focusAfterHandoff(game);
     Log.i(TAG,"Returned focus to the existing game task");
    }
   }
   Thread.sleep(focus==display?300:500);
  }
 }
 public static void main(String[] args){
  try{new YouTubeFocus().run();}
  catch(FileNotFoundException|IllegalStateException ended){/* Pair no longer available. */}
  catch(Exception e){Log.w(TAG,"Focus unavailable: "+e.getClass().getSimpleName());}
  finally{Log.i(TAG,"YouTube handoff ended");}
 }
}
