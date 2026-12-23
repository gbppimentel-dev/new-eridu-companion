package dev.gbppimentel.zzz;

import android.graphics.Bitmap;
import android.os.SystemClock;
import java.io.IOException;
import static dev.gbppimentel.zzz.ArcadeScreen.State;
import static dev.gbppimentel.zzz.ArcadeScreen.State.*;

/** Explicitly requested solo sessions. All observations stay in RAM. */
final class ArcadeCollector {
 private static final String[] DIRECTIONS={"RIGHT","DOWN","LEFT","UP"};
 private final DailyAutomation a;
 private final int[] pixels=new int[960*540];
 private int task;
 private long published;
 private String intent="Reading The Board";
 private static long now(){return SystemClock.uptimeMillis();}
 ArcadeCollector(DailyAutomation automation){a=automation;}

 private void guard()throws Exception{
  a.check();
  if(a.foreground.focusedDisplay()!=0||a.foreground.visibleGameTask()!=task){
   // A tap takes focus on touch-down. Release boost immediately, then
   // allow the Stop click on touch-up to identify the interruption.
   if(a.controller.held.contains("A"))a.controller.up("A");
   Thread.sleep(270);
   a.requireCurrentCommand();
   throw new InterruptedException("Snake Duel Lost Focus");
  }
 }

 private State frame()throws Exception{
  guard();
  // Publish progress before acquiring the frame. File IO between the
  // capture and its movement timestamp would skew the next pivot.
  if(a.scoreRun&&now()-published>=800){
   a.publish("running",intent);
   published=now();
   guard();
  }
  Bitmap image=a.capture.frame();
  try{image.getPixels(pixels,0,960,0,0,960,540);}
  finally{image.recycle();}
  if(!a.scoreRun&&now()-published>=1500){
   a.publish("running",a.step);
   published=now();
  }
  return ArcadeScreen.read(pixels);
 }

 private void press(String key,int ms)throws Exception{
  guard();
  a.input=key;
  a.inputAt=System.currentTimeMillis();
  a.controller.pressFocused(key,ms,null,a.scoreRun);
 }

 private boolean enter(boolean first)throws Exception{
  State initial=frame();
  Thread.sleep(160);
  if(frame()!=initial)throw new IOException("Wait For A Stable Snake Duel Screen");
  if(initial==RESULT){
   press("A",100);
   return true;
  }
  if(!first||initial!=QUIT&&initial!=RESTART&&initial!=CANCEL)
   throw new IOException("Pause Solo Snake Duel Or Open Its Results");
  // Move only to the left, one observed step at a time. Never confirm
  // Restart or Quit, even if a D-pad press was dropped.
  State selected=initial;
  for(int i=0;i<2&&(selected==QUIT||selected==RESTART);i++){
   press("LEFT",95);
   Thread.sleep(320);
   selected=frame();
  }
  if(selected!=CANCEL||frame()!=CANCEL)throw new IOException("Could Not Verify Cancel");
  press("A",100);
  return false;
 }

