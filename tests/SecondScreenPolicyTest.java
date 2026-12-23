package dev.gbppimentel.zzz;public final class SecondScreenPolicyTest{static int n;static void check(boolean b){if(!b)throw new AssertionError("Screen handoff "+n);n++;}public static void main(String[]args){String own="dev.gbppimentel.zzz";check(SecondScreenPolicy.allowed(own,"com.google.android.youtube",true,false));check(SecondScreenPolicy.allowed(own,"org.example.reader",true,false));check(!SecondScreenPolicy.allowed(own,own,true,false));check(!SecondScreenPolicy.allowed(own,"com.HoYoverse.Nap",true,false));check(!SecondScreenPolicy.allowed(own,"dev.gbppimentel.sessionhome",true,false));check(!SecondScreenPolicy.allowed(own,"rip.moth.cocoonshell",true,true));check(!SecondScreenPolicy.allowed(own,"org.example.missing",false,false));check(!SecondScreenPolicy.allowed(own,"bad-id",true,false));check(!SecondScreenPolicy.allowed(own,null,true,false));check(SecondScreenPolicy.restoreGameFocus(4,true,100));check(!SecondScreenPolicy.restoreGameFocus(0,true,100));check(!SecondScreenPolicy.restoreGameFocus(-1,true,100));check(!SecondScreenPolicy.restoreGameFocus(4,false,100));check(!SecondScreenPolicy.restoreGameFocus(4,true,3500));check(!SecondScreenPolicy.restoreGameFocus(4,true,-1));
 check(SecondScreenPolicy.safeTarget(4,"com.google.android.youtube","com.google.android.youtube"));
 check(!SecondScreenPolicy.safeTarget(4,"com.google.android.youtube","com.HoYoverse.Nap"));
 check(!SecondScreenPolicy.safeTarget(4,"com.HoYoverse.Nap","com.HoYoverse.Nap"));
 check(!SecondScreenPolicy.safeTarget(4,"com.google.android.youtube",null));
 check(!SecondScreenPolicy.safeTarget(-1,"a.b","a.b"));
 check(!SecondScreenPolicy.canFocus(4,true,180,"a.b","a.b"));
 check(SecondScreenPolicy.canFocus(4,true,380,"a.b","a.b"));
 check(!SecondScreenPolicy.canFocus(4,false,380,"a.b","a.b"));
 check(!SecondScreenPolicy.canFocus(4,true,1500,"a.b","a.b"));
 check(!SecondScreenPolicy.canFocus(0,true,380,"a.b","a.b"));
 check(!SecondScreenPolicy.canFocus(4,true,380,"a.b","other.app"));
 System.out.println(n+" second-screen launch guards passed");}}
