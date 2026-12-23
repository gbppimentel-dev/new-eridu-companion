package dev.gbppimentel.zzz;
import static dev.gbppimentel.zzz.ArcadeGrid.*;
import java.util.Arrays;
final class ArcadeInteriorTest {
 static int count;
 static void test(boolean condition){if(!condition)throw new AssertionError("check "+count);count++;}
 public static void main(String[] args){
  for(int d=0;d<4;d++){
   ArcadeGrid b=new ArcadeGrid();ArcadeHunt h=new ArcadeHunt();b.hunt=h;h.grid=b;
   int step=DX[d]+COL*DY[d],side=DX[(d+1)&3]+COL*DY[(d+1)&3];
   int wall=id(14+14*DX[d],12+12*DY[d]);b.dir=d;b.at=wall-3*step;b.length=b.minBody=21;
   b.cells[b.at]=SELF;
   h.threats.reset();h.compareExits();h.measureRoom();h.mapInterior();
   test(!h.routeInward);test(h.rimCost(b.at,b.at+step,1)==0);
   int opp=b.at+4*side+step;
   b.cells[opp]=BLOCK;b.features[opp]=ArcadeItems.HEAD;
   int[] p=new int[W*540];
   for(int j=-6;j<=6;j++){
    int center=ax(opp)+W*(ay(opp)+j);Arrays.fill(p,center-6,center+7,0xff0000);
   }
   h.threats.update(b,p,1000);h.compareExits();h.measureRoom();h.mapInterior();
   test(h.routeInward);test(h.rimCost(b.at,b.at+step,1)>h.rimCost(b.at,b.at-step,1));
   test(h.rimCost(b.at,b.at+step,9)==0);
   int pressed=h.rimCost(b.at,b.at+step,1);
   for(int n=-4;n<=4;n++)b.cells[b.at+n*side]=SELF;
   h.compareExits();h.measureRoom();h.mapInterior();
   test(h.rimCost(b.at,b.at+step,1)>pressed);
   h.position.pursuing=true;h.mapInterior();test(!h.routeInward);
   h.position.pursuing=false;h.invincible=true;h.mapInterior();test(!h.routeInward);
   h.invincible=false;h.coasting=true;h.mapInterior();test(!h.routeInward);
   h.coasting=false;b.minBody=10;h.mapInterior();test(!h.routeInward);
  }
  System.out.println(count+" approach checks passed");
 }
}
