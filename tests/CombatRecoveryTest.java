package dev.gbppimentel.zzz;
public class CombatRecoveryTest{
 static int n;static void check(boolean ok){if(!ok)throw new AssertionError("recovery "+n);n++;}
 static CombatRotation.Frame f(long at,int fill){CombatRotation.Frame f=new CombatRotation.Frame();f.at=at;f.controls=true;f.team.addAll(CombatSquad.WEEKLY.members);if(fill>=0)f.target=new CombatTarget.Signal(960,400,fill,true);return f;}
 public static void main(String[]a){CombatRecovery r=new CombatRecovery(CombatSquad.WEEKLY);check(r.next(f(1000,-1),1000).run);int moves=0;boolean stopped=false;for(long t=5000;t<30000;t+=2500){CombatRecovery.Decision d=r.next(f(t,-1),t);if(!d.key.isEmpty()){moves++;check(d.hold<=480);if(moves==3)check(d.key.equals("BACKWARD"));}if(d.stop){stopped=true;break;}}check(moves==4&&stopped);
 r=new CombatRecovery(CombatSquad.WEEKLY);for(long t=1000;t<60000;t+=500){CombatRecovery.Decision d=r.next(f(t,500-(int)(t/500)*3),t);check(d.run&&!d.stop);}
 r=new CombatRecovery(CombatSquad.WEEKLY);check(r.next(f(1000,200),1000).run);check(!r.next(f(13500,200),13500).key.isEmpty());
 CombatRotation.Frame unknown=f(17000,-1);unknown.team.clear();check(r.next(unknown,17000).key.isEmpty());unknown=f(18000,-1);unknown.controls=false;check(r.next(unknown,18000).key.isEmpty());check(r.next(f(10000,-1),20000).key.isEmpty());
 r=new CombatRecovery(CombatSquad.WEEKLY);r.next(f(1000,100),1000);CombatRotation.Frame chain=f(20000,-1);chain.chain=true;chain.controls=false;check(r.next(chain,20000).run);check(r.next(f(20500,100),20500).run);
 r=new CombatRecovery(CombatSquad.WEEKLY);for(long t=1000;t<12000;t+=500){CombatRotation.Frame faint=f(t,-1);faint.target=new CombatTarget.Signal(1412,386,22,true,"stagger");check(r.next(faint,t).run);}
 r=new CombatRecovery(CombatSquad.WEEKLY);r.next(f(1000,100),1000);for(long t=4500;t<13000;t+=500){CombatRotation.Frame faint=f(t,-1);faint.target=new CombatTarget.Signal(1412,386,22,true,"stagger");check(!r.next(faint,t).stop);}
 System.out.println(n+" independent combat recovery checks passed");}
}
