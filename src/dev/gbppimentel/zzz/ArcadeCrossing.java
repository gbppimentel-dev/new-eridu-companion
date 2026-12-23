package dev.gbppimentel.zzz;
import java.util.Arrays;
import static dev.gbppimentel.zzz.ArcadeGrid.*;

// For each move simulate nearby chasers re-aiming at that move, then
// check if there is an exit if they reach the crossing before us.
final class ArcadeCrossing {
 private final int[] q=new int[N],dist=new int[N],arrival=new int[N],time=new int[N];
 private final int[] near=new int[10],kind=new int[10],heading=new int[10],room=new int[4];
 private int count;
 private int spread(ArcadeHunt h,int d){
  ArcadeGrid b=h.grid;
  int root=b.next[b.at][d];
  Arrays.fill(dist,99);
  Arrays.fill(arrival,9999);
  q[0]=root;dist[root]=0;
  int n=1,free=0;
  for(int j=0;j<n;j++){
   int v=q[j];if(dist[v]>=10)break;
   if(dist[v]<8)free++;
   for(int u:b.next[v])if(u>=0&&dist[u]==99&&u!=b.at&&h.open(u)){
    dist[u]=dist[v]+1;q[n++]=u;
   }
  }
  // Take the shortest clear line to this proposed move. The known
  // heading resolves ties. Refuse to cross the current pivot or body.
  for(int j=0;j<count;j++){
   int p=near[j],dir=heading[j];
   for(int t=1;t<=10;t++){
    int best=99,next=-1;
    for(int k=0;k<3;k++){
     int c=(dir+(k==2?3:k))&3,v=b.next[p][c];
     if(v<0||dist[v]>=best||t>1&&dist[v]>=dist[p])continue;
     best=dist[v];next=c;
    }
    if(next<0)break;
    dir=next;p=b.next[p][dir];
    arrival[p]=Math.min(arrival[p],t*kind[j]);
    if(best==0)break;
   }
  }
  // Retain some credit for total room if the chase turns away.
  n=1;Arrays.fill(time,99);time[root]=1;
  for(int j=0;j<n;j++){
   int v=q[j],t=time[v]+1;
   if(t>8)break;
   for(int u:b.next[v])if(u>=0&&dist[u]<99&&time[u]==99&&
        arrival[u]>100*(t+1)&&h.threats.penalty(u,t)<1600){
    time[u]=t;q[n++]=u;
   }
  }
  return (free+2*n)/3;
 }
 void compare(ArcadeHunt h){
  ArcadeGrid b=h.grid;
  if(b.at<0||h.position.pursuing||h.position.yielding()||b.motion.covered||h.invincible||h.coasting||b.motion.periodMs()<150||
     b.minBody<12||b.length<10||h.gold.head()>=0||h.threats.count()==0)return;
  count=0;
  for(int v=0;v<N&&count<near.length;v++){
   int k=h.threats.tier(v);
   if((k!=ArcadeThreats.RED&&k!=ArcadeThreats.BLACK)||b.minDistance(v,b.at)>10)continue;
   for(int d=0;d<4;d++)if(h.threats.pursuing(v,d)){
    near[count]=v;kind[count]=(int)Math.round((k==ArcadeThreats.RED?14100:13200)/b.motion.periodMs());heading[count++]=d;break;
   }
  }
  if(count==0)return;
  int best=-1;
  Arrays.fill(room,-1);
  for(int d=0;d<4;d++){
   int v=b.next[b.at][d];
   if(d==(b.dir^2)||!h.open(v)||b.cells[v]!=OPEN||h.loot[v]!=0)continue;
   room[d]=spread(h,d);
   if(b.danger[v]!=0||b.edge(v)<3||h.exposure[d]>0||h.race[d]>=2000||
      h.margin[d]<9||h.threats.penalty(v,1)>=550||h.arrival[v]<320||h.reach[v]<2)continue;
   int w=b.next[v][d];
   if(!h.open(w)||b.danger[w]>=5||h.threats.penalty(w,2)>=900||arrival[w]<=320)continue;
   if(best<0||room[d]>room[best])best=d;
  }
  if(best<0||room[best]<26)return;
  for(int d=0;d<4;d++){
   if(room[d]<0||room[d]+10>room[best]||h.margin[d]>h.margin[best]+6)continue;
   h.race[d]+=Math.min(7600,2400+135*(room[best]-room[d]));
  }
 }
}
