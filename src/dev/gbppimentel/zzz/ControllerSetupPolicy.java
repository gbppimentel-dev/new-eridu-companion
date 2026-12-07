package dev.gbppimentel.zzz;
/** Only the verified UI-layout route may use setup touches. Gameplay stays gamepad-only. */
final class ControllerSetupPolicy {
 enum Action { READY, MENU, OPTIONS, INPUT, LAYOUT, CONTROLLER, BACK, WAIT }
 static Action next(boolean controllerCity,boolean touchCity,boolean touchMenu,boolean settings,boolean touchLayout,boolean controllerChoice,boolean controllerLayout,boolean controllerMenu){
  if(controllerCity)return Action.READY;
  if(controllerLayout||controllerMenu)return Action.BACK;
  if(touchLayout)return controllerChoice?Action.CONTROLLER:Action.LAYOUT;
  if(settings)return Action.INPUT;
  if(touchMenu)return Action.OPTIONS;
  if(touchCity)return Action.MENU;
  return Action.WAIT;
 }
 static int[] target(Action a){switch(a){
  case MENU:return new int[]{145,90};case OPTIONS:return new int[]{601,950};
  case INPUT:return new int[]{255,344};case LAYOUT:return new int[]{1546,286};
  case CONTROLLER:return new int[]{1546,463};default:throw new IllegalArgumentException("Not A Setup Touch");
 }}
}
