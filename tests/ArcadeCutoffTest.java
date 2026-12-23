package dev.gbppimentel.zzz;
import static dev.gbppimentel.zzz.ArcadeGrid.*;
import java.util.Arrays;
final class ArcadeCutoffTest {
 static int checks;
 static void verify(boolean ok,String label){checks++;if(!ok)throw new AssertionError(label);}
 static ArcadeHunt scene(int dir){
  ArcadeGrid b=new ArcadeGrid();
  ArcadeHunt h=b.hunt=new ArcadeHunt();
  h.grid=b;b.at=id(14,12);b.length=b.minBody=28;b.steps=38;
  b.dir=(dir+3)&3;b.phase=.03;
  Arrays.fill(h.arrival,10000);Arrays.fill(h.margin,32);
  return h;
 }
 static void shift(ArcadeGrid b,int d){
  b.prev=b.at;b.dir=d;b.at=b.next[b.at][d];b.advance();
 }
 static void crossings(){
  for(int d=0;d<4;d++){
   ArcadeHunt h=scene(d);ArcadeGrid b=h.grid;
   ArcadeCutoff cut=new ArcadeCutoff();
   verify(cut.preference(h,2890)==0,"requires a crossing");
   cut.begin(h,d,3000);shift(b,d);
   int first=cut.preference(h,3180);
   shift(b,d);int second=cut.preference(h,3360);
   shift(b,d);int third=cut.preference(h,3540);
   verify(first>second&&second>0&&third==0,"two fresh steps, then release");
   for(int mode=0;mode<24;mode++){
    h=scene(d);b=h.grid;cut=new ArcadeCutoff();
    cut.begin(h,d,3000);shift(b,d);long t=3180;
    int x=b.next[b.at][d],y=b.next[x][d],z=b.next[y][d];
    switch(mode){
     case 0:b.cells[x]=BLOCK;break;
     case 1:b.cells[y]=SELF;break;
     case 2:b.cells[z]=WALL;break;
     case 3:b.features[x]=ArcadeItems.HEAD;break;
     case 4:b.features[y]=ArcadeItems.SPIKE;break;
     case 5:b.motion.covered=true;break;
     case 6:h.coasting=true;break;
     case 7:h.invincible=true;break;
     case 8:h.arrival[x]=210;break;
     case 9:h.arrival[y]=320;break;
     case 10:b.crossing[x]=24;break;
     case 11:b.risk[y]=16;break;
     case 12:b.danger[z]=5;break;
     case 13:b.steps++;break;
     case 14:b.dir=(d+1)&3;break;
     case 15:b.at=y;break;
     case 16:t=3420;break;
     case 17:t=3040;break;
     case 18:h.exposure[d]=1950;break;
     case 19:h.race[d]=1250;break;
     case 20:h.margin[d]=5;break;
     case 21:h.position.waiting=true;break;
     case 22:h.loot[z]=ArcadeLoot.STAR;break;
     case 23:b.cells[b.next[y][(d+1)&3]]=b.cells[b.next[y][(d+3)&3]]=BLOCK;break;
    }
    verify(cut.preference(h,t)==0,"cancel crossing "+mode);
    h=scene(d);shift(h.grid,d);shift(h.grid,d);
    verify(cut.preference(h,3360)==0,"expired crossing "+mode);
   }
  }
 }
 static void earlyCrossing(){
  int[] px=new int[W*540];
  for(int course=0;course<4;course++)for(int turn:new int[]{1,3})for(int gap:new int[]{7,8})
   for(int mode=0;mode<13;mode++){
    ArcadeHunt h=scene((course+1)&3);
    ArcadeGrid b=h.grid;
    int side=(course+turn)&3;
    // A four-tile clear crossing as a fast rival closes the outside lane.
    int rim=mode==1?10:mode==2?3:7;
    b.at=id(14+(14-rim)*DX[course],12+(12-rim)*DY[course]);
    int v=b.next[b.at][side],tip=v;
    for(int n=0;n<gap;n++)tip=b.next[tip][course^2];
    int neck=b.next[tip][course^2],rear=b.next[neck][course^2];
    Arrays.fill(px,0);
    int color=mode==3?0xffff00ff:mode==12?0xff202044:0xffff0000;
    for(int z:new int[]{tip,neck,rear}){
     int k=ay(z)*W+ax(z);
     for(int j=-6;j<=6;j++)Arrays.fill(px,k+j*W-6,k+j*W+7,color);
    }
    b.cells[neck]=b.cells[rear]=BLOCK;
    b.features[neck]=ArcadeItems.HEAD;
    if(mode!=4)h.threats.update(b,px,3000);
    b.steps++;b.cells[tip]=BLOCK;b.features[neck]=ArcadeItems.NONE;
    b.features[tip]=ArcadeItems.HEAD;
    h.threats.update(b,px,mode==5?3380:3180);
    if(mode==6)b.cells[b.next[v][side]]=WALL;
    if(mode==7)h.position.pursuing=true;
    if(mode==8)h.position.waiting=true;
    if(mode==9)b.motion.covered=true;
    if(mode==10)b.features[b.next[v][side]]=ArcadeItems.SPIKE;
    if(mode==11)b.turn=side;
    int chosen=ArcadeCutoff.choose(h);
    verify(chosen==(mode==0||mode==12?side:-1),"extended crossing "+mode+" at "+gap+" heading "+course+" side "+turn+" got "+chosen);
   }
 }
 public static void main(String[] args){
  earlyCrossing();
  crossings();
  int[] pixels=new int[W*540];
  for(int d=0;d<4;d++)for(int q=1;q<=3;q+=2)for(int dist=2;dist<=6;dist++){
   ArcadeGrid b=new ArcadeGrid();
   ArcadeHunt h=b.hunt=new ArcadeHunt();
   h.grid=b;b.dir=d;b.at=id(14,12);b.length=b.minBody=30;b.turn=-1;b.phase=.08;
   int side=(d+q)&3,v=b.next[b.at][side],p=v;
   for(int i=0;i<dist;i++)p=b.next[p][d^2];
   int neck=b.next[p][d^2];
   b.cells[p]=b.cells[neck]=BLOCK;
   b.features[p]=ArcadeItems.HEAD;
   Arrays.fill(pixels,0);
   for(int tile:new int[]{p,neck})for(int k=-6;k<=6;k++){
    int z=ax(tile)+W*(ay(tile)+k);
    Arrays.fill(pixels,z-6,z+7,0xff0000);
   }
   h.threats.update(b,pixels,3000);
   int turn=ArcadeCutoff.choose(h);
   verify(turn==(dist>=4?side:-1),"gap "+dist+" side "+side+" move "+turn+" penalty "+h.threats.penalty(v,1));
   b.cells[b.next[v][side]]=WALL;
   verify(ArcadeCutoff.choose(h)<0,"wall");
   b.cells[b.next[v][side]]=OPEN;
   b.motion.covered=true;
   verify(ArcadeCutoff.choose(h)<0,"popup");
   b.motion.covered=false;
   b.cells[neck]=OPEN;
   verify(ArcadeCutoff.choose(h)<0,"no neck");
  }
  System.out.println(checks+" pursuit checks passed");
 }
}
