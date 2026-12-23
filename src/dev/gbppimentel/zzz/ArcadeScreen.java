package dev.gbppimentel.zzz;

import static dev.gbppimentel.zzz.ArcadeGrid.*;

/** Only the solo scoreboard, two-button results footer and paused board are actionable. */
final class ArcadeScreen {
 enum State { PLAY, RESULT, CANCEL, RESTART, QUIT, UNKNOWN }
 private static boolean selected(int[] p,int x) {
  int yellow=0;
  for(int i=x-50;i<x+50;i++)for(int j=305;j<=323;j++){
   int v=p[j*W+i]; if(r(v)>130&&g(v)>130&&b(v)<110&&g(v)-b(v)>72&&r(v)-b(v)>60)yellow++;
  }
  return yellow>620;
 }

 static State read(int[] p) {
  if(p==null||p.length!=W*540)return State.UNKNOWN;
  int blue=0,cyan=0,dim=0;
  for(int j=20;j<65;j+=2)for(int i=250;i<710;i+=2){
   int v=p[j*W+i];
   if(r(v)<90&&g(v)>155&&b(v)>155)cyan++;
   if(r(v)<50&&g(v)<90&&b(v)<110)blue++;
   if(r(v)<48&&g(v)>46&&g(v)<148&&b(v)>45&&b(v)<148&&g(v)-r(v)>26)dim++;
  }
  int grid=0;
  for(int j=108;j<518;j+=10)for(int i=248;i<720;i+=10){
   int v=p[j*W+i];
   if(r(v)<120&&g(v)>136&&b(v)>140&&Math.abs(g(v)-b(v))<58)grid++;
  }
  if(blue>1750&&cyan>420&&grid>600)return State.PLAY;

  int navy=0,pink=0,orange=0;
  for(int j=268;j<390;j+=3)for(int i=342;i<617;i+=3){
   int v=p[j*W+i];if(r(v)<60&&g(v)<90&&b(v)>64&&b(v)<138)navy++;
  }
  for(int j=239;j<265;j++)for(int i=565;i<596;i++){
   int v=p[j*W+i];if(r(v)>65&&b(v)>164&&g(v)<110)pink++;
  }
  for(int j=155;j<209;j+=2)for(int i=360;i<462;i+=2){
   int v=p[j*W+i];if(r(v)>190&&g(v)>50&&g(v)<170&&b(v)<85)orange++;
  }
  if(navy>700&&pink>40&&orange>60&&grid>400)return State.RESULT;

  // The same exit dialog is used outside live games. Require the dimmed
  // score strip, all three buttons and the underlying board as well.
  int black=0,backdrop=0;
  for(int i=40;i<920;i+=3)if((p[244*W+i]&0xffffff)<0x232323)black++;
  for(int j=112;j<210;j+=6)for(int i=253;i<711;i+=6){
   int v=p[j*W+i];
   if(r(v)<60&&g(v)>42&&b(v)>45&&Math.abs(g(v)-b(v))<26)backdrop++;
  }
  if(black<240||dim<300||dim>2200||backdrop<550)return State.UNKNOWN;
  boolean cancel=selected(p,328),restart=selected(p,480),quit=selected(p,632);
  if((cancel?1:0)+(restart?1:0)+(quit?1:0)!=1)return State.UNKNOWN;
  return cancel?State.CANCEL:restart?State.RESTART:State.QUIT;
 }

 static boolean spawn(int[] p){
  for(int row=20;row<=24;row++){
   int v=p[ay(29*row+8)*W+382];
   if(r(v)<190||g(v)>170||b(v)>140)return false;
  }
  return true;
 }
}
