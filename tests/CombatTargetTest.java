package dev.gbppimentel.zzz;
import java.util.*;
public class CombatTargetTest{
 static int n;static void check(boolean ok){if(!ok)throw new AssertionError("target "+n);n++;}
 public static void main(String[]a){int w=960,h=540;int[] p=new int[w*h];Arrays.fill(p,0xff777777);check(CombatTarget.read(p,w,h)==null);check(CombatTarget.read(null,w,h)==null);
 for(int y=197;y<=207;y++)for(int x=400;x<485;x++)p[y*w+x]=0xff111111;for(int y=200;y<=202;y++)for(int x=402;x<480;x++)p[y*w+x]=0xff53e324;
 CombatTarget.Signal s=CombatTarget.read(p,w,h);check(s!=null&&s.aimable&&Math.abs(s.x-882)<8&&s.fill>=150);
 Arrays.fill(p,0xff111111);for(int y=188;y<=195;y++)for(int x=537;x<552;x++)p[y*w+x]=0xff53e324;
 s=CombatTarget.read(p,w,h);check(s!=null&&s.aimable&&s.fill==30);
 Arrays.fill(p,0xff111111);for(int y=26;y<33;y++)for(int x=140;x<280;x++)p[y*w+x]=0xff53e324;check(CombatTarget.read(p,w,h)==null);
 for(int y=26;y<33;y++)for(int x=580;x<750;x++)p[y*w+x]=0xff53e324;s=CombatTarget.read(p,w,h);check(s!=null&&!s.aimable&&s.x==960);
 Arrays.fill(p,0xff7a8090);for(int x=700;x<715;x++){p[191*w+x]=0xff6d727f;p[193*w+x]=0xffa59275;p[195*w+x]=0xff6b7596;}
 s=CombatTarget.read(p,w,h);check(s!=null&&s.cue.equals("stagger")&&Math.abs(s.x-1414)<=2);
 for(int y=26;y<33;y++)for(int x=580;x<750;x++)p[y*w+x]=0xff53e324;s=CombatTarget.read(p,w,h);check(s!=null&&!s.aimable&&s.cue.equals("health"));
 Arrays.fill(p,0xffa59275);check(CombatTarget.read(p,w,h)==null);
 Arrays.fill(p,0xff7a8090);for(int y=188;y<199;y++)for(int x=700;x<715;x++)p[y*w+x]=0xffa59275;check(CombatTarget.read(p,w,h)==null);
 Arrays.fill(p,0xff7a8090);for(int x=200;x<270;x++)p[300*w+x]=0xffa59275;check(CombatTarget.read(p,w,h)==null);
 Arrays.fill(p,0xff7a8090);for(int x=700;x<705;x++)p[193*w+x]=0xffa59275;check(CombatTarget.read(p,w,h)==null);
 System.out.println(n+" target cue checks passed");}
}
