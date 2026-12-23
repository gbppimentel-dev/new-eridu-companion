package dev.gbppimentel.zzz;

import java.nio.file.Files;
import java.nio.file.Path;
import org.json.JSONObject;
import dev.gbppimentel.zzz.MemoryJournal.Event;
import dev.gbppimentel.zzz.MemoryJournal.Surface;

public final class MemoryJournalTest {
 static int count;
 static void check(boolean value){if(!value)throw new AssertionError("Memory diagnostic "+count);count++;}
 static void update(MemoryJournal.Session s,Event e){s.apply(e,Surface.COMPANION,1000,500);}
 public static void main(String[] args)throws Exception{
  MemoryJournal.Session s=new MemoryJournal.Session();
  check(!s.sampling());
  update(s,Event.VISIBLE);check(!s.sampling());
  update(s,Event.RESUME);check(!s.sampling());
  update(s,Event.VISIBLE);check(s.sampling());
  check(!s.apply(Event.VISIBLE,Surface.COMPANION,1000,500));
  update(s,Event.HIDDEN);check(!s.sampling());
  update(s,Event.VISIBLE);update(s,Event.PAUSE);check(!s.sampling());
  check(!s.apply(Event.HANDOFF,Surface.OTHER,1000,500));
  update(s,Event.RESUME);
  s.apply(Event.HANDOFF,Surface.YOUTUBE,1000,500);
  update(s,Event.PAUSE);update(s,Event.HIDDEN);
  check(s.sampling()&&s.surface==Surface.YOUTUBE&&s.handoffAt==1000);
  check(s.endReason(500+MemoryJournal.MAX_HANDOFF_MS-1,true)==null);
  check(s.endReason(500+MemoryJournal.MAX_HANDOFF_MS,true)==Event.EXPIRED);
  check(s.endReason(501,false)==Event.DISPLAY_OFF);
  for(Event e:new Event[]{Event.EXPIRED,Event.DISPLAY_OFF,Event.STOP,Event.RESUME,Event.CLOSE}){
   update(s,e);check(!s.sampling()&&s.handoffAt==0&&s.surface==Surface.COMPANION);
   update(s,Event.RESUME);s.apply(Event.HANDOFF,Surface.OTHER,1000,500);update(s,Event.PAUSE);
  }
  Path dir=Files.createTempDirectory("memory-journal-");
  Path file=dir.resolve("memory-diagnostics.jsonl"),old=dir.resolve("memory-diagnostics.previous.jsonl");
  try{
   MemoryJournal.write(dir.toFile(),2000,Event.TRIM,s,15,120,140,true,60,256,71);
   JSONObject row=new JSONObject(Files.readString(file));
   check(row.getString("source").equals("other")&&row.getLong("handoffAt")==1000);
   check(row.getString("event").equals("trim")&&row.getInt("level")==15&&row.getBoolean("low"));
   check(row.getInt("availMiB")==120&&row.getInt("thresholdMiB")==140&&row.getInt("swapFreeMiB")==71);
   check(row.getInt("heapMiB")==60&&row.getInt("maxHeapMiB")==256&&row.length()==11);
   MemoryJournal.write(dir.toFile(),3000,Event.LOW_MEMORY,s,-1,-1,-1,false,61,256,-1);
   row=new JSONObject(Files.readAllLines(file).get(1));
   check(row.getString("event").equals("low_memory")&&!row.has("level")&&!row.has("low")&&!row.has("swapFreeMiB"));
   for(int i=0;i<4500;i++)MemoryJournal.write(dir.toFile(),4000+i,Event.SAMPLE,s,0,2300,900,false,62,256,510);
   check(Files.size(file)<=MemoryJournal.LIMIT&&Files.size(old)<=MemoryJournal.LIMIT);
   check(new JSONObject(Files.readAllLines(old).get(0)).getLong("at")>4000);
   java.util.List<String> lines=Files.readAllLines(file);
   check(new JSONObject(lines.get(lines.size()-1)).getLong("at")==8499);
  }finally{
   Files.deleteIfExists(file);Files.deleteIfExists(old);Files.deleteIfExists(dir);
  }
  System.out.println(count+" memory sampling, privacy and rotation checks passed");
 }
}
