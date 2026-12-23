package dev.gbppimentel.zzz;

import java.util.*;

/** Verified deployment order follows a single stage, including its consecutive repeats. */
enum CombatSquad {
 WEEKLY(CombatRotation.KOLEDA,CombatRotation.RINA,CombatRotation.CLARET),
 ANGELS(CombatRotation.SUNNA,CombatRotation.ARIA,CombatRotation.NANGONG),
 ANGELS_REVERSE(CombatRotation.SUNNA,CombatRotation.NANGONG,CombatRotation.ARIA);

 final List<String> order;
 final Set<String> members;
 CombatSquad(String... ids){
  order=Collections.unmodifiableList(Arrays.asList(ids));
  members=Collections.unmodifiableSet(new HashSet<>(order));
 }
 static CombatSquad farming(boolean ariaAfterSunna){return ariaAfterSunna?ANGELS:ANGELS_REVERSE;}
 boolean matches(CombatRotation.Frame frame){return frame!=null&&!frame.squadLost&&members.equals(frame.team);}
 boolean battleObserved(CombatRotation.Frame frame){return matches(frame)&&(frame.controls||frame.chain);}
 String bumper(String from,String to){
  int i=order.indexOf(from),j=order.indexOf(to);
  if(i<0||j<0||i==j)throw new IllegalArgumentException("Unknown Agent Swap");
  return (i+1)%3==j?"R1":"L1";
 }

 /** Never transfer the staging screen's verification or a previous battle's HUD to a new fight. */
 static final class Tracker {
  final CombatSquad required;
  private int completeFrames;
  private boolean confirmed;
  private long missingSince=-1;
  Tracker(CombatSquad required){this.required=required;}
  void observe(CombatRotation.Frame frame,Set<String> current){
   boolean complete=required.members.equals(current);
   boolean foreign=!required.members.containsAll(current);
   if(complete){
    if(++completeFrames>=2)confirmed=true;
   }else{
    completeFrames=0;
    if(foreign)confirmed=false;
   }
   // A partial first read must not leave an unknown arena waiting for the
   // entire battle timeout. Give initial portrait acquisition extra time.
   if(frame.controls&&!(complete&&confirmed)&&(confirmed||!current.isEmpty()||missingSince>=0)){
    if(missingSince<0)missingSince=frame.at;
    frame.squadLost=frame.at-missingSince>=(confirmed||foreign?4000:12000);
   }else missingSince=-1;
   if(confirmed&&!frame.squadLost)frame.team.addAll(required.members);
  }
 }
}
