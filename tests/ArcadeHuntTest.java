package dev.gbppimentel.zzz;
import java.util.Random;
import static dev.gbppimentel.zzz.ArcadeGrid.*;
final class ArcadeHuntTest {
 static int checks;
 static void check(boolean ok,String label){if(!ok)throw new AssertionError(label);checks++;}
 static ArcadeGrid make(){
  ArcadeGrid g=new ArcadeGrid();g.dir=0;g.at=id(10,10);g.length=7;g.steps=20;
  for(int i=0;i<7;i++)g.cells[g.at-i]=SELF;
  return g;
 }
 static void opponent(ArcadeGrid grid,int[] pixels,int tip,int size){
  for(int i=0;i<size;i++){
   int z=tip+i;
   grid.cells[z]=BLOCK;
   if(i==0)grid.features[z]=ArcadeItems.HEAD;
   int center=ay(z)*W+ax(z);
   for(int y=-6;y<=6;y++)java.util.Arrays.fill(pixels,center+y*W-6,center+y*W+7,i==0?0xff0000:0xff387d);
  }
 }
 static void spiral(){
  ArcadeGrid g=new ArcadeGrid();ArcadeHunt h=new ArcadeHunt();h.grid=g;
  g.at=id(14,12);g.dir=0;g.steps=80;g.minBody=g.length=30;
  int u=g.at,step=g.steps;
  // The recent trail curls around the next tile to the right.
  for(int d:new int[]{2,2,3,3,3,0,0,0,0,0,0,1,1,1,1,1,1,2,2,2,2,2,2}){
   u=g.next[u][d];g.trail[u]=step--;g.cells[u]=SELF;
  }
  h.compareExits();java.util.Arrays.fill(h.reach,3);h.compareRoutes();
  check(h.coil[0]>=295&&h.coil[0]-h.coil[1]>=45,"measure continuous trail around new tile");
  check(h.exposure[0]>0&&h.exposure[1]==0,"favor lower sweep with open exit");
  h.invincible=true;h.compareRoutes();
  check(h.exposure[0]==0,"ignore spiral during star");
  h.invincible=false;g.trail[g.at-1]=0;h.compareRoutes();
  check(h.coil[0]==0&&h.exposure[0]==0,"end at a gap in the observed trail");
 }
 static void normalHead(){
  int[] px=new int[W*540];
  java.util.Arrays.fill(px,0xff1ec6d9);
  ArcadeGrid g=new ArcadeGrid();g.hunt=new ArcadeHunt();
  int x=256,y=158,k=y*W+x;
  for(int j=-7;j<=7;j++)java.util.Arrays.fill(px,k+j*W-6,k+j*W+38,0xfffe492b);
  for(int i=-2;i<=2;i++){px[k-3*W+i]=0xffffffff;px[k+4*W+i]=0xffffffff;}
  check(g.orangeFacing(px,x,y,0)==2,"horizontal eyes connected to orange neck");
  g.planned=104153;g.changed=104463;g.ex=371;g.ey=175;g.dir=3;
  check(g.find(px,104979)==2&&Math.abs(g.ex-x)<=1,"reacquire after false score glint");
  check(g.stalled(px,104979)==1,"turn away from wall on recovery");
  check(g.stalled(px,105010)==-1,"suppress duplicate turn");
  for(int j=-7;j<=7;j++)java.util.Arrays.fill(px,k+j*W+9,k+j*W+38,0xff1ec6d9);
  check(g.orangeFacing(px,x,y,0)<0,"score-colored square alone cannot reacquire");
 }
 static void rainbowExit(){
  int[] px=new int[W*540];
  int[] colors={0xff86fe51,0xff46ffff,0xff697cff,0xfffd6eff,0xfffdaaaf,0xffffff71};
  for(int mode=0;mode<12;mode++){
   java.util.Arrays.fill(px,0xff1ec6d9);
   ArcadeGrid g=new ArcadeGrid();g.hunt=new ArcadeHunt();
   g.at=g.motion.next(4000,true,ax(id(15,3))+4,ay(id(15,3)),0,id(15,3),true);
   check(g.at==id(16,3),"verified outgoing lane");
   g.dir=0;g.planned=4000;g.hunt.pickedStar=1500;g.hunt.confirmedUntil=4150;
   g.hunt.starFlash(g,px,mode==10?3580:mode>=9?3820:4000);
   if(mode>=9){
    g.motion.covered=mode!=11;
    g.trail[id(28,2)]=g.steps=20;
    int k=ay(id(28,4))*W+ax(id(28,4));
    for(int y=-6;y<=6;y++)java.util.Arrays.fill(px,k+W*y-6,k+W*y+7,colors[1]);
    check(g.hunt.lastClear(id(28,4),g.planned,g.motion.covered)==(mode==9),"only recent forecast may bridge a missing scan");
   }
   for(int i=0;i<colors.length;i++){
    int v=id((mode>=6&&mode<=8?25:28)-i,3),k=ay(v)*W+ax(v);
    for(int y=-6;y<=6;y++)java.util.Arrays.fill(px,k+W*y-6,k+W*y+7,mode==1?colors[2]:colors[i]);
   }
   if(mode==2)g.hunt.confirmedUntil=0;
   if(mode==3)g.planned=6120;
   if(mode==4)g.trail[id(28,2)]=g.trail[id(28,4)]=g.steps=20;
   if(mode==5)g.hunt.pickedStar=0;
   if(mode==7)g.trail[id(26,5)]=g.steps=25;
   if(mode==8)g.command=6100;
   check(g.ribbon(px,6250)<0,"require second reading");
   check(g.ribbon(px,6350)==(mode==0||mode==6||mode==9?1:-1),"two frames and a safe runway "+mode);
   check(g.ribbon(px,6400)<0,"no duplicate rescue press");
  }
 }
 static void splitTip(){
  ArcadeGrid g=make();g.at=id(14,16);g.dir=1;
  int[] p=new int[W*540];int marker=id(13,14);
  ArcadeThreats threats=new ArcadeThreats();
  for(int y=12;y<=15;y++){
   int u=id(13,y),k=ay(u)*W+ax(u);
   if(y<15)g.cells[u]=BLOCK;
   for(int j=-6;j<=6;j++)java.util.Arrays.fill(p,k+j*W-6,k+j*W+7,y==14?0xffff00ff:0xffde38ff);
  }
  g.features[marker]=ArcadeItems.HEAD;threats.update(g,p,1000);
  g.steps++;g.cells[marker+COL]=BLOCK;threats.update(g,p,1185);
  check(threats.penalty(id(13,16),1)>=7000,"pink moving beyond its brightest tile");
  check(threats.penalty(id(12,16),1)>=900,"pink turns ahead of a partial head");
  check(threats.tier(id(13,15))==0,"one rival only");
  for(int mode=0;mode<3;mode++){
   threats.reset();
   g.cells[marker]=g.cells[marker+COL]=OPEN;
   g.features[marker]=ArcadeItems.NONE;
   g.cells[marker-COL]=mode==2?OPEN:BLOCK;
   threats.update(g,p,1500);g.steps++;
   g.cells[marker]=g.cells[marker+COL]=BLOCK;
   g.features[marker]=ArcadeItems.HEAD;
   int k=ay(marker+COL)*W+ax(marker+COL);
   for(int j=-6;j<=6;j++)java.util.Arrays.fill(p,k+j*W-6,k+j*W+7,mode==1?0xff180808:0xffde38ff);
   threats.update(g,p,1685);
   check(threats.arrivalTier(marker+COL)==(mode==0?ArcadeThreats.PINK:0),"two new segments need a matching tip and old trail "+mode);
   check(threats.tier(marker+COL)==0,"a leading fragment is not a second head");
   if(mode==0)check(threats.penalty(id(13,16),1)>=7000,"two fresh segments project the real tip");
  }
  g.cells[marker-COL]=BLOCK;
  ArcadeHunt h=new ArcadeHunt();h.grid=g;
  h.threats.reset();g.cells[marker+COL]=OPEN;h.threats.update(g,p,2000);
  g.steps++;g.cells[marker+COL]=BLOCK;h.threats.update(g,p,2185);
  h.mapRivals();
  check(h.arrival[id(13,16)]<=110,"estimate from the forward edge");
  check(h.arrival[id(12,16)]<=220,"time to reach diagonal");
  threats.reset();check(threats.penalty(id(13,16),1)==0&&threats.arrivalTier(marker+COL)==0,"reset extension");
 }
 static void positioning(){
  int[] p=new int[W*540];
  ArcadeHunt h=new ArcadeHunt();
  ArcadeGrid g=make();
  g.minBody=g.length=18;
  opponent(g,p,g.at+3,5);
  h.threats.update(g,p,1000);
  check(!h.threats.favorableClash(g,true),"one sighting is insufficient");
  g=make();g.minBody=g.length=18;
  opponent(g,p,g.at+2,5);
  h.threats.update(g,p,1185);
  check(h.threats.favorableClash(g,false),"face a verified approaching smaller head");
  g.cells[g.at+1+COL]=BLOCK;
  check(!h.threats.favorableClash(g,true),"no contact with a crossing body");
  g.cells[g.at+1+COL]=OPEN;
  g.length=7;
  check(!h.threats.favorableClash(g,true),"require visible length advantage");
  g.length=18;g.dir=1;
  check(!h.threats.favorableClash(g,true),"no sideways impact");

  // A narrow lane is apparently open to the right, but the red head
  // will reach its only exit first. Compare that side with the free turn.
  g=make();h=new ArcadeHunt();h.grid=g;
  for(int n=1;n<=4;n++){
   g.cells[g.at+n+COL]=WALL;
   g.cells[g.at+n-COL]=SELF;
  }
  opponent(g,p,g.at+6,4);
  h.threats.update(g,p,2000);
  h.compareExits();
  check(h.space(g.at+1,8)>30,"static flood misses closing lane");
  check(h.margin[0]<5&&h.margin[1]>15&&h.race[0]>2000,"rival reaches exit first");
  g.cells[g.at+1]=BEAN;
  check(h.decide(g,p,2185)!=0,"decline food inside closing lane");
  h.invincible=true;h.compareExits();
  check(h.race[0]==0,"star removes closing lane penalty");
  // A stopped rainbow head pointing at the right boundary can still
  // turn. Do not repeat the input or trust a stale tint.
  g=new ArcadeGrid();g.hunt=new ArcadeHunt();g.dir=0;
  g.ex=g.starEyes.x=ax(id(28,1));g.ey=g.starEyes.y=ay(id(28,1));
  g.starEyes.rainbow=true;g.hunt.confirmedUntil=1400;g.changed=900;
  java.util.Arrays.fill(p,0xff1ec6d9);
  check(g.stalled(p,940)==-1,"wait for a stationary head");
  check(g.stalled(p,1020)==1,"take the longer runway");
  check(g.stalled(p,1080)==-1,"no repeated wall command");
  check(g.stalled(p,1500)==-1,"do not rely on expired star");
  g.hunt.confirmedUntil=3200;g.ex=g.starEyes.x=ax(id(27,1));g.changed=1810;
  g.planned=1550;
  check(g.stalled(p,1820)==-1,"keep the current plan while the clock is live");
  g.changed=1940;
  check(g.stalled(p,1950)==1,"late recovery one square before the boundary");
  check(g.stalled(p,2060)==-1,"one rescue turn per reading");
  g.ex=g.starEyes.x=ax(id(24,1));g.changed=2560;
  check(g.stalled(p,2580)==-1,"no rescue in mid-lane");
 }
 static void starClock(){
  ArcadeGrid g=make();ArcadeHunt h=new ArcadeHunt();
  h.pickedStar=8000;h.starUntil=16100;g.minBody=22;g.length=0;
  for(int i=0;i<10;i++){
   long t=8000+new int[]{4670,6600,6750,7699,7700,6100,6100,6100,6100,6100}[i];
   h.confirmedUntil=t+(i==5?0:150);g.motion.covered=i==6;
   g.noiseWalls=i==7?19:0;g.length=i==8?20:0;g.minBody=i==9?3:22;
   h.starState(g,t,0xff98cd);
   check(h.invincible==(i<4),"verified rainbow window "+i);
   check(h.coasting==(i>=2),"brake before visual expiry "+i);
   if(i==1||i==3){
    check(h.followStar(t),"current rainbow");
    check(!h.followStar(t+150),"no stale forecast crossing");
   }
  }
  h.pickedStar=9000;h.starUntil=17100;h.confirmedUntil=9250;
  g.minBody=20;g.length=0;h.starState(g,14200,0x42edff);
  check(h.invincible&&h.coasting,"conservative original fade without recent evidence");
  h.starState(g,14700,0x42edff);check(!h.invincible,"old pickup cannot grant extension");
 }
 public static void main(String[] args)throws Exception{
  starClock();
  rainbowExit();splitTip();spiral();normalHead();positioning();
  ArcadeHunt forage=new ArcadeHunt();ArcadeGrid map=make();
  forage.grid=map;int from=map.at+1,dest=from+1;
  forage.target[from]=1100;forage.target[dest]=1205;
  check(forage.approach(from,dest,1)>0,"close on a distant pickup");
  check(forage.approach(dest,from,2)<0,"do not loop at constant range");
  map.danger[dest]=5;
  check(forage.approach(from,dest,1)==0,"do not pursue through a head");
  map.danger[dest]=0;forage.position.waiting=true;
  check(forage.approach(from,dest,1)==0,"first wave takes priority");
  forage.position.waiting=false;forage.position.pursuing=true;
  check(forage.approach(from,dest,1)==0,"yellow remains the target");
  for(int mode=0;mode<8;mode++){
   ArcadeHunt test=new ArcadeHunt();ArcadeGrid board=make();test.grid=board;
   int tile=board.at+1;
   int[] view=new int[W*540];java.util.Arrays.fill(view,0xff1ec6d9);
   test.invincible=true;test.confirmedUntil=1250;
   test.starFlash(board,view,1000);
   board.cells[tile]=WALL;
   if(mode==1)test.invincible=false;
   if(mode==2)test.coasting=true;
   if(mode==3)board.features[tile]=ArcadeItems.SPIKE;
   if(mode==4)board.features[tile+COL]=ArcadeItems.SPIKE;
   if(mode==5)board.trail[tile]=board.steps;
   if(mode==6)test.confirmedUntil=1010;
   test.starFlash(board,view,mode==7?1300:1190);
   check(board.cells[tile]==(mode==0?OPEN:WALL),"flash evidence "+mode);
   board.cells[tile]=WALL;
   test.starFlash(board,view,1220);
   check(board.cells[tile]==WALL,"never reopen a second covered reading");
  }
  int[] empty=new int[W*540];
  ArcadeHunt h=new ArcadeHunt();
  ArcadeGrid g=make();
  g.cells[g.at+COL]=BEAN;
  check(h.decide(g,empty,1000)==1,"adjacent bean");
  check("Collecting Beans".equals(h.intent),"describe actual target");
  g=make();
  g.cells[g.at+COL]=DIAMOND;
  g.cells[g.at+2*COL]=WALL;
  g.cells[g.at+COL-1]=g.cells[g.at+COL+1]=WALL;
  check(h.decide(g,empty,2000)!=1,"pocket");
  g=make();g.cells[g.at+1]=WALL;g.cells[g.at+COL]=BLOCK;
  check(h.decide(g,empty,3000)==3,"free exit");
  Random rng=new Random(0);
  for(int k=0;k<360;k++){
   g=make();
   for(int j=0;j<90;j++){
    int tile=rng.nextInt(N);
    if(g.cells[tile]==OPEN)g.cells[tile]=j<75?WALL:j<80?BEAN:BLOCK;
   }
   h.threats.reset();
   int d=h.decide(g,empty,4100+k*180);
   if(d<0)continue;
   check(d!=2&&g.safe(g.next[g.at][d]),"invalid route");
  }
  System.out.println(checks+" Snake Duel route checks passed");
 }
}
