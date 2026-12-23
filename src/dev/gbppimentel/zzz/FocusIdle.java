package dev.gbppimentel.zzz;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A filtered InputDispatcher and keyboard snapshot, with no key codes or coordinates. */
final class FocusIdle {
 private static final long RETRY=1000, QUIET_MS=FocusSession.IDLE_MS;
 private static final Pattern IME=Pattern.compile("(?:^|\\s)(mInputShown|mShowRequested)=([^\\s]+)");
 private static final Pattern FOCUS=Pattern.compile("FocusedDisplayId:\\s*(-?\\d+)");
 private static final Pattern WINDOW=Pattern.compile("displayId=(\\d+),\\s*name='(?:[a-fA-F0-9]+\\s+)?([A-Za-z0-9_.]+)/[^']+'");
 private static final Pattern QUEUE=Pattern.compile("RecentQueue:\\s*(?:length=(\\d+)|<empty>)");
 private static final Pattern EVENT=Pattern.compile("(?:(MotionEvent|KeyEvent)|FocusEvent(?:\\(hasFocus=(?:true|false)\\))?|DeviceResetEvent\\(deviceId=\\d+\\), policyFlags=0x[0-9a-fA-F]+),\\s*age=(\\d+)ms");

 /** Zero permits a focus check. A negative value means the lower screen lost focus. */
 static long delay(String snapshot,int display){
  if(display<=0||snapshot==null||snapshot.length()>16384)return RETRY;
  boolean inputHidden=false,requestClear=false,focused=false,game=false,youtube=false;
  boolean inWindows=false,touchIdle=false,queueRead=false,inboundClear=false;
  int remaining=-1;
  long quiet=QUIET_MS;
  try{
   for(String raw:snapshot.split("\n")){
    String line=raw.trim();
    if(line.isEmpty())continue;
    if(inWindows){
     if(line.equals("FocusRequests:")){
      if(!game||!youtube)return RETRY;
      inWindows=false;
      continue;
     }
     Matcher window=WINDOW.matcher(line);
     if(!window.matches())return RETRY;
     int id=Integer.parseInt(window.group(1));
     String pkg=window.group(2);
     if(id==0&&!game&&pkg.equals("com.HoYoverse.Nap"))game=true;
     else if(id==display&&!youtube&&pkg.equals("com.google.android.youtube"))youtube=true;
     else return RETRY;
    }else if(remaining>0){
     Matcher event=EVENT.matcher(line);
     if(!event.matches())return RETRY;
     if(event.group(1)!=null)quiet=Math.min(quiet,Long.parseLong(event.group(2)));
     remaining--;
    }else if(remaining==0){
     if(!line.equals("PendingEvent: <none>"))return RETRY;
     remaining=-1;
     queueRead=true;
    }else if(line.startsWith("FocusedDisplayId:")){
     Matcher focus=FOCUS.matcher(line);
     if(focused||!focus.matches())return RETRY;
     if(Integer.parseInt(focus.group(1))!=display)return -1;
     focused=true;
    }else if(line.equals("FocusedWindows:")){
     if(game||youtube)return RETRY;
     inWindows=true;
    }else if(line.startsWith("TouchStates:")){
     if(touchIdle||!line.equals("TouchStates: <no displays touched>"))return RETRY;
     touchIdle=true;
    }else if(line.startsWith("RecentQueue:")){
     Matcher queue=QUEUE.matcher(line);
     if(queueRead||!queue.matches())return RETRY;
     remaining=queue.group(1)==null?0:Integer.parseInt(queue.group(1));
    }else if(line.equals("InboundQueue: <empty>")){
     if(!queueRead||inboundClear)return RETRY;
     inboundClear=true;
    }else{
     Matcher ime=IME.matcher(line);
     if(!ime.find())return RETRY;
     do{
      if(!ime.group(2).equals("false"))return RETRY;
      if(ime.group(1).equals("mInputShown"))inputHidden=true;
      else requestClear=true;
     }while(ime.find());
    }
   }
  }catch(NumberFormatException malformed){return RETRY;}
  if(!inputHidden||!requestClear||!focused||!game||!youtube||inWindows||!touchIdle||!inboundClear)return RETRY;
  return QUIET_MS-quiet;
 }
}
