package dev.gbppimentel.zzz;
import android.graphics.Bitmap;import org.json.*;import java.io.*;import java.nio.channels.*;import java.nio.charset.StandardCharsets;import java.nio.file.Files;

/** Firmware-run, game-only screen observer. Never stores or transmits a frame. */
public final class GameObserver {
 static final File DIR=new File("/data/user/0/dev.gbppimentel.zzz/files"),WATCH=new File(DIR,"observer.watch"),OUTPUT=new File(DIR,"observation.json");
 static final String VERSION=BuildFlags.VERSION;static DeviceStatsReader telemetry;
 static void write(JSONObject value)throws Exception{File next=new File(DIR,"observation.next");try(FileOutputStream out=new FileOutputStream(next)){out.write(value.toString().getBytes(StandardCharsets.UTF_8));}next.setReadable(true,false);if(!next.renameTo(OUTPUT))throw new IOException("Cannot publish observation");}
 static JSONObject frame(String phase,double confidence,long sequence,int interval,long captureMs,long classifyMs)throws Exception{return new JSONObject().put("telemetry",telemetry==null?new JSONObject():telemetry.latest).put("version",VERSION).put("phase",phase).put("confidence",Math.round(confidence*100)/100.0).put("at",System.currentTimeMillis()).put("sequence",sequence).put("intervalMs",interval).put("captureMs",captureMs).put("classifyMs",classifyMs).put("source","visible_hud").put("gameVisible",!phase.equals("not_visible")&&!phase.equals("unavailable"));}
 static volatile boolean closing;
 static boolean watching(){return !closing&&WATCH.exists()&&System.currentTimeMillis()-WATCH.lastModified()<3500;}
 // Consume a one-shot request only after the selected app is visible. This
 // path cannot send an intent or input to ZZZ, or bring back a hidden game.
 static void finishHandoff(GameCapture.Foreground foreground){
  File pending=new File(DIR,"second-screen.pending");
  if(!pending.isFile())return;
  try{
   long when;int display;String expected;
   try(DataInputStream in=new DataInputStream(new FileInputStream(pending))){
    when=in.readLong();display=in.readInt();expected=in.readUTF();
   }
   int task=foreground.visibleGameTask();
   while(!WATCH.exists()&&pending.exists()){
    long age=android.os.SystemClock.elapsedRealtime()-when;
    boolean visible=foreground.gameVisible();
    if(!SecondScreenPolicy.restoreGameFocus(display,visible,age))return;
    if(SecondScreenPolicy.canFocus(display,visible,age,expected,foreground.topPackage(display))){
     if(!WATCH.exists()&&pending.delete())foreground.focusAfterHandoff(task);
     return;
    }
    Thread.sleep(65);
   }
  }catch(Exception ignored){}finally{pending.delete();}
 }
 public static void main(String[] args){
  try{if(args.length>0&&args[0].equals("--benchmark")){benchmark();return;}
   if(!watching())return;
   try(RandomAccessFile lockFile=new RandomAccessFile(new File(DIR,"observer.lock"),"rw");FileLock lock=lockFile.getChannel().tryLock()){
    if(lock==null)return;telemetry=new DeviceStatsReader();Thread statsThread=new Thread(telemetry,"GameStatistics");statsThread.setDaemon(true);statsThread.start();
    GameContextReader context=new GameContextReader();Thread contextThread=new Thread(context,"GameContext");contextThread.setDaemon(true);contextThread.start();Thread dailyThread=new Thread(new DailyAutomation(context),"DailyRoutine");dailyThread.setDaemon(true);dailyThread.start();Thread controllerThread=new Thread(()->ControllerReader.main(new String[]{"embedded"}),"ControllerInput");controllerThread.setDaemon(true);controllerThread.start();
    PortraitMatcher basePortraits=PortraitMatcher.bundled(DIR),portraits=basePortraits;
    File dynamicPortraits=new File(DIR,"portraits.dynamic.json");
    long portraitStamp=0;String lastSquad="";SquadTracker squadTracker=new SquadTracker();
    GameCapture capture=new GameCapture(960,540);GameCapture.Foreground foreground=new GameCapture.Foreground();
    HudClassifier classifier=new HudClassifier(new String(Files.readAllBytes(new File(DIR,"hud-templates.json").toPath()),StandardCharsets.UTF_8));HudClassifier.Stable stable=new HudClassifier.Stable();
    long sequence=0,published=0,lastJar=new File(DIR,"observer.jar").lastModified();String lastPhase="";boolean lastMoving=false;int motionCount=0;int interval=100;double average=20;
    // Only this thread reads these arrays. The classifier keeps its own sparse
    // motion history and portrait matching publishes values, never the pixels.
    int[] portraitPixels=null,pixels=null;
    while(watching()&&new File(DIR,"observer.jar").lastModified()==lastJar){
     long begin=System.nanoTime();long now=System.currentTimeMillis();
     String foregroundPackage=foreground.topPackage();if(foregroundPackage==null){Thread.sleep(300);continue;}
     if(!"com.HoYoverse.Nap".equals(foregroundPackage)){
      if(!lastPhase.equals("not_visible")||now-published>=1000){write(frame("not_visible",1,++sequence,500,0,0).put("launcherVisible","rip.moth.cocoonshell".equals(foregroundPackage)||"com.android.launcher3".equals(foregroundPackage)));published=now;lastPhase="not_visible";}
      portraitPixels=null;pixels=null;
      stable=new HudClassifier.Stable();classifier.resetMotion();squadTracker.clear();Thread.sleep(300);continue;
     }
     try{
      if(portraitPixels==null)portraitPixels=new int[960*540];
      if(pixels==null)pixels=new int[480*270];
      long c0=System.nanoTime();
      Bitmap bitmap=capture.frame();
      long c1=System.nanoTime();
      try{
       bitmap.getPixels(portraitPixels,0,960,0,0,960,540);
       Bitmap reduced=Bitmap.createScaledBitmap(bitmap,480,270,true);
       try{reduced.getPixels(pixels,0,480,0,0,480,270);}
       finally{if(reduced!=bitmap)reduced.recycle();}
      }finally{bitmap.recycle();}
      // A window change invalidates the sample before classification/publication.
      if(!watching()||!foreground.gameVisible())continue;
      HudClassifier.Result result=classifier.classify(pixels);
      boolean eous=HollowRest.visible(portraitPixels,960,540);
      long c2=System.nanoTime();
      if(dynamicPortraits.lastModified()!=portraitStamp){
       portraitStamp=dynamicPortraits.lastModified();portraits=basePortraits.withRoster(dynamicPortraits);
      }
      // Some trial stages use a different arena HUD. Only promote an uncertain
      // phase with both a controller legend and a recognized active portrait.
      boolean uncertain=result.phase.equals("unknown")||result.phase.equals("transition");
      JSONArray raw=null;
      if(!eous&&uncertain&&CombatHudSignals.controllerVisible(portraitPixels,960,540)){
       raw=portraits.find(portraitPixels,960,540,"combat");
       if(raw.length()>0&&raw.getJSONObject(0).optInt("slot",-1)==0){
        result.phase="combat";result.confidence=raw.getJSONObject(0).optDouble("confidence");
       }
      }
      String observedPhase=stable.observe(result.phase,result.confidence,eous,now);
      context.phase=observedPhase;
      boolean combat=observedPhase.equals("combat"),rest=observedPhase.equals("hollow_rest");
      if(rest!=lastPhase.equals("hollow_rest")||observedPhase.equals("exploring")||observedPhase.equals("shortcuts")||observedPhase.equals("login"))squadTracker.clear();
      if(combat&&lastPhase.equals("results"))squadTracker.clear();
      if(rest&&eous)raw=portraits.findRest(portraitPixels,960,540);
      else if(combat&&!eous&&raw==null)raw=portraits.find(portraitPixels,960,540,"combat");
      JSONArray squad;
      if(rest)squad=eous?squadTracker.update(raw,now):squadTracker.snapshot();
      else if(combat)squad=squadTracker.update(raw==null?new JSONArray():raw,now);
      else squad=observedPhase.equals("results")?squadTracker.snapshot():new JSONArray();
      StringBuilder squadKey=new StringBuilder();
      for(int i=0;i<squad.length();i++){
       JSONObject member=squad.getJSONObject(i);
       squadKey.append(member.optString("id")).append(':').append(member.optInt("slot")).append(':').append(member.optString("form")).append(';');
      }
      String squadSignature=squadKey.toString();
      motionCount=result.motion>.025?Math.min(4,motionCount+1):Math.max(-4,motionCount-1);boolean moving=motionCount>=2?true:motionCount<=-2?false:lastMoving;
      long captureMs=(c1-c0)/1000000,classifyMs=(c2-c1)/1000000;average=average*.85+((c2-c0)/1000000.0)*.15;
      interval=average>180?400:average>80?200:100;
      if(!observedPhase.equals(lastPhase)||moving!=lastMoving||!squadSignature.equals(lastSquad)||now-published>=1000){
       JSONObject details=System.currentTimeMillis()-context.latest.optLong("at")<6000?new JSONObject(context.latest.toString()):new JSONObject();
       details.put("agents",squad);details.remove("activeAgent");
       if(rest){details.remove("enemy");details.remove("selectedAgent");details.remove("area");}
       if(combat)for(int i=0;i<squad.length();i++)if(squad.getJSONObject(i).optInt("slot",-1)==0)details.put("activeAgent",squad.getJSONObject(i).optString("id"));
       JSONObject out=frame(details.optBoolean("login")?"login":observedPhase,stable.confidence,++sequence,interval,captureMs,classifyMs).put("context",details).put("motion",moving).put("scores",new JSONObject().put("city",round(result.city)).put("combat",round(result.combat)).put("menu",round(result.menu)).put("shortcuts",round(result.shortcuts)));
       write(out);published=now;lastPhase=observedPhase;lastMoving=moving;lastSquad=squadSignature;
      }
     }catch(Exception e){if(now-published>=1000){write(frame("unavailable",0,++sequence,1000,0,0).put("reason","Screen capture unavailable"));published=now;}interval=1000;}
     long elapsed=(System.nanoTime()-begin)/1000000;if(elapsed<interval)Thread.sleep(interval-elapsed);
    }
    closing=true;
    contextThread.interrupt();
    finishHandoff(foreground);
    // Let the native readers release their OCR handles on their own threads.
    contextThread.join(1800);
    dailyThread.join(1200);
    ControllerReader.cleanup();
   }
  }catch(Exception e){try{write(frame("unavailable",0,0,1000,0,0).put("reason","Observer could not start"));}catch(Exception ignored){}}
 }
 static double round(double v){return Math.round(v*1000)/1000.0;}
 static void benchmark()throws Exception{
  GameCapture c=new GameCapture();GameCapture.Foreground foreground=new GameCapture.Foreground();
  HudClassifier classifier=new HudClassifier(new String(Files.readAllBytes(new File(DIR,"hud-templates.json").toPath()),StandardCharsets.UTF_8));
  long total=0,max=0;int n=25;HudClassifier.Result last=null;
  int[] p=new int[480*270];
  for(int i=0;i<n;i++){
   long start=System.nanoTime();Bitmap b=c.frame();
   try{b.getPixels(p,0,480,0,0,480,270);}finally{b.recycle();}
   last=classifier.classify(p);long ms=(System.nanoTime()-start)/1000000;
   if(i>0){total+=ms;max=Math.max(max,ms);}Thread.sleep(50);
  }
  System.out.println(new JSONObject().put("gameVisible",foreground.gameVisible()).put("meanMs",total/(double)(n-1)).put("maxMs",max).put("phase",last.phase).put("confidence",last.confidence).put("city",last.city).put("combat",last.combat).put("menu",last.menu));
 }
}
