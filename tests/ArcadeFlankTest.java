package dev.gbppimentel.zzz;

import java.util.Arrays;
import static dev.gbppimentel.zzz.ArcadeGrid.*;

public final class ArcadeFlankTest {
 static void check(boolean result,String label){if(!result)throw new AssertionError(label);}
 static ArcadeHunt scene(int d,int flank,int edge,int lead,int ahead,int heading){
  ArcadeGrid b=new ArcadeGrid();
  ArcadeHunt h=b.hunt=new ArcadeHunt(); h.grid=b;
  b.at=id(d==0?28-edge:d==2?edge:13,d==1?24-edge:d==3?edge:10);
  b.dir=d;b.length=b.minBody=24;
  b.cells[b.at]=b.cells[b.next[b.at][d^2]]=SELF;
  int y=b.at;
  for(int i=0;i<lead;i++)y=b.next[y][d];
  for(int i=0;i<ahead;i++)y=b.next[y][flank];
  int neck=b.next[y][heading^2];
  b.cells[y]=b.cells[neck]=BLOCK;
  h.loot[y]=ArcadeLoot.TROPHY;h.loot[neck]=ArcadeLoot.BODY;
  Arrays.fill(h.arrival,10000);Arrays.fill(h.margin,32);Arrays.fill(h.reach,3);
  h.gold.update(b,h.loot,1000,false);
  check(h.gold.head()==y&&h.gold.dir()==heading,"yellow fixture");
  return h;
 }
 static void none(ArcadeHunt h,int d,String reason){check(ArcadeFlank.risk(h,d)==0,reason);}
 public static void main(String[] args){
  for(int d=0;d<4;d++)for(int delta:new int[]{1,3}){
   int side=(d+delta)&3,away=side^2;
   ArcadeHunt h=scene(d,side,2,1,2,d);
   ArcadeGrid b=h.grid;
   check(ArcadeFlank.risk(h,d)>0,"parallel trap "+d+" "+side);
   none(h,away,"safest route");
   h.invincible=true;none(h,d,"star");h.invincible=false;
   b.motion.covered=true;none(h,d,"hidden");b.motion.covered=false;
   int out=b.next[b.at][away];
   b.cells[out]=SELF;none(h,d,"blocked escape");b.cells[out]=OPEN;
   b.features[out]=ArcadeItems.SPIKE;none(h,d,"spike");b.features[out]=0;
   h.arrival[out]=75;none(h,d,"rival on escape");h.arrival[out]=10000;
   b.dir=side;none(h,d,"reverse");b.dir=d;
   check(ArcadeFlank.risk(scene(d,side,5,5,1,d),d)>0,"yellow pinned against wall");
   none(scene(d,side,3,1,2,side),d,"yellow retreating");
   none(scene(d,side,4,2,0,d^2),d,"aligned contact");
   none(scene(d,side,9,1,2,d),d,"interior");
  }
  System.out.println("Flank checks passed");
 }
}
