package dev.gbppimentel.zzz;
import static dev.gbppimentel.zzz.ArcadeGrid.*;

/** Predict the moving bomb's 2 by 2 footprint through its changes of
 * color. Predictions influence ranking only, never passability. */
final class ArcadeOrb {
 private static final double RATE=.00073;
 private long seen=-1,clock;
 private int anchor=-1;
 private boolean tracking;
 private final Axis x=new Axis(COL-2,1),y=new Axis(ROW-2,-1);
 private static final class Axis{
  final int limit,initial;
  double p;
  int sign;
  Axis(int limit,int initial){this.limit=limit;this.initial=initial;}
  void reset(int v){p=v;sign=v==0?1:v==limit?-1:initial;}
  double project(double ms){
   double value=p+sign*ms*RATE;
   if(value<0)value=-value;
   if(value>limit)value=limit*2-value;
   return value;
  }
  int cell(double ms){return Math.max(0,Math.min(limit,(int)Math.round(project(ms))));}
  void observe(int old,int v,long ms){
   double estimate=project(ms);
   if(v!=old)sign=v>old?1:-1;
   if(v==0||v==limit){
    // The outer pair of cells remains occupied while it bounces.
    if(old==v&&Math.abs(p-v)<ms*RATE)sign=v==0?1:-1;
   }
   p=v+Math.max(-.42,Math.min(.42,(estimate-v)*.80));
  }
 }
 // The cycling orb can flash yellow, masking two or three corners of
 // its own footprint as a new snake. Require a fresh moving orb and a
 // complete observed 2 by 2 square. Never erase an existing yellow track.
 boolean recoverFlash(ArcadeGrid g,int[] loot,long now,boolean priorYellow){
  if(priorYellow||!active()||now<=clock||now-seen>1100||g.motion.covered)return false;
  int first=-1,parts=0,heads=0,body=0;
  for(int z=0;z<N;z++){
   int mark=loot[z];
   if(mark!=ArcadeLoot.BOMB&&mark!=ArcadeLoot.TROPHY&&mark!=ArcadeLoot.BODY)continue;
   if(first<0)first=z;
   if(!contains(first,z)||g.cells[z]==SELF||g.features[z]==ArcadeItems.HEAD||
        g.features[z]==ArcadeItems.SPIKE)return false;
   parts++;
   if(mark==ArcadeLoot.TROPHY)heads++;
   if(mark==ArcadeLoot.BODY)body++;
  }
  if(parts!=4||heads!=1||body<1||body>2)return false;
  int expected=predict(now-clock);
  if(expected<0||Math.abs(expected%COL-first%COL)>1||
     Math.abs(expected/COL-first/COL)>1)return false;
  loot[first]=loot[first+1]=loot[first+COL]=loot[first+COL+1]=ArcadeLoot.BOMB;
  return true;
 }
 void update(int[] loot,long now){
  if(now<clock||seen<0||now-seen>1640){anchor=-1;tracking=false;}
  clock=now;
  int v=-1;
  for(int z=0;z<N-COL;z++){
   if(z%COL==COL-1||loot[z]!=ArcadeLoot.BOMB||loot[z+1]!=ArcadeLoot.BOMB||
       loot[z+COL]!=ArcadeLoot.BOMB||loot[z+COL+1]!=ArcadeLoot.BOMB)continue;
   v=z;break;
  }
  if(v<0||now==seen)return;
  if(anchor<0){
   anchor=v;seen=now;x.reset(v%COL);y.reset(v/COL);
   return;
  }
  long ms=now-seen;
  int limit=1+(int)(ms*RATE);
  if(Math.abs(v%COL-anchor%COL)>limit||Math.abs(v/COL-anchor/COL)>limit)return;
  if(ms>=65&&v!=anchor)tracking=true;
  x.observe(anchor%COL,v%COL,ms);
  y.observe(anchor/COL,v/COL,ms);
  seen=now;anchor=v;
 }
 boolean active(){return tracking&&anchor>=0;}
 int predict(double delay){
  if(!active()||delay<0||delay>4000)return -1;
  double ms=clock-seen+delay;
  return id(x.cell(ms),y.cell(ms));
 }
 static boolean contains(int start,int v){
  if(start<0||v<0)return false;
  int dx=v%COL-start%COL,dy=v/COL-start/COL;
  return dx>=0&&dx<=1&&dy>=0&&dy<=1;
 }
}
