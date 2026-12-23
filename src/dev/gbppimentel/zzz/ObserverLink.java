package dev.gbppimentel.zzz;
import android.content.Context;import android.os.*;import java.io.*;import java.nio.file.Files;import org.json.JSONObject;
/** Only fixed commands and app-private feature data cross the firmware boundary. */
final class ObserverLink {
 final Context context;final File watch,output;long lastStart,lastHeartbeat;final long createdAt=System.currentTimeMillis();boolean installed;
 ObserverLink(Context c){context=c;watch=new File(c.getFilesDir(),"observer.watch");output=new File(c.getFilesDir(),"observation.json");}
 private long epoch;
 private boolean suspended=true;
 private JSONObject cached;
 private long cachedEpoch,frameStamp,statusStamp,checkedAt;
 private String cachedAccount="";
 private File handoffFile(){return new File(context.getFilesDir(),"second-screen.pending");}
 // Running native readers may still map these libraries during a quick reopen.
 // Replace each inode atomically, never truncate a library in use.
 void installFile(String name,InputStream input)throws IOException{
  File dst=new File(context.getFilesDir(),name),tmp=new File(dst.getPath()+".install");
  try{
   try(OutputStream out=new FileOutputStream(tmp)){
    byte[] buffer=new byte[65536];int n;
    while((n=input.read(buffer))!=-1)out.write(buffer,0,n);
   }
   if(!tmp.renameTo(dst))throw new IOException("Could Not Prepare Observer");
  }finally{tmp.delete();}
 }
 void prepare()throws Exception{
  if(installed)return;
  new File(context.getFilesDir(),"tessdata").mkdirs();
  new File(context.getFilesDir(),"native").mkdirs();
  for(String name:new String[]{"hud-templates.json","combat-catalog.json","portraits.json","eng.traineddata",
      "native/libjpeg.so","native/libpngx.so","native/libleptonica.so","native/libtesseract.so","observer.jar"}){
   try(InputStream in=context.getAssets().open(name)){installFile(name.equals("eng.traineddata")?"tessdata/"+name:name,in);}
  }
  String start="#!/system/bin/sh\nCLASSPATH=/data/user/0/dev.gbppimentel.zzz/files/observer.jar app_process -Djava.library.path=/data/user/0/dev.gbppimentel.zzz/files/native /system/bin dev.gbppimentel.zzz.GameObserver >/dev/null 2>&1 &\n";
  installFile("observer-start.sh",new ByteArrayInputStream(start.getBytes("UTF-8")));
  String focus="#!/system/bin/sh\nCLASSPATH=/data/user/0/dev.gbppimentel.zzz/files/observer.jar app_process /system/bin dev.gbppimentel.zzz.YouTubeFocus >/dev/null 2>&1 &\n";
  installFile("youtube-focus.sh",new ByteArrayInputStream(focus.getBytes("UTF-8")));
  installed=true;
 }
 synchronized void resume(){cancelFocus();epoch++;suspended=false;lastHeartbeat=0;}
 synchronized void cancelFocus(){
  handoffFile().delete();
  new File(context.getFilesDir(),YouTubeFocus.SESSION).delete();
 }
 synchronized long ticket(){return epoch;}
 synchronized boolean current(long id){return !suspended&&epoch==id;}
 synchronized void handoff(int display,String pkg,java.util.concurrent.Executor worker){
  cancelFocus();
  if(!suspended&&display>0&&YouTubeFocus.YOUTUBE.equals(pkg)){
   stop();
   File session=new File(context.getFilesDir(),YouTubeFocus.SESSION);
   long when=SystemClock.elapsedRealtime();
   try(DataOutputStream out=new DataOutputStream(new FileOutputStream(session))){
    out.writeLong(when);out.writeInt(display);
   }catch(IOException ignored){session.delete();return;}
   worker.execute(()->{
    try{
     prepare();
     try(DataInputStream in=new DataInputStream(new FileInputStream(session))){
      if(in.readLong()!=when||in.readInt()!=display)return;
     }
     launch(true);
    }catch(Exception ignored){/* YouTube stays usable even without the firmware helper. */}
   });
   return;
  }
  if(!suspended&&display>0&&watch.exists()){
   File tmp=new File(context.getFilesDir(),"second-screen.next");
   try{
    try(DataOutputStream out=new DataOutputStream(new FileOutputStream(tmp))){
     out.writeLong(SystemClock.elapsedRealtime());out.writeInt(display);out.writeUTF(pkg);
    }
    tmp.renameTo(handoffFile());
   }catch(IOException ignored){}finally{tmp.delete();}
  }
  stop();
 }
 synchronized void stop(){suspended=true;epoch++;watch.delete();}
 synchronized void disabled(){epoch++;watch.delete();}
 private static void launch(boolean youtube)throws Exception{
  IBinder binder=(IBinder)Class.forName("android.os.ServiceManager").getMethod("getService",String.class).invoke(null,"PServerBinder");
  if(binder==null)throw new IOException("Firmware service unavailable");
  Parcel data=Parcel.obtain(),reply=Parcel.obtain();
  try{
   String command=youtube?"sh /data/user/0/dev.gbppimentel.zzz/files/youtube-focus.sh":"sh /data/user/0/dev.gbppimentel.zzz/files/observer-start.sh";
   data.writeStringArray(new String[]{command,"0"});
   if(!binder.transact(0,data,reply,0))throw new IOException("Observer unavailable");
  }finally{data.recycle();reply.recycle();}
 }
 JSONObject poll(boolean enabled,long id)throws Exception{
  if(!enabled||!current(id))return new JSONObject().put("phase","disabled");
  prepare();
  synchronized(this){
   if(!current(id))return new JSONObject().put("phase","disabled");
   if(!watch.exists())watch.createNewFile();
   if(System.currentTimeMillis()-lastHeartbeat>=1000){lastHeartbeat=System.currentTimeMillis();watch.setLastModified(lastHeartbeat);}
  }
  long modified=output.lastModified();
  long age=modified==0?Long.MAX_VALUE:System.currentTimeMillis()-modified;
  if(age>2500&&System.currentTimeMillis()-lastStart>5000){lastStart=System.currentTimeMillis();launch(false);}
  if(age>3500)return new JSONObject().put("phase","starting");
  // Controller input still polls every 40 ms. Reuse the immutable account
  // snapshot until the frame or routine changes, with a bounded history refresh.
  String account=context.getSharedPreferences("eridu",0).getString("uid","");
  long status=new File(context.getFilesDir(),"daily-status.json").lastModified();
  long now=SystemClock.elapsedRealtime();
  if(cached!=null&&cachedEpoch==id&&modified==frameStamp&&status==statusStamp&&
     account.equals(cachedAccount)&&now-checkedAt<500)return cached;
  JSONObject value=new JSONObject(new String(Files.readAllBytes(output.toPath()),"UTF-8"));if(value.optLong("at")<createdAt||value.optJSONObject("context")!=null&&value.getJSONObject("context").optLong("at")<createdAt)return new JSONObject().put("phase","starting");value.put("automation",DailyRunLink.status(context.getFilesDir()));value.put("weeklyHistory",WeeklyHistory.summary(context.getFilesDir(),account,System.currentTimeMillis()));try{File bosses=new File(context.getFilesDir(),"weekly-bosses.json");if(bosses.exists()&&bosses.length()<16000){JSONObject list=new JSONObject(new String(Files.readAllBytes(bosses.toPath()),"UTF-8"));if(list.optString("uid").equals(account))value.put("weeklyBosses",list.optJSONArray("bosses"));}}catch(Exception ignored){}value.put("dailyHistory",DailyHistory.summary(context.getFilesDir(),account,System.currentTimeMillis()));try{File stages=new File(context.getFilesDir(),"daily-stages.json");if(stages.exists()&&stages.length()<16000)value.put("farmStages",new JSONObject(new String(Files.readAllBytes(stages.toPath()),"UTF-8")).optJSONArray("stages"));}catch(Exception ignored){}
  cached=value;cachedEpoch=id;frameStamp=modified;statusStamp=status;checkedAt=now;cachedAccount=account;
  return value;
 }
}