 private void collect(boolean replay)throws Exception{
  ArcadeGrid grid=new ArcadeGrid();
  ArcadeDash dash=a.scoreRun?new ArcadeDash():null;
  if(a.scoreRun)grid.hunt=new ArcadeHunt();
  long priorScore=-1;
  int priorLength=0;
  int before=a.pickups;
  long entered=now(),started=0,lastPlay=entered,firstItem=0,lastStart=0;
  boolean boost=false;
  try{
   while(now()-entered<(a.scoreRun?1800000:45000)){
    State screen=frame();
    long t=now();
    if(screen!=PLAY){
     if(boost){
      a.controller.up("A");boost=false;
      if(dash!=null)dash.released(now());
     }
     if(started!=0&&screen==RESULT){
      Thread.sleep(220);
      if(frame()==RESULT){
       if(a.scoreRun){
        long first=ArcadeResult.read(pixels);
        if(first>=0){
         Thread.sleep(115);
         if(frame()!=RESULT)continue;
         a.arcadeScore=ArcadeResult.settle(a.arcadeScore,first,ArcadeResult.read(pixels));
        }
       }
       return;
      }
     }
     if(started!=0&&(screen==QUIT||screen==CANCEL||screen==RESTART))
      throw new InterruptedException("Snake Duel Paused");
     if(t-lastPlay>6500)throw new IOException("Could Not Verify Solo Snake Duel");
     Thread.sleep(45);
     continue;
    }
    lastPlay=t;
    if(started==0){
     if(replay&&t-entered<(a.scoreRun?2950:2250)){Thread.sleep(20);continue;}
     started=t;
    }
    // Stay in the normal capture and Stop loop throughout the pulse.
    // Reacquire the moving eyes before the next D-pad choice.
    if(dash!=null&&dash.busy()){
     if(dash.tick(grid,pixels,t)){
      a.controller.up("A");boost=false;dash.released(now());
     }
     if(dash.busy())continue;
    }
    if(boost){Thread.sleep(40);continue;}
    if(t-started<3000&&grid.steps==0&&ArcadeScreen.spawn(pixels)){
     if(t-lastStart>460){
      grid.prev=grid.at=20*29+8;
      grid.dir=3;
      grid.changed=lastStart=t;
      press("UP",65);
     }
     continue;
    }
    int direction=grid.plan(pixels,t);
    if(a.scoreRun&&direction>=0&&grid.walls<75)press(DIRECTIONS[direction],grid.turnMillis(direction));
    if(a.scoreRun){
     intent=grid.motion.covered?"Following The Last Clear Route":grid.hunt.intent;
     // Filter transient OCR and animation artifacts before displaying a peak.
     long score=ArcadeScore.read(pixels,960,540);
     if(score>=0&&priorScore>=0&&Math.abs(score-priorScore)<500000)
      a.arcadeScore=Math.max(a.arcadeScore,Math.min(priorScore,score));
     priorScore=score;
     if(grid.walls<75&&grid.length>=3){
      if(Math.abs(grid.length-priorLength)<=2)a.arcadeLength=Math.max(a.arcadeLength,Math.min(grid.length,priorLength));
      priorLength=grid.length;
     }
    }else if(grid.picked>0&&firstItem==0){
     firstItem=t;
     a.pickups=before+grid.picked;
     a.publish("running",a.step);
    }
    if(!a.scoreRun&&direction>=0&&grid.walls<75)press(DIRECTIONS[direction],grid.turnMillis(direction));
    if(dash!=null&&direction<0&&now()-t<45&&dash.offer(grid,started,t)>0){
     guard();
     intent=dash.trapping()?"Getting Ahead Of Yellow":dash.transiting()?"Crossing Open Ground":dash.escaping()?"Escaping A Pursuer":"Boosting Toward Food";
     a.input="A";
     a.inputAt=System.currentTimeMillis();
     boost=true;
     // guard() has already verified display 0 and the original game task.
     a.controller.downFocused("A");
    }
    // Once the early pickup has passed, finish this short round in a
    // straight line. Never restart a live round or select the quit option.
    if(!a.scoreRun&&(firstItem!=0&&t-firstItem>390||t-started>21000)&&frame()==PLAY){
     guard();
     a.input="A";
     a.inputAt=System.currentTimeMillis();
     a.controller.down("A");
     boost=true;
    }
    if(t-started>6000&&t-grid.changed>4200)
     throw new IOException("Lost Sight Of The Snake");
    Thread.sleep(5);
   }
   throw new IOException("Snake Duel Round Timed Out");
  }finally{
   if(boost&&a.controller.held.contains("A"))a.controller.up("A");
  }
 }

 void run(int rounds)throws Exception{
  if(rounds!=1&&rounds!=5&&rounds!=10)throw new IOException("Choose 1, 5 Or 10 Rounds");
  task=a.foreground.visibleGameTask();
  for(int i=0;i<rounds;i++){
   a.task(a.scoreRun?"Playing For Score":"Round "+(i+1)+" Of "+rounds);
   boolean replay=enter(i==0);
   collect(replay);
   a.roundsDone=i+1;
   a.publish("running",a.step);
   if(i+1<rounds)Thread.sleep(740);
  }
 }
}
