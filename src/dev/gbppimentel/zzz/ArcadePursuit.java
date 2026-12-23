package dev.gbppimentel.zzz;
import static dev.gbppimentel.zzz.ArcadeGrid.*;
import java.util.Arrays;

/** A fast rival that loses a straight path can turn toward our current
 * pivot. Trace an unobstructed chase and re-evaluate at each pivot.
 * This never makes a cell passable or lowers another threat estimate. */
final class ArcadePursuit {
 private static final int H=5;
 private final int[] dist=new int[N],queue=new int[N];
 private final int[][] cost=new int[H+1][N];
 boolean active;
 int penalty(int v,int eta){
  return active&&eta>0&&eta<=H?cost[eta][v]:0;
 }
 private boolean walk(ArcadeGrid b,int v){
  return v>=0&&v!=b.at&&b.safe(v)&&b.features[v]!=ArcadeItems.SPIKE&&
    b.features[v]!=ArcadeItems.HEAD;
 }
 private void prepare(ArcadeGrid b){
  active=true;
  for(int t=1;t<=H;t++)Arrays.fill(cost[t],0);
  Arrays.fill(dist,99);
  queue[0]=b.at;dist[b.at]=0;
  int n=1;
  for(int t=0;t<n;t++){
   int u=queue[t];
   if(dist[u]>=12)break;
   for(int v:b.next[u])if(walk(b,v)&&dist[v]==99){
    dist[v]=dist[u]+1;
    queue[n++]=v;
   }
  }
 }
 void update(ArcadeHunt h){
  active=false;
  ArcadeGrid b=h.grid;
  if(b.at<0||h.invincible||h.coasting||b.motion.covered||
      b.motion.periodMs()<150||h.gold.head()>=0||h.threats.count()==0)return;
  for(int v=0;v<N;v++){
   int tier=h.threats.tier(v);
   if((tier!=ArcadeThreats.RED&&tier!=ArcadeThreats.BLACK)||b.cells[v]!=BLOCK||
       b.minDistance(v,b.at)>12)continue;
   for(int d=0;d<4;d++)if(h.threats.pursuing(v,d)){
    if(!active)prepare(b);
    trace(b,v,d,tier);break;
   }
  }
 }
 private void trace(ArcadeGrid b,int pos,int heading,int tier){
  double lead=Math.max(.1,Math.min(1.12,1-b.phase));
  double perMove=b.motion.periodMs()*(tier==ArcadeThreats.RED?.0071:.0076);
  int strength=3000;
  for(int step=1;step<=8;step++){
   int choice=-1,near=step==1?13:dist[pos],options=0;
   for(int j=0;j<3;j++){
    int d=(heading+(j==2?3:j))&3;
    int v=b.next[pos][d];
    if(v<0||dist[v]>=99)continue;
    if(v==b.at)return;
    if(dist[v]<near){choice=d;near=dist[v];options=1;}
    else if(dist[v]==near&&choice>=0)options++;
   }
   if(choice<0||choice!=heading&&options>1)return;
   if(options>1)strength=strength*8/10;
   if(choice!=heading)strength=strength*8/10;
   heading=choice;pos=b.next[pos][heading];
   for(int eta=1;eta<=H;eta++){
    double gap=step-(eta+lead)*perMove;
    if(gap>.55||gap< -3.2)continue;
    int weight=gap< -1.2?strength/2:strength;
    if(gap>.10)weight=weight*2/3;
    if(eta>=3)weight=weight*2/eta;
    cost[eta][pos]=Math.max(cost[eta][pos],weight);
   }
  }
 }
 private final int[] lanes=new int[4],blocked=new int[4],when=new int[N];
 // A straight or turning chase can cut off our last exit. Compare
 // distinct reachable cells before the predicted crossing closes it.
 private int room(ArcadeHunt h,int d){
  ArcadeGrid b=h.grid;int root=b.next[b.at][d];
  int n=1;queue[0]=root;
  Arrays.fill(when,99);when[root]=1;
  for(int i=0;i<n;i++){
   int x=queue[i],eta=when[x];
   if(eta>=7)break;
   int t=eta+1;
   for(int z:b.next[x])if(walk(b,z)&&when[z]>t){
    if(penalty(z,Math.min(H,t))>=450){
     blocked[d]++;continue;
    }
    if(h.threats.penalty(z,t)>=1600&&eta<=2)continue;
    queue[n++]=z;when[z]=t;
   }
  }
  return n;
 }
 void compare(ArcadeHunt h){
  update(h);
  if(!active||h.position.pursuing||h.position.yielding())return;
  ArcadeGrid b=h.grid;int best=-1;
  Arrays.fill(lanes,0);Arrays.fill(blocked,0);
  for(int d=0;d<4;d++){
   int v=b.next[b.at][d];
   if(d==(b.dir^2)||!h.open(v))continue;
   lanes[d]=room(h,d);
   if(b.cells[v]!=OPEN||b.danger[v]!=0||b.edge(v)<2||h.exposure[d]>0||
      h.race[d]>=1500||h.margin[d]<16||h.threats.penalty(v,1)>=550||
      penalty(v,1)>0||h.arrival[v]<320||h.reach[v]<2)continue;
   int ahead=b.next[v][d];
   if(!walk(b,ahead)||b.cells[ahead]!=OPEN||b.danger[ahead]>=5||
      penalty(ahead,2)>0||h.threats.penalty(ahead,2)>=850)continue;
   if(best<0||lanes[d]>lanes[best])best=d;
  }
  if(best<0||lanes[best]<30)return;
  for(int d=0;d<4;d++){
   if(lanes[d]==0||blocked[d]==0||lanes[d]+9>lanes[best])continue;
   int v=b.next[b.at][d];
   if(b.cells[v]!=OPEN||h.loot[v]!=0||h.margin[d]>h.margin[best]+4)continue;
   h.race[d]+=Math.min(6000,1500+170*(lanes[best]-lanes[d]));
  }
 }
}
