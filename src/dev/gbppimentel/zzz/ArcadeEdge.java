package dev.gbppimentel.zzz;
import static dev.gbppimentel.zzz.ArcadeGrid.*;

/** When the only bean is on the rim, approach it with an exit already
 * visible. Do not turn towards one if a rival can reach the exit first. */
final class ArcadeEdge {
 private int next=-1,direction=-1,remaining;
 private long last;
 private int safeRun(ArcadeHunt h,int tile,int d,int start){
  ArcadeGrid b=h.grid;
  for(int n=1;n<=5;n++){
   tile=b.next[tile][d];
   if(tile<0||!h.open(tile)||b.cells[tile]==SPEED||h.loot[tile]!=0
    ||h.threats.penalty(tile,start+n)>400||b.danger[tile]>0||b.risk[tile]>5)return n-1;
   if(n<=3&&h.arrival[tile]<(n+start+1)*100)return n-1;
  }
  return 5;
 }
 int attempt(ArcadeHunt h,long now){
  ArcadeGrid b=h.grid;
  if(h.invincible||h.coasting||b.motion.covered||b.turn>=0||b.motion.periodMs()<165
    ||h.gold.head()>=0||b.length<4||b.minBody>=22||b.phase>.32||b.walls>=48||b.noiseWalls>=14){
   remaining=0;return -1;
  }
  if(remaining>0&&b.at==next&&now-last<=280&&b.dir!=(direction^2)){
   if(safeRun(h,b.at,direction,0)>=remaining){
    h.depth=remaining--;
    for(int n=1;n<=h.depth;n++)h.route[n]=direction;
    last=now;next=b.next[b.at][direction];
    return direction;
   }
  }
  remaining=0;
  for(int j=0;j<3;j++){
   int d=(b.dir+(j==2?3:j))&3,z=b.at;
   for(int n=1;n<=3;n++){
    z=b.next[z][d];
    if(z<0||!h.open(z)||b.cells[z]==SPEED||h.loot[z]!=0||h.threats.penalty(z,n)>250
       ||b.danger[z]>0||b.risk[z]>0||h.arrival[z]<(n+2)*100)break;
    if(b.cells[z]==OPEN)continue;
    if(b.edge(z)!=0||b.cells[z]!=BEAN||b.foodAge[z]<2||b.features[z]!=ArcadeItems.BEAN)break;
    // A short clear exit along an occupied corner can still leave a
    // long body trapped. Let the full planner compare escape routes.
    if(b.minBody>=14&&b.them>=14&&
       Math.min(z%COL,COL-1-z%COL)+Math.min(z/COL,ROW-1-z/COL)<=6)break;
    int out=-1,best=0;
    for(int k=0;k<3;k++){
     int side=(d+(k==2?3:k))&3;
     int free=safeRun(h,z,side,n);
     int score=free>=3?free+(side==d?3:0):0;
     if(score>best){best=score;out=side;}
    }
    if(out<0||n==1&&out!=d&&b.dir!=d&&b.phase>.18)break;
    if(h.space(b.next[b.at][d],b.minBody+1)<2*b.minBody+5)break;
    h.depth=n+3;
    for(int k=1;k<=h.depth;k++)h.route[k]=k<=n?d:out;
    if(n==1){next=z;direction=out;last=now;remaining=3;}
    return d;
   }
  }
  return -1;
 }
}
