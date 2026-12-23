package dev.gbppimentel.zzz;
import org.json.*;import java.io.*;import java.nio.file.Files;
/** App-owned fixed start/stop requests; no arbitrary macro or shell input. */
final class DailyRunLink {
 static boolean starts(String action){
  return "start".equals(action)||"scan".equals(action)||"weekly".equals(action)||"weekly-scan".equals(action)
      ||"discs".equals(action)||"arcade".equals(action);
 }
 static boolean fresh(JSONObject command,long now){
  long age=now-command.optLong("issuedAt");
  return starts(command.optString("action"))&&!command.optString("id").isEmpty()&&age>=0&&age<10000;
 }
 static int arcadeRounds(JSONObject plan)throws IOException{
  Object scoreRun=plan.opt("scoreRun");
  if(plan.has("scoreRun")&&!(scoreRun instanceof Boolean))throw new IOException("Invalid Snake Duel Mode");
  Object count=plan.opt("rounds");
  if(count instanceof Integer||count instanceof Long||count instanceof Double){
   double n=((Number)count).doubleValue();
   if(Boolean.TRUE.equals(scoreRun)&&n!=1)throw new IOException("High Score Requires One Round");
   if(n==1||n==5||n==10)return (int)n;
  }
  throw new IOException("Choose 1, 5 Or 10 Rounds");
 }
 private static JSONObject read(File file)throws Exception{
  if(!file.isFile()||file.length()>16384)return new JSONObject();
  return new JSONObject(new String(Files.readAllBytes(file.toPath()),"UTF-8"));
 }
 // The helper polls commands every 200 ms. Reserve the slot immediately, even
 // while it is setting up the controller and has yet to post a running status.
 static boolean busy(File directory)throws Exception{
  JSONObject job=status(directory);
  if(job.optBoolean("running"))return true;
  File pending=new File(directory,"daily-command.json");
  // Old requests can predate this installation and be owned by a different
  // observer process. Their ten-second acceptance window has already closed.
  if(System.currentTimeMillis()-pending.lastModified()>10500)return false;
  if(!pending.canRead())return true;
  JSONObject command=read(pending);
  return fresh(command,System.currentTimeMillis())&&!command.optString("id").equals(job.optString("id"));
 }
 static boolean current(File directory,String id,String action)throws Exception{
  JSONObject command=read(new File(directory,"daily-command.json"));
  return !id.isEmpty()&&id.equals(command.optString("id"))&&action.equals(command.optString("action"));
 }
 static synchronized String request(File directory,String action,String uid,String options)throws Exception{
  boolean stop="stop".equals(action);
  if(!stop&&!starts(action))return "";
  if(!stop&&busy(directory))throw new IOException("A Routine Is Already Running");
  if(!stop&&options.length()>4096)throw new IOException("Plan Too Large");
  JSONObject plan=stop?new JSONObject():new JSONObject(options),clean=new JSONObject();
  if("arcade".equals(action)){
   clean.put("rounds",arcadeRounds(plan));
   if(plan.has("scoreRun"))clean.put("scoreRun",plan.getBoolean("scoreRun"));
  }
  else if(action.startsWith("weekly")){clean.put("bosses",plan.optBoolean("bosses",false));String boss=plan.optString("boss");if(!boss.isEmpty()&&!WeeklyPolicy.bossName(boss))throw new IOException("Invalid Weekly Boss");clean.put("boss",boss);}
  else if("start".equals(action)){for(String key:new String[]{"coffee","draw","store","reserve"})clean.put(key,plan.optBoolean(key,true));clean.put("target",plan.optString("target","dennies"));clean.put("farmOnly",plan.optBoolean("farmOnly",false));clean.put("category",plan.optString("category","Basic Material"));clean.put("stage",plan.optString("stage",""));}
  JSONObject command=new JSONObject().put("id",java.util.UUID.randomUUID().toString()).put("action",action).put("issuedAt",System.currentTimeMillis()).put("uid",uid).put("battery",action.equals("start")&&plan.optBoolean("battery",true)).put("plan",clean);
  File next=new File(directory,"daily-command.next"),target=new File(directory,"daily-command.json");
  try(FileOutputStream out=new FileOutputStream(next)){out.write(command.toString().getBytes("UTF-8"));}if(!next.renameTo(target))throw new IOException("Cannot queue daily request");
  return command.getString("id");
 }
 static JSONObject status(File directory){try{JSONObject j=read(new File(directory,"daily-status.json"));if(j.optBoolean("running")&&System.currentTimeMillis()-j.optLong("at")>10000){j.put("running",false).put("state","interrupted").put("message","arcade".equals(j.optString("action"))?"Snake Duel Interrupted · Check The Game":"Routine Interrupted. Return To The City Before Starting Again.");}return j;}catch(Exception ignored){return new JSONObject();}}
}
