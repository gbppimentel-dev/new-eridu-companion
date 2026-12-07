package dev.gbppimentel.zzz;
import java.util.*;
public final class ControllerOverrideTest {
 static int n;
 static void check(boolean ok,String why){n++;if(!ok)throw new AssertionError(why);}
 static void key(ControllerOverride o,int code,int value,long at){o.event(1,code,value,false,at,true);}
 public static void main(String[] args)throws Exception{
  ControllerOverride o=new ControllerOverride();
  // A device resting on a trigger or stick must not cancel even after seconds.
  int[][] bumps={{1,304,1},{1,305,1},{1,310,1},{1,313,1},{3,0,32767},{3,1,-32767},{3,2,32767},{3,5,-32767},{3,9,4095},{3,10,4095},{3,16,1},{3,17,-1}};
  for(int[] e:bumps){o.reset();check(!o.event(e[0],e[1],e[2],false,0,true),"Ordinary input ignored");check(!o.requested(5000),"Sustained bump ignored");}
  o.reset();key(o,317,1,0);check(!o.requested(5000),"One stick click is insufficient");key(o,317,0,5001);key(o,318,1,6000);check(!o.requested(9000),"Separate clicks do not combine");
  o.reset();key(o,317,1,100);key(o,318,1,200);key(o,317,0,450);check(!o.requested(5000),"Brief simultaneous bump ignored");
  o.reset();key(o,317,1,100);key(o,318,1,200);check(!o.requested(1199),"Require a full second of overlap");check(o.requested(1200),"Hold recognized without repeats");key(o,317,0,1201);check(o.requested(1300),"Stop remains latched");
  o.reset();key(o,317,1,100);key(o,318,1,200);key(o,318,2,500);check(o.event(1,318,0,false,1200,true),"Release after one second still cancels");
  o.reset();o.event(1,317,1,true,100,true);o.event(1,318,1,true,100,true);check(!o.requested(2000),"Routine inputs cannot arm takeover");
  o.reset();key(o,317,1,0);key(o,318,1,0);o.event(0,3,0,false,5000,true);check(!o.requested(6000),"Dropped event stream disarms stale buttons");
  key(o,317,1,7000);key(o,318,1,7000);o.event(1,304,1,false,7100,false);check(!o.requested(9000),"Inactive routines disarm");
  key(o,317,1,10000);key(o,318,1,10000);o.reset();check(!o.requested(12000),"Next run starts disarmed");
  // The cancellation must interrupt and release a held EX input, not wait for it to finish.
  final ControllerOverride duringHold=new ControllerOverride();final long[] clock={0};List<Boolean> signals=new ArrayList<>();
  key(duringHold,317,1,0);key(duringHold,318,1,0);
  try{ControllerHold.run(2000,()->{if(duringHold.requested(clock[0]))throw new InterruptedException("Controller Stop");},signals::add,new ControllerHold.Timer(){public long now(){return clock[0];}public void sleep(int ms){clock[0]+=ms;}});throw new AssertionError("Held input did not stop");}catch(InterruptedException expected){}
  check(clock[0]>=1000&&clock[0]<=1040,"Hold checked promptly");check(signals.equals(Arrays.asList(true,false)),"Held input released on cancellation");
  System.out.println(n+" deliberate controller override checks passed");
 }
}
