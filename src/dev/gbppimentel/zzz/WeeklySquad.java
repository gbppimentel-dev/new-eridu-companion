package dev.gbppimentel.zzz;
import java.io.IOException;import java.util.*;
/** Select an existing preset, then verify the actual three deployment labels. */
final class WeeklySquad {
 static DailyScreen angels(DailyAutomation a)throws Exception{
  DailyScreen f=squad(a);
  if(f.weekly.farmSquadReady)return f;
  a.publish("running","Finding Angels");
  a.press("X");
  PresetGrid grid=new PresetGrid();
  long until=System.currentTimeMillis()+DailyPolicy.SCREEN_LIMIT_MS;
  while(System.currentTimeMillis()<until){
   f=a.screen(false);
   PresetGrid.Frame view=f.weekly==null?null:f.weekly.grid;
   String key=grid.observe(view);
   if("STOP".equals(key))break;
   if("WAIT".equals(key)){
    a.publish("waiting","Checking The Angels Preset");
    Thread.sleep(350);continue;
   }
   if(System.currentTimeMillis()-f.at>8000)throw new IOException("Preset Selection Expired. No Deployment Sent.");
   String progress="Preset Row "+(view.row+1)+" · "+(view.column==0?"Left":"Right")+" · "+key;
   a.diagnostic("angels_preset","running",progress);
   if("A".equals(key)){
    a.press("A");
    DailyScreen result=squad(a);
    if(!result.weekly.farmSquadReady)
     throw new IOException("Check Sunna, Aria And Nangong Yu In Angels. No Deployment Sent.");
    a.completed.put("Angels Verified");
    return result;
   }
   a.movePreset(key,progress);
  }
  throw new IOException("Could Not Confirm The Full Angels Preset. No Deployment Sent.");
 }

 // Weekly bosses keep their independent Koleda, Rina and Claret requirement.
 static DailyScreen ensure(DailyAutomation a)throws Exception{
  DailyScreen f=squad(a);
  if(f.weekly.squadReady)return f;
  f=first(a);
  Set<String> seen=new HashSet<>();
  for(int i=0;i<40;i++){
   WeeklyScreen w=f.weekly;
   String name=w.presetName;
   if(!seen.add(name+"|"+w.presetColumn+"|"+w.presetTop/40+"|"+w.presetFull))break;
   if(w.presetFull){
    a.press("A");f=squad(a);
    if(f.weekly.squadReady){
     a.history.put("preferredSquadPreset",name);
     WeeklyHistory.save(a.dir,a.uid,a.history);
     a.completed.put("Koleda → Rina → Claret Verified");
     return f;
    }
    f=first(a);
    for(int row=0;row<i/2;row++){a.press("DOWN");f=presets(a);}
    if(i%2==1){a.press("RIGHT");f=presets(a);}
   }
   if(f.weekly.presetColumn==0)a.press("RIGHT");
   else{a.press("LEFT");presets(a);a.press("DOWN");}
   f=presets(a);
  }
  throw new IOException("No Saved Koleda → Rina → Claret Preset Was Verified. No Deployment Sent.");
 }
 private static DailyScreen squad(DailyAutomation a)throws Exception{
  return a.waitFor("Squad Labels",s->s.weekly!=null&&s.weekly.squad);
 }
 private static DailyScreen first(DailyAutomation a)throws Exception{
  a.press("X");DailyScreen f=presets(a);
  if(f.weekly.presetColumn==1){a.press("LEFT");f=presets(a);}
  return f;
 }
 private static DailyScreen presets(DailyAutomation a)throws Exception{return a.waitFor("Focused Squad Preset",s->s.weekly!=null&&s.weekly.presets&&s.weekly.presetColumn>=0);}
}
