package dev.gbppimentel.zzz;
import java.io.*;import java.nio.file.Files;import org.json.*;
/** Bounded allowlisted evidence. No screenshots, raw OCR, UID, URLs or credentials. */
final class RoutineDiagnostics {
 static final int LIMIT=131072;
 static String safe(String value){if(value==null)return "";String s=value.replaceAll("https?://[^ ]+","[link]").replaceAll("(?<![0-9])[0-9]{8,12}(?![0-9])","[redacted]");return s.substring(0,Math.min(200,s.length()));}
 static JSONObject allowed(JSONObject source,String[] keys)throws Exception{JSONObject out=new JSONObject();for(String key:keys){Object v=source.opt(key);if(v instanceof String)v=safe((String)v);if(v instanceof String||v instanceof Number||v instanceof Boolean)out.put(key,v);}return out;}
 static synchronized void record(File dir,JSONObject event){try{
  JSONObject e=allowed(event,new String[]{"at","run","event","action","state","step","message","battles","batterySpent","reserveUsed"});JSONObject screen=event.optJSONObject("screen");if(screen!=null)e.put("screen",allowed(screen,new String[]{"phase","journal","tab","world","cityControls","gameMenu","receiptTitle","receiptConfirm","batteryLabel","coffeeReceipt","obtainedBattery","backupAmount","storeConfirm","templeTab","controls","squadConfirmed","activeAgent","frameAgeMs","targetVisible","targetX","targetFill","targetAimable","targetCue"}));
  byte[] line=(e.toString()+"\n").getBytes("UTF-8");if(line.length>8192)return;
  File file=new File(dir,"routine-diagnostics.jsonl"),previous=new File(dir,"routine-diagnostics.previous.jsonl");
  if(file.length()+line.length>LIMIT)Files.move(file.toPath(),previous.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);
  try(FileOutputStream out=new FileOutputStream(file,true)){out.write(line);}file.setReadable(true,false);
 }catch(Exception ignored){} }
}
