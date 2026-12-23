package dev.gbppimentel.zzz;
import static dev.gbppimentel.zzz.ArcadeGrid.*;
import java.util.Arrays;

/** Set up a parallel approach with the opponent between our body and the
 * nearest wall. Every attempt needs a fresh sighting. No route may waive
 * a blocked tile or enemy check until the outside lane is actually sealed. */
final class ArcadeLane {
 private final int[] space=new int[N*4];
 private int last=-1,tip=-1,dir=-1,priorDir=-1,streak;
 private long time;
 private ArcadeGrid b;
 private ArcadeHunt h;
 private boolean active;
 int value(int v,int d,int turns){
  if(!active||turns>7||v<0||d<0||d>3)return 0;
  int quality=space[4*v+d];
  if(quality>0&&d==dir){
   double advance=h.gold.rate()*.001*b.motion.periodMs()*(turns+Math.max(.1,1-b.phase));
   double gap=(v%COL-tip%COL)*DX[d]+(v/COL-tip/COL)*DY[d]-advance;
   if(gap<0)return 0;
   quality=Math.max(0,quality+480-(int)(205*Math.abs(gap-5)));
   // With yellow on the rim a parallel run can build a wall. A lead
   // shorter than a turn is only useful if a clear sprint can extend it.
   if(!h.gold.hasApproach()&&b.edge(tip)==0&&gap>=1&&gap<=7)quality+=gap>=4?2800:1400;
  }
  return quality*(8-turns)/7;
 }
 private int wall(int v,int d){
  return d==0?COL-1-v%COL:d==1?ROW-1-v/COL:d==2?v%COL:v/COL;
 }
 private boolean safe(int z){
  return z>=0&&b.safe(z)&&b.features[z]!=ArcadeItems.SPIKE&&b.features[z]!=ArcadeItems.HEAD
   &&h.loot[z]==0&&h.threats.penalty(z,1)<1200&&b.danger[z]<5;
 }
 private boolean runway(int p,int d,int n){
  for(int i=0;i<n;i++){
   if(!safe(p))return false;
   p=b.next[p][d];
  }
  return true;
 }
 private boolean sealed(int p,int side){
  if(p<0)return false;
  int inner=b.next[p][side^2];
  return inner>=0&&b.cells[inner]==SELF&&b.trail[inner]>0&&b.steps-b.trail[inner]+5<b.minBody;
 }
 private int hook(int side){
  if(wall(tip,side)!=0||(dir&1)==(side&1)||streak<2||b.phase>.39)return -1;
  int back=dir^2,me=b.at,offset=wall(me,side);
  if(offset>1)return -1;
  int outer=offset==0?me:b.next[me][side];
  int gap=b.minDistance(outer,tip);
  if(gap==0||gap>8||gap<(offset==1?5:1))return -1;
  if(offset==1&&(b.dir!=dir||!safe(outer)))return -1;
  if(offset==0&&b.dir!=side&&b.dir!=back)return -1;
  if(offset==0&&gap==1&&!h.gold.allow(tip))return -1;
  int z=outer;
  for(int i=1;i<=gap;i++){
   z=b.next[z][back];
   if(z<0||i==gap&&z!=tip)return -1;
   if(i<gap&&(!safe(z)||!sealed(z,side)))return -1;
  }
  return offset==1?side:back;
 }
 int update(ArcadeHunt hunt,long now){
  h=hunt;b=h.grid;active=false;
  tip=h.gold.head();dir=h.gold.dir();
  if(tip<0||dir<0||h.gold.veering()||h.invincible||b.motion.covered||b.motion.periodMs()<155||b.minBody<12
    ||b.length<12||Math.min(b.length,b.minBody)<h.gold.cost()+7||b.danger[tip]>=5){
   last=-1;streak=0;return -1;
  }
  if(last>=0&&priorDir==dir&&now-time<=330&&(b.next[last][dir]==tip||
    b.next[last][dir]>=0&&b.next[b.next[last][dir]][dir]==tip))streak++;
  else if(last!=tip||priorDir!=dir||now-time>330)streak=0;
  last=tip;priorDir=dir;time=now;
  if(b.minDistance(b.at,tip)>15)return -1;
  Arrays.fill(space,0);
  for(int side=0;side<4;side++){
   int theirs=wall(tip,side),ours=wall(b.at,side);
   if(theirs>5||ours>8)continue;
   int contact=hook(side);
   if(contact>=0)return contact;
   if(ours<theirs-2||theirs>=2&&dir==(side^2))continue;
   // Parallel travel on the second row forms one barrier. Leave at
   // least five free outer tiles and room for an inside turn.
   for(int sign=1;sign<=3;sign+=2){
    int d=(side+sign)&3;
    for(int i=0;i<(d%2==0?COL:ROW);i++){
     int p=side==0?id(COL-2,i):side==2?id(1,i):side==1?id(i,ROW-2):id(i,1);
     int edge=b.next[p][side];
     if(b.minDistance(b.at,p)>7||!safe(p)||!runway(b.next[p][d],d,3))continue;
     if(!runway(edge,d,4)||!safe(b.next[p][side^2]))continue;
     int ahead=(p%COL-tip%COL)*DX[d]+(p/COL-tip/COL)*DY[d];
     if(ahead<0||ahead>15)continue;
     int gain=Math.max(0,2100-210*theirs-(dir==d?0:410+145*Math.abs(ahead-4)));
     space[p*4+d]=Math.max(space[p*4+d],gain);
     active|=gain>0;
    }
   }
  }
  return -1;
 }
}
