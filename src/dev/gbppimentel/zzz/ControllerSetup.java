package dev.gbppimentel.zzz;
import java.io.IOException;
/** Runs only after a user request and linked-account proof; no launch-time inputs. */
final class ControllerSetup {
 static void ensure(DailyAutomation a)throws Exception{
  DailyAutomation.controllerSetupReading=true;
  try{
   long until=System.currentTimeMillis()+120000;ControllerSetupPolicy.Action previous=null;int stable=0,inputs=0;boolean announced=false;
   while(System.currentTimeMillis()<until){
    DailyScreen f=a.screen(false);ControllerSetupPolicy.Action action=f.setup==null?ControllerSetupPolicy.Action.WAIT:f.setup.action;
    // Preserve the existing pending-receipt recovery and unknown-screen gate.
    if(inputs==0&&a.action.equals("start")&&f.coffeeRewardReceipt)return;
    if(action==ControllerSetupPolicy.Action.WAIT&&inputs==0&&(f.storeOpeningConfirm||f.coffeeRewardReceipt||f.journal()||f.weekly!=null&&f.weekly.huntSetup))return;
    if(action==previous)stable++;else{previous=action;stable=1;}
    if(stable<2||action==ControllerSetupPolicy.Action.WAIT){Thread.sleep(350);continue;}
    if(action==ControllerSetupPolicy.Action.READY)return;
    if(++inputs>10)throw new IOException("Controller Setup Did Not Settle. No Routine Inputs Sent.");
    if(!announced){a.task("Preparing Controller");announced=true;}
    a.check();if(System.currentTimeMillis()-f.at>8000)throw new IOException("Controller Setup Screen Expired");
    if(action==ControllerSetupPolicy.Action.BACK)a.press("B");
    else{a.input="Setup Tap";a.inputAt=System.currentTimeMillis();a.setupTouches++;a.publish("running","Enabling Controller Layout");a.controller.setupTouch(action);}
    stable=0;Thread.sleep(1000);
   }
   throw new IOException("Could Not Verify Controller Layout. No Routine Inputs Sent.");
  }finally{DailyAutomation.controllerSetupReading=false;}
 }
}
