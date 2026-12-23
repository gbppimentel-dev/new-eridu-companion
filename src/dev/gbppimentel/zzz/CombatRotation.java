package dev.gbppimentel.zzz;

import java.util.*;

/** One battle, one verified deployment. A sent bumper never establishes the active agent. */
final class CombatRotation {
 static final String CLARET="1611",KOLEDA="1101",RINA="1211";
 static final String SUNNA="1491",ARIA="1501",NANGONG="1511";
 private final CombatSquad squad;
 private final Angels angels;
 CombatRotation(CombatSquad squad){
  this.squad=squad;
  angels=squad==CombatSquad.WEEKLY?null:new Angels();
 }
 static final class Frame {
  long at;String active="";Set<String> team=new HashSet<>();CombatTarget.Signal target;
  boolean skillReady,ultimateReady,chain,squadLost,controls,lowHealth;
  String leftChain="",rightChain="";double health=-1;
 }
 static final class Action {
  final String key,label;final int holdMs,settleMs;final long at;
  Action(String key,int hold,int settle,String label,long at){this.key=key;holdMs=hold;settleMs=settle;this.label=label;this.at=at;}
 }
 private String candidate="",active="",pendingSwapFrom="",supportExit="",lastChainChoices="";
 private String swapButton="R1";
 private int seen,skillSeen,ultimateSeen,ultimateOff,basicStep,claretSkills,swapAttempts;
 private final Set<String> spentUltimates=new HashSet<>();
 private long activeAt,lastFrameAt,notBefore,swapAt,lastSwapTry,lastSupportVisit,lastEnhance,lastChain;
 private boolean established,dodgePending,hurtDodge;
 private final Map<String,Double> health=new HashMap<>();
 private long lastDodge;
 private Action action(String key,int hold,int settle,String label,long now){
  notBefore=now+hold+settle;return new Action(key,hold,settle,label,lastFrameAt);
 }
 static String name(String id){
  switch(id){
   case CLARET:return "Claret"; case KOLEDA:return "Koleda"; case RINA:return "Rina";
   case SUNNA:return "Sunna"; case ARIA:return "Aria"; case NANGONG:return "Nangong Yu";
   default:return "Agent";
  }
 }
 private String chainChoice(Frame f){
  String priority=angels==null?CLARET:ARIA;
  if(priority.equals(f.leftChain)||priority.equals(f.rightChain))return priority;
  if(angels!=null&&(NANGONG.equals(f.leftChain)||NANGONG.equals(f.rightChain)))return NANGONG;
  if(squad.members.contains(f.leftChain))return f.leftChain;
  return squad.members.contains(f.rightChain)?f.rightChain:"";
 }
 Action next(Frame f,long now){
  if(f==null||f.squadLost||f.at<=lastFrameAt||now<f.at||now-f.at>900){candidate="";seen=skillSeen=ultimateSeen=0;return null;}
  if(lastFrameAt>0&&f.at-lastFrameAt>1200){candidate="";seen=skillSeen=ultimateSeen=0;}
  lastFrameAt=f.at;
  // Chain decisions take priority, including over a skill's animation wait.
  if(f.chain){
   if(!squad.matches(f))return null;
   candidate="";seen=skillSeen=ultimateSeen=0;
   String choices=f.leftChain+":"+f.rightChain;
   if(now-lastChain<900||choices.equals(lastChainChoices))return null;
   String target=chainChoice(f);
   if(target.isEmpty()||f.leftChain.equals(f.rightChain))return null;
   String key=target.equals(f.leftChain)?"L1":"R1";
   if(angels!=null)angels.onChain(target,now);
   lastChain=now;lastChainChoices=choices;pendingSwapFrom="";supportExit="";
   return action(key,140,550,"Chain Attack · "+name(target),now);
  }
  lastChainChoices="";
  if(!f.controls||!squad.matches(f)||!squad.members.contains(f.active)){
   candidate="";seen=skillSeen=ultimateSeen=0;return null;
  }
  if(!f.active.equals(candidate)){candidate=f.active;seen=1;skillSeen=ultimateSeen=0;}
  else seen++;
  if(seen<2)return null;
  if(!f.active.equals(active)||angels!=null&&angels.chainArrived(f.active,now)){
   if(angels!=null)angels.onArrival(f.active,now);
   active=f.active;activeAt=now;dodgePending=hurtDodge=false;skillSeen=ultimateSeen=ultimateOff=basicStep=0;
   if(CLARET.equals(active))lastSupportVisit=now;
   // A swap is acknowledged only by a new portrait, never by the sent input.
   if(!active.equals(pendingSwapFrom))pendingSwapFrom="";
   if(!active.equals(supportExit))supportExit="";
  }
  if(f.health>=0){Double before=health.put(active,f.health);if((CLARET.equals(active)||ARIA.equals(active))&&before!=null&&before-f.health>.05)hurtDodge=true;}
  skillSeen=f.skillReady?skillSeen+1:0;
  ultimateSeen=f.ultimateReady?ultimateSeen+1:0;
  ultimateOff=f.ultimateReady?0:ultimateOff+1;
  if(ultimateOff>=2)spentUltimates.remove(active);
  if(!established){lastSupportVisit=now;established=true;}
  if(now<notBefore)return null;
  if(!pendingSwapFrom.isEmpty()){
   // A swap can be swallowed during an EX/impact animation. Retry only while
   // fresh, repeated portraits still prove the original agent is on field.
   if(active.equals(pendingSwapFrom)&&seen>=3&&swapAttempts<3&&now-lastSwapTry>=1800){swapAttempts++;lastSwapTry=now;return action(swapButton,140,650,"Retry Confirmed Agent Swap",now);}
   return null;
  }
  if(angels!=null)return angels.next(f,now);
  if(active.equals(supportExit))return swap(now,"Quick Swap After "+name(active)+" EX");
  if(ultimateSeen>=2&&!spentUltimates.contains(active)){
   spentUltimates.add(active);
   ultimateSeen=0;
   return action("R2",140,2400,name(active)+" · Ultimate",now);
  }
  if(RINA.equals(active)){
   if(now-activeAt<500||seen<4)return null;
   if(skillSeen>=2){
    supportExit=active;skillSeen=0;
    return action("Y",1150,350,"Rina · Held EX",now);
   }
   return swap(now,"Rina · Return To Damage Rotation");
  }
  if(KOLEDA.equals(active)){
   if(now-activeAt<500||seen<4)return null;
   if(skillSeen>=2){
    supportExit=active;skillSeen=0;
    return action("Y",160,750,"Koleda · EX",now);
   }
   return swap(now,"Koleda · Return To Damage Rotation");
  }
  if(seen<3)return null;
  if(dodgePending||hurtDodge&&now-lastDodge>=850||f.lowHealth&&now-lastDodge>=1700){dodgePending=hurtDodge=false;lastDodge=now;return action("A",120,180,"Claret · Defensive Dodge",now);}
  if(skillSeen>=2&&now-lastEnhance>=6500&&basicStep==0){
   lastEnhance=now;skillSeen=0;
   if(claretSkills++%2==1){return action("Y",1550,350,"Claret · Held EX Follow-Up",now);}
   return action("Y",160,350,"Claret · Crimson Inscription",now);
  }
  if(now-lastSupportVisit>=16000&&basicStep==0){lastSupportVisit=now;return swap(now,"Refresh Support Skills");}
  // Her enhanced basic has three stages; hold the third instead of scattering holds.
  int hit=basicStep++%3;
  if(hit==2){basicStep=0;dodgePending=true;return action("X",1450,350,"Claret · Held Basic Finisher",now);}
  return action("X",110,hit==0?330:420,"Claret · Basic Combo "+(hit+1)+" / 3",now);
 }
 private Action swap(long now,String label){return swap(now,"R1",label);}
 private Action swap(long now,String bumper,String label){
  pendingSwapFrom=active;swapButton=bumper;swapAt=lastSwapTry=now;swapAttempts=1;supportExit="";
  return action(bumper,140,650,label,now);
 }
 boolean swapUnconfirmed(long now){return !pendingSwapFrom.isEmpty()&&now-swapAt>9000||angels!=null&&angels.redirects>=3;}

