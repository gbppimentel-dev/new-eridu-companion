package dev.gbppimentel.zzz;
import static dev.gbppimentel.zzz.ArcadeGrid.*;
import java.util.Arrays;

final class ArcadeEdgeTest {
 static int checks;
 static void verify(boolean ok,String label){checks++;if(!ok)throw new AssertionError(label);}
 static ArcadeGrid setup(int d,int at,int bean){
  ArcadeGrid b=new ArcadeGrid();
  ArcadeHunt h=b.hunt=new ArcadeHunt();
  h.grid=b;b.at=at;b.dir=d;b.length=b.minBody=9;b.phase=.08;
  b.cells[at]=SELF;b.cells[bean]=BEAN;b.foodAge[bean]=2;b.features[bean]=ArcadeItems.BEAN;
  h.mapRivals();
  return b;
 }
 static void pickup(int d,int rim,int side){
  int other=side^2,step=DX[d]+COL*DY[d];
  ArcadeGrid b=setup(d,rim-3*step,rim);
  ArcadeHunt h=b.hunt;
  b.cells[b.next[rim][other]]=WALL;
  verify(h.edge.attempt(h,1000)==d&&h.depth==6,"approach from "+d);
  for(int i=1;i<=6;i++)verify(h.route[i]==(i<=3?d:side),"exit planned before pickup");
  b.at=rim-step;
  verify(h.edge.attempt(h,1370)==d,"last step");
  b.at=rim;b.cells[rim]=SELF;b.features[rim]=ArcadeItems.NONE;
  verify(h.edge.attempt(h,1555)==side&&h.depth==3,"turn on pickup");
  b.dir=side;b.at=b.next[rim][side];
  int next=b.next[b.at][side];
  b.danger[next]=1;
  verify(h.edge.attempt(h,1740)<0,"cancel stored exit when lane changes");
  b=setup(side,b.next[rim][other],rim);h=b.hunt;
  verify(h.edge.attempt(h,1000)==side&&h.route[2]==side,"straight along rim");
 }
 static void unsafe(int d,int rim){
  int at=rim-DX[d]-COL*DY[d],side=(d+1)&3;
  ArcadeGrid b=setup(d,at,rim);
  ArcadeHunt h=b.hunt;
  b.cells[b.next[rim][side^2]]=WALL;
  int exit=b.next[rim][side],third=b.next[b.next[exit][side]][side];
  b.cells[third]=BLOCK;
  verify(h.edge.attempt(h,1000)<0,"two steps do not make an exit");
  b.cells[third]=OPEN;b.features[exit]=ArcadeItems.SPIKE;
  verify(h.edge.attempt(h,1000)<0,"spike at exit");
  b.features[exit]=ArcadeItems.NONE;h.arrival[third]=300;
  verify(h.edge.attempt(h,1000)<0,"rival cuts off escape");
  h.mapRivals();b.foodAge[rim]=1;
  verify(h.edge.attempt(h,1000)<0,"unconfirmed bean");
  b.foodAge[rim]=2;b.motion.covered=true;
  verify(h.edge.attempt(h,1000)<0,"obscured eyes");
  b.motion.covered=false;b.dir=side;b.phase=.25;
  verify(h.edge.attempt(h,1000)<0,"too late for two turns");
  b.phase=.08;
  verify(h.edge.attempt(h,1000)==d,"early turn with clear exit");
 }
 static void forecast(int d,int rim,int[] pixels){
  ArcadeGrid b=setup(d,id(14,12),rim);
  int dest=b.next[b.at][d],flank=b.next[dest][(d+1)&3];
  verify(b.clearForecast(pixels,dest),"clear route");
  verify(!b.clearForecast(pixels,-1),"outside grid");
  b.cells[dest]=WALL;
  verify(!b.clearForecast(pixels,dest),"wall");
  b.cells[dest]=OPEN;b.danger[dest]=5;
  verify(!b.clearForecast(pixels,dest),"nearby danger");
  b.danger[dest]=0;b.crossing[dest]=22;
  verify(!b.clearForecast(pixels,dest),"crossing rival");
  b.crossing[dest]=0;
  // A fresh magenta tip can precede the next update of the board map.
  for(int tile:new int[]{flank,dest}){
   for(int y=-6;y<=6;y++){
    int c=ax(tile)+W*(ay(tile)+y);
    Arrays.fill(pixels,c-6,c+7,0xff00ff);
   }
   verify(!b.clearForecast(pixels,dest),"new tip at "+tile);
   Arrays.fill(pixels,0);
  }
  verify(b.clearForecast(pixels,dest),"route clear again");
 }
 public static void main(String[] args){
  int[] pixels=new int[W*540];
  for(int d=0;d<4;d++){
   int rim=id(14+14*DX[d],12+12*DY[d]);
   for(int s:new int[]{1,3})pickup(d,rim,(d+s)&3);
   ArcadeGrid g=new ArcadeGrid();
   g.at=rim;g.dir=d;int side=(d+1)&3;
   verify(g.turnMillis(side)==60,"item mode timing unchanged");
   g.hunt=new ArcadeHunt();
   verify(g.turnMillis(side)==83,"early rim turn");
   verify(g.turnMillis(d)==60,"no extended straight");
   g.phase=.25;verify(g.turnMillis(side)==60,"late turn");g.phase=.09;
   g.motion.covered=true;verify(g.turnMillis(side)==60,"covered");g.motion.covered=false;
   g.cells[g.next[rim][side]]=WALL;verify(g.turnMillis(side)==60,"blocked turn");
   g.at=id(14,12);verify(g.turnMillis(side)==60,"open ground");
   int nearCorner=id(14+14*DX[d]+10*DY[d],12+12*DY[d]+8*DX[d]);
   ArcadeGrid crowded=setup(d,nearCorner-DX[d]-COL*DY[d],nearCorner);
   crowded.minBody=20;crowded.them=19;
   verify(crowded.hunt.edge.attempt(crowded.hunt,1000)<0,"no forced pickup near occupied corner");
   crowded.them=0;
   verify(crowded.hunt.edge.attempt(crowded.hunt,1000)==d,"uncontested pickup still allowed");
   unsafe(d,rim);
   forecast(d,rim,pixels);
  }
  System.out.println(checks+" wall pickup and forecast checks passed");
 }
}
