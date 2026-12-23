package dev.gbppimentel.zzz;
import static dev.gbppimentel.zzz.ArcadeGrid.*;
import java.util.Arrays;

final class ArcadeLaneTest {
 static int checks;
 static void check(boolean pass,String name){if(!pass)throw new AssertionError(name);checks++;}
 final ArcadeGrid b=new ArcadeGrid();
 final ArcadeHunt h=new ArcadeHunt();
 int sample(int side,int d,int step,int gap,int scenario){
  int x=side==0?27:side==2?1:14+DX[d]*step;
  int y=side==1?23:side==3?1:12+DY[d]*step;
  int at=id(x,y),outer=b.next[at][side];
  int tip=id(outer%COL-DX[d]*gap,outer/COL-DY[d]*gap);
  h.grid=b;b.at=at;b.dir=d;b.turn=-1;b.steps=100+step;b.minBody=b.length=20;
  Arrays.fill(b.cells,OPEN);Arrays.fill(h.loot,0);Arrays.fill(b.trail,0);
  b.cells[at]=SELF;
  int v=at;
  for(int i=0;i<6;i++){
   v=b.next[v][d^2];
   if(scenario==1&&i==1)continue;
   b.cells[v]=SELF;b.trail[v]=b.steps-i;
  }
  int neck=b.next[tip][d^2];
  b.cells[tip]=b.cells[neck]=BLOCK;
  h.loot[tip]=ArcadeLoot.TROPHY;h.loot[neck]=ArcadeLoot.BODY;
  if(scenario==2)b.cells[outer]=WALL;
  if(scenario==3)b.cells[b.next[outer][d^2]]=BLOCK;
  if(scenario==4)b.length=6;
  if(scenario==5)b.motion.covered=true;
  h.gold.update(b,h.loot,3000+step*180,false);
  return h.lane.update(h,3000+step*180);
 }
 void setup(int side,int d,int scenario){
  int gap=scenario==6?3:5;
  check(sample(side,d,0,gap,scenario)<0,"no unverified hook");
  check(sample(side,d,1,gap,scenario)<0,"wait for two observations");
  int choice=sample(side,d,2,gap,scenario);
  check(choice==(scenario==0?side:-1),"hook "+side+" scenario "+scenario+" returned "+choice);
 }
 static void checkLength(){
  ArcadeGrid b=new ArcadeGrid();b.hunt=new ArcadeHunt();
  b.at=id(12,12);b.dir=0;b.walls=22;b.noiseWalls=2;b.minBody=22;b.length=7;
  b.cells[b.at-1]=SELF;
  for(int i=0;i<4;i++)b.advance();
  check(b.minBody==22,"brief effects do not shorten trail");
  for(int i=0;i<14;i++)b.advance();
  check(b.minBody==10,"mines do not prevent length updates");
  b.minBody=22;b.hunt.invincible=true;
  for(int i=0;i<14;i++)b.advance();
  check(b.minBody==22,"protect a rainbow trail");
 }
 static void checkClashRecovery(){
  for(int d=0;d<4;d++)for(int mode=0;mode<10;mode++){
   ArcadeGrid b=new ArcadeGrid();b.hunt=new ArcadeHunt();
   b.at=id(14,12);b.dir=d;b.length=7;b.minBody=41;b.steps=100;
   b.cells[b.next[b.at][d^2]]=SELF;
   int p=id(9,7);
   for(int z=0;z<4;z++)b.trail[p+z]=b.steps-(34+z);
   for(int i=0;i<5;i++){
    for(int z=0;z<4;z++)b.cells[p+z]=OPEN;
    if(mode==1)b.cells[p+2]=BLOCK;
    if(mode==2)b.features[p+2]=ArcadeItems.SPIKE;
    if(mode==3)b.cells[p]=SELF;
    if(mode==4)b.trail[p+1]=0;
    if(mode==5)b.hunt.starUntil=200;
    if(mode==6)b.motion.covered=true;
    if(mode==7)b.hunt.invincible=true;
    if(mode==8)b.noiseWalls=19;
    if(mode==9)b.hunt.coasting=true;
    b.advance();
    if(i<4)check(b.minBody==41,"wait for repeated loss");
   }
   int expected=mode==0?35:mode>=6&&mode<=8?41:39;
   check(b.minBody==expected,"recovery mode "+mode+" dir "+d);
   if(mode==0)check(b.cells[p]==OPEN&&b.cells[p+3]==OPEN,"clear only confirmed tiles");
  }
 }
 public static void main(String[] args){
  for(int side=0;side<4;side++)for(int turn=1;turn<=3;turn+=2)for(int test=0;test<=6;test++)
   new ArcadeLaneTest().setup(side,(side+turn)&3,test);
  checkLength();checkClashRecovery();
  System.out.println(checks+" lane and length checks passed");
 }
}
