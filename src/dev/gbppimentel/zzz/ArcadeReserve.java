package dev.gbppimentel.zzz;

import static dev.gbppimentel.zzz.ArcadeGrid.*;

/** Prefer lanes with several exits after the next bend. Count distinct
 * outward steps before a rival can arrive. A long corridor with only one
 * exit at each step should not look as safe as a broad interior lane. */
final class ArcadeReserve {
 final int[] width=new int[4];
 private boolean clean(ArcadeHunt h,int v,int step){
  ArcadeGrid g=h.grid;
  return h.open(v)&&g.cells[v]!=SPEED&&g.danger[v]<5&&
    h.arrival[v]>=step*100+65&&h.threats.penalty(v,step)<850;
 }
 private int width(ArcadeHunt h,int v){
  ArcadeGrid g=h.grid;
  // Reuse the planner's queue and stamp. Each cell contributes once, and
  // an earlier layer leads back into our trail rather than to a new exit.
  int stamp=++h.mark,n=1,total=0;
  h.q[0]=v;h.seen[v]=stamp;h.times[v]=1;
  for(int i=0;i<n;i++){
   int u=h.q[i],step=h.times[u],doors=0;
   for(int w:g.next[u]){
    if(!clean(h,w,step+1)||h.seen[w]==stamp&&h.times[w]<step)continue;
    if(h.reach[w]>=2)doors++;
    if(step<6&&h.seen[w]!=stamp){
     h.q[n++]=w;h.seen[w]=stamp;h.times[w]=step+1;
    }
   }
   if(step<2||doors<1)continue;
   total+=1;
   if(doors>=2)total+=g.edge(u)>=5&&h.room[u]>=26?4:1;
  }
  return total;
 }
 void compare(ArcadeHunt h){
  ArcadeGrid g=h.grid;
  java.util.Arrays.fill(width,0);
  if(h.invincible||h.coasting||g.motion.covered||g.minBody<10||g.motion.periodMs()<150||
     h.gold.head()>=0||h.position.pursuing||h.threats.count()==0)return;
  // The suggested escape must tolerate one delayed steering observation.
  int best=0,pick=-1;
  for(int d=0;d<4;d++){
   int v=g.next[g.at][d];
   if(d==(g.dir^2)||!clean(h,v,1))continue;
   width[d]=width(h,v);
   int next=g.next[v][d];
   if(h.exposure[d]>0||h.race[d]>=1400||h.threats.penalty(v,1)>=650||
       h.margin[d]<13||g.risk[v]>=8||g.danger[v]!=0||h.arrival[v]<285||h.reach[v]<2||!clean(h,next,2))continue;
   if(g.edge(v)<2||h.arrival[v]<340&&g.edge(v)<3)continue;
   if(width[d]>best){best=width[d];pick=d;}
  }
  // A long body can wrap around a rival while the static flood
  // still sees a way through. Near the rim, compare both open sides
  // before turning through the mouth of a tight bend.
  if(g.minBody>=12&&g.edge(g.at)<=7){
   for(int d=0;d<4;d++){
    int v=g.next[g.at][d];
    if(d==(g.dir^2)||!h.open(v)||g.cells[v]!=OPEN||h.loot[v]!=0||
       h.coil[d]<145||h.margin[d]>=27||h.room[v]>=27||width[d]>29)continue;
    for(int alt=0;alt<4;alt++){
     int z=g.next[g.at][alt];
     if(alt==d||alt==(g.dir^2)||!clean(h,z,1)||g.edge(z)<1||g.danger[z]!=0||
        h.arrival[z]<355||h.room[z]<=h.room[v]+7||h.margin[alt]+4<h.margin[d]||
        h.coil[alt]>h.coil[d]-78||h.race[alt]>4100||h.exposure[alt]>0||
        !clean(h,g.next[z][alt],2)||h.reach[z]<2)continue;
     h.race[d]+=7600;break;
    }
   }
  }
  if(best<14)return;
  int exit=g.next[g.at][pick];
  for(int d=0;d<4;d++){
   int v=g.next[g.at][d];
   // Leave immediate pickups to the existing pickup and escape checks.
   if(d==(g.dir^2)||!h.open(v)||g.cells[v]!=OPEN||width[d]>=best)continue;
   // A long snake can fill a large U while both branches still have
   // ample local room. Unwind before the opposite end of the bend cuts
   // the next lane off. The outward branch must stay clear for three steps.
   if(g.minBody>=28&&g.length>=26&&h.coil[d]>=175&&h.coil[d]-h.coil[pick]>=80&&
      h.coil[pick]<=110&&g.edge(exit)>=4&&h.arrival[exit]>=420&&h.margin[pick]>=32&&
      h.margin[pick]>=h.margin[d]-2&&h.race[pick]<=750&&best>=75&&
      h.room[exit]>=28&&h.room[exit]+10>=h.room[v]&&
      clean(h,g.next[g.next[exit][pick]][pick],3))
    h.exposure[d]=Math.max(h.exposure[d],3900);
   // Do not give up a safely held interior to approach a rival.
   if(h.arrival[exit]<460&&h.arrival[v]>h.arrival[exit]+120&&
      h.room[v]>=28&&g.edge(v)>=5&&h.margin[d]>=22)continue;
   int gap=best-width[d];
   // If our own trail is already wrapping around this branch, unwind
   // while the wider alternative still has at least two clean steps.
   boolean winding=h.coil[d]>=120&&h.coil[d]-h.coil[pick]>=62&&
       h.margin[pick]>=h.margin[d]+4&&h.arrival[exit]>=350&&h.room[exit]>=h.room[v]-3;
   if(winding&&gap>=7&&h.margin[d]<42){
    h.exposure[d]=Math.max(h.exposure[d],2200);
    h.race[d]+=1350;
   }
   if(gap<9||4*gap<best||h.margin[d]>44&&h.room[v]>=35)continue;
   h.race[d]+=Math.min(4900,gap*(width[d]<25?103:40));
   if(width[d]*2<best&&(h.room[v]<29||h.coil[d]>=120||h.margin[d]<14))
    h.exposure[d]=Math.max(h.exposure[d],Math.min(4700,1100+gap*48));
  }
 }

