package dev.gbppimentel.zzz;
import android.graphics.Bitmap;import android.os.IBinder;import java.lang.reflect.*;import java.util.*;

/** Small screenshot of physical display 0. Called only by the firmware helper. */
final class GameCapture {
 private final Object args;private final Method capture;
 GameCapture()throws Exception{this(480,270);}
 GameCapture(int width,int height)throws Exception{
  Class<?> surface=Class.forName("android.view.SurfaceControl");
  long[] ids=(long[])surface.getDeclaredMethod("getPhysicalDisplayIds").invoke(null);
  if(ids.length==0)throw new IllegalStateException("No display");
  long display=ids[0];
  try{Class<?> global=Class.forName("android.hardware.display.DisplayManagerGlobal");Object manager=global.getDeclaredMethod("getInstance").invoke(null);Object info=global.getDeclaredMethod("getDisplayInfo",int.class).invoke(manager,0);Object address=info.getClass().getField("address").get(info);display=((Number)address.getClass().getMethod("getPhysicalDisplayId").invoke(address)).longValue();}catch(Exception ignored){}
  IBinder token=(IBinder)surface.getDeclaredMethod("getPhysicalDisplayToken",long.class).invoke(null,display);
  Class<?> builder=Class.forName("android.view.SurfaceControl$DisplayCaptureArgs$Builder");Object b=builder.getConstructor(IBinder.class).newInstance(token);
  builder.getMethod("setSize",int.class,int.class).invoke(b,width,height);
  for(Class<?> c=builder;c!=null;c=c.getSuperclass())try{c.getDeclaredMethod("setCaptureSecureLayers",boolean.class).invoke(b,false);break;}catch(NoSuchMethodException ignored){}
  args=builder.getMethod("build").invoke(b);capture=surface.getDeclaredMethod("captureDisplay",args.getClass());
 }
 Bitmap frame()throws Exception{
  Object result=capture.invoke(null,args);
  if(result==null)throw new IllegalStateException("Capture unavailable");
  Bitmap hardware=null;
  try{
   hardware=(Bitmap)result.getClass().getMethod("asBitmap").invoke(result);
   if(hardware==null)throw new IllegalStateException("Protected frame");
   Bitmap copy=hardware.copy(Bitmap.Config.ARGB_8888,false);
   if(copy==null)throw new IllegalStateException("Frame copy unavailable");
   return copy;
  }finally{
   // The capture owns a hardware buffer even if wrapping it as a bitmap failed.
   try{if(hardware!=null)hardware.recycle();}
   finally{
    try{
     Object buffer=result.getClass().getMethod("getHardwareBuffer").invoke(result);
     if(buffer instanceof AutoCloseable)((AutoCloseable)buffer).close();
    }catch(Exception ignored){}
   }
  }
 }

 static final class Foreground {
  private final Object service;private final Method tasks;
  Foreground()throws Exception{service=Class.forName("android.app.ActivityTaskManager").getDeclaredMethod("getService").invoke(null);tasks=service.getClass().getMethod("getTasks",int.class,boolean.class,boolean.class,int.class);}
  String topPackage(){return topPackage(0);}
  String topPackage(int display){try{List<?> list=(List<?>)tasks.invoke(service,8,false,false,display);for(Object info:list){Object component=info.getClass().getField("topActivity").get(info);if(component==null)continue;boolean visible=true;try{visible=info.getClass().getField("isVisible").getBoolean(info);}catch(Exception ignored){}if(!visible)continue;String pkg=(String)component.getClass().getMethod("getPackageName").invoke(component);return pkg;}return "";}catch(Exception e){return null;}}
  // The long-lived focus helper needs just the top task on each display.
  int topTaskId(int display,String expected)throws Exception{
   for(Object info:(List<?>)tasks.invoke(service,1,false,false,display)){
    if(!info.getClass().getField("isVisible").getBoolean(info))continue;
    Object component=info.getClass().getField("topActivity").get(info);
    if(component==null||!expected.equals(component.getClass().getMethod("getPackageName").invoke(component)))return -1;
    return info.getClass().getField("taskId").getInt(info);
   }
   return -1;
  }
  int focusedDisplay()throws Exception{
   Object top=service.getClass().getMethod("getFocusedRootTaskInfo").invoke(service);
   return top==null?-1:top.getClass().getField("displayId").getInt(top);
  }
  int visibleGameTask()throws Exception{
   List<?> list=(List<?>)tasks.invoke(service,8,false,false,0);
   for(Object info:list){
    Object component=info.getClass().getField("topActivity").get(info);
    if(component==null||!info.getClass().getField("isVisible").getBoolean(info))continue;
    if(!"com.HoYoverse.Nap".equals(component.getClass().getMethod("getPackageName").invoke(component)))
     throw new IllegalStateException("Game Left The Foreground");
    return info.getClass().getField("taskId").getInt(info);
   }
   throw new IllegalStateException("Game Task Unavailable");
  }
  void focusGame()throws Exception{
   service.getClass().getMethod("setFocusedTask",int.class).invoke(service,visibleGameTask());
  }
  void focusAfterHandoff(int expectedTask)throws Exception{
   // setFocusedTask alone does not change Thor's global controller display if
   // the game is already top on display 0. Select its live task as in Recents.
   android.app.ActivityOptions options=android.app.ActivityOptions.makeBasic();
   options.setLaunchDisplayId(0);
   Method front=service.getClass().getMethod("startActivityFromRecents",int.class,android.os.Bundle.class);
   if(expectedTask>=0&&expectedTask==visibleGameTask())front.invoke(service,expectedTask,options.toBundle());
  }
  void activateGameInput()throws Exception{
   if(!gameVisible())throw new IllegalStateException("Game Left The Foreground");
   // setFocusedTask alone may leave global key delivery on the other display.
   // Deliver an intent to the already-visible game instance once at routine start.
   Process p=new ProcessBuilder("/system/bin/am","start","--display","0","-n","com.HoYoverse.Nap/com.mihoyo.combosdk.ComboSDKActivity").redirectErrorStream(true).start();
   try{if(!p.waitFor(4000,java.util.concurrent.TimeUnit.MILLISECONDS)||p.exitValue()!=0)throw new IllegalStateException("Game Controller Focus Could Not Be Restored");}finally{p.destroy();}
   Thread.sleep(350);if(!gameVisible())throw new IllegalStateException("Game Left The Foreground");focusGame();
  }
  boolean gameVisible(){return "com.HoYoverse.Nap".equals(topPackage());}
 }
}