 /** Fandom Power and Downbeats aren't exposed as numbers in the observed HUD.
  * Bound follow-ups to observed entries, skill windows and the current agent. */
 private final class Angels {
  private String chainTarget="",destination="";
  private long chainUntil,refreshSunnaAt,visitNangongAt,assistUntil,burstUntil,exAfter;
  private int stomps,charges,redirects;
  private boolean leaveSunna,leaveNangong,redirect;

  void onChain(String target,long now){
   chainTarget=target;chainUntil=now+6000;destination="";assistUntil=0;
   stomps=charges=0;leaveSunna=leaveNangong=redirect=false;
  }
  boolean chainArrived(String agent,long now){return agent.equals(chainTarget)&&now<=chainUntil;}
  void onArrival(String agent,long now){
   boolean chained=chainArrived(agent,now);
   redirect=ARIA.equals(destination)&&!ARIA.equals(agent)&&!chained;
   if(redirect)redirects++;
   if(ARIA.equals(agent))redirects=0;
   destination="";stomps=charges=0;leaveSunna=leaveNangong=false;
   if(visitNangongAt==0)visitNangongAt=now+7000;
   if(ARIA.equals(agent)){
    if(chained)burst(2,now);
    else if(now<assistUntil)burst(1,now);
   }else if(chained&&NANGONG.equals(agent))charge(now);
   else if(chained&&SUNNA.equals(agent)){leaveSunna=true;assistUntil=now+4000;}
   if(chained||now>chainUntil)chainTarget="";
   if(!SUNNA.equals(agent))assistUntil=0;
  }
  private void burst(int count,long now){
   stomps=count;burstUntil=now+3000+count*1800L;basicStep=0;
  }
  private void charge(long now){
   charges=2;burstUntil=now+5800;leaveNangong=true;
  }
  private Action to(String target,long now){
   destination=target;
   return swap(now,squad.bumper(active,target),name(active)+" → "+name(target));
  }
  Action next(Frame f,long now){
   // A Quick Assist can override the normal bumper target. Wait for that
   // prompt to clear before trying the verified route from the actual portrait.
   if(redirect)return now-activeAt>=1500?to(ARIA,now):null;
   if(seen<3)return null;
   if(now>burstUntil)stomps=charges=0;
   if(ultimateSeen>=2&&!spentUltimates.contains(active)){
    spentUltimates.add(active);ultimateSeen=0;
    if(ARIA.equals(active))burst(3,now);
    else if(NANGONG.equals(active))charge(now);
    else{leaveSunna=true;assistUntil=now+6200;}
    return action("R2",140,2300,name(active)+" · Ultimate",now);
   }
   if(SUNNA.equals(active)){
    if(leaveSunna)return to(ARIA,now);
    if(now-activeAt<500||seen<4)return null;
    if(skillSeen>=2){
     // Keep Y down through Bubblegum Barrage for the free Photography follow-up.
     leaveSunna=true;refreshSunnaAt=now+33000;assistUntil=now+5500;
     return action("Y",1450,320,"Sunna · Held EX · Ether Veil",now);
    }
    refreshSunnaAt=now+11000;
    return to(ARIA,now);
   }
   if(NANGONG.equals(active)){
    if(charges>0){
     charges--;
     return action("X",1050,270,"Nangong Yu · Charged Basic",now);
    }
    if(leaveNangong){
     visitNangongAt=now+15500;
     assistUntil=now+3200;
     return to(ARIA,now);
    }
    if(now-activeAt<450||seen<4)return null;
    charge(now);
    if(skillSeen>=2)return action("Y",160,460,"Nangong Yu · EX Stun",now);
    // A first charged Basic can still build Daze without an EX.
    return action("X",850,220,"Nangong Yu · Charging",now);
   }
   if(hurtDodge&&now-lastDodge>=900||f.lowHealth&&now-lastDodge>=2100){
    hurtDodge=false;lastDodge=now;return action("A",120,180,"Aria · Defensive Dodge",now);
   }
   if(stomps>0){
    stomps--;
    return action("X",1050,250,"Aria · Perfect Pitch",now);
   }
   // Refresh buffs between combos. A ready icon is required before an EX.
   if(basicStep==0){
    if(now>=refreshSunnaAt)return to(SUNNA,now);
    if(now>=visitNangongAt)return to(NANGONG,now);
    if(skillSeen>=2&&now>=exAfter){
     exAfter=now+4200;burst(1,now);
     return action("Y",160,520,"Aria · Fall Into Delusion",now);
    }
   }
   if(basicStep<4)return action("X",120,325,"Aria · Sweet Melody "+(++basicStep)+" / 4",now);
   // After the fourth basic even the ordinary Special can generate Fandom Power.
   burst(1,now);
   return action("Y",150,360,"Aria · No Ice Follow-Up",now);
  }
 }
}
