package dev.gbppimentel.zzz;
/** A screen handoff must not launch the game, itself, or the paired Home helper. */
final class SecondScreenPolicy {
 static boolean safeTarget(int display,String requested,String resolved){
  return display>=0&&requested!=null&&requested.equals(resolved)&&!requested.equals("com.HoYoverse.Nap");
 }
 static boolean restoreGameFocus(int display,boolean visible,long age){
  return display>0&&visible&&age>=0&&age<1500;
 }
 static boolean canFocus(int display,boolean gameVisible,long age,String expected,String shown){
  return age>=350&&restoreGameFocus(display,gameVisible,age)&&safeTarget(display,expected,shown);
 }
 static boolean allowed(String own,String target,boolean launcher,boolean home){
  return launcher&&!home&&target!=null&&target.matches("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z0-9_]+)+")&&!target.equals(own)&&!target.equals("com.HoYoverse.Nap")&&!target.equals("dev.gbppimentel.sessionhome");
 }
}
