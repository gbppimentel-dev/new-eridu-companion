package dev.gbppimentel.zzz;

import java.util.*;
import java.nio.file.*;
import org.json.*;
import static dev.gbppimentel.zzz.CombatRotation.*;

/** Synthetic HUD samples only. No controller or network access. */
public final class AngelsRotationTest {
 static int checks;
 static void check(boolean value,String reason){checks++;if(!value)throw new AssertionError(reason);}
 static final class Fight {
  final CombatRotation rotation;
  final CombatSquad squad;
  String agent;
  long now=100000;
  boolean ex,ultimate;
  Fight(CombatSquad s,String start){squad=s;agent=start;rotation=new CombatRotation(s);}
  Frame frame(){
   Frame f=new Frame();f.at=now;f.team.addAll(squad.members);f.controls=true;f.active=agent;
   f.skillReady=ex;f.ultimateReady=ultimate;
   return f;
  }
  Action next(){
   for(int i=0;i<55;i++){
    now+=160;
    Action a=rotation.next(frame(),now);
    if(a!=null){now+=a.holdMs;return a;}
   }
   throw new AssertionError("No action for "+agent+" at "+now);
  }
  Action expect(String key){
   Action a=next();check(a.key.equals(key),"Expected "+key+" for "+agent+" but got "+a.label);return a;
  }
  Action chain(String left,String right){
   now+=300;Frame f=frame();f.chain=true;f.controls=false;f.leftChain=left;f.rightChain=right;
   return rotation.next(f,now);
  }
  void swap(String target){
   expect(squad.bumper(agent,target));agent=target;
  }
 }
 static void observedTeams(){
  CombatSquad.Tracker tracker=new CombatSquad.Tracker(CombatSquad.ANGELS);
  Fight fight=new Fight(CombatSquad.ANGELS,SUNNA);
  CombatSquad.Tracker partial=new CombatSquad.Tracker(CombatSquad.ANGELS);
  for(int i=0;i<=12;i++){
   Frame frame=fight.frame();frame.team.clear();frame.at+=1000L*i;
   partial.observe(frame,i%3==1?CombatSquad.ANGELS.members:Set.of(SUNNA,ARIA));
   check(frame.squadLost==(i==12)&&frame.team.isEmpty(),"Bounded wait on initial partial HUD");
  }
  Frame evidence=fight.frame();evidence.controls=false;
  check(!fight.squad.battleObserved(evidence),"Phase alone cannot count a fight");
  check(!CombatRecovery.canPause(evidence,evidence.at),"No pause on a hidden HUD");
  evidence.chain=true;
  check(fight.squad.battleObserved(evidence),"Confirmed team with chain counts");
  check(!CombatSquad.WEEKLY.battleObserved(evidence),"Chain with incorrect team cannot authorize a repeat");
  evidence.chain=false;evidence.controls=true;
  check(CombatRecovery.canPause(evidence,evidence.at+500),"Fresh combat can request a pause");
  check(!CombatRecovery.canPause(evidence,evidence.at+901),"No pause from stale evidence");
  evidence.chain=true;check(!CombatRecovery.canPause(evidence,evidence.at),"No pause during a chain");
  evidence.chain=false;
  check(fight.squad.battleObserved(evidence),"Confirmed team with controls counts");
  Fight lag=new Fight(CombatSquad.ANGELS,SUNNA);
  Action fromFrame=null;
  for(int i=0;i<6&&fromFrame==null;i++){
   lag.now+=300;Frame frame=lag.frame();
   fromFrame=lag.rotation.next(frame,lag.now+700);
  }
  check(fromFrame!=null&&fromFrame.at==lag.now,"Preflight retains capture timestamp");
  for(int i=0;i<5;i++){
   Frame f=fight.frame();f.team.clear();f.at+=i*200;
   tracker.observe(f,i==2?CombatSquad.WEEKLY.members:CombatSquad.ANGELS.members);
   check(CombatSquad.ANGELS.matches(f)==(i==1||i==4),"Two fresh confirmations after mismatch");
  }
  for(int i=0;i<=4;i++){
   Frame f=fight.frame();f.at+=1000L*(i+1);f.team.clear();tracker.observe(f,Set.of(ARIA,SUNNA));
   check(f.squadLost==(i==4),"Short portrait dropout vs prolonged loss");
  }
  CombatRecovery recovery=new CombatRecovery(CombatSquad.ANGELS);
  Frame f=fight.frame();check(recovery.next(f,f.at).run,"Farm watch recognizes the Angels");
  f.at+=4000;check(!recovery.next(f,f.at).key.isEmpty(),"Target recovery works for Angels");
  f.at+=4000;f.team.clear();f.team.addAll(CombatSquad.WEEKLY.members);
  check(recovery.next(f,f.at).key.isEmpty(),"No recovery input to old team");
  for(int i=0;i<5;i++){
   f.at+=300;check(fight.rotation.next(f,f.at)==null,"No farming inputs for weekly team");
   f.chain=true;f.leftChain=ARIA;
  }
  Frame delayed=fight.frame();check(fight.rotation.next(delayed,delayed.at+901)==null,"Reject stale HUD");
  Frame hidden=fight.frame();hidden.controls=false;
  for(int i=0;i<5;i++){hidden.at+=160;check(fight.rotation.next(hidden,hidden.at)==null,"No input in menus");}
 }
 static void simulate(CombatSquad squad,String start){
  Fight f=new Fight(squad,start);
  Map<String,Integer> visits=new HashMap<>();
  int damage=0;
  for(int i=0;i<90;i++){
   f.ex=i%11<7;f.ultimate=i%29<2;
   Action a=f.next();
   visits.merge(f.agent,1,Integer::sum);
   check(a.holdMs>0&&a.holdMs<=2000,"Bounded hold");
   if(a.key.equals("L1")||a.key.equals("R1")){
    int pos=squad.order.indexOf(f.agent);
    f.agent=squad.order.get((pos+(a.key.equals("R1")?1:2))%3);
   }else if(f.agent.equals(ARIA))damage++;
   check(!f.rotation.swapUnconfirmed(f.now),"No failed swap when the game acknowledges the input");
  }
  check(visits.size()==3&&damage>45,"Aria leads and both supports return in "+squad+" from "+start+" "+visits);
 }
 // Exercise the shipped portrait bank through the live matcher. This checks
 // registration and slot routing, not performance on unknown live frames.
 static void putPortrait(int[] pixels,int slot,JSONArray rgb)throws Exception{
  putPortrait(pixels,PortraitMatcher.BOXES[slot],rgb);
 }
 static void putPortrait(int[] pixels,int[] b,JSONArray rgb)throws Exception{
  for(int y=0;y<b[3];y++)for(int x=0;x<b[2];x++){
   int index=3*((((y+1)*12-1)/b[3])*24+((x+1)*24-1)/b[2]);
   pixels[(b[1]+y)*960+b[0]+x]=rgb.getInt(index)<<16|rgb.getInt(index+1)<<8|rgb.getInt(index+2);
  }
 }
 static void portraits()throws Exception{
  String source=Files.readString(Path.of("assets/portraits.json"));
  PortraitMatcher matcher=new PortraitMatcher(source);
  JSONArray data=new JSONArray(source);
  Path cache=Files.createTempFile("hud-roster-", ".json");
  try{
   JSONObject cached=new JSONObject(data.getJSONObject(0).toString());
   cached.remove("x");
   Files.writeString(cache,new JSONArray().put(data.getJSONObject(0)).put(cached).toString());
   check(matcher.withRoster(cache.toFile()).refs.size()==data.length(),"Do not double count bundled portraits in the roster cache");
   cached.put("id","99999");
   Files.writeString(cache,new JSONArray().put(cached).toString());
   PortraitMatcher merged=matcher.withRoster(cache.toFile());
   check(merged.refs.size()==data.length()+1&&merged.refs.get(data.length()).id.equals("99999"),"Extend the bank with an unseen agent");
   check(matcher.refs.size()==data.length(),"Keep the base roster intact for account changes");
   Files.writeString(cache,"[");
   check(matcher.withRoster(cache.toFile())==matcher,"Invalid roster cache leaves all bundled guests available");
  }finally{Files.deleteIfExists(cache);}
  Map<String,JSONArray> tile=new HashMap<>();
  for(int i=0;i<data.length();i++){
   JSONObject row=data.getJSONObject(i);
   tile.putIfAbsent(row.getString("id")+row.getString("role"),row.getJSONArray("rgb"));
   if(row.has("form"))tile.putIfAbsent("form"+row.getString("form")+row.getString("role"),row.getJSONArray("rgb"));
  }
  for(String form:new String[]{"1601","1602","1603"}){
   for(int slot=0;slot<(form.equals("1603")?1:3);slot++){
    int[] pixels=new int[960*540];
    putPortrait(pixels,slot,tile.get("form"+form+(slot==0?"active":"reserve")));
    JSONArray found=matcher.find(pixels,960,540,"combat");
    check(found.length()==1&&found.getJSONObject(0).getString("id").equals("1601")&&found.getJSONObject(0).getString("form").equals(form)&&found.getJSONObject(0).getInt("slot")==slot,"Sunbringer form "+form+" in slot "+slot);
   }
  }
  int[] duplicate=new int[960*540];
  int[] rest=new int[960*540];
  String[] expected={"1601","1661","1611"};
  for(int i=0;i<3;i++)putPortrait(rest,new int[]{132+91*i,23,41,20},tile.get(expected[i]+"reserve"));
  JSONArray resting=matcher.findRest(rest,960,540);
  check(resting.length()==3,"Eous layout contains three reserve portraits");
  for(int i=0;i<3;i++)check(resting.getJSONObject(i).getString("id").equals(expected[i])&&resting.getJSONObject(i).getInt("slot")==i,"Preserve Hollow Zero HUD order");
  check(matcher.findRest(new int[960*540],960,540).length()==0,"Never invent a rest party");
  putPortrait(duplicate,0,tile.get("form1602active"));
  putPortrait(duplicate,1,tile.get("form1601reserve"));
  check(matcher.find(duplicate,960,540,"combat").length()==1,"A transformation cannot create a fourth member");
  for(CombatSquad s:new CombatSquad[]{CombatSquad.ANGELS,CombatSquad.ANGELS_REVERSE}){
   for(int offset=0;offset<3;offset++){
    int[] pixels=new int[960*540];
    for(int slot=0;slot<3;slot++){
     JSONArray rgb=tile.get(s.order.get((offset+slot)%3)+(slot==0?"active":"reserve"));
     putPortrait(pixels,slot,rgb);
    }
    JSONArray found=matcher.find(pixels,960,540,"combat");
    check(found.length()==3,"Recognize all three Angels in every HUD position");
    for(int i=0;i<3;i++)check(found.getJSONObject(i).getString("id").equals(s.order.get((offset+i)%3)),"Active and reserve portraits");
   }
  }
 }
 public static void main(String[]args)throws Exception{
  portraits();
  observedTeams();
  for(boolean forward:new boolean[]{true,false}){
   CombatSquad squad=CombatSquad.farming(forward);
   for(String start:squad.members)simulate(squad,start);
   check(squad.bumper(SUNNA,ARIA).equals(forward?"R1":"L1"),"Sunna to Aria");
   check(squad.bumper(NANGONG,ARIA).equals(forward?"L1":"R1"),"Nangong to Aria");
   Fight f=new Fight(squad,SUNNA);f.ex=true;
   check(f.expect("Y").holdMs>=1000,"Hold for Photography");
   f.swap(ARIA);
   check(f.expect("X").holdMs>=900,"Charge on assist");
   f.expect("Y");check(f.expect("X").holdMs>=900,"EX into Perfect Pitch");
   f=new Fight(squad,SUNNA);f.swap(ARIA);
   for(int i=0;i<4;i++)check(f.expect("X").holdMs<300,"Sweet Melody input "+i);
   f.expect("Y");check(f.expect("X").holdMs>=900,"Low-energy No Ice into Perfect Pitch");
   f=new Fight(squad,NANGONG);f.ex=true;
   check(f.expect("Y").holdMs<300,"Nangong EX tap");
   for(int i=0;i<2;i++)check(f.expect("X").holdMs>=900,"Charged follow-up");
   f.swap(ARIA);
   f=new Fight(squad,ARIA);f.ultimate=true;
   f.expect("R2");for(int i=0;i<3;i++)check(f.expect("X").holdMs>=900,"Ultimate stomp "+i);
   check(!f.next().key.equals("R2"),"Unchanged Ultimate doesn't spam");
   f=new Fight(squad,SUNNA);
   check(f.chain(NANGONG,ARIA).key.equals("R1"),"Prioritize Aria on right");
   f.now+=1000;check(f.chain(NANGONG,ARIA)==null,"Ignore duplicate prompt");
   f.agent=ARIA;for(int i=0;i<2;i++)check(f.expect("X").holdMs>=900,"Chain into Aria burst");
   check(f.chain(ARIA,SUNNA).key.equals("L1"),"Prioritize Aria on left");
   f.now+=1000;check(f.chain(SUNNA,NANGONG).key.equals("R1"),"Nangong if Aria unavailable");
   f.now+=1000;check(f.chain(CLARET,RINA)==null,"Out-of-squad choices rejected");
   f=new Fight(squad,SUNNA);
   String key=squad.bumper(SUNNA,ARIA);
   f.expect(key);f.expect(key);f.expect(key);
   check(f.rotation.swapUnconfirmed(f.now+9500),"Unconfirmed swap has a finite limit");
   f=new Fight(squad,SUNNA);f.ex=true;f.expect("Y");f.expect(key);
   f.agent=NANGONG;f.swap(ARIA);
   check(!f.rotation.swapUnconfirmed(f.now),"Correct an unexpected assist from the observed agent");
  }
  System.out.println(checks+" Angels rotation and team checks passed");
 }
}
