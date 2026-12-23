package dev.gbppimentel.zzz;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import org.json.JSONObject;

/** Bounded local diagnostics. No package names, account, process IDs or screen content. */
final class MemoryJournal {
 static final int LIMIT=256*1024;
 static final long MAX_HANDOFF_MS=3*60*60*1000L;
 enum Surface { COMPANION, YOUTUBE, OTHER }
 enum Event { RESUME, VISIBLE, HIDDEN, HANDOFF, PAUSE, STOP, CLOSE, DISPLAY_OFF, EXPIRED, TRIM, LOW_MEMORY, SAMPLE }

 // Owned by the sampler thread. The monotonic clock bounds a handoff even
 // across clock adjustments, while the wall clock lets us match Android logs.
 static final class Session {
  Surface surface=Surface.COMPANION;
  private boolean resumed,visible;
  private long started;
  long handoffAt;
  boolean sampling(){return surface!=Surface.COMPANION||resumed&&visible;}
  Event endReason(long elapsed,boolean displayOn){
   if(!displayOn)return Event.DISPLAY_OFF;
   return surface!=Surface.COMPANION&&elapsed-started>=MAX_HANDOFF_MS?Event.EXPIRED:null;
  }
  boolean apply(Event event,Surface target,long at,long elapsed){
   switch(event){
    case HANDOFF:
     if(!resumed||target==Surface.COMPANION)return false;
     surface=target;handoffAt=at;started=elapsed;visible=false;break;
    case VISIBLE:case HIDDEN:
     if(!resumed||surface!=Surface.COMPANION||visible==(event==Event.VISIBLE))return false;
     visible=event==Event.VISIBLE;break;
    case PAUSE:
     resumed=visible=false;break;
    case STOP:case CLOSE:case DISPLAY_OFF:case EXPIRED:case RESUME:
     resumed=event==Event.RESUME;visible=false;
     surface=Surface.COMPANION;handoffAt=0;break;
    default:break;
   }
   return true;
  }
 }

 // Synchronize across an old and a newly created Activity during recreation.
 static synchronized void write(File dir,long at,Event event,Session session,int level,
                               long available,long threshold,boolean low,long heap,long heapLimit,long swapFree){
  try{
   JSONObject row=new JSONObject().put("at",at).put("event",event.name().toLowerCase(Locale.ROOT))
     .put("source",session.surface.name().toLowerCase(Locale.ROOT));
   if(session.handoffAt>0)row.put("handoffAt",session.handoffAt);
   if(event==Event.TRIM)row.put("level",level);
   if(available>=0)row.put("availMiB",available).put("thresholdMiB",threshold).put("low",low);
   row.put("heapMiB",heap).put("maxHeapMiB",heapLimit);
   if(swapFree>=0)row.put("swapFreeMiB",swapFree);
   byte[] line=(row.toString()+"\n").getBytes(StandardCharsets.UTF_8);
   File file=new File(dir,"memory-diagnostics.jsonl");
   if(file.length()+line.length>LIMIT){
    File previous=new File(dir,"memory-diagnostics.previous.jsonl");
    Files.move(file.toPath(),previous.toPath(),StandardCopyOption.REPLACE_EXISTING);
   }
   if(!file.exists()){
    if(!file.createNewFile())return;
    file.setReadable(false,false);file.setReadable(true,true);
    file.setWritable(false,false);file.setWritable(true,true);
   }
   try(FileOutputStream out=new FileOutputStream(file,true)){out.write(line);}
  }catch(Exception ignored){} // Diagnostics must not interrupt the game or companion.
 }
}
