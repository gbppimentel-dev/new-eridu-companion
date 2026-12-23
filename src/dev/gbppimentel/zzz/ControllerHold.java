package dev.gbppimentel.zzz;

/** Bounded controller holds always release, including Stop and failed input writes. */
final class ControllerHold {
 interface Guard {void check()throws Exception;}
 interface Signal {void send(boolean down)throws Exception;}
 interface Timer {long now();void sleep(int ms)throws Exception;}
 static final Timer REAL=new Timer(){public long now(){return System.nanoTime()/1000000;}public void sleep(int ms)throws Exception{Thread.sleep(ms);}};
 static void run(int requestedMs,Guard guard,Signal signal,Timer timer)throws Exception{
  run(requestedMs,guard,signal,timer,false);
 }
 // A Snake Duel turn can have less than a full 20 ms poll interval
 // remaining. Preserve existing controller timing for other routines.
 static void run(int requestedMs,Guard guard,Signal signal,Timer timer,boolean exact)throws Exception{
  guard.check();
  try{
   signal.send(true);long until=timer.now()+Math.min(2000,Math.max(50,requestedMs));
   while(timer.now()<until){
    guard.check();
    long sleep=exact?Math.min(20,until-timer.now()):20;
    if(sleep>0)timer.sleep((int)sleep);
   }
  }finally{signal.send(false);}
 }
}
