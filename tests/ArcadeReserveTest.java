package dev.gbppimentel.zzz;

import java.util.Arrays;
import static dev.gbppimentel.zzz.ArcadeGrid.*;

final class ArcadeReserveTest {
 static int checks;
 static void check(boolean condition,String reason){
  if(!condition)throw new AssertionError(reason);
  checks++;
 }
 static ArcadeHunt fixture(int d,int side){
  ArcadeGrid b=new ArcadeGrid(); ArcadeHunt h=b.hunt=new ArcadeHunt();h.grid=b;
  b.at=id(14,12);b.dir=d;b.minBody=b.length=21;
  b.cells[b.at]=b.cells[b.next[b.at][d^2]]=SELF;
  // One free lane along the fresh trail. A wide escape starts beside us.
  for(int n=1,u=b.at;n<=7;n++){
   u=b.next[u][d];
   b.cells[b.next[u][side]]=SELF;
   b.cells[b.next[u][side^2]]=WALL;
  }
  b.cells[b.next[b.at][side^2]]=WALL;
  int opponent=id(1,1);
  b.cells[opponent]=BLOCK;b.features[opponent]=ArcadeItems.HEAD;
  int[] px=new int[W*540];
  for(int j=-6;j<=6;j++){
   int center=ax(opponent)+W*(ay(opponent)+j);
   Arrays.fill(px,center-6,center+7,0xff0000);
  }
  h.threats.update(b,px,1000);h.goals(1000);h.compareExits();h.measureRoom();
  Arrays.fill(h.race,0);
  return h;
 }
 static void unchanged(ArcadeHunt h,int d,String reason){
  Arrays.fill(h.race,0);Arrays.fill(h.exposure,0);
  h.reserve.compare(h);
  check(h.race[d]==0&&h.exposure[d]==0,reason);
 }
 static void wideBend(){
  for(int d=0;d<4;d++)for(int side:new int[]{(d+1)&3,(d+3)&3}){
   for(int mode=0;mode<7;mode++){
    ArcadeHunt h=fixture(d,side);ArcadeGrid b=h.grid;
    Arrays.fill(b.cells,OPEN);b.cells[b.at]=SELF;b.cells[b.next[b.at][d^2]]=SELF;
    b.minBody=b.length=40;
    Arrays.fill(h.reach,4);Arrays.fill(h.room,34);Arrays.fill(h.arrival,10000);
    Arrays.fill(h.margin,40);Arrays.fill(h.race,0);Arrays.fill(h.exposure,0);
    int inside=b.next[b.at][side],exit=b.next[b.at][d],third=b.next[b.next[exit][d]][d];
    b.cells[b.next[b.next[b.next[inside][side]][side]][side]]=SELF;
    h.coil[side]=184;h.coil[d]=90;h.arrival[exit]=444;
    h.race[side^2]=2300; // Only the forward lane can be the wide escape.
    if(mode==1)h.coil[side]=155;
    if(mode==2)b.length=22;
    if(mode==3)h.arrival[third]=300;
    if(mode==4)b.cells[inside]=BEAN;
    if(mode==5)h.arrival[exit]=380;
    if(mode==6)h.coil[d]=138;
    h.reserve.compare(h);
    check((h.exposure[side]==3900)==(mode==0),"long bend "+d+" "+side+" case "+mode+" "+Arrays.toString(h.reserve.width));
   }
  }
 }
 static void tightBend(){
  for(int d=0;d<4;d++)for(int side:new int[]{(d+1)&3,(d+3)&3}){
   for(int mode=0;mode<15;mode++){
    ArcadeHunt h=fixture(d,side);
    ArcadeGrid b=h.grid;
    // Mirror the short turn on the rim in the second 50674 route.
    // The forward tile goes deeper into the bend. Leave a lane on
    // the opposite side and rule out a second, unrelated exit.
    Arrays.fill(b.cells,OPEN);
    b.at=id(14-8*DX[side],12-8*DY[side]);
    int turn=b.next[b.at][d],escape=b.next[b.at][side];
    b.cells[b.at]=SELF;b.cells[b.next[b.at][side^2]]=WALL;
    b.cells[b.next[b.at][d^2]]=SELF;
    b.minBody=b.length=23;
    Arrays.fill(h.arrival,10000);Arrays.fill(h.reach,3);
    Arrays.fill(h.margin,13);Arrays.fill(h.room,30);
    Arrays.fill(h.race,0);Arrays.fill(h.exposure,0);Arrays.fill(b.danger,0);
    h.room[turn]=11;h.arrival[escape]=536;
    h.coil[d]=225;h.coil[side]=53;h.race[side]=3150;
    for(int k=1,p=b.at;k<=6;k++){
     p=b.next[p][d];b.cells[b.next[p][side]]=SELF;
     b.cells[b.next[p][side^2]]=WALL;
    }
    if(mode==1)b.cells[turn]=BEAN;
    if(mode==2)h.coil[d]=125;
    if(mode==3)h.margin[d]=27;
    if(mode==4)h.room[turn]=28;
    if(mode==5)h.arrival[escape]=320;
    if(mode==6)b.danger[escape]=1;
    if(mode==7)h.margin[side]=8;
    if(mode==8)h.coil[side]=155;
    if(mode==9)h.exposure[side]=3200;
    if(mode==10)b.cells[b.next[escape][side]]=BLOCK;
    if(mode==11)b.motion.covered=true;
    if(mode==12)h.position.pursuing=true;
    if(mode==13)h.invincible=true;
    if(mode==14)b.minBody=11;
    h.reserve.compare(h);
    check((h.race[d]>=7600)==(mode==0),"rim turn "+d+" "+side+" case "+mode);
   }
  }
 }
 static void approachingBend(){
  int[] px=new int[W*540];
  for(int d=0;d<4;d++)for(int side:new int[]{(d+1)&3,(d+3)&3}){
   for(int mode=0;mode<17;mode++){
    ArcadeGrid b=new ArcadeGrid();ArcadeHunt h=b.hunt=new ArcadeHunt();
    b.at=id(14,12);b.dir=d;b.length=b.minBody=22;
    h.grid=b;h.start=1000;
    int in=b.next[b.at][d],out=b.next[b.at][side];
    b.cells[b.at]=b.cells[b.next[b.at][d^2]]=SELF;
    b.cells[b.next[b.at][side^2]]=WALL;
    int enemy=b.at;
    for(int k=0;k<6;k++)enemy=b.next[enemy][side^2];
    b.cells[enemy]=BLOCK;b.features[enemy]=ArcadeItems.HEAD;
    int color=mode==1?0xff0000:mode==2?0x6d40f5:0xff09ff;
    for(int k=-6;k<=6;k++){
     int c=ax(enemy)+(ay(enemy)+k)*W;Arrays.fill(px,c-6,c+7,color);
    }
    h.threats.update(b,px,1000);
    h.room[in]=29;h.room[out]=38;h.coil[d]=150;h.coil[side]=60;
    h.margin[d]=40;h.margin[side]=43;h.reach[out]=3;
    h.reserve.width[d]=78;h.reserve.width[side]=77;
    Arrays.fill(h.arrival,900);
    long time=52000;
    if(mode==3)time=111000;
    if(mode==4)h.invincible=true;
    if(mode==5)h.chase.active=true;
    if(mode==6)b.motion.covered=true;
    if(mode==7)b.cells[in]=DIAMOND;
    if(mode==8)h.reserve.width[side]=45;
    if(mode==9)b.cells[b.next[out][side]]=SPEED;
    if(mode==10)h.arrival[b.next[b.next[out][side]][side]]=320;
    if(mode==11)h.room[out]=32;
    if(mode==12)b.danger[out]=1;
    if(mode==13)h.coil[side]=97;
    if(mode==14)h.exposure[side]=1200;
    if(mode==15)h.coasting=true;
    if(mode==16)h.position.pursuing=true;
    h.reserve.unwind(h,time);
    check((h.race[d]>0)==(mode==0||mode==2),"early bend "+d+" "+side+" case "+mode);
    check(h.race[side]==0,"keep outside lane");
   }
  }
 }
 public static void main(String[] args){
  approachingBend();
  wideBend();tightBend();
  for(int d=0;d<4;d++)for(int delta:new int[]{1,3}){
   int side=(d+delta)&3;
   ArcadeHunt h=fixture(d,side);ArcadeGrid b=h.grid;
   int escape=b.next[b.at][side];
   h.reserve.compare(h);
   check(h.reserve.width[side]>h.reserve.width[d],"wide lane");
   check(h.exposure[d]>0&&h.race[d]>0,"fresh trail lane");
   check(h.exposure[side]==0&&h.race[side]==0,"keep the escape open");
   h.invincible=true;unchanged(h,d,"active star");h.invincible=false;
   h.coasting=true;unchanged(h,d,"fading star");h.coasting=false;
   h.position.pursuing=true;unchanged(h,d,"pursuit");h.position.pursuing=false;
   b.motion.covered=true;unchanged(h,d,"covered");b.motion.covered=false;
   b.danger[escape]=1;unchanged(h,d,"nearby enemy");b.danger[escape]=0;
   b.features[escape]=ArcadeItems.SPIKE;unchanged(h,d,"mine");b.features[escape]=0;
   h.arrival[escape]=210;unchanged(h,d,"early crossing");h.arrival[escape]=10000;
   h.arrival[b.next[escape][side]]=210;unchanged(h,d,"second step blocked");
   h.arrival[b.next[escape][side]]=10000;
   b.cells[escape]=SPEED;unchanged(h,d,"boost");b.cells[escape]=OPEN;
   h.threats.reset();unchanged(h,d,"open board");
  }
  System.out.println(checks+" reserve checks passed");
 }
}
