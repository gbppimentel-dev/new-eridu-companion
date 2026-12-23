package dev.gbppimentel.zzz;

public final class FocusIdleTest {
 private static int checks;
 private static final String KEYBOARD="  mShowRequested=false mShowExplicitlyRequested=false mShowForced=false mInputShown=false\n";
 private static final String GAME="    displayId=0, name='abc123 com.HoYoverse.Nap/com.mihoyo.combosdk.ComboSDKActivity'\n";
 private static final String VIDEO="    displayId=4, name='fed456 com.google.android.youtube/com.google.android.youtube.app.honeycomb.Shell$HomeActivity'\n";
 private static final String TOUCH="  TouchStates: <no displays touched>\n";
 private static final String HISTORY="  RecentQueue: length=4\n"
   +"    MotionEvent, age=4900ms\n    KeyEvent, age=4150ms\n"
   +"    FocusEvent(hasFocus=false), age=50ms\n    FocusEvent(hasFocus=true), age=1ms\n";
 private static final String CLEAR=KEYBOARD+"  FocusedDisplayId: 4\n  FocusedWindows:\n"+VIDEO+GAME
   +"  FocusRequests:\n"+TOUCH+HISTORY+"  PendingEvent: <none>\n  InboundQueue: <empty>\n";

 private static void expect(long expected,String snapshot,int display){
  long actual=FocusIdle.delay(snapshot,display);
  if(actual!=expected)throw new AssertionError("Idle check "+checks+" expected "+expected+" got "+actual);
  checks++;
 }
 private static void uncertain(String from,String to){expect(1000,CLEAR.replace(from,to),4);}
 public static void main(String[] args){
  expect(0,CLEAR,4);
  expect(0,CLEAR.replace(VIDEO+GAME,GAME+VIDEO).replace("\n","\r\n"),4);
  expect(0,CLEAR.replace("4150ms","4000ms"),4);
  expect(1,CLEAR.replace("4150ms","3999ms"),4);
  expect(4000,CLEAR.replace("4900ms","0ms"),4);
  expect(3997,CLEAR.replace("4900ms","3900ms").replace("4150ms","3ms"),4);
  expect(3980,CLEAR.replace("4900ms","20ms").replace("4150ms","100ms"),4);
  expect(0,CLEAR.replace(HISTORY,"  RecentQueue: <empty>\n"),4);
  expect(0,CLEAR.replace("FocusEvent(hasFocus=true)","DeviceResetEvent(deviceId=7), policyFlags=0x00000000"),4);
  expect(-1,CLEAR.replace("FocusedDisplayId: 4","FocusedDisplayId: 0"),4);
  expect(0,CLEAR.replace("FocusedDisplayId: 4","FocusedDisplayId: 14").replace("displayId=4","displayId=14"),14);
  expect(1000,null,4);
  expect(1000,CLEAR,0);
  uncertain(TOUCH,"  TouchStates:\n");
  uncertain(TOUCH,"  TouchStates: displayId=4, down=true\n");
  uncertain(TOUCH,"");
  uncertain("mInputShown=false","mInputShown=true");
  uncertain("mShowRequested=false","mShowRequested=true");
  uncertain("mShowRequested=false","mShowRequested=unknown");
  uncertain("mInputShown=false","");
  uncertain(KEYBOARD,"");
  uncertain("displayId=4","displayId=14");
  uncertain("com.google.android.youtube","com.google.android.youtube.music");
  uncertain("com.HoYoverse.Nap","com.android.settings");
  uncertain(GAME,"");
  uncertain(VIDEO,"    displayId=4, name='fed456 NotificationShade'\n");
  uncertain(VIDEO,VIDEO+VIDEO);
  uncertain("FocusRequests:","");
  uncertain("PendingEvent: <none>","PendingEvent: MotionEvent");
  uncertain("InboundQueue: <empty>","InboundQueue: length=1");
  uncertain("InboundQueue: <empty>","");
  uncertain("length=4","length=5");
  uncertain(HISTORY,"");
  uncertain("4150ms","-20ms");
  uncertain("4150ms","99999999999999999999999ms");
  uncertain("MotionEvent, age=4900ms","MotionEvent, age=unknown");
  System.out.println(checks+" second-screen focus idle checks passed");
 }
}
