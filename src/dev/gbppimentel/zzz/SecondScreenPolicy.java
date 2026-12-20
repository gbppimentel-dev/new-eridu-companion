package dev.gbppimentel.zzz;
/** A screen handoff must not launch the game, itself, or the paired Home helper. */
final class SecondScreenPolicy {
 static boolean restoreGameFocus(int display,boolean visible,long age){return display>0&&visible&&age>=0&&age<3500;}
 static boolean allowed(String own,String target,boolean launcher,boolean home){
  return launcher&&!home&&target!=null&&target.matches("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z0-9_]+)+")&&!target.equals(own)&&!target.equals("com.HoYoverse.Nap")&&!target.equals("dev.gbppimentel.sessionhome");
 }
}
