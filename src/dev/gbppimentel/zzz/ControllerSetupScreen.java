package dev.gbppimentel.zzz;
import android.graphics.Bitmap;
/** Exact fixed settings captions; never treats unknown menus as a setup action. */
final class ControllerSetupScreen {
 final ControllerSetupPolicy.Action action;
 static boolean exact(String a,String b){return DailyPolicy.clean(a).equals(b);}
 static boolean layoutLabel(String a){String s=DailyPolicy.clean(a);return s.equals("ui layout")||s.equals("ul layout");}
 ControllerSetupScreen(Bitmap full,OcrEngine o,DailyScreen f){
  boolean city=f.world(),touchCity=city&&f.touch,controllerCity=city&&!f.touch;
  if(city){action=ControllerSetupPolicy.next(controllerCity,touchCity,false,false,false,false,false,false);return;}
  boolean touchMenu=DailyPolicy.menuCaption(o.readLine(full,520,1015,180,45),"options")&&DailyPolicy.menuCaption(o.readLine(full,1070,1015,180,45),"storage");
  boolean touchLayout=layoutLabel(o.readLine(full,530,260,400,55))&&exact(o.readLine(full,1335,260,300,55),"touch");
  boolean controllerLayout=layoutLabel(o.readLine(full,425,205,350,55))&&exact(o.readLine(full,1440,205,300,55),"controller");
  boolean controllerChoice=touchLayout&&exact(o.readLine(full,1400,440,320,55),"controller");
  boolean settings=exact(o.readLine(full,135,235,260,50),"graphics")&&exact(o.readLine(full,150,320,210,50),"input")&&exact(o.readLine(full,140,570,240,50),"account");
  action=ControllerSetupPolicy.next(false,false,touchMenu,settings,touchLayout,controllerChoice,controllerLayout,f.gameMenu&&!touchMenu);
 }
}
