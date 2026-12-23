package dev.gbppimentel.zzz;
import static dev.gbppimentel.zzz.ArcadeGrid.*;
import java.util.Arrays;

final class ArcadePursuitTest {
 private static int checks;
 private static final int[] pixels=new int[W*540];
 private static void check(boolean b,String name){
  if(!b)throw new AssertionError(name);
  checks++;
 }
 private static void draw(ArcadeGrid b,int cell,int rgb,boolean front){
  b.cells[cell]=BLOCK;
  b.features[cell]=front?ArcadeItems.HEAD:ArcadeItems.NONE;
  int center=ay(cell)*W+ax(cell);
  for(int j=-6;j<=6;j++)Arrays.fill(pixels,center+j*W-6,center+j*W+7,rgb);
 }
 private static void test(int d,int toward,int rgb){
  ArcadeGrid b=new ArcadeGrid();ArcadeHunt h=b.hunt=new ArcadeHunt();h.grid=b;
  ArcadePursuit c=h.chase;
  int x=id(14,12),neck=b.next[x][d^2],tail=b.next[neck][d^2];
  int step=DX[toward]+COL*DY[toward];
  int near=x+step*2,opposite=x-step*2;
  b.at=x+step*4;b.dir=toward;b.length=b.minBody=24;
  draw(b,neck,rgb,true);draw(b,tail,rgb,false);
  h.threats.update(b,pixels,1000);c.update(h);
  check(!c.active,"single sighting");
  draw(b,neck,rgb,false);draw(b,x,rgb,true);
  b.steps++;
  h.threats.update(b,pixels,1180);c.update(h);
  check(c.active&&c.penalty(near,1)>850,"pursue pivot");
  check(c.penalty(opposite,1)==0,"ignore opposite side");
  check(c.penalty(near,0)==0&&c.penalty(near,6)==0,"horizon");
  b.at=x-step*4;c.update(h);
  check(c.penalty(near,1)==0&&c.penalty(opposite,1)>850,"react to pivot change");
  b.at=x+4*step;b.features[x+step]=ArcadeItems.SPIKE;c.update(h);
  check(c.penalty(near,1)==0,"do not project through spike");
  b.features[x+step]=ArcadeItems.NONE;b.cells[x+step]=SELF;c.update(h);
  check(c.penalty(near,1)==0,"do not project through trail");
  b.cells[x+step]=OPEN;b.motion.covered=true;c.update(h);
  check(!c.active&&c.penalty(near,1)==0,"no blind activation");
  b.motion.covered=false;h.coasting=true;c.update(h);
  check(!c.active,"fading star");h.coasting=false;
  h.invincible=true;c.update(h);check(!c.active,"active star");h.invincible=false;
  h.threats.reset();c.update(h);check(!c.active,"reset");
 }
 private static void lane(int d,int side,int rgb){
  ArcadeGrid b=new ArcadeGrid();ArcadeHunt h=b.hunt=new ArcadeHunt();h.grid=b;
  int origin=b.at=id(14,12),s=DX[d]+COL*DY[d];b.dir=d;b.minBody=b.length=22;
  b.cells[origin-s]=SELF;b.cells[b.next[origin][side^2]]=WALL;
  for(int i=1;i<6;i++){
   int v=origin+s*i;
   b.cells[b.next[v][side]]=WALL;b.cells[b.next[v][side^2]]=WALL;
  }
  int x=origin+6*s;
  draw(b,x+s,rgb,true);draw(b,x+2*s,rgb,false);
  h.threats.update(b,pixels,1000);
  draw(b,x+s,rgb,false);draw(b,x,rgb,true);
  b.steps++;h.threats.update(b,pixels,1180);
  Arrays.fill(h.margin,24);Arrays.fill(h.arrival,560);Arrays.fill(h.reach,3);
  int exit=b.next[origin][side],second=b.next[exit][side];
  for(int mode=0;mode<9;mode++){
   b.cells[origin+s]=mode==1?BEAN:OPEN;
   b.danger[exit]=mode==2?1:0;
   h.exposure[side]=mode==3?3000:0;
   h.arrival[exit]=mode==4?315:560;
   b.cells[second]=mode==5?BLOCK:OPEN;
   h.position.pursuing=mode==6;
   b.motion.covered=mode==7;
   h.invincible=mode==8;
   Arrays.fill(h.race,0);
   h.chase.compare(h);
   check((h.race[d]>0)==(mode==0),"corridor "+d+" "+side+" "+mode);
   check(h.race[side]==0,"keep the escape clear");
   Arrays.fill(h.race,0);
   h.crossingPlan.compare(h);
   check((h.race[d]>0)==(mode==0),"conditional crossing "+d+" "+side+" "+mode);
   check(h.race[side]==0,"preserve side lane");
   Arrays.fill(h.race,0);
   b.length=5;
   h.crossingPlan.compare(h);
   check(h.race[d]==0&&h.race[side]==0,"no stale length");
   b.length=22;
  }
 }
 public static void main(String[] args){
  for(int d=0;d<4;d++)for(int delta:new int[]{1,3})for(int rgb:new int[]{0xff0000,0x202044})
   {test(d,(d+delta)&3,rgb);lane(d,(d+delta)&3,rgb);}
  System.out.println(checks+" pursuit prediction checks passed");
 }
}