 // A slow head can close the mouth of a broad turn before the usual low
 // territory check fires. Keep an exit outside our arc while both moves
 // still have room. Leave fast chases and scoring encounters alone.
 void unwind(ArcadeHunt h,long now){
  ArcadeGrid g=h.grid;
  if(h.start<0||now-h.start>=110000||g.minBody<16||g.length<14||
     h.invincible||h.coasting||g.motion.covered||g.motion.periodMs()<150||
     h.gold.head()>=0||h.chase.active||h.position.pursuing||h.position.yielding()||
     h.threats.count()==0)return;
  int slow=10,fast=10;
  for(int v=0;v<N;v++){
   int kind=h.threats.tier(v);
   if(kind==0)continue;
   int gap=g.minDistance(g.at,v);
   if(kind==ArcadeThreats.PURPLE||kind==ArcadeThreats.PINK)slow=Math.min(slow,gap);
   else fast=Math.min(fast,gap);
  }
  if(slow>=10||slow>=fast)return;
  for(int d=0;d<4;d++){
   int in=g.next[g.at][d];
   if(d==(g.dir^2)||!h.open(in)||g.cells[in]!=OPEN||h.loot[in]!=0||
      h.coil[d]<115||h.exposure[d]>0||h.race[d]>1400)continue;
   for(int a=0;a<4;a++){
    int out=g.next[g.at][a];
    if(a==d||a==(g.dir^2)||!clean(h,out,1)||g.cells[out]!=OPEN||h.loot[out]!=0||
       g.edge(out)<3||h.room[out]<29||g.danger[out]!=0||g.risk[out]>=8||h.reach[out]<3||
       h.threats.penalty(out,1)>=550||h.arrival[out]<360||h.exposure[a]!=0||
       h.race[a]>=1350||h.margin[a]<Math.max(14,h.margin[d]-1)||width[a]<width[d]-8||
       h.room[out]<h.room[in]+5||h.coil[d]-h.coil[a]<65)continue;
    int next=g.next[out][a];
    if(!clean(h,next,2)||!clean(h,g.next[next][a],3))continue;
    h.race[d]+=4800;
    break;
   }
  }
 }
}
