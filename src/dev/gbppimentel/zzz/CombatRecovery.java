package dev.gbppimentel.zzz;

/** A separate target/progress watchdog: sending attacks never refreshes its clock. */
final class CombatRecovery {
 private final CombatSquad expected;
 CombatRecovery(CombatSquad expected){this.expected=expected;}
 static boolean canPause(CombatRotation.Frame frame,long now){
  return frame!=null&&frame.controls&&!frame.chain&&now>=frame.at&&now-frame.at<=900;
 }
 static final class Decision {
  final boolean run,stop;final String key,label;final int hold;
  Decision(boolean run,boolean stop,String key,int hold,String label){this.run=run;this.stop=stop;this.key=key;this.hold=hold;this.label=label;}
 }
 static final Decision RUN=new Decision(true,false,"",0,""),WAIT=new Decision(false,false,"",0,"Finding A Visible Target"),STOP=new Decision(false,true,"",0,"No Target Progress.");
 long lastAt,lastTick,progressAt=-1,lastTarget=-1,nextMove,trialUntil;int fill=-1,moves,trialMove;
 Decision next(CombatRotation.Frame f,long now){
  if(f==null||f.at<=lastAt||now<f.at||now-f.at>900)return WAIT;
  lastAt=f.at;long elapsed=lastTick==0?0:Math.max(0,now-lastTick);lastTick=now;
  if(!expected.matches(f)||!f.controls||f.chain){if(progressAt>=0)progressAt+=elapsed;if(lastTarget>=0)lastTarget+=elapsed;return f.chain&&expected.matches(f)?RUN:WAIT;}
  if(progressAt<0){progressAt=now;lastTarget=now;}
  CombatTarget.Signal t=f.target;
  if(moves>0&&now<nextMove){if(t!=null)fill=t.fill;return WAIT;}
  if(t!=null){
   boolean changed=fill<0||Math.abs(t.fill-fill)>=4;
   if(changed&&now>=nextMove){progressAt=now;moves=0;trialMove=0;trialUntil=0;fill=t.fill;}
   lastTarget=now;
   if(now-progressAt<12000)return RUN;
   if(moves>0&&t.aimable&&t.x>=790&&t.x<=1130&&trialMove!=moves){trialMove=moves;trialUntil=now+3500;}
   if(now<trialUntil&&now-progressAt<26000)return RUN;
  }else if(now-lastTarget<3500)return RUN;
  if(moves>=4){return now-progressAt>=20000?STOP:WAIT;}
  if(now<nextMove)return WAIT;
  String key;int hold;
  if(t!=null&&t.aimable){key=t.x<790?"LOOK_LEFT":t.x>1130?"LOOK_RIGHT":moves<2?"FORWARD":"BACKWARD";hold=key.startsWith("LOOK")?240:220;}
  else {key=moves==0?"LOOK_RIGHT":moves==1?"LOOK_LEFT":moves==2?"BACKWARD":"LOOK_RIGHT";hold=key.equals("LOOK_LEFT")?480:key.equals("BACKWARD")?220:240;}
  moves++;nextMove=now+hold+1800;
  return new Decision(false,false,key,hold,key.startsWith("LOOK")?"Searching For A Target":"Repositioning For A Target");
 }
}
